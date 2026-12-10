
package com.shadowforge.model.entities;

/** Entité qui a des points de vie. */
public abstract class LivingEntity extends Entity {

    /** Points de vie actuels. */
    private int hp;
    /** Points de vie maximum. */
    private int maxHp;

    /**
     * @param x      position horizontale
     * @param y      position verticale
     * @param width  largeur de la hitbox
     * @param height hauteur de la hitbox
     * @param maxHp  points de vie maximum, strictement positifs
     */
    public LivingEntity(float x, float y, int width, int height, int maxHp) {
        super(x, y, width, height);

        if (maxHp <= 0) {
            throw new IllegalArgumentException("Maximum HP must be positive.");
        }

        this.maxHp = maxHp;
        this.hp = maxHp;
    }

    /** @return les points de vie actuels */
    public int getHp() {
        return hp;
    }

    /** @return les points de vie maximum */
    public int getMaxHp() {
        return maxHp;
    }

    /** @return vrai tant qu'il reste des points de vie */
    public boolean isAlive() {
        return hp > 0;
    }

    /**
     * Retire des points de vie, sans descendre sous zéro.
     *
     * @param amount dégâts subis
     */
    public void takeDamage(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Damage cannot be negative.");
        }

        hp = Math.max(0, hp - amount);
    }

    /**
     * Rend des points de vie, sans dépasser le maximum.
     *
     * @param amount points de vie rendus
     */
    public void heal(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Healing cannot be negative.");
        }

        hp = Math.min(maxHp, hp + amount);
    }

    /**
     * Augmente les points de vie maximum, par exemple lors d'un gain de niveau.
     * Les points de vie actuels ne changent pas.
     *
     * @param amount points de vie maximum ajoutés, positifs ou nuls
     * @throws IllegalArgumentException si la valeur est négative
     */
    protected void increaseMaxHp(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Max HP increase cannot be negative.");
        }

        maxHp += amount;
    }
}
