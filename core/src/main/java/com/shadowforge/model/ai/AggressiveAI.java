package com.shadowforge.model.ai;

import com.shadowforge.model.battle.Skill;
import com.shadowforge.model.entities.Enemy;
import com.shadowforge.model.entities.Fighter;

/**
 * Stratégie agressive : toujours la compétence la plus puissante.
 * En cas d'égalité, la première apprise est gardée.
 */
public class AggressiveAI implements AIStrategy {

    @Override
    public Skill selectSkill(Enemy self, Fighter target) {
        Skill best = self.getSkill(0);

        for (Skill skill : self.getSkills()) {
            if (skill.getPower() > best.getPower()) {
                best = skill;
            }
        }

        return best;
    }
}
