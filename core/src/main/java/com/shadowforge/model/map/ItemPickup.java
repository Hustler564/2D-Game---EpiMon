package com.shadowforge.model.map;

import com.shadowforge.model.entities.Entity;

/**
 * Objet posé sur une carte, que le joueur ramasse en marchant dessus.
 */
public class ItemPickup extends Entity {

    private final String key;
    private final String itemId;

    /**
     * @param key    nom unique du ramassage sur sa carte, non vide
     * @param itemId identifiant de l'objet donné, non vide
     * @param x      position horizontale
     * @param y      position verticale
     * @param width  largeur de la zone, strictement positive
     * @param height hauteur de la zone, strictement positive
     * @throws IllegalArgumentException si un paramètre est invalide
     */
    public ItemPickup(String key, String itemId, float x, float y, int width, int height) {
        super(x, y, width, height);

        if (key == null || key.isBlank()) {
            throw new IllegalArgumentException("Pickup key cannot be null or blank.");
        }
        if (itemId == null || itemId.isBlank()) {
            throw new IllegalArgumentException("Pickup item id cannot be null or blank.");
        }

        this.key = key.strip();
        this.itemId = itemId.strip();
    }

    /** @return le nom unique du ramassage sur sa carte */
    public String getKey() {
        return key;
    }

    /** @return l'identifiant de l'objet donné */
    public String getItemId() {
        return itemId;
    }
}
