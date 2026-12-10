package com.shadowforge.model.entities;

import com.shadowforge.model.battle.TechType;

/**
 * EpiMon apprivoisé : un des trois compagnons proposés au début de la partie.
 *
 * <p>Contrairement à un {@link Enemy}, il n'a pas de stratégie d'IA : c'est le
 * joueur qui choisit ses attaques.</p>
 */
public class EpiMon extends Fighter {

    /** Largeur de la hitbox (un EpiMon de l'équipe n'est pas posé sur la carte). */
    public static final int WIDTH = 24;

    /** Hauteur de la hitbox. */
    public static final int HEIGHT = 28;

    /**
     * @param name    nom affiché, non vide
     * @param maxHp   points de vie maximum
     * @param attack  attaque
     * @param defense défense
     * @param speed   vitesse
     * @param type    type technique
     * @throws IllegalArgumentException si un paramètre est invalide
     */
    public EpiMon(String name, int maxHp, int attack, int defense, int speed, TechType type) {
        super(name, 0, 0, WIDTH, HEIGHT, maxHp, attack, defense, speed, type);
    }
}
