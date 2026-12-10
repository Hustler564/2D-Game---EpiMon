package com.shadowforge.application.exploration;

import com.shadowforge.model.entities.Entity;
import com.shadowforge.model.entities.Player;

import java.util.ArrayList;
import java.util.List;

/**
 * Connaît les obstacles de la carte courante et dit si le joueur peut se placer à un endroit.
 *
 * <p>Service de la couche application : pur Java, donc testable sans LibGDX.</p>
 */
public class CollisionService {

    private final List<Entity> obstacles = new ArrayList<>();

    /**
     * Ajoute un obstacle infranchissable.
     *
     * @param obstacle l'obstacle à ajouter
     */
    public void addObstacle(Entity obstacle) {
        if (obstacle == null) {
            throw new IllegalArgumentException("Obstacle cannot be null.");
        }

        obstacles.add(obstacle);
    }

    /**
     * Retire un obstacle.
     *
     * @param obstacle l'obstacle à retirer
     */
    public void removeObstacle(Entity obstacle) {
        obstacles.remove(obstacle);
    }

    /**
     * @param player  le joueur
     * @param targetX position horizontale visée
     * @param targetY position verticale visée
     * @return vrai si le joueur, placé là, ne touche aucun obstacle
     */
    public boolean canMoveTo(Player player, float targetX, float targetY) {
        if (player == null) {
            throw new IllegalArgumentException("Player cannot be null.");
        }

        if (!Float.isFinite(targetX) || !Float.isFinite(targetY)) {
            throw new IllegalArgumentException("Target position must be finite.");
        }

        Entity proposedPosition = new CollisionBox(
            targetX,
            targetY,
            player.getWidth(),
            player.getHeight()
        );

        for (Entity obstacle : obstacles) {
            if (proposedPosition.collidesWith(obstacle)) {
                return false;
            }
        }

        return true;
    }

    /** @return les obstacles connus */
    public List<Entity> getObstacles() {
        return List.copyOf(obstacles);
    }

    private static class CollisionBox extends Entity {

        public CollisionBox(float x, float y, int width, int height) {
            super(x, y, width, height);
        }
    }
}
