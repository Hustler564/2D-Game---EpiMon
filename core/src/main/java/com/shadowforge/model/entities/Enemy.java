package com.shadowforge.model.entities;

import com.shadowforge.model.ai.AIStrategy;
import com.shadowforge.model.battle.Skill;
import com.shadowforge.model.battle.TechType;

/**
 * Adversaire contrôlé par le jeu. Son comportement en combat est délégué
 * à une {@link AIStrategy} (pattern Strategy), que l'on peut changer
 * en cours de combat.
 */
public abstract class Enemy extends Fighter {

    /** Largeur de la hitbox d'un ennemi sur la carte. */
    public static final int WIDTH = 24;

    /** Hauteur de la hitbox d'un ennemi sur la carte. */
    public static final int HEIGHT = 28;

    /** Expérience donnée à l'EpiMon qui bat cet ennemi. */
    private final int xpReward;
    /** Stratégie qui choisit la compétence de l'ennemi (pattern Strategy). */
    private AIStrategy aiStrategy;

    /**
     * Crée un ennemi.
     *
     * @param name       nom affiché en combat
     * @param x          position horizontale sur la carte
     * @param y          position verticale sur la carte
     * @param maxHp      points de vie maximum
     * @param attack     attaque
     * @param defense    défense
     * @param speed      vitesse
     * @param type       type technologique
     * @param xpReward   expérience donnée au joueur en cas de victoire, positive ou nulle
     * @param aiStrategy stratégie de combat, non nulle
     * @throws IllegalArgumentException si un paramètre est invalide
     */
    protected Enemy(String name, float x, float y, int maxHp, int attack, int defense,
                    int speed, TechType type, int xpReward, AIStrategy aiStrategy) {
        super(name, x, y, WIDTH, HEIGHT, maxHp, attack, defense, speed, type);

        if (xpReward < 0) {
            throw new IllegalArgumentException("XP reward cannot be negative.");
        }

        if (aiStrategy == null) {
            throw new IllegalArgumentException("AI strategy cannot be null.");
        }

        this.xpReward = xpReward;
        this.aiStrategy = aiStrategy;
    }

    /** @return l'expérience gagnée par le joueur s'il bat cet ennemi */
    public int getXpReward() {
        return xpReward;
    }

    /** @return la stratégie de combat actuelle */
    public AIStrategy getAIStrategy() {
        return aiStrategy;
    }

    /**
     * Change la stratégie de combat.
     *
     * @param aiStrategy nouvelle stratégie, non nulle
     * @throws IllegalArgumentException si la stratégie est nulle
     */
    public void setAIStrategy(AIStrategy aiStrategy) {
        if (aiStrategy == null) {
            throw new IllegalArgumentException("AI strategy cannot be null.");
        }

        this.aiStrategy = aiStrategy;
    }

    /**
     * Choisit la compétence à utiliser ce tour-ci, selon la stratégie actuelle.
     *
     * @param target le combattant visé, non nul
     * @return la compétence choisie
     * @throws IllegalArgumentException si la cible est nulle
     * @throws IllegalStateException    si l'ennemi ne connaît aucune compétence
     */
    public Skill chooseMove(Fighter target) {
        if (target == null) {
            throw new IllegalArgumentException("Target cannot be null.");
        }
        if (getSkills().isEmpty()) {
            throw new IllegalStateException("Enemy has no skill to use.");
        }

        return aiStrategy.selectSkill(this, target);
    }

    /**
     * Indique si cet ennemi est un boss. Un ennemi normal répond {@code false} ;
     * {@link PedagoBoss} redéfinit cette méthode.
     *
     * @return {@code true} pour un boss
     */
    public boolean isBoss() {
        return false;
    }
}
