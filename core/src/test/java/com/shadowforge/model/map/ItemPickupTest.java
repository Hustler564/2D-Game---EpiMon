package com.shadowforge.model.map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

/** Tests d'un objet posé sur une carte. */
class ItemPickupTest {

    @Test
    void pickupShouldKeepItsData() {
        ItemPickup pickup = new ItemPickup("item_cafe_cour", "cafe", 10, 20, 24, 24);

        assertEquals("item_cafe_cour", pickup.getKey());
        assertEquals("cafe", pickup.getItemId());
        assertEquals(10f, pickup.getX());
        assertEquals(20f, pickup.getY());
        assertEquals(24, pickup.getWidth());
        assertEquals(24, pickup.getHeight());
    }

    @Test
    void pickupShouldRejectBlankTexts() {
        assertThrows(IllegalArgumentException.class, () -> new ItemPickup(null, "cafe", 0, 0, 24, 24));
        assertThrows(IllegalArgumentException.class, () -> new ItemPickup(" ", "cafe", 0, 0, 24, 24));
        assertThrows(IllegalArgumentException.class, () -> new ItemPickup("item", null, 0, 0, 24, 24));
        assertThrows(IllegalArgumentException.class, () -> new ItemPickup("item", " ", 0, 0, 24, 24));
    }
}
