package com.shadowforge.infrastructure.maps;

import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.math.Rectangle;

import com.shadowforge.application.exploration.CollisionService;
import com.shadowforge.model.entities.Entity;

/** Lit le calque « Collision » d'une carte Tiled et en fait des obstacles pour le {@link CollisionService}. */
public class MapCollisionLoader {

    private static final String COLLISION_LAYER_NAME = "Collision";

    /**
     * Ajoute au service un obstacle par rectangle du calque de collision.
     *
     * @param map              la carte chargée
     * @param collisionService le service à remplir
     */
    public void loadCollisions(
        TiledMap map,
        CollisionService collisionService
    ) {
        if (map == null || collisionService == null) {
            throw new IllegalArgumentException(
                "Map and CollisionService cannot be null."
            );
        }

        MapLayer collisionLayer = map.getLayers().get(
            COLLISION_LAYER_NAME
        );

        if (collisionLayer == null) {
            throw new IllegalArgumentException(
                "Collision layer not found in map."
            );
        }

        for (MapObject object : collisionLayer.getObjects()) {

            if (!(object instanceof RectangleMapObject)) {
                continue;
            }

            Rectangle rectangle =
                ((RectangleMapObject) object).getRectangle();

            Entity obstacle = new CollisionObstacle(
                rectangle.getX(),
                rectangle.getY(),
                Math.max(1, (int) Math.ceil(rectangle.getWidth())),
                Math.max(1, (int) Math.ceil(rectangle.getHeight()))
            );

            collisionService.addObstacle(obstacle);
        }
    }

    private static class CollisionObstacle extends Entity {

        public CollisionObstacle(
            float x,
            float y,
            int width,
            int height
        ) {
            super(x, y, width, height);
        }
    }
}