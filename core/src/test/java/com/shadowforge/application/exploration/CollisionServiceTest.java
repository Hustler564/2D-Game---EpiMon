
package com.shadowforge.application.exploration;

import com.shadowforge.model.entities.Entity;
import com.shadowforge.model.entities.Player;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CollisionServiceTest {

    private static class TestObstacle extends Entity {

        TestObstacle(float x, float y, int width, int height) {
            super(x, y, width, height);
        }
    }

    @Test
    void shouldAllowMovementWithoutObstacle() {
        Player player = new Player("Shadow", 0, 0);
        CollisionService service = new CollisionService();

        assertTrue(service.canMoveTo(player, 100, 100));
    }

    @Test
    void shouldPreventMovementIntoObstacle() {
        Player player = new Player("Shadow", 0, 0);
        CollisionService service = new CollisionService();

        service.addObstacle(new TestObstacle(100, 100, 32, 32));

        assertFalse(service.canMoveTo(player, 100, 100));
    }

    @Test
    void shouldAllowMovementNextToObstacle() {
        Player player = new Player("Shadow", 0, 0);
        CollisionService service = new CollisionService();

        service.addObstacle(new TestObstacle(100, 100, 32, 32));

        assertTrue(service.canMoveTo(player, 70, 100));
    }

    @Test
    void shouldAllowMovementAfterRemovingObstacle() {
        Player player = new Player("Shadow", 0, 0);
        CollisionService service = new CollisionService();

        TestObstacle obstacle = new TestObstacle(100, 100, 32, 32);
        service.addObstacle(obstacle);
        service.removeObstacle(obstacle);

        assertTrue(service.canMoveTo(player, 100, 100));
    }

    @Test
    void shouldRejectNullObstacle() {
        CollisionService service = new CollisionService();

        assertThrows(
            IllegalArgumentException.class,
            () -> service.addObstacle(null)
        );
    }

    @Test
    void shouldRejectNullPlayer() {
        CollisionService service = new CollisionService();

        assertThrows(
            IllegalArgumentException.class,
            () -> service.canMoveTo(null, 100, 100)
        );
    }

    @Test
    void shouldRejectInvalidPosition() {
        Player player = new Player("Shadow", 0, 0);
        CollisionService service = new CollisionService();

        assertThrows(
            IllegalArgumentException.class,
            () -> service.canMoveTo(player, Float.NaN, 100)
        );
    }

    @Test
    void shouldReturnRegisteredObstacles() {
        CollisionService service = new CollisionService();
        TestObstacle obstacle = new TestObstacle(100, 100, 32, 32);

        service.addObstacle(obstacle);

        assertEquals(1, service.getObstacles().size());
        assertTrue(service.getObstacles().contains(obstacle));
    }
}
