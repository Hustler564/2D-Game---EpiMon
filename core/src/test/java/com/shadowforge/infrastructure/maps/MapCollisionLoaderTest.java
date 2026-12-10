
package com.shadowforge.infrastructure.maps;

import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;

import com.shadowforge.application.exploration.CollisionService;
import com.shadowforge.model.entities.Entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MapCollisionLoaderTest {

    private final MapCollisionLoader loader = new MapCollisionLoader();

    private TiledMap createTestMap() {
        TiledMap map = new TiledMap();

        map.getProperties().put("height", 32);
        map.getProperties().put("tileheight", 32);

        MapLayer collisionLayer = new MapLayer();
        collisionLayer.setName("Collision");

        map.getLayers().add(collisionLayer);

        return map;
    }

    @Test
    void shouldRejectNullMap() {
        CollisionService collisionService = new CollisionService();

        assertThrows(
            IllegalArgumentException.class,
            () -> loader.loadCollisions(null, collisionService)
        );
    }

    @Test
    void shouldRejectNullCollisionService() {
        TiledMap map = createTestMap();

        try {
            assertThrows(
                IllegalArgumentException.class,
                () -> loader.loadCollisions(map, null)
            );
        } finally {
            map.dispose();
        }
    }

    @Test
    void shouldRejectMapWithoutCollisionLayer() {
        TiledMap map = new TiledMap();
        CollisionService collisionService = new CollisionService();

        try {
            assertThrows(
                IllegalArgumentException.class,
                () -> loader.loadCollisions(map, collisionService)
            );
        } finally {
            map.dispose();
        }
    }

    @Test
    void shouldLoadRectangleAsObstacle() {
        TiledMap map = createTestMap();
        CollisionService collisionService = new CollisionService();

        MapLayer collisionLayer = map.getLayers().get("Collision");

        collisionLayer.getObjects().add(
            new RectangleMapObject(100, 100, 64, 32)
        );

        try {
            loader.loadCollisions(map, collisionService);

            assertEquals(1, collisionService.getObstacles().size());

            Entity obstacle = collisionService.getObstacles().get(0);

            assertEquals(100f, obstacle.getX(), 0.001f);
            assertEquals(100f, obstacle.getY());
            assertEquals(64, obstacle.getWidth());
            assertEquals(32, obstacle.getHeight());

        } finally {
            map.dispose();
        }
    }

    @Test
    void shouldLoadMultipleRectanglesAsObstacles() {
        TiledMap map = createTestMap();
        CollisionService collisionService = new CollisionService();

        MapLayer collisionLayer = map.getLayers().get("Collision");

        collisionLayer.getObjects().add(
            new RectangleMapObject(100, 100, 64, 32)
        );

        collisionLayer.getObjects().add(
            new RectangleMapObject(300, 200, 32, 64)
        );

        try {
            loader.loadCollisions(map, collisionService);

            assertEquals(2, collisionService.getObstacles().size());

        } finally {
            map.dispose();
        }
    }

    @Test
    void shouldIgnoreNonRectangleObjects() {
        TiledMap map = createTestMap();
        CollisionService collisionService = new CollisionService();

        MapLayer collisionLayer = map.getLayers().get("Collision");

        collisionLayer.getObjects().add(new MapObject());

        try {
            loader.loadCollisions(map, collisionService);

            assertTrue(collisionService.getObstacles().isEmpty());

        } finally {
            map.dispose();
        }
    }
}
