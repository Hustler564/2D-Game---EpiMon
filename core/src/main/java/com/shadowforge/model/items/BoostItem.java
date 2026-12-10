package com.shadowforge.model.items;

import com.shadowforge.model.entities.Fighter;

/** Objet qui augmente définitivement l'attaque ou la défense (clé USB, câble RJ45). */
public class BoostItem extends Item {

    private final int attackBonus;
    private final int defenseBonus;

    /**
     * @param id           identifiant de l'objet
     * @param name         nom affiché
     * @param description  description affichée dans le sac
     * @param attackBonus  attaque gagnée, positive ou nulle
     * @param defenseBonus défense gagnée, positive ou nulle
     * @throws IllegalArgumentException si un bonus est négatif ou si les deux sont nuls
     */
    public BoostItem(String id, String name, String description, int attackBonus, int defenseBonus) {
        super(id, name, description);

        if (attackBonus < 0 || defenseBonus < 0 || attackBonus + defenseBonus == 0) {
            throw new IllegalArgumentException("A boost item needs a positive bonus.");
        }
        this.attackBonus = attackBonus;
        this.defenseBonus = defenseBonus;
    }

    /** @return l'attaque gagnée */
    public int getAttackBonus() {
        return attackBonus;
    }

    /** @return la défense gagnée */
    public int getDefenseBonus() {
        return defenseBonus;
    }

    /** Un bonus est toujours utile tant que la cible est debout. */
    @Override
    public boolean canUse(Fighter target) {
        return target.isAlive();
    }

    @Override
    public String use(Fighter target) {
        target.changeAttack(attackBonus);
        target.changeDefense(defenseBonus);

        StringBuilder text = new StringBuilder(target.getName() + " utilise " + getName() + " :");
        if (attackBonus > 0) {
            text.append(" attaque +").append(attackBonus);
        }
        if (defenseBonus > 0) {
            text.append(" défense +").append(defenseBonus);
        }
        return text.append(".").toString();
    }
}
