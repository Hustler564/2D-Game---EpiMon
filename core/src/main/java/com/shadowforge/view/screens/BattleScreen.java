package com.shadowforge.view.screens;

import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.shadowforge.EpiMonGame;
import com.shadowforge.model.battle.Battle;
import com.shadowforge.model.battle.BattleMessage;
import com.shadowforge.model.battle.Skill;
import com.shadowforge.model.entities.Enemy;
import com.shadowforge.model.entities.Fighter;
import com.shadowforge.model.entities.Player;
import com.shadowforge.model.items.Inventory;
import com.shadowforge.model.items.Item;
import com.shadowforge.model.items.ItemFactory;
import com.shadowforge.view.ui.Ui;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Random;

/**
 * Écran de combat au tour par tour.
 *
 * <p>Cet écran ne contient aucune règle : il demande au joueur une action
 * (attaque, objet, capture, changement d'EpiMon ou fuite), la transmet à
 * {@link Battle}, puis affiche un par un les messages que le combat renvoie.</p>
 */
public class BattleScreen extends ScreenAdapter {

    /** Ce que le joueur est en train de faire sur cet écran. */
    private enum Mode {
        /** Lecture des messages du tour : Entrée passe au suivant. */
        MESSAGES,
        /** Menu principal : les cinq actions. */
        MAIN,
        /** Choix d'une compétence. */
        SKILLS,
        /** Choix d'un objet du sac. */
        ITEMS,
        /** Choix d'un EpiMon de l'équipe. */
        TEAM
    }

    private static final int MAIN_OPTION_COUNT = 5;
    private static final int COLUMNS = 2;

    private static final Color SKY = new Color(0.76f, 0.88f, 0.97f, 1f);
    private static final Color GROUND = new Color(0.80f, 0.90f, 0.76f, 1f);
    private static final Color PLATFORM = new Color(0.60f, 0.78f, 0.58f, 1f);
    private static final Color TEXT_BOX = new Color(0.16f, 0.24f, 0.40f, 1f);
    private static final Color TEXT_BOX_EDGE = new Color(0.86f, 0.72f, 0.30f, 1f);
    private static final Color SELECTED = new Color(0.80f, 0.90f, 1f, 1f);
    private static final Color SUBTLE = new Color(0.42f, 0.46f, 0.55f, 1f);

    private final EpiMonGame game;
    private final Ui ui;
    private final Battle battle;
    private final Player player;
    private final Enemy enemy;

    private final MenuList menu = new MenuList();
    private final Deque<BattleMessage> waitingMessages = new ArrayDeque<>();

    private Mode mode = Mode.MESSAGES;
    private String text;
    private int shownPlayerHp;
    private int shownEnemyHp;
    private float time;

    /**
     * @param game  le jeu, non {@code null}
     * @param enemy l'ennemi affronté, non {@code null}
     * @throws IllegalArgumentException si un paramètre est {@code null}
     */
    public BattleScreen(EpiMonGame game, Enemy enemy) {
        if (game == null || enemy == null) {
            throw new IllegalArgumentException("Game and enemy cannot be null.");
        }

        this.game = game;
        this.ui = game.getUi();
        this.enemy = enemy;
        this.player = game.getSession().getPlayer();
        this.battle = new Battle(player, enemy, new Random());

        shownPlayerHp = active().getHp();
        shownEnemyHp = enemy.getHp();
        text = enemy.isBoss()
                ? enemy.getName() + " commence la soutenance !"
                : enemy.getName() + " (niveau " + enemy.getLevel() + ") bloque le passage !";
    }

    /** @return l'EpiMon du joueur qui est au combat */
    private Fighter active() {
        return player.getActiveFighter();
    }

    // ------------------------------------------------------------------
    // Mise à jour
    // ------------------------------------------------------------------

    @Override
    public void render(float delta) {
        time += delta;
        if (update()) {
            draw();
        }
    }

    /** @return {@code false} si le combat est fini et qu'on a quitté cet écran */
    private boolean update() {
        switch (mode) {
            case MESSAGES -> {
                if (MenuList.confirmPressed()) {
                    return nextMessage();
                }
            }
            case MAIN -> updateMainMenu();
            case SKILLS -> updateSkillMenu();
            case ITEMS -> updateItemMenu();
            case TEAM -> updateTeamMenu();
            default -> { }
        }
        return true;
    }

    /**
     * Affiche le message suivant. S'il n'y en a plus : termine le combat,
     * demande un nouvel EpiMon si l'actif est K.O., ou rend la main au joueur.
     */
    private boolean nextMessage() {
        if (!waitingMessages.isEmpty()) {
            show(waitingMessages.poll());
            return true;
        }
        if (battle.isOver()) {
            game.endBattle(battle.getResult());
            return false;
        }

        mode = battle.mustSwitch() ? Mode.TEAM : Mode.MAIN;
        menu.reset();
        return true;
    }

    private void show(BattleMessage message) {
        text = message.text();
        shownPlayerHp = message.playerHp();
        shownEnemyHp = message.enemyHp();
    }

    /** Met en attente les messages d'un tour et affiche le premier. */
    private void play(List<BattleMessage> messages) {
        waitingMessages.addAll(messages);
        mode = Mode.MESSAGES;
        if (!waitingMessages.isEmpty()) {
            show(waitingMessages.poll());
        }
    }

    /** Affiche une simple information, sans faire jouer l'ennemi. */
    private void inform(String information) {
        text = information;
        mode = Mode.MESSAGES;
    }

    private void updateMainMenu() {
        menu.updateGrid(MAIN_OPTION_COUNT, COLUMNS);
        if (!MenuList.confirmPressed()) {
            return;
        }

        switch (menu.getSelected()) {
            case 0 -> open(Mode.SKILLS);
            case 1 -> {
                if (player.getInventory().isEmpty()) {
                    inform("Le sac est vide.");
                } else {
                    open(Mode.ITEMS);
                }
            }
            case 2 -> chooseCapture();
            case 3 -> open(Mode.TEAM);
            default -> play(battle.flee());
        }
    }

    private void open(Mode next) {
        mode = next;
        menu.reset();
    }

    /** Tente une capture, s'il reste une Pull Request (le refus pour un boss vient du combat). */
    private void chooseCapture() {
        if (!enemy.isBoss() && player.getInventory().getQuantity(ItemFactory.PULL_REQUEST) == 0) {
            inform("Aucune Pull Request dans le sac.");
        } else {
            play(battle.capture());
        }
    }

    private void updateSkillMenu() {
        menu.updateGrid(active().getSkills().size(), COLUMNS);

        if (MenuList.backPressed()) {
            open(Mode.MAIN);
        } else if (MenuList.confirmPressed()) {
            play(battle.attack(active().getSkill(menu.getSelected())));
        }
    }

    private void updateItemMenu() {
        Inventory inventory = player.getInventory();
        List<String> ids = inventory.getItemIds();
        menu.updateGrid(ids.size(), COLUMNS);

        if (MenuList.backPressed()) {
            open(Mode.MAIN);
        } else if (MenuList.confirmPressed()) {
            String itemId = ids.get(menu.getSelected());
            if (ItemFactory.PULL_REQUEST.equals(itemId)) {
                chooseCapture();
            } else if (inventory.canUse(itemId, active())) {
                play(battle.useItem(itemId));
            } else {
                inform("Inutile : les PV sont déjà au maximum.");
            }
        }
    }

    /** Choix d'un EpiMon : obligatoire (sans retour possible) quand l'actif est K.O. */
    private void updateTeamMenu() {
        List<Fighter> team = player.getTeam();
        menu.updateGrid(team.size(), COLUMNS);

        if (MenuList.backPressed() && !battle.mustSwitch()) {
            open(Mode.MAIN);
        } else if (MenuList.confirmPressed()) {
            int index = menu.getSelected();
            Fighter chosen = team.get(index);

            if (!chosen.isAlive()) {
                inform(chosen.getName() + " est K.O.");
            } else if (index == player.getActiveIndex()) {
                inform(chosen.getName() + " est déjà au combat.");
            } else {
                play(battle.switchTo(index));
            }
        }
    }

    // ------------------------------------------------------------------
    // Dessin
    // ------------------------------------------------------------------

    private void draw() {
        Fighter active = active();

        ui.clear(SKY);
        ui.begin();

        ui.rect(0, 0, Ui.WIDTH, 430, GROUND);
        ui.ellipse(730, 418, 400, 96, PLATFORM);
        ui.ellipse(70, 168, 520, 124, PLATFORM);

        if (shownEnemyHp > 0) {
            drawFighter(game.getSprites().forFighter(enemy), 930, 452, 6f, 250f, false, Ui.DANGER);
        }
        if (shownPlayerHp > 0) {
            drawFighter(game.getSprites().forFighter(active), 330, 214, 8f, 256f, true, Ui.ACCENT);
        }

        String enemyLabel = enemy.isBoss() ? "BOSS" : "Nv " + enemy.getLevel();
        drawCard(enemy.getName(), enemyLabel, shownEnemyHp, enemy.getMaxHp(), 60, 566);
        drawCard(active.getName(), "Nv " + active.getLevel(), shownPlayerHp, active.getMaxHp(), 750, 222);

        if (mode == Mode.MESSAGES) {
            drawMessageBox(text, Ui.WIDTH - 40);
            drawContinueArrow();
        } else if (mode == Mode.MAIN) {
            drawMessageBox("Que doit faire " + active.getName() + " ?", 740);
            ui.text(mainHint(), 54, 88, 1.15f, Ui.WARNING);
            drawChoiceGrid(mainLabels(), 780, 480, 1.1f);
        } else {
            drawChoiceGrid(choiceLabels(), 20, 820, mode == Mode.TEAM ? 1.15f : 1.3f);
            drawDetailBox();
        }

        ui.end();
    }

    /** Dessine un combattant posé sur le sol, agrandi sans dépasser une hauteur maximale. */
    private void drawFighter(Texture texture, float centerX, float groundY, float maxScale,
                             float maxHeight, boolean flipX, Color fallback) {
        if (texture == null) {
            ui.rect(centerX - 70, groundY, 140, 160, fallback);
            return;
        }

        float scale = Math.min(maxScale, maxHeight / texture.getHeight());
        float width = texture.getWidth() * scale;
        float height = texture.getHeight() * scale;
        ui.image(texture, centerX - width / 2f, groundY, width, height, flipX, Color.WHITE);
    }

    /** Fiche d'un combattant : son nom, une étiquette à droite et sa barre de vie. */
    private void drawCard(String name, String label, int hp, int maxHp, float x, float y) {
        float ratio = Math.max(0f, Math.min(1f, hp / (float) maxHp));

        ui.box(x, y, 480, 104, Ui.PAPER);
        ui.text(name, x + 18, y + 90, 1.5f, Ui.INK);
        ui.right(label, x + 462, y + 88, 1.15f, SUBTLE);

        ui.rect(x + 18, y + 34, 444, 24, Ui.INK);
        ui.text("PV", x + 26, y + 53, 1f, Ui.WARNING);
        ui.rect(x + 62, y + 39, 394, 14, Color.LIGHT_GRAY);
        ui.rect(x + 62, y + 39, 394 * ratio, 14, Ui.healthColor(ratio));

        ui.right(Math.max(0, hp) + " / " + maxHp, x + 462, y + 26, 1f, Ui.INK);
    }

    private void drawMessageBox(String message, float width) {
        ui.box(20, 16, width, 160, TEXT_BOX_EDGE);
        ui.rect(28, 24, width - 16, 144, TEXT_BOX);
        ui.wrapped(message, 54, 146, width - 80, 1.7f, Color.WHITE);
    }

    /** Petite flèche clignotante : il faut appuyer sur Entrée pour continuer. */
    private void drawContinueArrow() {
        if ((int) (time * 2.5f) % 2 == 0) {
            return;
        }
        float x = Ui.WIDTH - 86;
        float y = 44;
        for (int i = 0; i < 4; i++) {
            ui.rect(x + i * 4, y - i * 4, 28 - i * 8, 4, Color.WHITE);
        }
    }

    /** @return les cinq actions du menu principal, avec le nombre de Pull Requests restantes */
    private List<String> mainLabels() {
        int pullRequests = player.getInventory().getQuantity(ItemFactory.PULL_REQUEST);
        return List.of("ATTAQUE", "OBJETS", "CAPTURER x" + pullRequests, "EPIMONS", "FUITE");
    }

    /** @return une courte aide sur l'action sélectionnée dans le menu principal */
    private String mainHint() {
        return switch (menu.getSelected()) {
            case 0 -> "Utiliser une compétence";
            case 1 -> "Utiliser un objet du sac";
            case 2 -> enemy.isBoss()
                    ? "Impossible contre un boss"
                    : "Pull Request : " + Battle.captureChance(enemy) + " % de chance";
            case 3 -> "Envoyer un autre EpiMon";
            default -> enemy.isBoss() ? "Impossible contre un boss" : "Quitter le combat";
        };
    }

    private void drawCursor(float x, float y) {
        for (int i = 0; i < 5; i++) {
            ui.rect(x + i * 3, y - 10 + i * 2.5f, 3, 20 - i * 5, Ui.DANGER);
        }
    }

    /** Grille de choix sur deux colonnes (actions, compétences, objets ou EpiMons). */
    private void drawChoiceGrid(List<String> labels, float x, float width, float scale) {
        int rows = Math.max(2, (labels.size() + 1) / COLUMNS);
        float y = 16;
        float cellWidth = width / COLUMNS;
        float cellHeight = 160f / rows;

        ui.box(x, y, width, 160, Ui.PAPER);
        for (int i = 0; i < labels.size(); i++) {
            float cellX = x + (i % COLUMNS) * cellWidth;
            float cellY = y + 160 - (i / COLUMNS + 1) * cellHeight;

            if (i == menu.getSelected()) {
                ui.rect(cellX + 6, cellY + 4, cellWidth - 12, cellHeight - 8, SELECTED);
                drawCursor(cellX + 18, cellY + cellHeight / 2f);
            }
            ui.text(labels.get(i), cellX + 46, cellY + cellHeight / 2f + 9f * scale, scale, Ui.INK);
        }
    }

    /** @return les choix du sous-menu ouvert : compétences, objets ou EpiMons de l'équipe */
    private List<String> choiceLabels() {
        List<String> labels = new ArrayList<>();

        if (mode == Mode.SKILLS) {
            for (Skill skill : active().getSkills()) {
                labels.add(skill.getName());
            }
        } else if (mode == Mode.ITEMS) {
            for (String itemId : player.getInventory().getItemIds()) {
                labels.add(ItemFactory.create(itemId).getName() + "  x" + player.getInventory().getQuantity(itemId));
            }
        } else {
            for (Fighter fighter : player.getTeam()) {
                labels.add(fighter.getName() + "  Nv " + fighter.getLevel() + (fighter.isAlive() ? "" : "  K.O."));
            }
        }
        return labels;
    }

    /** Détail du choix sélectionné : une compétence, un objet ou un EpiMon de l'équipe. */
    private void drawDetailBox() {
        float x = 860;
        float y = 16;
        ui.box(x, y, 400, 160, Ui.PAPER);

        if (mode == Mode.SKILLS) {
            Skill skill = active().getSkill(menu.getSelected());
            ui.text(Ui.typeName(skill.getType().ordinal()), x + 18, y + 142, 1.3f,
                    Ui.typeColor(skill.getType().ordinal()));
            ui.text("Puissance " + skill.getPower() + "     Précision " + skill.getAccuracy() + " %",
                    x + 18, y + 104, 1.05f, Ui.INK);

            if (skill.getType().isStrongAgainst(enemy.getType())) {
                ui.text("Super efficace", x + 18, y + 70, 1.15f, Ui.GOOD_DARK);
            } else if (skill.getType().isWeakAgainst(enemy.getType())) {
                ui.text("Peu efficace", x + 18, y + 70, 1.15f, Ui.DANGER);
            } else {
                ui.text("Efficacité normale", x + 18, y + 70, 1.15f, SUBTLE);
            }
        } else if (mode == Mode.ITEMS) {
            List<String> ids = player.getInventory().getItemIds();
            Item item = ItemFactory.create(ids.get(menu.getSelected()));
            ui.text(item.getName(), x + 18, y + 142, 1.3f, Ui.INK);
            ui.wrapped(item.getDescription(), x + 18, y + 104, 364, 1.05f, Ui.INK);
        } else {
            Fighter fighter = player.getTeam().get(menu.getSelected());
            int type = fighter.getType().ordinal();
            ui.text(Ui.typeName(type), x + 18, y + 142, 1.3f, Ui.typeColor(type));
            ui.text("PV " + fighter.getHp() + " / " + fighter.getMaxHp(), x + 18, y + 104, 1.05f, Ui.INK);
            ui.text("Attaque " + fighter.getAttack() + "     Défense " + fighter.getDefense(),
                    x + 18, y + 74, 1.05f, Ui.INK);
        }

        String help = mode == Mode.TEAM && battle.mustSwitch()
                ? "Entrée : envoyer cet EpiMon"
                : "Entrée : valider     Échap : retour";
        ui.text(help, x + 18, y + 30, 0.9f, SUBTLE);
    }
}
