package com.shadowforge.view.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.shadowforge.EpiMonGame;
import com.shadowforge.application.exploration.CollisionService;
import com.shadowforge.application.exploration.PlayerMovementController;
import com.shadowforge.infrastructure.maps.MapCollisionLoader;
import com.shadowforge.infrastructure.maps.MapLoader;
import com.shadowforge.infrastructure.maps.MapObjectLoader;
import com.shadowforge.model.battle.BattleResult;
import com.shadowforge.model.entities.Enemy;
import com.shadowforge.model.entities.Entity;
import com.shadowforge.model.entities.Fighter;
import com.shadowforge.model.entities.Player;
import com.shadowforge.model.game.GameSession;
import com.shadowforge.model.items.Inventory;
import com.shadowforge.model.items.Item;
import com.shadowforge.model.items.ItemFactory;
import com.shadowforge.model.map.Door;
import com.shadowforge.model.map.ItemPickup;
import com.shadowforge.model.map.Npc;
import com.shadowforge.view.characters.CharacterDirection;
import com.shadowforge.view.characters.CharacterSprites;
import com.shadowforge.view.ui.Ui;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Écran d'exploration : le joueur se déplace sur une carte du campus.
 *
 * <p>À chaque image, l'écran lit le clavier, déplace le joueur (les collisions
 * sont gérées par {@link PlayerMovementController}), puis regarde s'il touche
 * une porte, un objet, un ennemi ou un personnage. Il dessine ensuite la
 * carte, les personnages et les informations du joueur.</p>
 */
public class ExplorationScreen extends ScreenAdapter {

    private static final float MAP_WIDTH = 1536f;
    private static final float MAP_HEIGHT = 1024f;
    private static final String MAP_FOLDER = "maps/";

    /** Partie de la carte visible à l'écran : la caméra suit le joueur. */
    private static final float VIEW_WIDTH = 960f;
    private static final float VIEW_HEIGHT = 540f;

    private static final float CHARACTER_SCALE = 1.5f;
    private static final float ITEM_SCALE = 1.5f;

    /** Distance à laquelle un ennemi déclenche le combat. */
    private static final float TOUCH_MARGIN = 10f;

    /** Distance à laquelle on peut parler à un personnage. */
    private static final float TALK_REACH = 26f;

    private static final float STEP_DURATION = 0.16f;
    private static final float TOAST_DURATION = 3f;

    private static final Color HINT_STRIP = new Color(0f, 0f, 0f, 0.55f);
    private static final Color DIM = new Color(0f, 0f, 0f, 0.6f);
    private static final Color SELECTED = new Color(0.80f, 0.90f, 1f, 1f);
    private static final Color SUBTLE = new Color(0.42f, 0.46f, 0.55f, 1f);
    private static final Color TEXT_BOX = new Color(0.16f, 0.24f, 0.40f, 1f);
    private static final Color TEXT_BOX_EDGE = new Color(0.86f, 0.72f, 0.30f, 1f);

    private final EpiMonGame game;
    private final Ui ui;
    private final CharacterSprites sprites;
    private final GameSession session;
    private final Player player;

    private final FitViewport worldViewport = new FitViewport(VIEW_WIDTH, VIEW_HEIGHT);
    private final MapLoader mapLoader = new MapLoader();
    private final MapCollisionLoader mapCollisionLoader = new MapCollisionLoader();
    private final MapObjectLoader mapObjectLoader = new MapObjectLoader();
    private final MenuList bagMenu = new MenuList();
    private final MenuList teamMenu = new MenuList();

    // Animation du joueur.
    private CharacterDirection playerDirection = CharacterDirection.DOWN;
    private boolean walking;
    private float walkTime;

    // Contenu de la carte affichée.
    private String mapFile;
    private OrthogonalTiledMapRenderer renderer;
    private PlayerMovementController movementController;
    private CollisionService collisionService;
    private List<Door> doors = new ArrayList<>();
    private Map<String, Enemy> enemies = new LinkedHashMap<>();
    private List<ItemPickup> pickups = new ArrayList<>();
    private List<Npc> npcs = new ArrayList<>();

    /** Vrai juste après un changement de carte, tant que le joueur est encore sur la porte. */
    private boolean doorsLocked;

    /** Ennemi qu'on vient de fuir : il ne relance pas le combat tant qu'on reste à côté. */
    private Enemy ignoredEnemy;

    private boolean bagOpen;
    private boolean teamOpen;

    /** Phrase du personnage à qui on parle, ou {@code null} si personne ne parle. */
    private String dialogue;
    private float elapsed;
    private String toast = "";
    private float toastTime;

    /**
     * Ouvre la première carte de la partie en cours.
     *
     * @param game le jeu, non {@code null}
     * @throws IllegalArgumentException si le jeu est {@code null}
     */
    public ExplorationScreen(EpiMonGame game) {
        if (game == null) {
            throw new IllegalArgumentException("Game cannot be null.");
        }

        this.game = game;
        this.ui = game.getUi();
        this.sprites = game.getSprites();
        this.session = game.getSession();
        this.player = session.getPlayer();

        worldViewport.update(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), true);
        loadMap(GameSession.FIRST_MAP, null);
        showToast("Bats ou capture les EpiMons, puis trouve Le Pédago de ouf en salle serveur !");
    }

    // ------------------------------------------------------------------
    // Chargement d'une carte
    // ------------------------------------------------------------------

    /**
     * Charge une carte : image, collisions, portes, ennemis, objets et personnages.
     * Les ennemis déjà battus et les objets déjà ramassés ne sont pas remis.
     *
     * @param file          fichier de la carte, par exemple {@code "cour.tmx"}
     * @param spawnDoorName porte près de laquelle placer le joueur, ou {@code null}
     */
    private void loadMap(String file, String spawnDoorName) {
        if (renderer != null) {
            renderer.dispose();
        }

        mapFile = file;
        TiledMap map = mapLoader.load(MAP_FOLDER + file);
        renderer = new OrthogonalTiledMapRenderer(map, 1f, ui.getBatch());

        collisionService = new CollisionService();
        mapCollisionLoader.loadCollisions(map, collisionService);

        /**System.out.println(
            "[DEBUG COLLISION] Carte : " + file
            + " | Obstacles chargés : "
            + collisionService.getObstacles().size()
        );**/

        addMapBoundaries();
        movementController = new PlayerMovementController(player, collisionService);

        doors = mapObjectLoader.loadDoors(map);

        enemies = new LinkedHashMap<>();
        for (Map.Entry<String, Enemy> entry : mapObjectLoader.loadEnemies(map).entrySet()) {
            if (!session.isEnemyDefeated(GameSession.key(file, entry.getKey()))) {
                enemies.put(entry.getKey(), entry.getValue());
            }
        }

        pickups = new ArrayList<>();
        for (ItemPickup pickup : mapObjectLoader.loadItems(map)) {
            if (!session.isItemPicked(GameSession.key(file, pickup.getKey()))) {
                pickups.add(pickup);
            }
        }

        // Les personnages sont des obstacles : on ne leur marche pas dessus.
        npcs = mapObjectLoader.loadNpcs(map);
        for (Npc npc : npcs) {
            collisionService.addObstacle(npc);
        }

        ignoredEnemy = null;
        Door spawnDoor = findDoor(spawnDoorName);
        if (spawnDoor != null) {
            placePlayerNear(spawnDoor);
            doorsLocked = true;
        }
    }

    /** Ajoute quatre murs invisibles autour de la carte pour ne pas en sortir. */
    private void addMapBoundaries() {
        int thickness = 100;
        int width = (int) MAP_WIDTH;
        int height = (int) MAP_HEIGHT;

        collisionService.addObstacle(new MapBoundary(-thickness, -thickness, thickness, height + 2 * thickness));
        collisionService.addObstacle(new MapBoundary(width, -thickness, thickness, height + 2 * thickness));
        collisionService.addObstacle(new MapBoundary(-thickness, -thickness, width + 2 * thickness, thickness));
        collisionService.addObstacle(new MapBoundary(-thickness, height, width + 2 * thickness, thickness));
    }

    /** Mur invisible au bord de la carte. */
    private static final class MapBoundary extends Entity {
        MapBoundary(float x, float y, int width, int height) {
            super(x, y, width, height);
        }
    }

    private Door findDoor(String name) {
        if (name == null) {
            return null;
        }
        for (Door door : doors) {
            if (door.getName().equals(name)) {
                return door;
            }
        }
        return null;
    }

    /**
     * Place le joueur sur la case libre la plus proche d'une porte, sans la
     * toucher (sinon il repartirait aussitôt dans l'autre salle).
     */
    private void placePlayerNear(Door door) {
        float centerX = door.getX() + (door.getWidth() - player.getWidth()) / 2f;
        float centerY = door.getY() + (door.getHeight() - player.getHeight()) / 2f;

        for (int radius = 0; radius <= 240; radius += 4) {
            for (int dx = -radius; dx <= radius; dx += 4) {
                for (int dy = -radius; dy <= radius; dy += 4) {
                    boolean onRing = Math.abs(dx) == radius || Math.abs(dy) == radius;
                    float x = centerX + dx;
                    float y = centerY + dy;

                    if (onRing && isInsideMap(x, y)
                            && collisionService.canMoveTo(player, x, y)
                            && !overlaps(x, y, door)) {
                        player.setPosition(x, y);
                        return;
                    }
                }
            }
        }

        player.setPosition(centerX, centerY);
    }

    private boolean overlaps(float x, float y, Entity other) {
        return x < other.getX() + other.getWidth()
                && x + player.getWidth() > other.getX()
                && y < other.getY() + other.getHeight()
                && y + player.getHeight() > other.getY();
    }

    private boolean isInsideMap(float x, float y) {
        return x >= 0 && y >= 0
                && x + player.getWidth() <= MAP_WIDTH
                && y + player.getHeight() <= MAP_HEIGHT;
    }

    /**
     * Appelée par le jeu au retour d'un combat.
     *
     * @param enemy  l'ennemi affronté
     * @param result résultat du combat
     */
    public void onBattleFinished(Enemy enemy, BattleResult result) {
        if (result == BattleResult.VICTORY) {
            enemies.values().remove(enemy);
            showToast(enemy.getName() + " est corrigé !");
        } else if (result == BattleResult.CAPTURED) {
            enemies.values().remove(enemy);
            showToast(enemy.getName() + " rejoint ton équipe !  (T : voir l'équipe)");
        } else {
            ignoredEnemy = enemy;
        }
    }

    // ------------------------------------------------------------------
    // Mise à jour (une fois par image)
    // ------------------------------------------------------------------

    @Override
    public void render(float delta) {
        if (update(delta)) {
            draw();
        }
    }

    /** @return {@code false} si on a changé d'écran : il ne faut alors plus dessiner celui-ci */
    private boolean update(float delta) {
        toastTime = Math.max(0f, toastTime - delta);
        elapsed += delta;

        if (dialogue != null) {
            if (MenuList.confirmPressed() || Gdx.input.isKeyJustPressed(Input.Keys.E)) {
                dialogue = null;
            }
            return true;
        }
        if (bagOpen) {
            updateBag();
            return true;
        }
        if (teamOpen) {
            updateTeam();
            return true;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.T)) {
            teamOpen = true;
            teamMenu.reset();
            return true;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.E)) {
            talkToNearbyNpc();
            return true;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.showMenu();
            return false;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.I)) {
            bagOpen = true;
            bagMenu.reset();
            return true;
        }

        handlePlayerMovement(delta);
        handleDoors();
        handlePickups();
        return !handleEnemies();
    }

    /** Sac ouvert : haut/bas pour choisir, Entrée pour utiliser sur l'EpiMon de tête, I ou Échap pour fermer. */
    private void updateBag() {
        Inventory inventory = player.getInventory();
        Fighter lead = player.getActiveFighter();
        List<String> ids = inventory.getItemIds();
        bagMenu.update(ids.size());

        if (MenuList.backPressed() || Gdx.input.isKeyJustPressed(Input.Keys.I)) {
            bagOpen = false;
            return;
        }
        if (MenuList.confirmPressed() && !ids.isEmpty()) {
            String itemId = ids.get(bagMenu.getSelected());
            if (inventory.canUse(itemId, lead)) {
                showToast(inventory.use(itemId, lead));
            } else {
                showToast("Cet objet ne peut pas servir maintenant.");
            }
        }
    }

    /** Équipe ouverte : haut/bas pour choisir, Entrée pour mettre l'EpiMon en tête, T ou Échap pour fermer. */
    private void updateTeam() {
        List<Fighter> team = player.getTeam();
        teamMenu.update(team.size());

        if (MenuList.backPressed() || Gdx.input.isKeyJustPressed(Input.Keys.T)) {
            teamOpen = false;
            return;
        }
        if (MenuList.confirmPressed()) {
            Fighter chosen = team.get(teamMenu.getSelected());
            if (chosen.isAlive()) {
                player.setActiveFighter(teamMenu.getSelected());
                showToast(chosen.getName() + " passe en tête : c'est lui qui combattra.");
            } else {
                showToast(chosen.getName() + " est K.O. Le barista de la cafétéria peut le soigner.");
            }
        }
    }

    /** Parle au personnage qui est à portée, s'il y en a un. Un soigneur soigne toute l'équipe. */
    private void talkToNearbyNpc() {
        for (Npc npc : npcs) {
            if (isNear(npc, TALK_REACH)) {
                dialogue = npc.getName() + " : " + npc.talkTo(player);
                return;
            }
        }
    }

    private void handlePlayerMovement(float delta) {
        float horizontal = 0;
        float vertical = 0;

        if (Gdx.input.isKeyPressed(Input.Keys.W) || Gdx.input.isKeyPressed(Input.Keys.UP)) {
            vertical += 1;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.S) || Gdx.input.isKeyPressed(Input.Keys.DOWN)) {
            vertical -= 1;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.A) || Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
            horizontal -= 1;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.D) || Gdx.input.isKeyPressed(Input.Keys.RIGHT)) {
            horizontal += 1;
        }

        if (horizontal < 0) {
            playerDirection = CharacterDirection.LEFT;
        } else if (horizontal > 0) {
            playerDirection = CharacterDirection.RIGHT;
        } else if (vertical > 0) {
            playerDirection = CharacterDirection.UP;
        } else if (vertical < 0) {
            playerDirection = CharacterDirection.DOWN;
        }

        float beforeX = player.getX();
        float beforeY = player.getY();
        movementController.move(horizontal, vertical, delta);

        walking = player.getX() != beforeX || player.getY() != beforeY;
        walkTime = walking ? walkTime + delta : 0f;
    }

    /** Change de carte quand le joueur marche sur une porte. */
    private void handleDoors() {
        Door touched = null;
        for (Door door : doors) {
            if (player.collidesWith(door)) {
                touched = door;
                break;
            }
        }

        if (touched == null) {
            doorsLocked = false;
            return;
        }
        if (!doorsLocked) {
            loadMap(touched.getTargetMap(), touched.getTargetSpawn());
        }
    }

    /** Ramasse les objets sur lesquels le joueur marche. */
    private void handlePickups() {
        Iterator<ItemPickup> iterator = pickups.iterator();
        while (iterator.hasNext()) {
            ItemPickup pickup = iterator.next();
            if (player.collidesWith(pickup)) {
                session.pickItem(GameSession.key(mapFile, pickup.getKey()), pickup.getItemId());
                iterator.remove();
                showToast("Objet ramassé : " + ItemFactory.create(pickup.getItemId()).getName()
                        + "  (I : ouvrir le sac)");
            }
        }
    }

    /** @return {@code true} si un combat vient d'être lancé */
    private boolean handleEnemies() {
        if (ignoredEnemy != null && !isNear(ignoredEnemy, TOUCH_MARGIN)) {
            ignoredEnemy = null;
        }

        for (Map.Entry<String, Enemy> entry : enemies.entrySet()) {
            Enemy enemy = entry.getValue();
            if (enemy != ignoredEnemy && isNear(enemy, TOUCH_MARGIN)) {
                game.startBattle(enemy, GameSession.key(mapFile, entry.getKey()));
                return true;
            }
        }
        return false;
    }

    /** @return {@code true} si le joueur est à moins de {@code margin} pixels de l'entité */
    private boolean isNear(Entity other, float margin) {
        return player.getX() < other.getX() + other.getWidth() + margin
                && player.getX() + player.getWidth() > other.getX() - margin
                && player.getY() < other.getY() + other.getHeight() + margin
                && player.getY() + player.getHeight() > other.getY() - margin;
    }

    private void showToast(String text) {
        toast = text;
        toastTime = TOAST_DURATION;
    }

    // ------------------------------------------------------------------
    // Dessin
    // ------------------------------------------------------------------

    private void draw() {
        ui.clear(Color.BLACK);
        drawWorld();

        ui.begin();
        drawHud();
        if (toastTime > 0f) {
            ui.panel(190, 596, 900, 40, Ui.ACCENT);
            ui.centered(toast, Ui.WIDTH / 2f, 623, 1.1f, Color.WHITE);
        }
        if (bagOpen) {
            drawBag();
        }
        if (teamOpen) {
            drawTeam();
        }
        if (dialogue != null) {
            ui.box(140, 50, 1000, 150, TEXT_BOX_EDGE);
            ui.rect(148, 58, 984, 134, TEXT_BOX);
            ui.wrapped(dialogue, 172, 172, 936, 1.25f, Color.WHITE);
            ui.right("Entrée", 1112, 84, 0.95f, Ui.WARNING);
        }
        ui.end();
    }

    /** Dessine la carte puis les objets, les personnages, les ennemis et le joueur, avec une caméra qui suit le joueur. */
    private void drawWorld() {
        SpriteBatch batch = ui.getBatch();
        OrthographicCamera camera = (OrthographicCamera) worldViewport.getCamera();

        camera.position.set(
                clamp(player.getX() + player.getWidth() / 2f, VIEW_WIDTH / 2f, MAP_WIDTH - VIEW_WIDTH / 2f),
                clamp(player.getY() + player.getHeight() / 2f, VIEW_HEIGHT / 2f, MAP_HEIGHT - VIEW_HEIGHT / 2f),
                0f);
        worldViewport.apply(false);
        camera.update();

        renderer.setView(camera);
        renderer.render();

        batch.setProjectionMatrix(camera.combined);
        batch.begin();

        for (ItemPickup pickup : pickups) {
            drawSprite(batch, sprites.forItem(pickup.getItemId()), pickup, ITEM_SCALE, bob(pickup), Ui.WARNING);
        }

        for (Npc npc : npcs) {
            Texture texture = sprites.forNpc(npc);
            float centerX = npc.getX() + npc.getWidth() / 2f;
            float top = npc.getY() + (texture == null ? npc.getHeight() : texture.getHeight() * CHARACTER_SCALE);
            drawSprite(batch, texture, npc, CHARACTER_SCALE, 0f, Ui.ACCENT);
            ui.centered(npc.getName(), centerX, top + 22f, 1.05f, Color.WHITE);
            if (dialogue == null && isNear(npc, TALK_REACH)) {
                ui.centered("E : parler", centerX, npc.getY() - 6f, 1.05f, Ui.WARNING);
            }
        }

        for (Enemy enemy : enemies.values()) {
            Texture texture = sprites.forFighter(enemy);
            float top = enemy.getY() + (texture == null ? enemy.getHeight() : texture.getHeight() * CHARACTER_SCALE);
            drawSprite(batch, texture, enemy, CHARACTER_SCALE, bob(enemy), Ui.DANGER);
            ui.centered(enemy.getName(), enemy.getX() + enemy.getWidth() / 2f, top + 26f, 1.05f,
                    enemy.isBoss() ? Ui.WARNING : Color.WHITE);
        }

        Texture playerTexture = walking
                ? sprites.forWalkingPlayer(playerDirection, (int) (walkTime / STEP_DURATION))
                : sprites.forPlayer(playerDirection);
        drawSprite(batch, playerTexture, player, CHARACTER_SCALE, 0f, Color.WHITE);

        batch.setColor(Color.WHITE);
        batch.end();
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }

    /** Petit mouvement de haut en bas pour que les objets et les ennemis attirent l'œil. */
    private float bob(Entity entity) {
        return (float) Math.sin(elapsed * 3f + entity.getX() * 0.05f) * 2.5f;
    }

    /** Dessine une image centrée sur une entité, ou un rectangle de couleur si l'image manque. */
    private void drawSprite(SpriteBatch batch, Texture texture, Entity entity, float scale,
                            float offsetY, Color fallback) {
        if (texture == null) {
            ui.rect(entity.getX(), entity.getY(), entity.getWidth(), entity.getHeight(), fallback);
            return;
        }

        float width = texture.getWidth() * scale;
        float height = texture.getHeight() * scale;
        float x = entity.getX() + (entity.getWidth() - width) / 2f;
        batch.draw(texture, x, entity.getY() + offsetY, width, height);
    }

    /** EpiMon de tête en haut à gauche, nom de la salle en haut à droite, aide en bas. */
    private void drawHud() {
        Fighter lead = player.getActiveFighter();
        float hpRatio = lead.getHp() / (float) lead.getMaxHp();
        float xpRatio = lead.getXp() / (float) Fighter.XP_PER_LEVEL;

        ui.panel(16, 586, 350, 118, Ui.ACCENT);
        ui.text(lead.getName(), 28, 694, 1.3f, Color.WHITE);
        ui.right("Nv " + lead.getLevel(), 354, 694, 1.2f, Ui.WARNING);
        ui.text("PV", 28, 664, 1f, Ui.MUTED);
        ui.bar(64, 650, 190, 12, hpRatio, Ui.healthColor(hpRatio));
        ui.right(lead.getHp() + " / " + lead.getMaxHp(), 354, 664, 1f, Color.WHITE);
        ui.text("XP", 28, 640, 1f, Ui.MUTED);
        ui.bar(64, 628, 190, 8, xpRatio, Ui.ACCENT);
        ui.text("Équipe " + standingCount() + " / " + player.getTeam().size() + " debout    Sac "
                + player.getInventory().getTotalCount(), 28, 612, 0.95f, Ui.WARNING);

        ui.panel(1010, 664, 254, 40, Ui.ACCENT);
        ui.centered(zoneName(), 1137, 692, 1.2f, Color.WHITE);

        ui.rect(0, 0, Ui.WIDTH, 34, HINT_STRIP);
        ui.centered("ZQSD / flèches : bouger    E : parler    T : équipe    I : sac    M : son    Échap : menu    F11 : plein écran",
                Ui.WIDTH / 2f, 24, 0.95f, Color.WHITE);
    }

    /** @return le nombre d'EpiMons de l'équipe qui ne sont pas K.O. */
    private int standingCount() {
        int count = 0;
        for (Fighter fighter : player.getTeam()) {
            if (fighter.isAlive()) {
                count++;
            }
        }
        return count;
    }

    private String zoneName() {
        return switch (mapFile) {
            case "cour.tmx" -> "Cour centrale";
            case "cafeteria.tmx" -> "Cafétéria";
            case "marie_curie.tmx" -> "Salle Marie Curie";
            case "soutenance.tmx" -> "Salle de soutenance";
            case "serveur.tmx" -> "Salle serveur";
            default -> mapFile;
        };
    }

    /** Fenêtre du sac : les objets avec leur quantité et leur description. */
    private void drawBag() {
        Inventory inventory = player.getInventory();
        List<String> ids = inventory.getItemIds();

        ui.rect(0, 0, Ui.WIDTH, Ui.HEIGHT, DIM);
        ui.box(340, 92, 600, 496, Ui.PAPER);
        ui.text("SAC", 370, 564, 1.7f, Ui.INK);

        if (ids.isEmpty()) {
            ui.text("Le sac est vide.", 370, 500, 1.25f, Ui.INK);
        }
        for (int i = 0; i < ids.size(); i++) {
            Item item = ItemFactory.create(ids.get(i));
            float y = 506 - i * 56;

            if (i == bagMenu.getSelected()) {
                ui.rect(356, y - 42, 568, 52, SELECTED);
            }
            ui.text(item.getName() + "   x" + inventory.getQuantity(item.getId()), 376, y, 1.25f, Ui.INK);
            ui.text(item.getDescription(), 376, y - 24, 0.95f, SUBTLE);
        }

        ui.text("Soins et bonus : pour " + player.getActiveFighter().getName() + ", l'EpiMon de tête.",
                370, 190, 0.95f, Ui.INK);
        ui.text("Entrée : utiliser     I ou Échap : fermer", 370, 122, 0.95f, SUBTLE);
    }

    /** Fenêtre de l'équipe : chaque EpiMon avec son niveau, son type et ses PV. */
    private void drawTeam() {
        List<Fighter> team = player.getTeam();

        ui.rect(0, 0, Ui.WIDTH, Ui.HEIGHT, DIM);
        ui.box(340, 92, 600, 496, Ui.PAPER);
        ui.text("ÉQUIPE", 370, 564, 1.7f, Ui.INK);

        for (int i = 0; i < team.size(); i++) {
            Fighter fighter = team.get(i);
            float y = 506 - i * 62;
            float ratio = fighter.getHp() / (float) fighter.getMaxHp();
            int type = fighter.getType().ordinal();

            if (i == teamMenu.getSelected()) {
                ui.rect(356, y - 46, 568, 56, SELECTED);
            }
            ui.text(fighter.getName() + "   Nv " + fighter.getLevel()
                    + (i == player.getActiveIndex() ? "   (en tête)" : ""), 376, y, 1.2f, Ui.INK);
            ui.right(Ui.typeName(type), 908, y, 0.95f, Ui.typeColor(type));
            ui.bar(376, y - 36, 300, 10, ratio, Ui.healthColor(ratio));
            ui.text(fighter.isAlive() ? fighter.getHp() + " / " + fighter.getMaxHp() + " PV" : "K.O.",
                    692, y - 24, 0.95f, fighter.isAlive() ? Ui.INK : Ui.DANGER);
        }

        ui.text("Entrée : mettre en tête     T ou Échap : fermer", 370, 122, 0.95f, SUBTLE);
    }

    // ------------------------------------------------------------------
    // Fenêtre et ressources
    // ------------------------------------------------------------------

    @Override
    public void resize(int width, int height) {
        worldViewport.update(width, height, true);
    }

    @Override
    public void dispose() {
        if (renderer != null) {
            renderer.dispose();
        }
        mapLoader.dispose();
    }
}
