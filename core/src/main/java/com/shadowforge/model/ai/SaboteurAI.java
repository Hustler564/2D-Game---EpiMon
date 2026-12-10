package com.shadowforge.model.ai;

import com.shadowforge.model.battle.Skill;
import com.shadowforge.model.entities.Enemy;
import com.shadowforge.model.entities.Fighter;

/**
 * Stratégie du saboteur : il vise le point faible de la cible en choisissant
 * la compétence dont le type est le plus efficace contre elle. À efficacité
 * égale, il prend la plus puissante.
 */
public class SaboteurAI implements AIStrategy {

    @Override
    public Skill selectSkill(Enemy self, Fighter target) {
        Skill best = self.getSkill(0);
        double bestMultiplier = best.getType().getMultiplierAgainst(target.getType());

        for (Skill skill : self.getSkills()) {
            double multiplier = skill.getType().getMultiplierAgainst(target.getType());

            if (multiplier > bestMultiplier
                    || (multiplier == bestMultiplier && skill.getPower() > best.getPower())) {
                best = skill;
                bestMultiplier = multiplier;
            }
        }

        return best;
    }
}
