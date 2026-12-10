
package com.shadowforge.model.battle;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SkillTest {

    // TEST 1 : Vérifie la création d'une compétence.
    @Test
    void shouldCreateSkillWithValidValues() {

        Skill skill = new Skill(
                "Git Strike", 50, 90, TechType.BACKEND
        );

        assertEquals("Git Strike", skill.getName());
        assertEquals(50, skill.getPower());
        assertEquals(90, skill.getAccuracy());
        assertEquals(TechType.BACKEND, skill.getType());
    }

    // TEST 2 : Vérifie la suppression des espaces autour du nom.
    @Test
    void shouldTrimSkillName() {

        Skill skill = new Skill(
                "  Git Strike  ", 50, 90, TechType.BACKEND
        );

        assertEquals("Git Strike", skill.getName());
    }

    // TEST 3 : Vérifie le refus d'un nom null.
    @Test
    void shouldRejectNullName() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new Skill(null, 50, 90, TechType.BACKEND)
        );
    }

    // TEST 4 : Vérifie le refus d'un nom vide ou composé d'espaces.
    @Test
    void shouldRejectBlankName() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new Skill("   ", 50, 90, TechType.BACKEND)
        );
    }

    // TEST 5 : Vérifie le refus d'une puissance négative.
    @Test
    void shouldRejectNegativePower() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new Skill("Git Strike", -10, 90, TechType.BACKEND)
        );
    }

    // TEST 6 : Vérifie les limites de précision.
    @Test
    void shouldRejectInvalidAccuracy() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new Skill("Git Strike", 50, -1, TechType.BACKEND)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new Skill("Git Strike", 50, 101, TechType.BACKEND)
        );
    }

    // TEST 7 : Vérifie le refus d'un type null.
    @Test
    void shouldRejectNullType() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new Skill("Git Strike", 50, 90, null)
        );
    }

    // TEST 8 : Vérifie que les limites de précision sont acceptées.
    @Test
    void shouldAcceptAccuracyBoundaries() {

        Skill skillWithZeroAccuracy = new Skill(
                "Weak Strike", 10, 0, TechType.BACKEND
        );

        Skill skillWithPerfectAccuracy = new Skill(
                "Perfect Strike", 50, 100, TechType.FRONTEND
        );

        assertEquals(0, skillWithZeroAccuracy.getAccuracy());
        assertEquals(100, skillWithPerfectAccuracy.getAccuracy());
    }
}
