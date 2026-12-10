package com.shadowforge.model.items;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.shadowforge.model.battle.TechType;
import com.shadowforge.model.entities.EpiMon;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Tests du sac : ajout, quantités et utilisation des objets. */
class InventoryTest {

    private EpiMon hurtPlayer() {
        EpiMon player = new EpiMon("Gitou", 100, 20, 10, 13, TechType.GIT_NETWORK);
        player.takeDamage(50);
        return player;
    }

    @Test
    void newInventoryShouldBeEmpty() {
        Inventory inventory = new Inventory();

        assertTrue(inventory.isEmpty());
        assertEquals(0, inventory.getTotalCount());
        assertTrue(inventory.getItemIds().isEmpty());
        assertEquals(0, inventory.getQuantity(ItemFactory.CAFE));
    }

    @Test
    void addShouldCountCopiesOfTheSameItem() {
        Inventory inventory = new Inventory();

        inventory.add(ItemFactory.CAFE);
        inventory.add(ItemFactory.CAFE);
        inventory.add(ItemFactory.CLE_USB);

        assertEquals(2, inventory.getQuantity(ItemFactory.CAFE));
        assertEquals(1, inventory.getQuantity(ItemFactory.CLE_USB));
        assertEquals(3, inventory.getTotalCount());
        assertFalse(inventory.isEmpty());
    }

    @Test
    void itemIdsShouldKeepTheOrderOfDiscovery() {
        Inventory inventory = new Inventory();

        inventory.add(ItemFactory.CLE_USB);
        inventory.add(ItemFactory.CAFE);
        inventory.add(ItemFactory.CLE_USB);

        assertEquals(List.of(ItemFactory.CLE_USB, ItemFactory.CAFE), inventory.getItemIds());
    }

    @Test
    void addShouldRejectUnknownItems() {
        Inventory inventory = new Inventory();

        assertThrows(IllegalArgumentException.class, () -> inventory.add("pizza"));
        assertTrue(inventory.isEmpty());
    }

    @Test
    void useShouldApplyTheEffectAndRemoveOneCopy() {
        Inventory inventory = new Inventory();
        inventory.add(ItemFactory.CAFE);
        inventory.add(ItemFactory.CAFE);
        EpiMon player = hurtPlayer();

        inventory.use(ItemFactory.CAFE, player);

        assertEquals(80, player.getHp());
        assertEquals(1, inventory.getQuantity(ItemFactory.CAFE));
    }

    @Test
    void usingTheLastCopyShouldRemoveTheItemFromTheBag() {
        Inventory inventory = new Inventory();
        inventory.add(ItemFactory.CAFE);

        inventory.use(ItemFactory.CAFE, hurtPlayer());

        assertTrue(inventory.isEmpty());
        assertTrue(inventory.getItemIds().isEmpty());
    }

    @Test
    void removeShouldTakeOneCopyWithoutUsingIt() {
        Inventory inventory = new Inventory();
        inventory.add(ItemFactory.PULL_REQUEST);
        inventory.add(ItemFactory.PULL_REQUEST);

        inventory.remove(ItemFactory.PULL_REQUEST);
        assertEquals(1, inventory.getQuantity(ItemFactory.PULL_REQUEST));

        inventory.remove(ItemFactory.PULL_REQUEST);
        assertTrue(inventory.isEmpty());
    }

    @Test
    void removeShouldFailWhenTheItemIsNotOwned() {
        Inventory inventory = new Inventory();

        assertThrows(IllegalStateException.class, () -> inventory.remove(ItemFactory.CAFE));
    }

    @Test
    void captureItemShouldStayInTheBagWhenUsedLikeAnOrdinaryItem() {
        Inventory inventory = new Inventory();
        inventory.add(ItemFactory.PULL_REQUEST);

        assertFalse(inventory.canUse(ItemFactory.PULL_REQUEST, hurtPlayer()));
        assertThrows(IllegalStateException.class, () -> inventory.use(ItemFactory.PULL_REQUEST, hurtPlayer()));
        assertEquals(1, inventory.getQuantity(ItemFactory.PULL_REQUEST));
    }

    @Test
    void canUseShouldBeFalseWhenTheItemIsNotOwned() {
        assertFalse(new Inventory().canUse(ItemFactory.CAFE, hurtPlayer()));
    }

    @Test
    void canUseShouldBeFalseWhenTheItemWouldDoNothing() {
        Inventory inventory = new Inventory();
        inventory.add(ItemFactory.CAFE);
        EpiMon fullHp = new EpiMon("Gitou", 100, 20, 10, 13, TechType.GIT_NETWORK);

        assertFalse(inventory.canUse(ItemFactory.CAFE, fullHp));
        assertTrue(inventory.canUse(ItemFactory.CAFE, hurtPlayer()));
    }

    @Test
    void useShouldFailWithoutConsumingWhenTheItemWouldDoNothing() {
        Inventory inventory = new Inventory();
        inventory.add(ItemFactory.CAFE);
        EpiMon fullHp = new EpiMon("Gitou", 100, 20, 10, 13, TechType.GIT_NETWORK);

        assertThrows(IllegalStateException.class, () -> inventory.use(ItemFactory.CAFE, fullHp));
        assertEquals(1, inventory.getQuantity(ItemFactory.CAFE));
    }

    @Test
    void useShouldFailWhenTheItemIsNotOwned() {
        Inventory inventory = new Inventory();

        assertThrows(IllegalStateException.class, () -> inventory.use(ItemFactory.CAFE, hurtPlayer()));
    }
}
