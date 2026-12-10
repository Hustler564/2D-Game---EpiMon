package com.shadowforge.model.entities;

import com.shadowforge.model.ai.AIStrategy;
import com.shadowforge.model.battle.TechType;

/**
 * Bug sauvage rencontré dans les zones de rush : Segfault, Memory Leak,
 * Port 8080 Occupied...
 */
public class WildBug extends Enemy {

    /**
     * Crée un bug sauvage.
     *
     * @param name       nom du bug
     * @param x          position horizontale sur la carte
     * @param y          position verticale sur la carte
     * @param maxHp      points de vie maximum
     * @param attack     attaque
     * @param defense    défense
     * @param speed      vitesse
     * @param type       type technologique
     * @param xpReward   expérience donnée en cas de victoire
     * @param aiStrategy stratégie de combat
     */
    public WildBug(String name, float x, float y, int maxHp, int attack, int defense,
                   int speed, TechType type, int xpReward, AIStrategy aiStrategy) {
        super(name, x, y, maxHp, attack, defense, speed, type, xpReward, aiStrategy);
    }
}
