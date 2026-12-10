
package com.shadowforge.application.exploration;

import com.shadowforge.model.entities.Player;
import com.shadowforge.model.entities.Entity;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PlayerMovementControllerTest {

    @Test
    void shouldMovePlayerToTheRight() {
        Player player = new Player("Shadow", 0, 0);
        PlayerMovementController controller = new PlayerMovementController(player);

        controller.move(1, 0, 1);

        assertEquals(200, player.getX(), 0.001);
        assertEquals(0, player.getY(), 0.001);
    }

    @Test
    void shouldMovePlayerUp() {
        Player player = new Player("Shadow", 0, 0);
        PlayerMovementController controller = new PlayerMovementController(player);

        controller.move(0, 1, 1);

        assertEquals(0, player.getX(), 0.001);
        assertEquals(200, player.getY(), 0.001);
    }

    @Test
    void shouldMovePlayerDiagonallyWithoutExtraSpeed() {
        Player player = new Player("Shadow", 0, 0);
        PlayerMovementController controller = new PlayerMovementController(player);

        controller.move(1, 1, 1);

        assertEquals(141.42136, player.getX(), 0.001);
        assertEquals(141.42136, player.getY(), 0.001);
    }

    @Test
    void shouldNotMoveWhenNoDirectionIsGiven() {
        Player player = new Player("Shadow", 10, 20);
        PlayerMovementController controller = new PlayerMovementController(player);

        controller.move(0, 0, 1);

        assertEquals(10, player.getX(), 0.001);
        assertEquals(20, player.getY(), 0.001);
    }

    @Test
    void shouldRespectDeltaTimeshouldRespectDeltaTime() {
        Player player = new Player("Shadow", 0, 0);
        PlayerMovementController controller = new PlayerMovementController(player);

        controller.move(1, 0, 0.5f);

        assertEquals(100, player.getX(), 0.001);
    }

    @Test
    void shouldRejectNullPlayer() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new PlayerMovementController(null)
        );
    }

    @Test
    void shouldRejectNegativeDeltaTime() {
        Player player = new Player("Shadow", 0, 0);
        PlayerMovementController controller = new PlayerMovementController(player);

        assertThrows(
            IllegalArgumentException.class,
            () -> controller.move(1, 0, -1)
        );
    }

    @Test
    void shouldRejectInvalidDeltaTime() {
        Player player = new Player("Shadow", 0, 0);
        PlayerMovementController controller = new PlayerMovementController(player);

        assertThrows(
            IllegalArgumentException.class,
            () -> controller.move(1, 0, Float.NaN)
        );
    }

    @Test
    void shouldRejectInvalidDirection() {
        Player player = new Player("Shadow", 0, 0);
        PlayerMovementController controller = new PlayerMovementController(player);

        assertThrows(
            IllegalArgumentException.class,
            () -> controller.move(Float.NaN, 0, 1)
        );
    }

    @Test
    void shouldExposeMovementSpeed() {
        Player player = new Player("Shadow", 0, 0);
        PlayerMovementController controller = new PlayerMovementController(player);

        assertEquals(200, controller.getMovementSpeed(), 0.001);
    }

    private static class TestObstacle extends Entity {

        TestObstacle(float x, float y, int width, int height) {
            super(x, y, width, height);
        }
    }

    @Test
    void shouldPreventMovementIntoObstacle() {
        Player player = new Player("Shadow", 0, 0);
        CollisionService collisionService = new CollisionService();
        collisionService.addObstacle(new TestObstacle(100, 0, 32, 32));

        PlayerMovementController controller =
            new PlayerMovementController(player, collisionService);

        controller.move(1, 0, 0.5f);

        assertEquals(0, player.getX(), 0.001);
        assertEquals(0, player.getY(), 0.001);
    }

    @Test
    void shouldAllowMovementWithoutObstacle() {
        Player player = new Player("Shadow", 0, 0);
        CollisionService collisionService = new CollisionService();

        PlayerMovementController controller =
            new PlayerMovementController(player, collisionService);

        controller.move(1, 0, 0.5f);

        assertEquals(100, player.getX(), 0.001);
        assertEquals(0, player.getY(), 0.001);
    }

    @Test
    void shouldRejectNullCollisionService() {
        Player player = new Player("Shadow", 0, 0);

        assertThrows(
            IllegalArgumentException.class,
            () -> new PlayerMovementController(player, null)
        );
    }
    
    @Test
    void shouldSlideAlongWallWhenMovingDiagonally() {
        Player player = new Player("Shadow", 0, 0);
        CollisionService collisionService = new CollisionService();

        collisionService.addObstacle(new TestObstacle(85, 0, 32, 100));

        PlayerMovementController controller =
            new PlayerMovementController(player, collisionService);

        controller.move(1, 1, 0.5f);

        assertEquals(0, player.getX(), 0.001);
        assertEquals(70.71068, player.getY(), 0.001);
    }


    @Test
    void shouldMoveDiagonallyWhenPathIsClear() {
        Player player = new Player("Shadow", 0, 0);
        CollisionService collisionService = new CollisionService();

        PlayerMovementController controller =
            new PlayerMovementController(player, collisionService);

        controller.move(1, 1, 1);

        assertEquals(141.42136, player.getX(), 0.001);
        assertEquals(141.42136, player.getY(), 0.001);
    }
}
