package com.shadowforge.model.items;

import com.shadowforge.model.entities.Fighter;

/**
 * Objet que le joueur ramasse sur une carte et garde dans son inventaire.
 *
 * <p>Classe abstraite : chaque sorte d'objet ({@link HealingItem},
 * {@link BoostItem}) définit son propre effet dans {@link #use(Fighter)}.</p>
 */
public abstract class Item {

    private final String id;
    private final String name;
    private final String description;

    /**
     * @param id          identifiant utilisé dans les cartes et l'inventaire, non vide
     * @param name        nom affiché, non vide
     * @param description courte phrase affichée dans le sac
     * @throws IllegalArgumentException si un texte est vide
     */
    protected Item(String id, String name, String description) {
        if (id == null || id.isBlank() || name == null || name.isBlank()
                || description == null || description.isBlank()) {
            throw new IllegalArgumentException("Item id, name and description cannot be blank.");
        }

        this.id = id;
        this.name = name;
        this.description = description;
    }

    /** @return l'identifiant de l'objet */
    public String getId() {
        return id;
    }

    /** @return le nom affiché */
    public String getName() {
        return name;
    }

    /** @return la description affichée dans le sac */
    public String getDescription() {
        return description;
    }

    /**
     * Indique si l'objet servirait à quelque chose sur cette cible.
     *
     * @param target combattant qui recevrait l'effet
     * @return {@code true} si l'objet peut être utilisé
     */
    public abstract boolean canUse(Fighter target);

    /**
     * Applique l'effet de l'objet.
     *
     * @param target combattant qui reçoit l'effet
     * @return la phrase qui décrit ce qui s'est passé
     */
    public abstract String use(Fighter target);
}
