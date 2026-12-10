
package com.shadowforge.view.characters;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CharacterDirectionTest {

    @Test
    void shouldContainFourDirections() {
        assertEquals(4, CharacterDirection.values().length);
    }

    @Test
    void shouldContainAllDirections() {
        assertNotNull(CharacterDirection.valueOf("UP"));
        assertNotNull(CharacterDirection.valueOf("DOWN"));
        assertNotNull(CharacterDirection.valueOf("LEFT"));
        assertNotNull(CharacterDirection.valueOf("RIGHT"));
    }
}
