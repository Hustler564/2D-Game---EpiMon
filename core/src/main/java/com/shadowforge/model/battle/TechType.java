package com.shadowforge.model.battle;

/**
 * Type technique d'un EpiMon ou d'une compétence.
 *
 * <p>Trois types forment un triangle, comme feu / eau / plante dans Pokémon :
 * Backend bat Frontend, Frontend bat Git / Réseau, Git / Réseau bat Backend.
 * Le quatrième type, Vibe Code, est neutre.</p>
 */
public enum TechType {
    /** Fort contre Frontend, faible contre Git / Réseau. */
    BACKEND,
    /** Fort contre Git / Réseau, faible contre Backend. */
    FRONTEND,
    /** Fort contre Backend, faible contre Frontend. */
    GIT_NETWORK,
    /** Type neutre : ni fort ni faible contre les autres. */
    VIBE_CODE;

    /** Multiplicateur de dégâts contre un type faible. */
    public static final double SUPER_EFFECTIVE_MULTIPLIER = 2.0;
    /** Multiplicateur de dégâts contre un type résistant. */
    public static final double NOT_VERY_EFFECTIVE_MULTIPLIER = 0.5;
    /** Multiplicateur de dégâts sans avantage. */
    public static final double NEUTRAL_MULTIPLIER = 1.0;

    /**
     * Donne le multiplicateur de dégâts de ce type contre un autre.
     *
     * <p>Trois types forment un triangle, comme feu / eau / plante : Backend
     * bat Frontend, Frontend bat Git / Réseau, Git / Réseau bat Backend. Le
     * quatrième, Vibe Code, est neutre : il n'a ni avantage ni faiblesse.</p>
     *
     * @param opponentType type du combattant visé
     * @return 2.0 si ce type est fort, 0.5 s'il est faible, 1.0 sinon
     * @throws IllegalArgumentException si le type visé est {@code null}
     */
    public double getMultiplierAgainst(TechType opponentType) {
        if (opponentType == null) {
            throw new IllegalArgumentException("Opponent type cannot be null.");
        }

        if (beats(this, opponentType)) {
            return SUPER_EFFECTIVE_MULTIPLIER;
        }
        if (beats(opponentType, this)) {
            return NOT_VERY_EFFECTIVE_MULTIPLIER;
        }
        return NEUTRAL_MULTIPLIER;
    }

    /** @return {@code true} si le premier type bat le second dans le triangle */
    private static boolean beats(TechType attacker, TechType defender) {
        return (attacker == BACKEND && defender == FRONTEND)
                || (attacker == FRONTEND && defender == GIT_NETWORK)
                || (attacker == GIT_NETWORK && defender == BACKEND);
    }

    /**
     * @param opponentType type de la cible
     * @return vrai si ce type est super efficace contre la cible
     */
    public boolean isStrongAgainst(TechType opponentType) {
        return getMultiplierAgainst(opponentType) == SUPER_EFFECTIVE_MULTIPLIER;
    }

    /**
     * @param opponentType type de la cible
     * @return vrai si ce type est peu efficace contre la cible
     */
    public boolean isWeakAgainst(TechType opponentType) {
        return getMultiplierAgainst(opponentType) == NOT_VERY_EFFECTIVE_MULTIPLIER;
    }
}