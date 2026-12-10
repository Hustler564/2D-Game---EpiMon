package com.shadowforge.model.ai;

import com.shadowforge.model.battle.Skill;
import com.shadowforge.model.battle.TechType;
import com.shadowforge.model.entities.Enemy;
import com.shadowforge.model.entities.WildBug;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class AIStrategyTest {

    private static final Skill BACKEND_WEAK = new Skill("Backend weak", 20, 100, TechType.BACKEND);
    private static final Skill BACKEND_STRONG = new Skill("Backend strong", 80, 100, TechType.BACKEND);
    private static final Skill GIT_MEDIUM = new Skill("Git medium", 40, 100, TechType.GIT_NETWORK);
    private static final Skill GIT_STRONG = new Skill("Git strong", 60, 100, TechType.GIT_NETWORK);

    private Enemy enemyOfType(TechType type, Skill... skills) {
        Enemy enemy = new WildBug("Bug", 0, 0, 50, 10, 10, 10, type, 10, new AggressiveAI());

        for (Skill skill : skills) {
            enemy.addSkill(skill);
        }

        return enemy;
    }

    @Test
    void aggressiveShouldPickTheMostPowerfulSkill() {
        Enemy self = enemyOfType(TechType.BACKEND, BACKEND_WEAK, BACKEND_STRONG, GIT_MEDIUM);
        Enemy target = enemyOfType(TechType.BACKEND);

        assertSame(BACKEND_STRONG, new AggressiveAI().selectSkill(self, target));
    }

    @Test
    void aggressiveShouldKeepTheFirstSkillOnATie() {
        Skill twin = new Skill("Twin", 80, 100, TechType.FRONTEND);
        Enemy self = enemyOfType(TechType.BACKEND, BACKEND_STRONG, twin);
        Enemy target = enemyOfType(TechType.BACKEND);

        assertSame(BACKEND_STRONG, new AggressiveAI().selectSkill(self, target));
    }

    @Test
    void saboteurShouldAimAtTheWeakness() {
        Enemy self = enemyOfType(TechType.GIT_NETWORK, BACKEND_STRONG, GIT_MEDIUM);
        Enemy backendTarget = enemyOfType(TechType.BACKEND);

        // GIT_NETWORK est super efficace contre BACKEND, même avec moins de puissance.
        assertSame(GIT_MEDIUM, new SaboteurAI().selectSkill(self, backendTarget));
    }

    @Test
    void saboteurShouldAvoidNotVeryEffectiveSkills() {
        Skill neutral = new Skill("Vibe weak", 20, 100, TechType.VIBE_CODE);
        Enemy self = enemyOfType(TechType.GIT_NETWORK, GIT_STRONG, neutral);
        Enemy frontendTarget = enemyOfType(TechType.FRONTEND);

        // GIT_NETWORK est peu efficace contre FRONTEND : il préfère l'attaque neutre.
        assertSame(neutral, new SaboteurAI().selectSkill(self, frontendTarget));
    }

    @Test
    void saboteurShouldPickTheStrongestSkillOnATie() {
        Enemy self = enemyOfType(TechType.GIT_NETWORK, GIT_MEDIUM, GIT_STRONG);
        Enemy backendTarget = enemyOfType(TechType.BACKEND);

        assertSame(GIT_STRONG, new SaboteurAI().selectSkill(self, backendTarget));
    }

    @Test
    void randomShouldAlwaysPickAKnownSkill() {
        Enemy self = enemyOfType(TechType.VIBE_CODE, BACKEND_WEAK, BACKEND_STRONG, GIT_MEDIUM);
        Enemy target = enemyOfType(TechType.BACKEND);
        RandomVibeAI ai = new RandomVibeAI(new Random(42));
        Set<Skill> picked = new HashSet<>();

        for (int i = 0; i < 100; i++) {
            Skill skill = ai.selectSkill(self, target);
            assertTrue(self.getSkills().contains(skill));
            picked.add(skill);
        }

        assertEquals(3, picked.size());
    }

    @Test
    void randomShouldBeReproducibleWithTheSameSeed() {
        Enemy self = enemyOfType(TechType.VIBE_CODE, BACKEND_WEAK, BACKEND_STRONG, GIT_MEDIUM);
        Enemy target = enemyOfType(TechType.BACKEND);
        RandomVibeAI first = new RandomVibeAI(new Random(7));
        RandomVibeAI second = new RandomVibeAI(new Random(7));

        for (int i = 0; i < 20; i++) {
            assertSame(first.selectSkill(self, target), second.selectSkill(self, target));
        }
    }

    @Test
    void randomShouldWorkWithDefaultGenerator() {
        Enemy self = enemyOfType(TechType.VIBE_CODE, BACKEND_WEAK);
        Enemy target = enemyOfType(TechType.BACKEND);

        assertSame(BACKEND_WEAK, new RandomVibeAI().selectSkill(self, target));
    }

    @Test
    void randomShouldRejectNullGenerator() {
        assertThrows(IllegalArgumentException.class, () -> new RandomVibeAI(null));
    }
}
