package com.shadowforge.model.map;

import com.shadowforge.model.entities.Entity;

/**
 * Porte entre deux cartes : une zone au sol qui, quand le joueur marche
 * dessus, l'envoie sur une autre carte, devant la porte d'arrivée.
 */
public class Door extends Entity {

    private final String name;
    private final String targetMap;
    private final String targetSpawn;

    /**
     * Crée une porte.
     *
     * @param name        nom de la porte sur sa carte, non vide
     * @param x           position horizontale de la zone
     * @param y           position verticale de la zone
     * @param width       largeur de la zone, strictement positive
     * @param height      hauteur de la zone, strictement positive
     * @param targetMap   fichier de la carte d'arrivée, par exemple {@code marie_curie.tmx}
     * @param targetSpawn nom de la porte d'arrivée sur cette carte, ou {@code null}
     * @throws IllegalArgumentException si le nom ou la carte d'arrivée est vide
     */
    public Door(String name, float x, float y, int width, int height,
                String targetMap, String targetSpawn) {
        super(x, y, width, height);

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Door name cannot be null or blank.");
        }
        if (targetMap == null || targetMap.isBlank()) {
            throw new IllegalArgumentException("Door target map cannot be null or blank.");
        }

        this.name = name.strip();
        this.targetMap = targetMap.strip();
        this.targetSpawn = targetSpawn == null ? null : targetSpawn.strip();
    }

    /** @return le nom de la porte sur sa carte */
    public String getName() {
        return name;
    }

    /** @return le fichier de la carte d'arrivée */
    public String getTargetMap() {
        return targetMap;
    }

    /** @return le nom de la porte d'arrivée, ou {@code null} si aucune n'est précisée */
    public String getTargetSpawn() {
        return targetSpawn;
    }
}
