package com.shadowforge.model.entities;

import com.shadowforge.model.ai.AggressiveAI;
import com.shadowforge.model.ai.SaboteurAI;
import com.shadowforge.model.battle.TechType;

/**
 * Boss final : le Pédago en soutenance.
 *
 * <p>Phase 1 : il pose ses questions en visant le point faible de l'adversaire.
 * Phase 2, dès qu'il tombe à la moitié de ses points de vie : il passe en
 * revue de code, gagne de l'attaque et frappe avec sa compétence la plus forte.</p>
 */
public class PedagoBoss extends Enemy {

    /** Bonus d'attaque gagné au passage en phase 2. */
    public static final int CODE_REVIEW_ATTACK_BONUS = 15;

    private int phase = 1;

    /**
     * Crée le boss en phase 1.
     *
     * @param x        position horizontale sur la carte
     * @param y        position verticale sur la carte
     * @param maxHp    points de vie maximum
     * @param attack   attaque
     * @param defense  défense
     * @param speed    vitesse
     * @param xpReward expérience donnée en cas de victoire
     */
    public PedagoBoss(float x, float y, int maxHp, int attack, int defense, int speed, int xpReward) {
        super("Le Pédago de ouf", x, y, maxHp, attack, defense, speed,
                TechType.VIBE_CODE, xpReward, new SaboteurAI());
    }

    /** @return la phase actuelle du boss : 1 ou 2 */
    public int getPhase() {
        return phase;
    }

    /**
     * Inflige des dégâts au boss, puis déclenche la phase 2 s'il est encore
     * en vie et qu'il lui reste la moitié de ses points de vie ou moins.
     *
     * @param amount dégâts subis, positifs ou nuls
     */
    @Override
    public void takeDamage(int amount) {
        super.takeDamage(amount);

        if (phase == 1 && isAlive() && getHp() * 2 <= getMaxHp()) {
            triggerCodeReviewPhase();
        }
    }

    /**
     * Passe en phase 2 : bonus d'attaque et stratégie agressive.
     * Sans effet si le boss est déjà en phase 2.
     */
    public void triggerCodeReviewPhase() {
        if (phase == 2) {
            return;
        }

        phase = 2;
        changeAttack(CODE_REVIEW_ATTACK_BONUS);
        setAIStrategy(new AggressiveAI());
    }

    /** @return toujours {@code true} : on ne peut pas fuir ce combat */
    @Override
    public boolean isBoss() {
        return true;
    }
}
