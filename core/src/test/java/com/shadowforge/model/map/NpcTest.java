package com.shadowforge.model.map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.shadowforge.model.battle.TechType;
import com.shadowforge.model.entities.EpiMon;
import com.shadowforge.model.entities.Player;
import org.junit.jupiter.api.Test;

/** Tests des personnages non joueurs : dialogue et soin de l'équipe. */
class NpcTest {

    /** Joueur avec un EpiMon blessé (30 PV sur 100) et un EpiMon K.O. */
    private Player playerWithHurtTeam() {
        Player player = new Player("Étudiant", 0, 0);
        EpiMon hurt = new EpiMon("Gitou", 100, 20, 10, 13, TechType.GIT_NETWORK);
        EpiMon knockedOut = new EpiMon("Pixelle", 100, 20, 10, 13, TechType.FRONTEND);
        hurt.takeDamage(70);
        knockedOut.takeDamage(1000);
        player.addToTeam(hurt);
        player.addToTeam(knockedOut);
        return player;
    }

    @Test
    void npcShouldKeepItsData() {
        Npc npc = new Npc("Barista", "Un café ?", true, 10, 20);

        assertEquals("Barista", npc.getName());
        assertTrue(npc.isHealer());
        assertEquals(10f, npc.getX());
        assertEquals(20f, npc.getY());
        assertEquals(Npc.WIDTH, npc.getWidth());
        assertEquals(Npc.HEIGHT, npc.getHeight());
    }

    @Test
    void healerShouldRestoreTheWholeTeam() {
        Npc barista = new Npc("Barista", "Un café ?", true, 0, 0);
        Player player = playerWithHurtTeam();

        String text = barista.talkTo(player);

        assertEquals("Un café ?", text);
        assertEquals(100, player.getTeam().get(0).getHp());
        assertEquals(100, player.getTeam().get(1).getHp());
    }

    @Test
    void ordinaryNpcShouldOnlyTalk() {
        Npc student = new Npc("Étudiant", "Bon courage !", false, 0, 0);
        Player player = playerWithHurtTeam();

        String text = student.talkTo(player);

        assertEquals("Bon courage !", text);
        assertFalse(student.isHealer());
        assertEquals(30, player.getTeam().get(0).getHp());
        assertEquals(0, player.getTeam().get(1).getHp());
    }

    @Test
    void npcShouldRejectBlankTexts() {
        assertThrows(IllegalArgumentException.class, () -> new Npc(null, "Bonjour", false, 0, 0));
        assertThrows(IllegalArgumentException.class, () -> new Npc(" ", "Bonjour", false, 0, 0));
        assertThrows(IllegalArgumentException.class, () -> new Npc("Barista", null, false, 0, 0));
        assertThrows(IllegalArgumentException.class, () -> new Npc("Barista", " ", false, 0, 0));
    }
}
