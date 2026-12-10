package com.shadowforge.view.characters;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Texture;
import com.shadowforge.model.entities.Fighter;
import com.shadowforge.model.items.ItemFactory;
import com.shadowforge.model.map.Npc;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Charge une seule fois toutes les images du jeu (joueur, EpiMons, objets, personnages)
 * et les donne aux écrans.
 *
 * <p>Si une image manque, la méthode renvoie {@code null} : l'écran dessine
 * alors un simple rectangle de couleur au lieu de planter.</p>
 */
public class CharacterSprites {

    private static final String FOLDER = "sprites/";

    private final Map<CharacterDirection, Texture> playerTextures =
            new EnumMap<>(CharacterDirection.class);
    private final Map<CharacterDirection, Texture[]> walkTextures =
            new EnumMap<>(CharacterDirection.class);
    private final Map<String, Texture> fighterTextures = new HashMap<>();
    private final Map<String, Texture> itemTextures = new HashMap<>();
    private final Texture studentTexture;
    private final Texture baristaTexture;

    /** Charge toutes les images depuis le dossier {@code assets/sprites}. */
    public CharacterSprites() {
        for (CharacterDirection direction : CharacterDirection.values()) {
            String name = "player_" + direction.name().toLowerCase(Locale.ROOT);
            playerTextures.put(direction, load(name + ".png"));
            walkTextures.put(direction, new Texture[] {
                load(name + "_1.png"),
                load(name + "_2.png")
            });
        }

        fighterTextures.put("Javabot", load("javabot.png"));
        fighterTextures.put("Pixelle", load("pixelle.png"));
        fighterTextures.put("Gitou", load("gitou.png"));
        fighterTextures.put("Segfault", load("segfault.png"));
        fighterTextures.put("Memory Leak", load("memory_leak.png"));
        fighterTextures.put("Port 8080 Occupied", load("port_8080.png"));
        fighterTextures.put("CSS Cassé", load("broken_css.png"));
        fighterTextures.put("Vibe-Coder Sauvage", load("vibe_coder.png"));
        fighterTextures.put("Erreur 404", load("error_404.png"));
        fighterTextures.put("Erreur 500", load("error_500.png"));
        fighterTextures.put("Boucle Infinie", load("infinite_loop.png"));
        fighterTextures.put("Attaque DDoS", load("ddos.png"));
        fighterTextures.put("Heisenbug", load("heisenbug.png"));
        fighterTextures.put("Kernel Panic", load("kernel_panic.png"));
        fighterTextures.put("Le Pédago de ouf", load("pedago.png"));

        itemTextures.put(ItemFactory.CAFE, load("item_cafe.png"));
        itemTextures.put(ItemFactory.SUPER_CAFE, load("item_super_cafe.png"));
        itemTextures.put(ItemFactory.CLE_USB, load("item_cle_usb.png"));
        itemTextures.put(ItemFactory.CABLE_RJ45, load("item_cable_rj45.png"));
        itemTextures.put(ItemFactory.PULL_REQUEST, load("item_pull_request.png"));

        studentTexture = load("melda.png");
        baristaTexture = load("npc_barista.png");
    }

    private Texture load(String fileName) {
        FileHandle file = Gdx.files.internal(FOLDER + fileName);
        if (!file.exists()) {
            Gdx.app.error("CharacterSprites", "Missing sprite: " + fileName);
            return null;
        }
        return new Texture(file);
    }

    /**
     * @param direction direction dans laquelle regarde le joueur
     * @return l'image du joueur immobile
     */
    public Texture forPlayer(CharacterDirection direction) {
        return playerTextures.get(direction);
    }

    /**
     * @param direction direction de la marche
     * @param step      numéro du pas, pour alterner les deux images de marche
     * @return l'image du joueur en train de marcher
     */
    public Texture forWalkingPlayer(CharacterDirection direction, int step) {
        Texture[] frames = walkTextures.get(direction);
        Texture frame = frames[Math.abs(step) % frames.length];
        return frame == null ? forPlayer(direction) : frame;
    }

    /**
     * @param fighter un EpiMon (de l'équipe, sauvage ou boss)
     * @return son image, trouvée grâce à son nom
     */
    public Texture forFighter(Fighter fighter) {
        return fighterTextures.get(fighter.getName());
    }

    /**
     * @param itemId identifiant d'un objet
     * @return l'image de l'objet
     */
    public Texture forItem(String itemId) {
        return itemTextures.get(itemId);
    }

    /**
     * @param npc un personnage de la carte
     * @return son image : celle du barista, ou celle d'un étudiant pour les autres
     */
    public Texture forNpc(Npc npc) {
        return "Barista".equals(npc.getName()) ? baristaTexture : studentTexture;
    }

    /** Libère toutes les images. À appeler à la fermeture du jeu. */
    public void dispose() {
        if (studentTexture != null) {
            studentTexture.dispose();
        }
        if (baristaTexture != null) {
            baristaTexture.dispose();
        }
        disposeAll(playerTextures);
        disposeAll(fighterTextures);
        disposeAll(itemTextures);
        for (Texture[] frames : walkTextures.values()) {
            for (Texture frame : frames) {
                if (frame != null) {
                    frame.dispose();
                }
            }
        }
    }

    private void disposeAll(Map<?, Texture> textures) {
        for (Texture texture : textures.values()) {
            if (texture != null) {
                texture.dispose();
            }
        }
    }
}
