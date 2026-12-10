
package com.shadowforge.model.entities;

/**
 * Tout ce qui occupe un rectangle sur la carte : joueur, ennemis, portes, obstacles.
 *
 * <p>Racine de la hiérarchie du modèle ; elle ne dépend d'aucune bibliothèque graphique.</p>
 */
public abstract class Entity {

    /** Position horizontale du coin bas gauche. */
    private float x;
    /** Position verticale du coin bas gauche. */
    private float y;

    /** Largeur de la hitbox. */
    private final int width;
    /** Hauteur de la hitbox. */
    private final int height;

    /**
     * @param x      position horizontale
     * @param y      position verticale
     * @param width  largeur de la hitbox
     * @param height hauteur de la hitbox
     */
    protected Entity(float x, float y, int width, int height) {
        validatePosition(x, y);
        validateDimensions(width, height);

        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    /** @return la position horizontale */
    public float getX() {
        return x;
    }

    /** @return la position verticale */
    public float getY() {
        return y;
    }

    /** @return la largeur de la hitbox */
    public int getWidth() {
        return width;
    }

    /** @return la hauteur de la hitbox */
    public int getHeight() {
        return height;
    }

    /**
     * Déplace l'entité.
     *
     * @param x nouvelle position horizontale
     * @param y nouvelle position verticale
     */
    public void setPosition(float x, float y) {
        validatePosition(x, y);

        this.x = x;
        this.y = y;
    }

    /**
     * @param other l'autre entité
     * @return vrai si les deux hitbox se chevauchent
     */
    public boolean collidesWith(Entity other) {
        if (other == null) {
            return false;
        }

        return x < other.x + other.width
                && x + width > other.x
                && y < other.y + other.height
                && y + height > other.y;
    }

    private void validatePosition(float x, float y) {
        if (!Float.isFinite(x) || !Float.isFinite(y)) {
            throw new IllegalArgumentException("Position must contain finite values.");
        }
    }

    private void validateDimensions(int width, int height) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Dimensions must be positive.");
        }
    }
}
