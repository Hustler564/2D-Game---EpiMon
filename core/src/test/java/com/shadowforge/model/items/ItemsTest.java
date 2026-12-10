package com.shadowforge.model.items;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.shadowforge.model.battle.TechType;
import com.shadowforge.model.entities.EpiMon;
import org.junit.jupiter.api.Test;

/** Tests des objets : effets du soin et des bonus, objet de capture et fabrique d'objets. */
class ItemsTest {

    private EpiMon player() {
        return new EpiMon("Gitou", 100, 20, 10, 13, TechType.GIT_NETWORK);
    }

    // --- Soin ---

    @Test
    void healingItemShouldRestoreHp() {
        EpiMon player = player();
        player.takeDamage(50);
        HealingItem cafe = new HealingItem("cafe", "Café", "Rend 30 PV.", 30);

        String text = cafe.use(player);

        assertEquals(80, player.getHp());
        assertTrue(text.contains("30 PV"));
    }

    @Test
    void healingItemShouldNotGoAboveMaxHp() {
        EpiMon player = player();
        player.takeDamage(10);
        HealingItem cafe = new HealingItem("cafe", "Café", "Rend 30 PV.", 30);

        String text = cafe.use(player);

        assertEquals(player.getMaxHp(), player.getHp());
        assertTrue(text.contains("10 PV"));
    }

    @Test
    void healingItemShouldBeUselessAtFullHp() {
        HealingItem cafe = new HealingItem("cafe", "Café", "Rend 30 PV.", 30);

        assertFalse(cafe.canUse(player()));
    }

    @Test
    void healingItemShouldBeUsableWhenHurtButNotWhenKnockedOut() {
        HealingItem cafe = new HealingItem("cafe", "Café", "Rend 30 PV.", 30);
        EpiMon hurt = player();
        hurt.takeDamage(1);
        EpiMon knockedOut = player();
        knockedOut.takeDamage(1000);

        assertTrue(cafe.canUse(hurt));
        assertFalse(cafe.canUse(knockedOut));
    }

    @Test
    void healingItemShouldRejectNonPositiveAmount() {
        assertThrows(IllegalArgumentException.class, () -> new HealingItem("cafe", "Café", "Rien.", 0));
        assertThrows(IllegalArgumentException.class, () -> new HealingItem("cafe", "Café", "Rien.", -5));
    }

    // --- Bonus ---

    @Test
    void boostItemShouldRaiseAttack() {
        EpiMon player = player();
        BoostItem usb = new BoostItem("cle_usb", "Clé USB", "Attaque +3.", 3, 0);

        String text = usb.use(player);

        assertEquals(20 + 3, player.getAttack());
        assertEquals(10, player.getDefense());
        assertTrue(text.contains("attaque +3"));
        assertFalse(text.contains("défense"));
    }

    @Test
    void boostItemShouldRaiseDefense() {
        EpiMon player = player();
        BoostItem cable = new BoostItem("cable_rj45", "Câble RJ45", "Défense +3.", 0, 3);

        String text = cable.use(player);

        assertEquals(10 + 3, player.getDefense());
        assertEquals(20, player.getAttack());
        assertTrue(text.contains("défense +3"));
    }

    @Test
    void boostItemShouldBeUsableOnlyWhileStanding() {
        BoostItem usb = new BoostItem("cle_usb", "Clé USB", "Attaque +3.", 3, 0);
        EpiMon knockedOut = player();
        knockedOut.takeDamage(1000);

        assertTrue(usb.canUse(player()));
        assertFalse(usb.canUse(knockedOut));
    }

    @Test
    void boostItemShouldRejectInvalidBonuses() {
        assertThrows(IllegalArgumentException.class, () -> new BoostItem("x", "X", "Rien.", -1, 3));
        assertThrows(IllegalArgumentException.class, () -> new BoostItem("x", "X", "Rien.", 3, -1));
        assertThrows(IllegalArgumentException.class, () -> new BoostItem("x", "X", "Rien.", 0, 0));
    }

    // --- Capture ---

    @Test
    void captureItemShouldNeverBeUsedDirectly() {
        Item pullRequest = ItemFactory.create(ItemFactory.PULL_REQUEST);
        EpiMon hurt = player();
        hurt.takeDamage(50);

        assertInstanceOf(CaptureItem.class, pullRequest);
        assertFalse(pullRequest.canUse(hurt));
        assertThrows(IllegalStateException.class, () -> pullRequest.use(hurt));
    }

    // --- Règles communes ---

    @Test
    void itemShouldExposeItsTexts() {
        BoostItem usb = new BoostItem("cle_usb", "Clé USB", "Attaque +3.", 3, 0);

        assertEquals("cle_usb", usb.getId());
        assertEquals("Clé USB", usb.getName());
        assertEquals("Attaque +3.", usb.getDescription());
        assertEquals(3, usb.getAttackBonus());
        assertEquals(0, usb.getDefenseBonus());
    }

    @Test
    void itemShouldRejectBlankTexts() {
        assertThrows(IllegalArgumentException.class, () -> new HealingItem(null, "Café", "Soin.", 30));
        assertThrows(IllegalArgumentException.class, () -> new HealingItem(" ", "Café", "Soin.", 30));
        assertThrows(IllegalArgumentException.class, () -> new HealingItem("cafe", null, "Soin.", 30));
        assertThrows(IllegalArgumentException.class, () -> new HealingItem("cafe", " ", "Soin.", 30));
        assertThrows(IllegalArgumentException.class, () -> new HealingItem("cafe", "Café", null, 30));
        assertThrows(IllegalArgumentException.class, () -> new HealingItem("cafe", "Café", " ", 30));
    }

    // --- Fabrique ---

    @Test
    void factoryShouldCreateHealingItems() {
        HealingItem cafe = assertInstanceOf(HealingItem.class, ItemFactory.create(ItemFactory.CAFE));
        HealingItem superCafe = assertInstanceOf(HealingItem.class, ItemFactory.create(ItemFactory.SUPER_CAFE));

        assertEquals(30, cafe.getHealAmount());
        assertEquals(80, superCafe.getHealAmount());
        assertEquals(ItemFactory.CAFE, cafe.getId());
    }

    @Test
    void factoryShouldCreateBoostItems() {
        BoostItem usb = assertInstanceOf(BoostItem.class, ItemFactory.create(ItemFactory.CLE_USB));
        BoostItem cable = assertInstanceOf(BoostItem.class, ItemFactory.create(ItemFactory.CABLE_RJ45));

        assertEquals(3, usb.getAttackBonus());
        assertEquals(3, cable.getDefenseBonus());
    }

    @Test
    void factoryShouldRejectUnknownIds() {
        assertThrows(IllegalArgumentException.class, () -> ItemFactory.create("pizza"));
        assertThrows(IllegalArgumentException.class, () -> ItemFactory.create(null));
    }
}
