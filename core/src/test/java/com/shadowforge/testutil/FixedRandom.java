package com.shadowforge.testutil;

import java.util.Random;

/**
 * Générateur « aléatoire » scénarisé pour les tests : il rend les valeurs
 * fournies dans l'ordre, puis une valeur par défaut.
 */
public class FixedRandom extends Random {

    private static final long serialVersionUID = 1L;

    private final int defaultValue;
    private final int[] values;
    private int index;

    /**
     * @param defaultValue valeur rendue une fois le scénario épuisé
     * @param values       valeurs rendues dans l'ordre par {@link #nextInt(int)}
     */
    public FixedRandom(int defaultValue, int... values) {
        this.defaultValue = defaultValue;
        this.values = values.clone();
    }

    @Override
    public int nextInt(int bound) {
        int value = index < values.length ? values[index++] : defaultValue;

        return Math.floorMod(value, bound);
    }
}
