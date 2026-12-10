package com.shadowforge.model.entities;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.shadowforge.model.battle.TechType;
import org.junit.jupiter.api.Test;

/** Tests de l'expérience et des niveaux, communs à tous les combattants. */
class FighterLevelTest {

    private EpiMon epimon() {
        return new EpiMon("Gitou", 100, 20, 10, 13, TechType.GIT_NETWORK);
    }

    @Test
    void newFighterShouldStartAtLevelOne() {
        EpiMon fighter = epimon();

        assertEquals(1, fighter.getLevel());
        assertEquals(0, fighter.getXp());
    }

    @Test
    void gainXpShouldAccumulateBelowTheThreshold() {
        EpiMon fighter = epimon();

        int levels = fighter.gainXp(20) + fighter.gainXp(20);

        assertEquals(0, levels);
        assertEquals(40, fighter.getXp());
        assertEquals(1, fighter.getLevel());
    }

    @Test
    void gainXpShouldLevelUpAtTheThreshold() {
        EpiMon fighter = epimon();

        int levels = fighter.gainXp(Fighter.XP_PER_LEVEL);

        assertEquals(1, levels);
        assertEquals(2, fighter.getLevel());
        assertEquals(0, fighter.getXp());
    }

    @Test
    void levelUpShouldImproveStats() {
        EpiMon fighter = epimon();

        fighter.levelUp();

        assertEquals(2, fighter.getLevel());
        assertEquals(100 + Fighter.HP_PER_LEVEL, fighter.getMaxHp());
        assertEquals(20 + Fighter.ATTACK_PER_LEVEL, fighter.getAttack());
        assertEquals(10 + Fighter.DEFENSE_PER_LEVEL, fighter.getDefense());
    }

    @Test
    void levelUpShouldGiveBackSomeHpButNotAFullHeal() {
        EpiMon fighter = epimon();
        fighter.takeDamage(50);

        fighter.levelUp();

        assertEquals(50 + Fighter.HP_PER_LEVEL, fighter.getHp());
    }

    @Test
    void gainXpShouldHandleSeveralLevelsAtOnce() {
        EpiMon fighter = epimon();

        int levels = fighter.gainXp(2 * Fighter.XP_PER_LEVEL + 20);

        assertEquals(2, levels);
        assertEquals(3, fighter.getLevel());
        assertEquals(20, fighter.getXp());
    }

    @Test
    void gainXpShouldRejectNegativeValues() {
        EpiMon fighter = epimon();

        assertThrows(IllegalArgumentException.class, () -> fighter.gainXp(-1));
    }
}
