package com.shadowforge.model.game;

import com.shadowforge.model.entities.Enemy;
import com.shadowforge.model.entities.EntityFactory;
import com.shadowforge.model.entities.Player;
import java.util.HashSet;
import java.util.Set;

/**
 * Une partie en cours : le joueur et son équipe, ce qu'il a déjà battu et
 * ramassé, et les conditions de victoire et de défaite.
 *
 * <p>Les cartes sont rechargées à chaque changement de salle. La partie
 * retient donc les ennemis battus et les objets ramassés pour qu'ils ne
 * réapparaissent pas.</p>
 */
public class GameSession {

    /** Première carte chargée au début d'une partie. */
    public static final String FIRST_MAP = "cour.tmx";

    /** Position horizontale du joueur au début d'une partie. */
    public static final float START_X = 756f;

    /** Position verticale du joueur au début d'une partie. */
    public static final float START_Y = 40f;

    private final Player player;
    private final Set<String> defeatedEnemies = new HashSet<>();
    private final Set<String> pickedItems = new HashSet<>();
    private boolean bossDefeated;

    /** Commence une nouvelle partie. Le joueur n'a pas encore d'EpiMon. */
    public GameSession() {
        this.player = new Player(EntityFactory.PLAYER_NAME, START_X, START_Y);
    }

    /**
     * Donne au joueur son premier EpiMon. On ne peut le faire qu'une fois.
     *
     * @param starterId identifiant de l'EpiMon de départ (voir {@link EntityFactory#STARTER_IDS})
     * @throws IllegalArgumentException si l'identifiant est inconnu
     * @throws IllegalStateException    si le joueur a déjà choisi
     */
    public void chooseStarter(String starterId) {
        if (hasStarter()) {
            throw new IllegalStateException("The starter has already been chosen.");
        }
        player.addToTeam(EntityFactory.createStarter(starterId));
    }

    /** @return {@code true} si le joueur a déjà choisi son premier EpiMon */
    public boolean hasStarter() {
        return !player.getTeam().isEmpty();
    }

    /**
     * Construit la clé unique d'un objet de carte.
     *
     * @param mapFile    fichier de la carte, par exemple {@code "cour.tmx"}
     * @param objectName nom de l'objet dans la carte
     * @return la clé, par exemple {@code "cour.tmx:enemy_segfault"}
     */
    public static String key(String mapFile, String objectName) {
        return mapFile + ":" + objectName;
    }

    /** @return le joueur de la partie */
    public Player getPlayer() {
        return player;
    }

    /**
     * Enregistre un combat gagné (ennemi battu ou capturé) : cet ennemi ne
     * reviendra plus sur la carte.
     *
     * @param enemyKey clé de l'ennemi (voir {@link #key(String, String)})
     * @param enemy    l'ennemi battu ou capturé
     * @throws IllegalArgumentException si un paramètre est {@code null}
     */
    public void recordVictory(String enemyKey, Enemy enemy) {
        if (enemyKey == null || enemy == null) {
            throw new IllegalArgumentException("Enemy key and enemy cannot be null.");
        }

        defeatedEnemies.add(enemyKey);
        if (enemy.isBoss()) {
            bossDefeated = true;
        }
    }

    /**
     * @param enemyKey clé d'un ennemi
     * @return {@code true} si cet ennemi a déjà été battu
     */
    public boolean isEnemyDefeated(String enemyKey) {
        return defeatedEnemies.contains(enemyKey);
    }

    /**
     * Ramasse un objet posé sur une carte : il va dans le sac du joueur.
     * Un même objet ne peut être ramassé qu'une fois.
     *
     * @param pickupKey clé de l'objet sur la carte
     * @param itemId    identifiant de l'objet donné
     * @return {@code true} si l'objet a été ramassé, {@code false} s'il l'avait déjà été
     */
    public boolean pickItem(String pickupKey, String itemId) {
        if (pickedItems.contains(pickupKey)) {
            return false;
        }

        player.getInventory().add(itemId);
        pickedItems.add(pickupKey);
        return true;
    }

    /**
     * @param pickupKey clé d'un objet de carte
     * @return {@code true} si cet objet a déjà été ramassé
     */
    public boolean isItemPicked(String pickupKey) {
        return pickedItems.contains(pickupKey);
    }

    /** @return {@code true} si le boss est battu : la partie est gagnée */
    public boolean isWon() {
        return bossDefeated;
    }

    /** @return {@code true} si toute l'équipe du joueur est K.O. : la partie est perdue */
    public boolean isLost() {
        return hasStarter() && !player.hasFighterAlive();
    }
}
