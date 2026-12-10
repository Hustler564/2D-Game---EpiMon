
package com.shadowforge.application.exploration;

import com.shadowforge.model.entities.Player;

/**
 * Déplace le joueur à vitesse constante en respectant les obstacles.
 *
 * <p>Couche application : reçoit une direction, pas des touches, ce qui la rend testable.</p>
 */
public class PlayerMovementController {
    //Speed Player
    private static final float MOVEMENT_SPEED = 200.0f;

    private final Player player;
    private final CollisionService collisionService;

    /** @param player le joueur à déplacer */
    public PlayerMovementController(Player player) {
        this(player, new CollisionService());
    }

    /**
     * @param player           le joueur à déplacer
     * @param collisionService les obstacles à respecter
     */
    public PlayerMovementController(Player player, CollisionService collisionService) {
        if (player == null || collisionService == null) {
            throw new IllegalArgumentException(
                "Player and CollisionService cannot be null."
            );
        }

        this.player = player;
        this.collisionService = collisionService;
    }

    /**
     * Déplace le joueur ; en diagonale la vitesse reste la même, et le joueur glisse le long des murs.
     *
     * @param horizontal -1 (gauche), 0 ou 1 (droite)
     * @param vertical   -1 (bas), 0 ou 1 (haut)
     * @param deltaTime  temps écoulé depuis la dernière image, en secondes
     */
    public void move(float horizontal, float vertical, float deltaTime) {
        if (deltaTime < 0 || !Float.isFinite(deltaTime)) {
            throw new IllegalArgumentException(
                "Delta time must be finite and non-negative."
            );
        }

        if (!Float.isFinite(horizontal) || !Float.isFinite(vertical)) {
            throw new IllegalArgumentException(
                "Movement directions must be finite."
            );
        }

        float directionX = Math.max(-1.0f, Math.min(1.0f, horizontal));
        float directionY = Math.max(-1.0f, Math.min(1.0f, vertical));

        float length = (float) Math.sqrt(
            directionX * directionX + directionY * directionY
        );

        if (length > 0) {
            directionX /= length;
            directionY /= length;
        }

        float distance = MOVEMENT_SPEED * deltaTime;

        float movementX = directionX * distance;
        float movementY = directionY * distance;

        float currentX = player.getX();
        float currentY = player.getY();

        float targetX = currentX + movementX;
        float targetY = currentY + movementY;

        if (collisionService.canMoveTo(player, targetX, targetY)) {
            player.setPosition(targetX, targetY);
            return;
        }

        if (movementX != 0 &&
            collisionService.canMoveTo(player, targetX, currentY)) {
            player.setPosition(targetX, currentY);
        }

        if (movementY != 0 &&
            collisionService.canMoveTo(player, player.getX(), targetY)) {
            player.setPosition(player.getX(), targetY);
        }
    }

    /** @return la vitesse de déplacement, en pixels par seconde */
    public float getMovementSpeed() {
        return MOVEMENT_SPEED;
    }
}
