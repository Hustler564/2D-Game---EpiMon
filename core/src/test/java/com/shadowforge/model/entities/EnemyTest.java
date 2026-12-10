package com.shadowforge.model.entities;

import com.shadowforge.model.ai.AIStrategy;
import com.shadowforge.model.ai.AggressiveAI;
import com.shadowforge.model.ai.SaboteurAI;
import com.shadowforge.model.battle.Skill;
import com.shadowforge.model.battle.TechType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EnemyTest {

    private Enemy newEnemy() {
        return new WildBug("Segfault", 10, 20, 60, 22, 8, 12,
                TechType.BACKEND, 20, new AggressiveAI());
    }

    @Test
    void enemyShouldHaveStandardHitbox() {
        Enemy enemy = newEnemy();

        assertEquals(Enemy.WIDTH, enemy.getWidth());
        assertEquals(Enemy.HEIGHT, enemy.getHeight());
        assertEquals(10, enemy.getX());
        assertEquals(20, enemy.getY());
    }

    @Test
    void enemyShouldGiveItsXpReward() {
        assertEquals(20, newEnemy().getXpReward());
    }

    @Test
    void enemyShouldRejectNegativeXpReward() {
        assertThrows(IllegalArgumentException.class,
                () -> new WildBug("Bug", 0, 0, 60, 22, 8, 12, TechType.BACKEND, -1, new AggressiveAI()));
    }

    @Test
    void enemyShouldRejectNullStrategy() {
        assertThrows(IllegalArgumentException.class,
                () -> new WildBug("Bug", 0, 0, 60, 22, 8, 12, TechType.BACKEND, 20, null));
        assertThrows(IllegalArgumentException.class, () -> newEnemy().setAIStrategy(null));
    }

    @Test
    void enemyShouldChangeStrategy() {
        Enemy enemy = newEnemy();
        AIStrategy saboteur = new SaboteurAI();

        enemy.setAIStrategy(saboteur);

        assertSame(saboteur, enemy.getAIStrategy());
    }

    @Test
    void chooseMoveShouldAskTheStrategy() {
        Enemy enemy = newEnemy();
        Skill weak = new Skill("Weak", 10, 100, TechType.BACKEND);
        Skill strong = new Skill("Strong", 50, 100, TechType.BACKEND);
        enemy.addSkill(weak);
        enemy.addSkill(strong);

        assertSame(strong, enemy.chooseMove(newEnemy()));

        enemy.setAIStrategy((self, target) -> weak);
        assertSame(weak, enemy.chooseMove(newEnemy()));
    }

    @Test
    void chooseMoveShouldRejectNullTarget() {
        Enemy enemy = newEnemy();
        enemy.addSkill(new Skill("Weak", 10, 100, TechType.BACKEND));

        assertThrows(IllegalArgumentException.class, () -> enemy.chooseMove(null));
    }

    @Test
    void chooseMoveShouldFailWithoutSkill() {
        assertThrows(IllegalStateException.class, () -> newEnemy().chooseMove(newEnemy()));
    }
}
