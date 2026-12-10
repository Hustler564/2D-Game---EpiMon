package com.shadowforge.model.entities;

import com.shadowforge.model.ai.AggressiveAI;
import com.shadowforge.model.ai.SaboteurAI;
import com.shadowforge.model.battle.TechType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PedagoBossTest {

    private PedagoBoss newBoss() {
        return new PedagoBoss(0, 0, 200, 25, 18, 10, 150);
    }

    @Test
    void bossShouldStartInPhaseOne() {
        PedagoBoss boss = newBoss();

        assertEquals("Le Pédago de ouf", boss.getName());
        assertEquals(TechType.VIBE_CODE, boss.getType());
        assertEquals(1, boss.getPhase());
        assertInstanceOf(SaboteurAI.class, boss.getAIStrategy());
    }

    @Test
    void bossShouldStayInPhaseOneAboveHalfHp() {
        PedagoBoss boss = newBoss();

        boss.takeDamage(99);

        assertEquals(1, boss.getPhase());
        assertEquals(25, boss.getAttack());
    }

    @Test
    void bossShouldEnterPhaseTwoAtHalfHp() {
        PedagoBoss boss = newBoss();

        boss.takeDamage(100);

        assertEquals(2, boss.getPhase());
        assertEquals(25 + PedagoBoss.CODE_REVIEW_ATTACK_BONUS, boss.getAttack());
        assertInstanceOf(AggressiveAI.class, boss.getAIStrategy());
    }

    @Test
    void phaseTwoBonusShouldApplyOnlyOnce() {
        PedagoBoss boss = newBoss();

        boss.takeDamage(120);
        boss.takeDamage(30);
        boss.triggerCodeReviewPhase();

        assertEquals(2, boss.getPhase());
        assertEquals(25 + PedagoBoss.CODE_REVIEW_ATTACK_BONUS, boss.getAttack());
    }

    @Test
    void deadBossShouldNotChangePhase() {
        PedagoBoss boss = newBoss();

        boss.takeDamage(500);

        assertFalse(boss.isAlive());
        assertEquals(1, boss.getPhase());
    }
}
