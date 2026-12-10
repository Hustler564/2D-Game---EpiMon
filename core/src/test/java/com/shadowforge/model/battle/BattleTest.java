package com.shadowforge.model.battle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.shadowforge.model.ai.AggressiveAI;
import com.shadowforge.model.entities.Enemy;
import com.shadowforge.model.entities.EntityFactory;
import com.shadowforge.model.entities.EpiMon;
import com.shadowforge.model.entities.Fighter;
import com.shadowforge.model.entities.PedagoBoss;
import com.shadowforge.model.entities.Player;
import com.shadowforge.model.entities.WildBug;
import com.shadowforge.model.items.ItemFactory;
import com.shadowforge.testutil.FixedRandom;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Tests du combat : calcul des dégâts, ordre des tours, précision, objets,
 * capture, changement d'EpiMon, fuite, victoire et défaite.
 *
 * <p>Le hasard est remplacé par {@link FixedRandom} : avec la valeur 0 une
 * attaque touche toujours, avec 99 elle rate (sauf si sa précision est 100).</p>
 */
class BattleTest {

    private static final Skill GIT_SKILL = new Skill("git commit", 40, 100, TechType.GIT_NETWORK);

    /** EpiMon de test : 100 PV, attaque 20, défense 10, vitesse 13, type Git / Réseau. */
    private EpiMon fighter(String name) {
        EpiMon fighter = new EpiMon(name, 100, 20, 10, 13, TechType.GIT_NETWORK);
        fighter.addSkill(GIT_SKILL);
        return fighter;
    }

    private Player playerWith(Fighter... team) {
        Player player = new Player("Étudiant", 0, 0);
        for (Fighter fighter : team) {
            player.addToTeam(fighter);
        }
        return player;
    }

    /** Joueur avec un seul EpiMon de test, appelé Gitou. */
    private Player player() {
        return playerWith(fighter("Gitou"));
    }

    /** Ennemi de test avec une seule compétence de puissance 40 qui touche toujours. */
    private Enemy bug(int hp, int attack, int defense, int speed, TechType type, int xp) {
        Enemy enemy = new WildBug("Bug", 0, 0, hp, attack, defense, speed, type, xp, new AggressiveAI());
        enemy.addSkill(new Skill("Plantage", 40, 100, type));
        return enemy;
    }

    private Battle battle(Player player, Enemy enemy) {
        return new Battle(player, enemy, new FixedRandom(0));
    }

    private boolean anyMessageContains(List<BattleMessage> messages, String part) {
        for (BattleMessage message : messages) {
            if (message.text().contains(part)) {
                return true;
            }
        }
        return false;
    }

    // --- Création ---

    @Test
    void constructorShouldRejectNullArguments() {
        Player player = player();
        Enemy enemy = bug(50, 10, 10, 5, TechType.BACKEND, 10);

        assertThrows(IllegalArgumentException.class, () -> new Battle(null, enemy, new FixedRandom(0)));
        assertThrows(IllegalArgumentException.class, () -> new Battle(player, null, new FixedRandom(0)));
        assertThrows(IllegalArgumentException.class, () -> new Battle(player, enemy, null));
    }

    @Test
    void constructorShouldRejectAKnockedOutActiveFighter() {
        Player player = player();
        player.getActiveFighter().takeDamage(1000);
        Enemy enemy = bug(50, 10, 10, 5, TechType.BACKEND, 10);

        assertThrows(IllegalArgumentException.class, () -> battle(player, enemy));
    }

    @Test
    void newBattleShouldBeOngoing() {
        Battle battle = battle(player(), bug(50, 10, 10, 5, TechType.BACKEND, 10));

        assertEquals(BattleResult.ONGOING, battle.getResult());
        assertFalse(battle.isOver());
        assertFalse(battle.mustSwitch());
    }

    // --- Calcul des dégâts ---

    @Test
    void damageShouldFollowTheFormulaWhenTypesAreNeutral() {
        // 40 x 20 / (10 x 4) = 20, Git contre Git : neutre.
        Enemy enemy = bug(50, 10, 10, 5, TechType.GIT_NETWORK, 10);

        assertEquals(20, Battle.computeDamage(fighter("Gitou"), enemy, GIT_SKILL));
    }

    @Test
    void damageShouldDoubleWhenSuperEffective() {
        // Git / Réseau est fort contre Backend : 20 x 2 = 40.
        Enemy enemy = bug(50, 10, 10, 5, TechType.BACKEND, 10);

        assertEquals(40, Battle.computeDamage(fighter("Gitou"), enemy, GIT_SKILL));
    }

    @Test
    void damageShouldBeHalvedWhenNotVeryEffective() {
        // Git / Réseau est faible contre Frontend : 20 / 2 = 10.
        Enemy enemy = bug(50, 10, 10, 5, TechType.FRONTEND, 10);

        assertEquals(10, Battle.computeDamage(fighter("Gitou"), enemy, GIT_SKILL));
    }

    @Test
    void damageShouldDependOnAttackAndDefense() {
        Enemy tough = bug(50, 10, 20, 5, TechType.GIT_NETWORK, 10);
        EpiMon strong = fighter("Gitou");
        strong.changeAttack(20);

        assertEquals(10, Battle.computeDamage(fighter("Gitou"), tough, GIT_SKILL));
        assertEquals(20, Battle.computeDamage(strong, tough, GIT_SKILL));
    }

    @Test
    void damageShouldBeAtLeastOne() {
        Enemy enemy = bug(50, 10, 10, 5, TechType.GIT_NETWORK, 10);
        Skill weak = new Skill("Chatouille", 0, 100, TechType.GIT_NETWORK);

        assertEquals(1, Battle.computeDamage(fighter("Gitou"), enemy, weak));
    }

    @Test
    void damageShouldNotDivideByZeroWhenDefenseIsZero() {
        Enemy enemy = bug(50, 10, 0, 5, TechType.GIT_NETWORK, 10);

        assertEquals(200, Battle.computeDamage(fighter("Gitou"), enemy, GIT_SKILL));
    }

    // --- Déroulement d'un tour ---

    @Test
    void attackShouldHurtBothFighters() {
        Player player = player();
        Enemy enemy = bug(100, 20, 10, 5, TechType.GIT_NETWORK, 10);

        battle(player, enemy).attack(GIT_SKILL);

        assertEquals(80, enemy.getHp());
        assertEquals(80, player.getActiveFighter().getHp());
    }

    @Test
    void fasterFighterShouldPlayFirst() {
        Enemy slow = bug(100, 20, 10, 5, TechType.GIT_NETWORK, 10);
        Enemy fast = bug(100, 20, 10, 30, TechType.GIT_NETWORK, 10);

        assertTrue(battle(player(), slow).attack(GIT_SKILL).get(0).text().startsWith("Gitou utilise"));
        assertTrue(battle(player(), fast).attack(GIT_SKILL).get(0).text().startsWith("Bug utilise"));
    }

    @Test
    void missedAttackShouldDoNoDamage() {
        Player player = player();
        Enemy enemy = bug(100, 20, 10, 5, TechType.GIT_NETWORK, 10);
        Skill risky = new Skill("Stack Overflow", 55, 75, TechType.VIBE_CODE);
        // Premier tirage 99 : l'attaque du joueur (précision 75) rate. Ensuite 0 : l'ennemi touche.
        Battle battle = new Battle(player, enemy, new FixedRandom(0, 99));

        List<BattleMessage> messages = battle.attack(risky);

        assertEquals(100, enemy.getHp());
        assertEquals("L'attaque échoue.", messages.get(1).text());
    }

    @Test
    void messagesShouldTellWhenATypeIsEffective() {
        Enemy backend = bug(100, 20, 10, 5, TechType.BACKEND, 10);
        Enemy frontend = bug(100, 20, 10, 5, TechType.FRONTEND, 10);

        assertTrue(anyMessageContains(battle(player(), backend).attack(GIT_SKILL), "super efficace"));
        assertTrue(anyMessageContains(battle(player(), frontend).attack(GIT_SKILL), "pas très efficace"));
    }

    @Test
    void messagesShouldRememberHpAtThatMoment() {
        Enemy enemy = bug(100, 20, 10, 5, TechType.GIT_NETWORK, 10);

        List<BattleMessage> messages = battle(player(), enemy).attack(GIT_SKILL);

        // Message 0 : Gitou annonce son attaque, l'ennemi a encore tous ses PV.
        assertEquals(100, messages.get(0).enemyHp());
        // Message 1 : l'ennemi a perdu 20 PV, Gitou n'a pas encore été touché.
        assertEquals(80, messages.get(1).enemyHp());
        assertEquals(100, messages.get(1).playerHp());
        // Dernier message : Gitou a été touché à son tour.
        assertEquals(80, messages.get(messages.size() - 1).playerHp());
    }

    @Test
    void attackMessageShouldNotDoublePunctuation() {
        Skill question = new Skill("Où sont tes tests ?", 40, 100, TechType.GIT_NETWORK);
        Enemy enemy = bug(100, 20, 10, 5, TechType.GIT_NETWORK, 10);

        List<BattleMessage> messages = battle(player(), enemy).attack(question);

        assertEquals("Gitou utilise Où sont tes tests ?", messages.get(0).text());
        assertEquals("Bug utilise Plantage !", messages.get(2).text());
    }

    @Test
    void attackShouldRejectNullSkill() {
        Battle battle = battle(player(), bug(100, 20, 10, 5, TechType.BACKEND, 10));

        assertThrows(IllegalArgumentException.class, () -> battle.attack(null));
    }

    // --- Victoire et défaite ---

    @Test
    void defeatingTheEnemyShouldWinTheBattle() {
        Enemy weak = bug(30, 20, 10, 5, TechType.BACKEND, 20);
        Battle battle = battle(player(), weak);

        List<BattleMessage> messages = battle.attack(GIT_SKILL);

        assertEquals(BattleResult.VICTORY, battle.getResult());
        assertTrue(battle.isOver());
        assertFalse(weak.isAlive());
        assertTrue(anyMessageContains(messages, "est corrigé"));
    }

    @Test
    void knockedOutEnemyShouldNotAnswer() {
        Player player = player();
        Enemy weak = bug(30, 500, 10, 5, TechType.BACKEND, 20);

        battle(player, weak).attack(GIT_SKILL);

        assertEquals(100, player.getActiveFighter().getHp());
    }

    @Test
    void victoryShouldGiveXpToTheActiveFighterOnly() {
        EpiMon first = fighter("Gitou");
        EpiMon second = fighter("Pixelle");
        Player player = playerWith(first, second);
        Enemy weak = bug(30, 20, 10, 5, TechType.BACKEND, 20);

        battle(player, weak).attack(GIT_SKILL);

        assertEquals(20, first.getXp());
        assertEquals(0, second.getXp());
    }

    @Test
    void victoryShouldLevelUpWhenEnoughXp() {
        Player player = player();
        Enemy weak = bug(30, 20, 10, 5, TechType.BACKEND, Fighter.XP_PER_LEVEL);

        List<BattleMessage> messages = battle(player, weak).attack(GIT_SKILL);

        assertEquals(2, player.getActiveFighter().getLevel());
        assertTrue(anyMessageContains(messages, "passe au niveau 2"));
    }

    @Test
    void battleShouldBeLostWhenTheWholeTeamIsKnockedOut() {
        Player player = player();
        Enemy deadly = bug(100, 500, 10, 30, TechType.GIT_NETWORK, 20);
        Battle battle = battle(player, deadly);

        List<BattleMessage> messages = battle.attack(GIT_SKILL);

        assertEquals(BattleResult.DEFEAT, battle.getResult());
        assertFalse(player.hasFighterAlive());
        // Gitou est K.O. avant d'avoir pu attaquer.
        assertEquals(100, deadly.getHp());
        assertTrue(anyMessageContains(messages, "Toute ton équipe est K.O."));
    }

    @Test
    void actionsShouldBeRejectedOnceTheBattleIsOver() {
        Battle battle = battle(player(), bug(30, 20, 10, 5, TechType.BACKEND, 20));
        battle.attack(GIT_SKILL);

        assertThrows(IllegalStateException.class, () -> battle.attack(GIT_SKILL));
        assertThrows(IllegalStateException.class, () -> battle.flee());
        assertThrows(IllegalStateException.class, () -> battle.useItem(ItemFactory.CAFE));
        assertThrows(IllegalStateException.class, () -> battle.capture());
        assertThrows(IllegalStateException.class, () -> battle.switchTo(0));
    }

    // --- Changement d'EpiMon ---

    @Test
    void knockedOutActiveFighterShouldForceASwitch() {
        Player player = playerWith(fighter("Gitou"), fighter("Pixelle"));
        Enemy deadly = bug(100, 500, 10, 30, TechType.GIT_NETWORK, 20);
        Battle battle = battle(player, deadly);

        List<BattleMessage> messages = battle.attack(GIT_SKILL);

        assertEquals(BattleResult.ONGOING, battle.getResult());
        assertTrue(battle.mustSwitch());
        assertTrue(anyMessageContains(messages, "Choisis un autre EpiMon"));
        assertThrows(IllegalStateException.class, () -> battle.attack(GIT_SKILL));
    }

    @Test
    void forcedSwitchShouldBeFree() {
        EpiMon second = fighter("Pixelle");
        Player player = playerWith(fighter("Gitou"), second);
        Battle battle = battle(player, bug(100, 500, 10, 30, TechType.GIT_NETWORK, 20));
        battle.attack(GIT_SKILL);

        List<BattleMessage> messages = battle.switchTo(1);

        assertSame(second, player.getActiveFighter());
        assertEquals(100, second.getHp());
        assertFalse(battle.mustSwitch());
        assertEquals("À toi, Pixelle !", messages.get(0).text());
    }

    @Test
    void voluntarySwitchShouldCostTheTurn() {
        EpiMon second = fighter("Pixelle");
        Player player = playerWith(fighter("Gitou"), second);
        Enemy enemy = bug(100, 20, 10, 5, TechType.GIT_NETWORK, 20);

        battle(player, enemy).switchTo(1);

        // Pixelle entre, puis l'ennemi l'attaque (20 dégâts). L'ennemi n'est pas touché.
        assertSame(second, player.getActiveFighter());
        assertEquals(80, second.getHp());
        assertEquals(100, enemy.getHp());
    }

    @Test
    void switchShouldRejectInvalidChoices() {
        EpiMon knockedOut = fighter("Javabot");
        knockedOut.takeDamage(1000);
        Player player = playerWith(fighter("Gitou"), knockedOut);
        Battle battle = battle(player, bug(100, 20, 10, 5, TechType.GIT_NETWORK, 20));

        assertThrows(IllegalArgumentException.class, () -> battle.switchTo(0));
        assertThrows(IllegalStateException.class, () -> battle.switchTo(1));
        assertThrows(IllegalArgumentException.class, () -> battle.switchTo(5));
    }

    // --- Fuite ---

    @Test
    void fleeShouldEndTheBattleAgainstAWildBug() {
        Player player = player();
        Battle battle = battle(player, bug(100, 20, 10, 5, TechType.BACKEND, 20));

        battle.flee();

        assertEquals(BattleResult.FLED, battle.getResult());
        assertTrue(battle.isOver());
        assertEquals(100, player.getActiveFighter().getHp());
    }

    @Test
    void fleeShouldBeImpossibleAgainstTheBoss() {
        Battle battle = battle(player(), EntityFactory.createEnemy(EntityFactory.PEDAGO, 0, 0));

        List<BattleMessage> messages = battle.flee();

        assertEquals(BattleResult.ONGOING, battle.getResult());
        assertTrue(anyMessageContains(messages, "Impossible de fuir"));
    }

    @Test
    void fleeingWithAKnockedOutFighterShouldPutAStandingOneInFront() {
        EpiMon second = fighter("Pixelle");
        Player player = playerWith(fighter("Gitou"), second);
        Battle battle = battle(player, bug(100, 500, 10, 30, TechType.GIT_NETWORK, 20));
        battle.attack(GIT_SKILL);

        battle.flee();

        assertEquals(BattleResult.FLED, battle.getResult());
        assertSame(second, player.getActiveFighter());
    }

    // --- Objets ---

    @Test
    void useItemShouldHealTheActiveFighterThenLetTheEnemyPlay() {
        Player player = player();
        player.getActiveFighter().takeDamage(50);
        player.getInventory().add(ItemFactory.CAFE);
        Enemy enemy = bug(100, 20, 10, 5, TechType.GIT_NETWORK, 10);

        List<BattleMessage> messages = battle(player, enemy).useItem(ItemFactory.CAFE);

        // 50 + 30 de soin, puis 20 de dégâts de l'ennemi.
        assertEquals(80, messages.get(0).playerHp());
        assertEquals(60, player.getActiveFighter().getHp());
        assertEquals(0, player.getInventory().getQuantity(ItemFactory.CAFE));
        assertEquals(100, enemy.getHp());
    }

    @Test
    void useItemShouldFailWhenTheItemIsNotInTheBag() {
        Player player = player();
        player.getActiveFighter().takeDamage(50);
        Battle battle = battle(player, bug(100, 20, 10, 5, TechType.BACKEND, 10));

        assertThrows(IllegalStateException.class, () -> battle.useItem(ItemFactory.CAFE));
    }

    // --- Capture ---

    @Test
    void captureChanceShouldBeMinimalAtFullHp() {
        Enemy enemy = bug(100, 20, 10, 5, TechType.BACKEND, 20);

        assertEquals(Battle.CAPTURE_MIN_CHANCE, Battle.captureChance(enemy));
    }

    @Test
    void captureChanceShouldGrowWhenTheEnemyIsHurt() {
        Enemy enemy = bug(100, 20, 10, 5, TechType.BACKEND, 20);

        enemy.takeDamage(50);
        assertEquals(60, Battle.captureChance(enemy));

        enemy.takeDamage(49);
        assertEquals(89, Battle.captureChance(enemy));
    }

    @Test
    void capturedEnemyShouldJoinTheTeamFullyHealed() {
        Player player = player();
        player.getInventory().add(ItemFactory.PULL_REQUEST);
        Enemy enemy = bug(100, 20, 10, 5, TechType.BACKEND, 20);
        enemy.takeDamage(60);
        // Tirage 0 : inférieur à la chance de capture.
        Battle battle = new Battle(player, enemy, new FixedRandom(0));

        List<BattleMessage> messages = battle.capture();

        assertEquals(BattleResult.CAPTURED, battle.getResult());
        assertTrue(battle.isOver());
        assertEquals(2, player.getTeam().size());
        assertSame(enemy, player.getTeam().get(1));
        assertEquals(100, enemy.getHp());
        assertEquals(0, player.getInventory().getQuantity(ItemFactory.PULL_REQUEST));
        assertEquals(20, player.getActiveFighter().getXp());
        assertTrue(anyMessageContains(messages, "est capturé"));
    }

    @Test
    void failedCaptureShouldSpendThePullRequestAndLetTheEnemyPlay() {
        Player player = player();
        player.getInventory().add(ItemFactory.PULL_REQUEST);
        Enemy enemy = bug(100, 20, 10, 5, TechType.GIT_NETWORK, 20);
        // Tirage 99 : la capture rate. Tirage suivant 0 : l'attaque de l'ennemi touche.
        Battle battle = new Battle(player, enemy, new FixedRandom(0, 99));

        List<BattleMessage> messages = battle.capture();

        assertEquals(BattleResult.ONGOING, battle.getResult());
        assertEquals(1, player.getTeam().size());
        assertEquals(0, player.getInventory().getQuantity(ItemFactory.PULL_REQUEST));
        assertEquals(80, player.getActiveFighter().getHp());
        assertTrue(anyMessageContains(messages, "Raté"));
    }

    @Test
    void captureShouldNeedAPullRequest() {
        Battle battle = battle(player(), bug(100, 20, 10, 5, TechType.BACKEND, 20));

        assertThrows(IllegalStateException.class, () -> battle.capture());
    }

    @Test
    void bossShouldNotBeCapturable() {
        Player player = player();
        player.getInventory().add(ItemFactory.PULL_REQUEST);
        Battle battle = battle(player, EntityFactory.createEnemy(EntityFactory.PEDAGO, 0, 0));

        List<BattleMessage> messages = battle.capture();

        assertEquals(BattleResult.ONGOING, battle.getResult());
        assertEquals(1, player.getInventory().getQuantity(ItemFactory.PULL_REQUEST));
        assertEquals(1, player.getTeam().size());
        assertTrue(anyMessageContains(messages, "On ne capture pas"));
    }

    @Test
    void captureShouldBeRefusedWhenTheTeamIsFull() {
        Player player = new Player("Étudiant", 0, 0);
        for (int i = 0; i < Player.MAX_TEAM_SIZE; i++) {
            player.addToTeam(fighter("EpiMon " + i));
        }
        player.getInventory().add(ItemFactory.PULL_REQUEST);
        Battle battle = battle(player, bug(100, 20, 10, 5, TechType.BACKEND, 20));

        List<BattleMessage> messages = battle.capture();

        assertEquals(BattleResult.ONGOING, battle.getResult());
        assertEquals(1, player.getInventory().getQuantity(ItemFactory.PULL_REQUEST));
        assertEquals(Player.MAX_TEAM_SIZE, player.getTeam().size());
        assertTrue(anyMessageContains(messages, "déjà complète"));
    }

    // --- Boss ---

    @Test
    void bossShouldAnnounceItsStrategyChange() {
        PedagoBoss boss = new PedagoBoss(0, 0, 100, 10, 5, 1, 50);
        boss.addSkill(new Skill("Question UML", 40, 100, TechType.BACKEND));
        Battle battle = battle(player(), boss);

        // Le boss est de type neutre. Chaque coup fait 40 dégâts :
        // 100 -> 60 (phase 1), puis 60 -> 20 (phase 2).
        List<BattleMessage> firstTurn = battle.attack(GIT_SKILL);
        List<BattleMessage> secondTurn = battle.attack(GIT_SKILL);

        assertFalse(anyMessageContains(firstTurn, "change de stratégie"));
        assertTrue(anyMessageContains(secondTurn, "change de stratégie"));
        assertEquals(2, boss.getPhase());
    }
}
