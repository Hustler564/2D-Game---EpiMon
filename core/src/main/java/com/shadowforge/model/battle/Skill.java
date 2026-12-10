
package com.shadowforge.model.battle;

/**
 * Compétence utilisée en combat : un nom, une puissance, une précision et un type.
 * Une compétence ne change plus après sa création.
 */
public class Skill {

    // Nom de la compétence.
    private final String name;

    // Puissance de base de la compétence.
    private final int power;

    // Précision de la compétence, exprimée entre 0 et 100.
    private final int accuracy;

    // Type technologique utilisé pour calculer les avantages.
    private final TechType type;

    /**
     * Constructeur : initialise les caractéristiques de la compétence.
     *
     * @param name     nom de la compétence, non vide
     * @param power    puissance de base, positive ou nulle
     * @param accuracy précision, entre 0 et 100
     * @param type     type technologique, non {@code null}
     * @throws IllegalArgumentException si un paramètre est invalide
     */
    public Skill(String name, int power, int accuracy, TechType type) {

        // Vérifie que le nom est valide.
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Skill name cannot be null or blank."
            );
        }

        // Vérifie que la puissance n'est pas négative.
        if (power < 0) {
            throw new IllegalArgumentException(
                    "Skill power cannot be negative."
            );
        }

        // Vérifie que la précision est comprise entre 0 et 100.
        if (accuracy < 0 || accuracy > 100) {
            throw new IllegalArgumentException(
                    "Skill accuracy must be between 0 and 100."
            );
        }

        // Vérifie que le type technologique existe.
        if (type == null) {
            throw new IllegalArgumentException(
                    "Skill type cannot be null."
            );
        }

        // Initialise les attributs de la compétence.
        this.name = name.strip();
        this.power = power;
        this.accuracy = accuracy;
        this.type = type;
    }

    /** @return le nom de la compétence */
    public String getName() {
        return name;
    }

    /** @return la puissance de la compétence */
    public int getPower() {
        return power;
    }

    /** @return la précision de la compétence, entre 0 et 100 */
    public int getAccuracy() {
        return accuracy;
    }

    /** @return le type technologique de la compétence */
    public TechType getType() {
        return type;
    }
}
