
package com.shadowforge.model.entities;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EntityTest {

    // Petite entité concrète utilisée uniquement pour les tests.
    private static class TestEntity extends Entity {

        public TestEntity(float x, float y, int width, int height) {
            super(x, y, width, height);
        }
    }

    @Test
    void shouldCreateEntityWithCorrectValues() {
        Entity entity = new TestEntity(10f, 20f, 24, 28);

        assertEquals(10f, entity.getX());
        assertEquals(20f, entity.getY());
        assertEquals(24, entity.getWidth());
        assertEquals(28, entity.getHeight());
    }

    @Test
    void shouldUpdatePosition() {
        Entity entity = new TestEntity(0f, 0f, 24, 28);

        entity.setPosition(50f, 60f);

        assertEquals(50f, entity.getX());
        assertEquals(60f, entity.getY());
    }

    @Test
    void shouldRejectInvalidDimensions() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new TestEntity(0f, 0f, 0, 28)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new TestEntity(0f, 0f, 24, -1)
        );
    }

    @Test
    void shouldRejectInvalidPosition() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new TestEntity(Float.NaN, 0f, 24, 28)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new TestEntity(0f, Float.POSITIVE_INFINITY, 24, 28)
        );
    }

    @Test
    void shouldDetectCollision() {
        Entity first = new TestEntity(0f, 0f, 32, 32);
        Entity second = new TestEntity(16f, 16f, 32, 32);

        assertTrue(first.collidesWith(second));
    }

    @Test
    void shouldNotDetectCollisionWhenEntitiesAreSeparated() {
        Entity first = new TestEntity(0f, 0f, 32, 32);
        Entity second = new TestEntity(40f, 40f, 32, 32);

        assertFalse(first.collidesWith(second));
    }

    @Test
    void shouldNotDetectCollisionWhenEntitiesOnlyTouch() {
        Entity first = new TestEntity(0f, 0f, 32, 32);
        Entity second = new TestEntity(32f, 0f, 32, 32);

        assertFalse(first.collidesWith(second));
    }

    @Test
    void shouldReturnFalseWhenOtherEntityIsNull() {
        Entity entity = new TestEntity(0f, 0f, 32, 32);

        assertFalse(entity.collidesWith(null));
    }
}