package com.shadowforge.infrastructure.maps;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.math.Rectangle;
import com.shadowforge.model.entities.Enemy;
import com.shadowforge.model.entities.EntityFactory;
import com.shadowforge.model.map.Door;
import com.shadowforge.model.map.ItemPickup;
import com.shadowforge.model.map.Npc;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Lit le calque {@code Objects} d'une carte Tiled et crée les objets du jeu :
 * portes, ennemis, objets à ramasser et personnages.
 *
 * <p>Dans Tiled, chaque rectangle porte une propriété qui dit ce qu'il est :
 * {@code target} pour une porte, {@code enemy} (et {@code level}) pour un ennemi, {@code item}
 * pour un objet, {@code label} pour un personnage.</p>
 */
public class MapObjectLoader {

    private static final String OBJECT_LAYER_NAME = "Objects";

    /**
     * @param map carte chargée
     * @return les portes de la carte
     */
    public List<Door> loadDoors(TiledMap map) {
        List<Door> doors = new ArrayList<>();

        for (RectangleMapObject object : rectangles(map)) {
            String target = object.getProperties().get("target", String.class);
            if (target == null || target.isBlank() || isUnnamed(object)) {
                continue;
            }

            Rectangle rectangle = object.getRectangle();
            doors.add(new Door(
                    object.getName(),
                    rectangle.getX(),
                    rectangle.getY(),
                    size(rectangle.getWidth()),
                    size(rectangle.getHeight()),
                    target,
                    object.getProperties().get("spawn", String.class)
            ));
        }

        return doors;
    }

    /**
     * @param map carte chargée
     * @return les ennemis de la carte, rangés par nom d'objet Tiled
     */
    public Map<String, Enemy> loadEnemies(TiledMap map) {
        Map<String, Enemy> enemies = new LinkedHashMap<>();

        for (RectangleMapObject object : rectangles(map)) {
            String enemyType = object.getProperties().get("enemy", String.class);
            if (enemyType == null || isUnnamed(object)) {
                continue;
            }

            Rectangle rectangle = object.getRectangle();
            try {
                int level = object.getProperties().get("level", 1, Integer.class);
                enemies.put(object.getName(),
                        EntityFactory.createEnemy(enemyType, level, rectangle.getX(), rectangle.getY()));
            } catch (IllegalArgumentException exception) {
                Gdx.app.error("MapObjectLoader", "Unknown enemy in map: " + enemyType);
            }
        }

        return enemies;
    }

    /**
     * @param map carte chargée
     * @return les objets à ramasser de la carte
     */
    public List<ItemPickup> loadItems(TiledMap map) {
        List<ItemPickup> items = new ArrayList<>();

        for (RectangleMapObject object : rectangles(map)) {
            String itemId = object.getProperties().get("item", String.class);
            if (itemId == null || itemId.isBlank() || isUnnamed(object)) {
                continue;
            }

            Rectangle rectangle = object.getRectangle();
            items.add(new ItemPickup(
                    object.getName(),
                    itemId,
                    rectangle.getX(),
                    rectangle.getY(),
                    size(rectangle.getWidth()),
                    size(rectangle.getHeight())
            ));
        }

        return items;
    }

    /**
     * @param map carte chargée
     * @return les personnages de la carte
     */
    public List<Npc> loadNpcs(TiledMap map) {
        List<Npc> npcs = new ArrayList<>();

        for (RectangleMapObject object : rectangles(map)) {
            String label = object.getProperties().get("label", String.class);
            String dialogue = object.getProperties().get("dialogue", String.class);
            if (label == null || label.isBlank() || dialogue == null || dialogue.isBlank()) {
                continue;
            }

            boolean healer = "true".equals(String.valueOf(object.getProperties().get("heal")));
            Rectangle rectangle = object.getRectangle();
            npcs.add(new Npc(label, dialogue, healer, rectangle.getX(), rectangle.getY()));
        }

        return npcs;
    }

    private boolean isUnnamed(MapObject object) {
        return object.getName() == null || object.getName().isBlank();
    }

    private int size(float value) {
        return Math.max(1, (int) Math.ceil(value));
    }

    private List<RectangleMapObject> rectangles(TiledMap map) {
        if (map == null) {
            throw new IllegalArgumentException("Map cannot be null.");
        }

        List<RectangleMapObject> result = new ArrayList<>();
        MapLayer layer = map.getLayers().get(OBJECT_LAYER_NAME);
        if (layer == null) {
            return result;
        }

        for (MapObject object : layer.getObjects()) {
            if (object instanceof RectangleMapObject) {
                result.add((RectangleMapObject) object);
            }
        }
        return result;
    }
}
