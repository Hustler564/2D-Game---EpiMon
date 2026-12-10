package com.shadowforge.model.entities;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.shadowforge.model.ai.AggressiveAI;
import com.shadowforge.model.ai.RandomVibeAI;
import com.shadowforge.model.ai.SaboteurAI;
import com.shadowforge.model.battle.Skill;
import com.shadowforge.model.battle.TechType;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

/** Tests de la fabrique : le joueur, chaque ennemi et les identifiants inconnus. */
class EntityFactoryTest {

    @Test
    void thereShouldBeOneStarterPerMainType() {
        Set<TechType> types = EnumSet.noneOf(TechType.class);

        for (String id : EntityFactory.STARTER_IDS) {
            EpiMon starter = EntityFactory.createStarter(id);

            assertEquals(1, starter.getLevel());
            assertEquals(3, starter.getSkills().size());
            types.add(starter.getType());
        }

        assertEquals(EnumSet.of(TechType.BACKEND, TechType.FRONTEND, TechType.GIT_NETWORK), types);
    }

    @Test
    void startersShouldHaveTheirOwnNames() {
        assertEquals("Javabot", EntityFactory.createStarter(EntityFactory.JAVABOT).getName());
        assertEquals("Pixelle", EntityFactory.createStarter(EntityFactory.PIXELLE).getName());
        assertEquals("Gitou", EntityFactory.createStarter(EntityFactory.GITOU).getName());
    }

    @Test
    void everyStarterShouldHaveASkillOfItsOwnType() {
        for (String id : EntityFactory.STARTER_IDS) {
            EpiMon starter = EntityFactory.createStarter(id);
            boolean found = false;
            for (Skill skill : starter.getSkills()) {
                found = found || skill.getType() == starter.getType();
            }
            assertTrue(found, id);
        }
    }

    @Test
    void everyStarterShouldHaveOneNeutralSkill() {
        for (String id : EntityFactory.STARTER_IDS) {
            int neutral = 0;
            for (Skill skill : EntityFactory.createStarter(id).getSkills()) {
                if (skill.getType() == TechType.VIBE_CODE) {
                    neutral++;
                }
            }
            assertEquals(1, neutral, id);
        }
    }

    @Test
    void startersShouldFormATriangle() {
        EpiMon javabot = EntityFactory.createStarter(EntityFactory.JAVABOT);
        EpiMon pixelle = EntityFactory.createStarter(EntityFactory.PIXELLE);
        EpiMon gitou = EntityFactory.createStarter(EntityFactory.GITOU);

        // Comme feu / eau / plante : chacun bat le suivant.
        assertTrue(javabot.getType().isStrongAgainst(pixelle.getType()));
        assertTrue(pixelle.getType().isStrongAgainst(gitou.getType()));
        assertTrue(gitou.getType().isStrongAgainst(javabot.getType()));
    }

    @Test
    void startersShouldHaveDifferentProfiles() {
        EpiMon javabot = EntityFactory.createStarter(EntityFactory.JAVABOT);
        EpiMon pixelle = EntityFactory.createStarter(EntityFactory.PIXELLE);
        EpiMon gitou = EntityFactory.createStarter(EntityFactory.GITOU);

        // Javabot : le plus résistant, mais le plus lent.
        assertTrue(javabot.getMaxHp() > gitou.getMaxHp());
        assertTrue(javabot.getDefense() > gitou.getDefense());
        assertTrue(javabot.getSpeed() < gitou.getSpeed());

        // Pixelle : la plus rapide et la plus forte, mais la plus fragile.
        assertTrue(pixelle.getSpeed() > gitou.getSpeed());
        assertTrue(pixelle.getAttack() > gitou.getAttack());
        assertTrue(pixelle.getMaxHp() < gitou.getMaxHp());
        assertTrue(pixelle.getDefense() < gitou.getDefense());
    }

    @Test
    void unknownStarterShouldBeRejected() {
        assertThrows(IllegalArgumentException.class, () -> EntityFactory.createStarter("pikachu"));
        assertThrows(IllegalArgumentException.class, () -> EntityFactory.createStarter(null));
    }

    @Test
    void enemyShouldBeCreatedAtTheRequestedLevel() {
        Enemy levelOne = EntityFactory.createEnemy(EntityFactory.SEGFAULT, 1, 0, 0);
        Enemy levelFour = EntityFactory.createEnemy(EntityFactory.SEGFAULT, 4, 5, 6);

        assertEquals(1, levelOne.getLevel());
        assertEquals(4, levelFour.getLevel());
        assertEquals(levelOne.getMaxHp() + 3 * Fighter.HP_PER_LEVEL, levelFour.getMaxHp());
        assertEquals(levelFour.getMaxHp(), levelFour.getHp());
        assertEquals(levelOne.getAttack() + 3 * Fighter.ATTACK_PER_LEVEL, levelFour.getAttack());
        assertEquals(levelOne.getDefense() + 3 * Fighter.DEFENSE_PER_LEVEL, levelFour.getDefense());
        assertEquals(5f, levelFour.getX());
    }

    @Test
    void enemyLevelShouldBeAtLeastOne() {
        assertThrows(IllegalArgumentException.class, () -> EntityFactory.createEnemy(EntityFactory.SEGFAULT, 0, 0, 0));
    }

    @Test
    void segfaultShouldBeAnAggressiveBackendBug() {
        Enemy enemy = EntityFactory.createEnemy(EntityFactory.SEGFAULT, 5, 6);

        assertInstanceOf(WildBug.class, enemy);
        assertEquals("Segfault", enemy.getName());
        assertEquals(TechType.BACKEND, enemy.getType());
        assertInstanceOf(AggressiveAI.class, enemy.getAIStrategy());
        assertEquals(5f, enemy.getX());
        assertEquals(6f, enemy.getY());
    }

    @Test
    void memoryLeakShouldBeSlowAndTough() {
        Enemy enemy = EntityFactory.createEnemy(EntityFactory.MEMORY_LEAK, 0, 0);

        Enemy segfault = EntityFactory.createEnemy(EntityFactory.SEGFAULT, 0, 0);

        assertEquals("Memory Leak", enemy.getName());
        assertTrue(enemy.getMaxHp() > segfault.getMaxHp());
        assertTrue(enemy.getSpeed() < segfault.getSpeed());
    }

    @Test
    void port8080ShouldBeASaboteurNetworkBug() {
        Enemy enemy = EntityFactory.createEnemy(EntityFactory.PORT_8080, 0, 0);

        assertEquals(TechType.GIT_NETWORK, enemy.getType());
        assertInstanceOf(SaboteurAI.class, enemy.getAIStrategy());
    }

    @Test
    void brokenCssShouldBeAFrontendBug() {
        Enemy enemy = EntityFactory.createEnemy(EntityFactory.BROKEN_CSS, 0, 0);

        assertEquals("CSS Cassé", enemy.getName());
        assertEquals(TechType.FRONTEND, enemy.getType());
    }

    @Test
    void vibeCoderShouldPlayRandomly() {
        Enemy enemy = EntityFactory.createEnemy(EntityFactory.VIBE_CODER, 0, 0);

        assertEquals(TechType.VIBE_CODE, enemy.getType());
        assertInstanceOf(RandomVibeAI.class, enemy.getAIStrategy());
    }

    @Test
    void newBugsShouldHaveTheirOwnTypeAndStrategy() {
        Enemy error404 = EntityFactory.createEnemy(EntityFactory.ERROR_404, 0, 0);
        Enemy error500 = EntityFactory.createEnemy(EntityFactory.ERROR_500, 0, 0);
        Enemy loop = EntityFactory.createEnemy(EntityFactory.INFINITE_LOOP, 0, 0);
        Enemy ddos = EntityFactory.createEnemy(EntityFactory.DDOS, 0, 0);
        Enemy heisenbug = EntityFactory.createEnemy(EntityFactory.HEISENBUG, 0, 0);
        Enemy kernelPanic = EntityFactory.createEnemy(EntityFactory.KERNEL_PANIC, 0, 0);

        assertEquals(TechType.FRONTEND, error404.getType());
        assertEquals(TechType.GIT_NETWORK, error500.getType());
        assertEquals(TechType.VIBE_CODE, loop.getType());
        assertEquals(TechType.GIT_NETWORK, ddos.getType());
        assertEquals(TechType.FRONTEND, heisenbug.getType());
        assertEquals(TechType.BACKEND, kernelPanic.getType());
        assertInstanceOf(SaboteurAI.class, ddos.getAIStrategy());
        assertInstanceOf(AggressiveAI.class, kernelPanic.getAIStrategy());
        assertInstanceOf(RandomVibeAI.class, heisenbug.getAIStrategy());
    }

    @Test
    void everyWildEpiMonShouldBeAUniqueCapturableBug() {
        Set<String> names = new HashSet<>();

        for (String id : EntityFactory.WILD_IDS) {
            Enemy enemy = EntityFactory.createEnemy(id, 0, 0);

            assertInstanceOf(WildBug.class, enemy);
            assertFalse(enemy.isBoss(), id);
            assertTrue(enemy.getSkills().size() >= 2, id);
            assertTrue(names.add(enemy.getName()), id);
        }

        assertEquals(11, EntityFactory.WILD_IDS.size());
        assertFalse(EntityFactory.WILD_IDS.contains(EntityFactory.PEDAGO));
    }

    @Test
    void bossShouldHaveASuperEffectiveSkillAgainstEveryStarter() {
        Enemy boss = EntityFactory.createEnemy(EntityFactory.PEDAGO, 0, 0);

        for (String id : EntityFactory.STARTER_IDS) {
            EpiMon starter = EntityFactory.createStarter(id);
            boolean found = false;
            for (Skill skill : boss.getSkills()) {
                found = found || skill.getType().isStrongAgainst(starter.getType());
            }
            assertTrue(found, id);
        }
    }

    @Test
    void bossStrongestSkillShouldBeItsSignatureMove() {
        Enemy boss = EntityFactory.createEnemy(EntityFactory.PEDAGO, 0, 0);
        Skill strongest = boss.getSkills().get(0);

        for (Skill skill : boss.getSkills()) {
            if (skill.getPower() > strongest.getPower()) {
                strongest = skill;
            }
        }

        assertEquals("De ouf", strongest.getName());
        // Type neutre : aussi dangereux pour les trois EpiMons de départ.
        assertEquals(TechType.VIBE_CODE, strongest.getType());
    }

    @Test
    void pedagoShouldBeTheOnlyBoss() {
        Enemy boss = EntityFactory.createEnemy(EntityFactory.PEDAGO, 0, 0);
        Enemy bug = EntityFactory.createEnemy(EntityFactory.SEGFAULT, 0, 0);

        assertInstanceOf(PedagoBoss.class, boss);
        assertEquals("Le Pédago de ouf", boss.getName());
        assertTrue(boss.isBoss());
        assertFalse(bug.isBoss());
    }

    @Test
    void pedagoShouldBeTheStrongestEnemy() {
        Enemy boss = EntityFactory.createEnemy(EntityFactory.PEDAGO, 0, 0);
        Enemy bug = EntityFactory.createEnemy(EntityFactory.MEMORY_LEAK, 0, 0);

        assertTrue(boss.getMaxHp() > bug.getMaxHp());
        assertTrue(boss.getXpReward() > bug.getXpReward());
    }

    @Test
    void unknownEnemyShouldBeRejected() {
        assertThrows(IllegalArgumentException.class, () -> EntityFactory.createEnemy("dragon", 0, 0));
        assertThrows(IllegalArgumentException.class, () -> EntityFactory.createEnemy(null, 0, 0));
    }
}
