package com.shadowforge.model.entities;

import com.shadowforge.model.items.Inventory;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Le joueur : un étudiant qui explore le campus avec son équipe d'EpiMons.
 *
 * <p>Le joueur ne se bat pas lui-même. Il possède une équipe de
 * {@link Fighter} (son EpiMon de départ et ceux qu'il capture), dont un est
 * « actif » : c'est lui qui combat. Il a aussi un {@link Inventory}.</p>
 */
public class Player extends Entity {

    /** Largeur de la hitbox du joueur sur la carte. */
    public static final int WIDTH = 24;

    /** Hauteur de la hitbox du joueur sur la carte. */
    public static final int HEIGHT = 28;

    /** Nombre maximum d'EpiMons dans l'équipe. */
    public static final int MAX_TEAM_SIZE = 6;

    private final String name;
    private final List<Fighter> team = new ArrayList<>();
    private final Inventory inventory = new Inventory();
    private int activeIndex;

    /**
     * Crée un joueur sans EpiMon et avec un inventaire vide.
     *
     * @param name nom affiché, non vide
     * @param x    position horizontale sur la carte
     * @param y    position verticale sur la carte
     * @throws IllegalArgumentException si le nom est vide
     */
    public Player(String name, float x, float y) {
        super(x, y, WIDTH, HEIGHT);

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Player name cannot be null or blank.");
        }
        this.name = name.strip();
    }

    /** @return le nom du joueur */
    public String getName() {
        return name;
    }

    /** @return l'inventaire du joueur */
    public Inventory getInventory() {
        return inventory;
    }

    /** @return l'équipe du joueur, dans l'ordre d'arrivée (liste non modifiable) */
    public List<Fighter> getTeam() {
        return Collections.unmodifiableList(team);
    }

    /** @return {@code true} si l'équipe a atteint {@value #MAX_TEAM_SIZE} EpiMons */
    public boolean isTeamFull() {
        return team.size() >= MAX_TEAM_SIZE;
    }

    /**
     * Ajoute un EpiMon à l'équipe (EpiMon de départ ou EpiMon capturé).
     *
     * @param fighter l'EpiMon à ajouter
     * @throws IllegalArgumentException si l'EpiMon est {@code null}
     * @throws IllegalStateException    si l'équipe est déjà complète
     */
    public void addToTeam(Fighter fighter) {
        if (fighter == null) {
            throw new IllegalArgumentException("Team member cannot be null.");
        }
        if (isTeamFull()) {
            throw new IllegalStateException("The team is full.");
        }
        team.add(fighter);
    }

    /**
     * @return l'EpiMon actif, celui qui combat
     * @throws IllegalStateException si l'équipe est vide
     */
    public Fighter getActiveFighter() {
        if (team.isEmpty()) {
            throw new IllegalStateException("The team is empty.");
        }
        return team.get(activeIndex);
    }

    /** @return la position de l'EpiMon actif dans l'équipe */
    public int getActiveIndex() {
        return activeIndex;
    }

    /**
     * Choisit l'EpiMon actif.
     *
     * @param index position dans l'équipe
     * @throws IllegalArgumentException si la position n'existe pas
     * @throws IllegalStateException    si cet EpiMon est K.O.
     */
    public void setActiveFighter(int index) {
        if (index < 0 || index >= team.size()) {
            throw new IllegalArgumentException("No team member at index " + index);
        }
        if (!team.get(index).isAlive()) {
            throw new IllegalStateException("A knocked out fighter cannot be active.");
        }
        activeIndex = index;
    }

    /**
     * Si l'EpiMon actif est K.O., met à sa place le premier EpiMon debout de
     * l'équipe. Ne fait rien si l'actif est debout ou si toute l'équipe est K.O.
     */
    public void ensureActiveIsStanding() {
        if (team.isEmpty() || team.get(activeIndex).isAlive()) {
            return;
        }

        for (int i = 0; i < team.size(); i++) {
            if (team.get(i).isAlive()) {
                activeIndex = i;
                return;
            }
        }
    }

    /** @return {@code true} s'il reste au moins un EpiMon debout dans l'équipe */
    public boolean hasFighterAlive() {
        for (Fighter fighter : team) {
            if (fighter.isAlive()) {
                return true;
            }
        }
        return false;
    }

    /** Rend tous leurs points de vie à tous les EpiMons de l'équipe, même K.O. */
    public void healTeam() {
        for (Fighter fighter : team) {
            fighter.heal(fighter.getMaxHp());
        }
    }
}
