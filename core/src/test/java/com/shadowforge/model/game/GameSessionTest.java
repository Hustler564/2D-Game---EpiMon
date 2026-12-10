package com.shadowforge.model.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.shadowforge.model.entities.Enemy;
import com.shadowforge.model.entities.EntityFactory;
import com.shadowforge.model.entities.Fighter;
import com.shadowforge.model.items.ItemFactory;
import org.junit.jupiter.api.Test;

/** Tests de la partie : choix du premier EpiMon, victoire, défaite, ennemis battus, objets ramassés. */
class GameSessionTest {

    private GameSession sessionWithStarter() {
        GameSession session = new GameSession();
        session.chooseStarter(EntityFactory.GITOU);
        return session;
    }

    @Test
    void newSessionShouldWaitForAStarter() {
        GameSession session = new GameSession();

        assertEquals(GameSession.START_X, session.getPlayer().getX());
        assertEquals(GameSession.START_Y, session.getPlayer().getY());
        assertFalse(session.hasStarter());
        assertFalse(session.isWon());
        assertFalse(session.isLost());
    }

    @Test
    void keyShouldJoinMapAndObjectName() {
        assertEquals("cour.tmx:enemy_segfault", GameSession.key("cour.tmx", "enemy_segfault"));
    }

    // --- Premier EpiMon ---

    @Test
    void chooseStarterShouldGiveTheFirstEpiMon() {
        GameSession session = new GameSession();

        session.chooseStarter(EntityFactory.PIXELLE);

        assertTrue(session.hasStarter());
        assertEquals(1, session.getPlayer().getTeam().size());
        assertEquals("Pixelle", session.getPlayer().getActiveFighter().getName());
    }

    @Test
    void starterShouldBeChosenOnlyOnce() {
        GameSession session = sessionWithStarter();

        assertThrows(IllegalStateException.class, () -> session.chooseStarter(EntityFactory.JAVABOT));
        assertEquals(1, session.getPlayer().getTeam().size());
    }

    @Test
    void unknownStarterShouldBeRejected() {
        GameSession session = new GameSession();

        assertThrows(IllegalArgumentException.class, () -> session.chooseStarter("pikachu"));
        assertFalse(session.hasStarter());
    }

    // --- Ennemis battus ---

    @Test
    void recordVictoryShouldRememberTheEnemy() {
        GameSession session = sessionWithStarter();
        Enemy bug = EntityFactory.createEnemy(EntityFactory.SEGFAULT, 0, 0);

        session.recordVictory("cour.tmx:enemy_segfault", bug);

        assertTrue(session.isEnemyDefeated("cour.tmx:enemy_segfault"));
        assertFalse(session.isEnemyDefeated("cour.tmx:enemy_memory_leak"));
    }

    @Test
    void beatingAWildBugShouldNotWinTheGame() {
        GameSession session = sessionWithStarter();

        session.recordVictory("cour.tmx:enemy_segfault", EntityFactory.createEnemy(EntityFactory.SEGFAULT, 0, 0));

        assertFalse(session.isWon());
    }

    @Test
    void beatingTheBossShouldWinTheGame() {
        GameSession session = sessionWithStarter();

        session.recordVictory("serveur.tmx:boss_pedago", EntityFactory.createEnemy(EntityFactory.PEDAGO, 0, 0));

        assertTrue(session.isWon());
    }

    @Test
    void recordVictoryShouldRejectNullArguments() {
        GameSession session = sessionWithStarter();
        Enemy bug = EntityFactory.createEnemy(EntityFactory.SEGFAULT, 0, 0);

        assertThrows(IllegalArgumentException.class, () -> session.recordVictory(null, bug));
        assertThrows(IllegalArgumentException.class, () -> session.recordVictory("cour.tmx:x", null));
    }

    // --- Défaite ---

    @Test
    void sessionShouldBeLostWhenTheWholeTeamIsKnockedOut() {
        GameSession session = sessionWithStarter();
        Fighter starter = session.getPlayer().getActiveFighter();
        Enemy captured = EntityFactory.createEnemy(EntityFactory.SEGFAULT, 0, 0);
        session.getPlayer().addToTeam(captured);

        starter.takeDamage(starter.getMaxHp());
        assertFalse(session.isLost());

        captured.takeDamage(captured.getMaxHp());
        assertTrue(session.isLost());
        assertFalse(session.isWon());
    }

    // --- Objets ramassés ---

    @Test
    void pickItemShouldPutTheItemInTheBag() {
        GameSession session = sessionWithStarter();

        boolean picked = session.pickItem("cour.tmx:item_cafe_cour", ItemFactory.CAFE);

        assertTrue(picked);
        assertTrue(session.isItemPicked("cour.tmx:item_cafe_cour"));
        assertEquals(1, session.getPlayer().getInventory().getQuantity(ItemFactory.CAFE));
    }

    @Test
    void sameItemShouldNotBePickedTwice() {
        GameSession session = sessionWithStarter();
        session.pickItem("cour.tmx:item_cafe_cour", ItemFactory.CAFE);

        boolean pickedAgain = session.pickItem("cour.tmx:item_cafe_cour", ItemFactory.CAFE);

        assertFalse(pickedAgain);
        assertEquals(1, session.getPlayer().getInventory().getQuantity(ItemFactory.CAFE));
    }

    @Test
    void unknownItemShouldNotBeMarkedAsPicked() {
        GameSession session = sessionWithStarter();

        assertThrows(IllegalArgumentException.class, () -> session.pickItem("cour.tmx:item_x", "pizza"));
        assertFalse(session.isItemPicked("cour.tmx:item_x"));
    }
}
