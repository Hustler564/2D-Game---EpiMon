
package com.shadowforge.infrastructure.maps;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MapLoaderTest {

    @Test
    void shouldRejectNullMapPath() {
        MapLoader loader = new MapLoader();

        assertThrows(
            IllegalArgumentException.class,
            () -> loader.load(null)
        );
    }

    @Test
    void shouldRejectEmptyMapPath() {
        MapLoader loader = new MapLoader();

        assertThrows(
            IllegalArgumentException.class,
            () -> loader.load("")
        );
    }

    @Test
    void shouldRejectBlankMapPath() {
        MapLoader loader = new MapLoader();

        assertThrows(
            IllegalArgumentException.class,
            () -> loader.load("   ")
        );
    }

    @Test
    void shouldRejectInvalidFileExtension() {
        MapLoader loader = new MapLoader();

        assertThrows(
            IllegalArgumentException.class,
            () -> loader.load("maps/cour/cour.png")
        );
    }
}
