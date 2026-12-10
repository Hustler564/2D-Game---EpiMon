package com.shadowforge.model.entities;

import com.shadowforge.model.ai.AggressiveAI;
import com.shadowforge.model.battle.Skill;
import com.shadowforge.model.battle.TechType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FighterTest {

    private static final Skill PUNCH = new Skill("Punch", 10, 100, TechType.BACKEND);

    private Fighter newFighter() {
        return new WildBug("Segfault", 10, 20, 60, 22, 8, 12,
                TechType.BACKEND, 20, new AggressiveAI());
    }

    @Test
    void fighterShouldKeepItsStats() {
        Fighter fighter = newFighter();

        assertEquals("Segfault", fighter.getName());
        assertEquals(22, fighter.getAttack());
        assertEquals(8, fighter.getDefense());
        assertEquals(12, fighter.getSpeed());
        assertEquals(TechType.BACKEND, fighter.getType());
        assertEquals(60, fighter.getHp());
        assertEquals(60, fighter.getMaxHp());
    }

    @Test
    void fighterShouldTrimItsName() {
        Fighter fighter = new WildBug("  Segfault  ", 0, 0, 60, 22, 8, 12,
                TechType.BACKEND, 20, new AggressiveAI());

        assertEquals("Segfault", fighter.getName());
    }

    @Test
    void fighterShouldRejectInvalidName() {
        assertThrows(IllegalArgumentException.class,
                () -> new WildBug(null, 0, 0, 60, 22, 8, 12, TechType.BACKEND, 20, new AggressiveAI()));
        assertThrows(IllegalArgumentException.class,
                () -> new WildBug("   ", 0, 0, 60, 22, 8, 12, TechType.BACKEND, 20, new AggressiveAI()));
    }

    @Test
    void fighterShouldRejectNegativeStats() {
        assertThrows(IllegalArgumentException.class,
                () -> new WildBug("Bug", 0, 0, 60, -1, 8, 12, TechType.BACKEND, 20, new AggressiveAI()));
        assertThrows(IllegalArgumentException.class,
                () -> new WildBug("Bug", 0, 0, 60, 22, -1, 12, TechType.BACKEND, 20, new AggressiveAI()));
        assertThrows(IllegalArgumentException.class,
                () -> new WildBug("Bug", 0, 0, 60, 22, 8, -1, TechType.BACKEND, 20, new AggressiveAI()));
    }

    @Test
    void fighterShouldRejectNullType() {
        assertThrows(IllegalArgumentException.class,
                () -> new WildBug("Bug", 0, 0, 60, 22, 8, 12, null, 20, new AggressiveAI()));
    }

    @Test
    void fighterShouldLearnSkillsInOrder() {
        Fighter fighter = newFighter();
        Skill kick = new Skill("Kick", 20, 90, TechType.FRONTEND);

        fighter.addSkill(PUNCH);
        fighter.addSkill(kick);

        assertEquals(2, fighter.getSkills().size());
        assertSame(PUNCH, fighter.getSkill(0));
        assertSame(kick, fighter.getSkill(1));
    }

    @Test
    void fighterShouldRejectNullSkill() {
        assertThrows(IllegalArgumentException.class, () -> newFighter().addSkill(null));
    }

    @Test
    void fighterShouldNotKnowMoreThanFourSkills() {
        Fighter fighter = newFighter();

        for (int i = 0; i < Fighter.MAX_SKILLS; i++) {
            fighter.addSkill(PUNCH);
        }

        assertThrows(IllegalStateException.class, () -> fighter.addSkill(PUNCH));
    }

    @Test
    void skillListShouldBeReadOnly() {
        Fighter fighter = newFighter();

        assertThrows(UnsupportedOperationException.class, () -> fighter.getSkills().add(PUNCH));
    }

    @Test
    void getSkillShouldRejectUnknownIndex() {
        assertThrows(IndexOutOfBoundsException.class, () -> newFighter().getSkill(0));
    }

    @Test
    void changeAttackShouldApplyBonusAndMalus() {
        Fighter fighter = newFighter();

        fighter.changeAttack(10);
        assertEquals(32, fighter.getAttack());

        fighter.changeAttack(-100);
        assertEquals(0, fighter.getAttack());
    }

    @Test
    void changeDefenseShouldApplyBonusAndMalus() {
        Fighter fighter = newFighter();

        fighter.changeDefense(5);
        assertEquals(13, fighter.getDefense());

        fighter.changeDefense(-100);
        assertEquals(0, fighter.getDefense());
    }

    @Test
    void fasterFighterShouldPlayFirst() {
        Fighter fast = newFighter();
        Fighter slow = new WildBug("Memory Leak", 0, 0, 90, 14, 16, 5,
                TechType.BACKEND, 25, new AggressiveAI());

        assertTrue(fast.isFasterThan(slow));
        assertFalse(slow.isFasterThan(fast));
        assertFalse(fast.isFasterThan(fast));
        assertThrows(IllegalArgumentException.class, () -> fast.isFasterThan(null));
    }
}
