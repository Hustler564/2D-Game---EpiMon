package com.shadowforge.model.items;

import com.shadowforge.model.entities.Fighter;

/** Objet qui rend des points de vie (café, super café). */
public class HealingItem extends Item {

    private final int healAmount;

    /**
     * @param id          identifiant de l'objet
     * @param name        nom affiché
     * @param description description affichée dans le sac
     * @param healAmount  points de vie rendus, strictement positifs
     * @throws IllegalArgumentException si le soin n'est pas positif
     */
    public HealingItem(String id, String name, String description, int healAmount) {
        super(id, name, description);

        if (healAmount <= 0) {
            throw new IllegalArgumentException("Heal amount must be positive.");
        }
        this.healAmount = healAmount;
    }

    /** @return les points de vie rendus par l'objet */
    public int getHealAmount() {
        return healAmount;
    }

    /** Un soin ne sert à rien si la cible est K.O. ou a déjà tous ses points de vie. */
    @Override
    public boolean canUse(Fighter target) {
        return target.isAlive() && target.getHp() < target.getMaxHp();
    }

    @Override
    public String use(Fighter target) {
        int before = target.getHp();
        target.heal(healAmount);

        return target.getName() + " boit un " + getName() + " et récupère "
                + (target.getHp() - before) + " PV.";
    }
}
