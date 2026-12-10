package com.shadowforge.model.entities;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.shadowforge.model.battle.TechType;
import org.junit.jupiter.api.Test;

/** Tests du joueur : son équipe d'EpiMons, l'EpiMon actif et le soin de l'équipe. */
class PlayerTest {

    private EpiMon epimon(String name) {
        return new EpiMon(name, 100, 20, 10, 13, TechType.GIT_NETWORK);
    }

    @Test
    void newPlayerShouldHaveNoEpiMonAndAnEmptyBag() {
        Player player = new Player("Étudiant", 10, 20);

        assertEquals("Étudiant", player.getName());
        assertEquals(10f, player.getX());
        assertEquals(20f, player.getY());
        assertTrue(player.getTeam().isEmpty());
        assertTrue(player.getInventory().isEmpty());
        assertFalse(player.hasFighterAlive());
    }

    @Test
    void constructorShouldRejectBlankName() {
        assertThrows(IllegalArgumentException.class, () -> new Player(" ", 0, 0));
        assertThrows(IllegalArgumentException.class, () -> new Player(null, 0, 0));
    }

    @Test
    void firstTeamMemberShouldBeActive() {
        Player player = new Player("Étudiant", 0, 0);
        EpiMon first = epimon("Gitou");
        EpiMon second = epimon("Pixelle");

        player.addToTeam(first);
        player.addToTeam(second);

        assertEquals(2, player.getTeam().size());
        assertSame(first, player.getActiveFighter());
        assertEquals(0, player.getActiveIndex());
    }

    @Test
    void activeFighterShouldNotExistInAnEmptyTeam() {
        Player player = new Player("Étudiant", 0, 0);

        assertThrows(IllegalStateException.class, () -> player.getActiveFighter());
    }

    @Test
    void teamShouldBeProtected() {
        Player player = new Player("Étudiant", 0, 0);

        assertThrows(IllegalArgumentException.class, () -> player.addToTeam(null));
        assertThrows(UnsupportedOperationException.class, () -> player.getTeam().add(epimon("Gitou")));
    }

    @Test
    void teamShouldBeLimitedInSize() {
        Player player = new Player("Étudiant", 0, 0);
        for (int i = 0; i < Player.MAX_TEAM_SIZE; i++) {
            assertFalse(player.isTeamFull());
            player.addToTeam(epimon("EpiMon " + i));
        }

        assertTrue(player.isTeamFull());
        assertThrows(IllegalStateException.class, () -> player.addToTeam(epimon("En trop")));
    }

    @Test
    void setActiveFighterShouldChooseAStandingTeamMember() {
        Player player = new Player("Étudiant", 0, 0);
        EpiMon second = epimon("Pixelle");
        player.addToTeam(epimon("Gitou"));
        player.addToTeam(second);

        player.setActiveFighter(1);

        assertSame(second, player.getActiveFighter());
    }

    @Test
    void setActiveFighterShouldRejectInvalidChoices() {
        Player player = new Player("Étudiant", 0, 0);
        EpiMon knockedOut = epimon("Pixelle");
        knockedOut.takeDamage(1000);
        player.addToTeam(epimon("Gitou"));
        player.addToTeam(knockedOut);

        assertThrows(IllegalArgumentException.class, () -> player.setActiveFighter(-1));
        assertThrows(IllegalArgumentException.class, () -> player.setActiveFighter(2));
        assertThrows(IllegalStateException.class, () -> player.setActiveFighter(1));
    }

    @Test
    void hasFighterAliveShouldBeFalseWhenEveryoneIsKnockedOut() {
        Player player = new Player("Étudiant", 0, 0);
        EpiMon first = epimon("Gitou");
        EpiMon second = epimon("Pixelle");
        player.addToTeam(first);
        player.addToTeam(second);

        first.takeDamage(1000);
        assertTrue(player.hasFighterAlive());

        second.takeDamage(1000);
        assertFalse(player.hasFighterAlive());
    }

    @Test
    void ensureActiveIsStandingShouldReplaceAKnockedOutLeader() {
        Player player = new Player("Étudiant", 0, 0);
        EpiMon first = epimon("Gitou");
        EpiMon second = epimon("Pixelle");
        player.addToTeam(first);
        player.addToTeam(second);

        player.ensureActiveIsStanding();
        assertSame(first, player.getActiveFighter());

        first.takeDamage(1000);
        player.ensureActiveIsStanding();
        assertSame(second, player.getActiveFighter());
    }

    @Test
    void ensureActiveIsStandingShouldDoNothingWhenNobodyCanFight() {
        Player empty = new Player("Étudiant", 0, 0);
        Player beaten = new Player("Étudiant", 0, 0);
        EpiMon only = epimon("Gitou");
        only.takeDamage(1000);
        beaten.addToTeam(only);

        empty.ensureActiveIsStanding();
        beaten.ensureActiveIsStanding();

        assertTrue(empty.getTeam().isEmpty());
        assertSame(only, beaten.getActiveFighter());
    }

    @Test
    void healTeamShouldRestoreEveryoneEvenKnockedOut() {
        Player player = new Player("Étudiant", 0, 0);
        EpiMon hurt = epimon("Gitou");
        EpiMon knockedOut = epimon("Pixelle");
        hurt.takeDamage(40);
        knockedOut.takeDamage(1000);
        player.addToTeam(hurt);
        player.addToTeam(knockedOut);

        player.healTeam();

        assertEquals(100, hurt.getHp());
        assertEquals(100, knockedOut.getHp());
        assertTrue(knockedOut.isAlive());
    }
}
