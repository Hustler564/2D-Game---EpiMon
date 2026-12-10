package com.shadowforge.model.map;

import com.shadowforge.model.entities.Player;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DoorTest {

    @Test
    void doorShouldKeepItsDestination() {
        Door door = new Door(" door_cour ", 10, 20, 30, 40, " cour.tmx ", " door_marie_curie ");

        assertEquals("door_cour", door.getName());
        assertEquals("cour.tmx", door.getTargetMap());
        assertEquals("door_marie_curie", door.getTargetSpawn());
        assertEquals(10, door.getX());
        assertEquals(20, door.getY());
        assertEquals(30, door.getWidth());
        assertEquals(40, door.getHeight());
    }

    @Test
    void doorShouldAcceptMissingSpawn() {
        Door door = new Door("door_cour", 0, 0, 10, 10, "cour.tmx", null);

        assertNull(door.getTargetSpawn());
    }

    @Test
    void doorShouldRejectInvalidName() {
        assertThrows(IllegalArgumentException.class,
                () -> new Door(null, 0, 0, 10, 10, "cour.tmx", null));
        assertThrows(IllegalArgumentException.class,
                () -> new Door("  ", 0, 0, 10, 10, "cour.tmx", null));
    }

    @Test
    void doorShouldRejectInvalidTargetMap() {
        assertThrows(IllegalArgumentException.class,
                () -> new Door("door", 0, 0, 10, 10, null, null));
        assertThrows(IllegalArgumentException.class,
                () -> new Door("door", 0, 0, 10, 10, " ", null));
    }

    @Test
    void doorShouldDetectThePlayerStandingOnIt() {
        Door door = new Door("door", 100, 100, 30, 70, "cour.tmx", null);

        assertTrue(new Player("Shadow", 110, 120).collidesWith(door));
        assertFalse(new Player("Shadow", 300, 300).collidesWith(door));
    }
}
