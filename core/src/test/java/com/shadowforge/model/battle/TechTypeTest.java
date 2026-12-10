package com.shadowforge.model.battle;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TechTypeTest {

    // TEST 1 : Vérifier les avantages du triangle Backend > Frontend > Git/Réseau > Backend
    @Test
    void shouldReturnSuperEffectiveMultiplier() {

        assertEquals(2.0,
                TechType.BACKEND.getMultiplierAgainst(TechType.FRONTEND));

        assertEquals(2.0,
                TechType.FRONTEND.getMultiplierAgainst(TechType.GIT_NETWORK));

        assertEquals(2.0,
                TechType.GIT_NETWORK.getMultiplierAgainst(TechType.BACKEND));
    }

    // TEST 2 : Vérifier les désavantages du triangle
    @Test
    void shouldReturnNotVeryEffectiveMultiplier() {

        assertEquals(0.5,
                TechType.BACKEND.getMultiplierAgainst(TechType.GIT_NETWORK));

        assertEquals(0.5,
                TechType.FRONTEND.getMultiplierAgainst(TechType.BACKEND));

        assertEquals(0.5,
                TechType.GIT_NETWORK.getMultiplierAgainst(TechType.FRONTEND));
    }

    // TEST 3 : Vérifier les multiplicateurs neutres (même type, ou type Vibe Code)
    @Test
    void shouldReturnNeutralMultiplier() {

        assertEquals(1.0,
                TechType.BACKEND.getMultiplierAgainst(TechType.BACKEND));

        assertEquals(1.0,
                TechType.VIBE_CODE.getMultiplierAgainst(TechType.VIBE_CODE));

        for (TechType type : TechType.values()) {
            assertEquals(1.0, TechType.VIBE_CODE.getMultiplierAgainst(type));
            assertEquals(1.0, type.getMultiplierAgainst(TechType.VIBE_CODE));
        }
    }

    // TEST 4 : Vérifier la méthode isStrongAgainst()
    @Test
    void shouldIdentifyStrongTypes() {

        assertTrue(TechType.BACKEND.isStrongAgainst(TechType.FRONTEND));

        assertFalse(TechType.BACKEND.isStrongAgainst(TechType.GIT_NETWORK));
    }

    // TEST 5 : Vérifier la méthode isWeakAgainst()
    @Test
    void shouldIdentifyWeakTypes() {

        assertTrue(TechType.BACKEND.isWeakAgainst(TechType.GIT_NETWORK));

        assertFalse(TechType.BACKEND.isWeakAgainst(TechType.FRONTEND));
    }

    // TEST 6 : Vérifier les valeurs null
    @Test
    void shouldRejectNullOpponentType() {

        assertThrows(IllegalArgumentException.class,
                () -> TechType.BACKEND.getMultiplierAgainst(null));

        assertThrows(IllegalArgumentException.class,
                () -> TechType.BACKEND.isStrongAgainst(null));

        assertThrows(IllegalArgumentException.class,
                () -> TechType.BACKEND.isWeakAgainst(null));
    }

    // TEST 7 : Chaque type du triangle bat un seul type et perd contre un seul type
    @Test
    void eachMainTypeShouldBeatOneTypeAndLoseToOne() {

        TechType[] triangle = {TechType.BACKEND, TechType.FRONTEND, TechType.GIT_NETWORK};

        for (TechType type : triangle) {
            int strong = 0;
            int weak = 0;

            for (TechType other : TechType.values()) {
                if (type.isStrongAgainst(other)) {
                    strong++;
                }
                if (type.isWeakAgainst(other)) {
                    weak++;
                }
            }

            assertEquals(1, strong);
            assertEquals(1, weak);
        }
    }
}
