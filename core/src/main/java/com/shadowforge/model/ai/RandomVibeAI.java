package com.shadowforge.model.ai;

import com.shadowforge.model.battle.Skill;
import com.shadowforge.model.entities.Enemy;
import com.shadowforge.model.entities.Fighter;

import java.util.List;
import java.util.Random;

/**
 * Stratégie imprévisible : une compétence tirée au hasard à chaque tour.
 */
public class RandomVibeAI implements AIStrategy {

    private final Random random;

    /** Crée une stratégie avec un générateur aléatoire standard. */
    public RandomVibeAI() {
        this(new Random());
    }

    /**
     * Crée une stratégie avec un générateur fourni, utile pour des tests
     * reproductibles.
     *
     * @param random générateur aléatoire, non nul
     * @throws IllegalArgumentException si le générateur est nul
     */
    public RandomVibeAI(Random random) {
        if (random == null) {
            throw new IllegalArgumentException("Random cannot be null.");
        }

        this.random = random;
    }

    @Override
    public Skill selectSkill(Enemy self, Fighter target) {
        List<Skill> skills = self.getSkills();

        return skills.get(random.nextInt(skills.size()));
    }
}
