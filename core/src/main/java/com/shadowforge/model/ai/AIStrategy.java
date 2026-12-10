package com.shadowforge.model.ai;

import com.shadowforge.model.battle.Skill;
import com.shadowforge.model.entities.Enemy;
import com.shadowforge.model.entities.Fighter;

/**
 * Façon dont un ennemi choisit sa compétence à chaque tour (pattern Strategy).
 */
public interface AIStrategy {

    /**
     * Choisit la compétence que l'ennemi va utiliser.
     *
     * @param self   l'ennemi qui joue, avec au moins une compétence
     * @param target le combattant visé
     * @return une compétence connue de l'ennemi
     */
    Skill selectSkill(Enemy self, Fighter target);
}
