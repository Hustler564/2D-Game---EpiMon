package com.shadowforge.model.map;

import com.shadowforge.model.entities.Entity;
import com.shadowforge.model.entities.Player;

/**
 * Personnage non joueur posé sur une carte. Il dit une phrase quand on lui
 * parle, et certains (le barista de la cafétéria) soignent l'équipe du joueur.
 */
public class Npc extends Entity {

    /** Largeur de la hitbox d'un personnage sur la carte. */
    public static final int WIDTH = 24;

    /** Hauteur de la hitbox d'un personnage sur la carte. */
    public static final int HEIGHT = 28;

    private final String name;
    private final String message;
    private final boolean healer;

    /**
     * @param name    nom affiché au-dessus du personnage, non vide
     * @param message phrase dite quand on lui parle, non vide
     * @param healer  {@code true} si le personnage soigne toute l'équipe du joueur
     * @param x       position horizontale sur la carte
     * @param y       position verticale sur la carte
     * @throws IllegalArgumentException si le nom ou la phrase est vide
     */
    public Npc(String name, String message, boolean healer, float x, float y) {
        super(x, y, WIDTH, HEIGHT);

        if (name == null || name.isBlank() || message == null || message.isBlank()) {
            throw new IllegalArgumentException("Npc name and message cannot be blank.");
        }

        this.name = name;
        this.message = message;
        this.healer = healer;
    }

    /** @return le nom du personnage */
    public String getName() {
        return name;
    }

    /** @return {@code true} si le personnage soigne */
    public boolean isHealer() {
        return healer;
    }

    /**
     * Parle au personnage. Un soigneur rend tous leurs points de vie aux
     * EpiMons du joueur, même K.O.
     *
     * @param player le joueur qui parle au personnage
     * @return la phrase du personnage
     */
    public String talkTo(Player player) {
        if (healer) {
            player.healTeam();
        }
        return message;
    }
}
