
package com.shadowforge.model.entities;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LivingEntityTest {

    private static class TestLivingEntity extends LivingEntity {

        public TestLivingEntity(int maxHp) {
            super(0f, 0f, 24, 28, maxHp);
        }
    }

    @Test
    void shouldStartWithFullHp() {
        LivingEntity entity = new TestLivingEntity(100);

        assertEquals(100, entity.getHp());
        assertEquals(100, entity.getMaxHp());
        assertTrue(entity.isAlive());
    }

    @Test
    void shouldTakeDamage() {
        LivingEntity entity = new TestLivingEntity(100);

        entity.takeDamage(30);

        assertEquals(70, entity.getHp());
        assertTrue(entity.isAlive());
    }

    @Test
    void shouldNotHaveNegativeHp() {
        LivingEntity entity = new TestLivingEntity(100);

        entity.takeDamage(150);

        assertEquals(0, entity.getHp());
        assertFalse(entity.isAlive());
    }

    @Test
    void shouldHeal() {
        LivingEntity entity = new TestLivingEntity(100);

        entity.takeDamage(40);
        entity.heal(20);

        assertEquals(80, entity.getHp());
    }

    @Test
    void shouldNotExceedMaxHp() {
        LivingEntity entity = new TestLivingEntity(100);

        entity.heal(50);

        assertEquals(100, entity.getHp());
    }

    @Test
    void shouldRejectInvalidMaxHp() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new TestLivingEntity(0)
        );
    }

    @Test
    void shouldRejectNegativeDamage() {
        LivingEntity entity = new TestLivingEntity(100);

        assertThrows(
                IllegalArgumentException.class,
                () -> entity.takeDamage(-10)
        );
    }

    @Test
    void shouldRejectNegativeHealing() {
        LivingEntity entity = new TestLivingEntity(100);

        assertThrows(
                IllegalArgumentException.class,
                () -> entity.heal(-10)
        );
    }
}
