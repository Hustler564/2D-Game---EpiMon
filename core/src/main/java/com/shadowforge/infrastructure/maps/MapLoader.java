
package com.shadowforge.infrastructure.maps;

import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;

/** Charge les cartes Tiled ({@code .tmx}) et libère la précédente à chaque changement. */
public class MapLoader {

    private final TmxMapLoader tiledLoader;
    private TiledMap currentMap;

    /** Crée le chargeur de cartes. */
    public MapLoader() {
        this.tiledLoader = new TmxMapLoader();
        this.currentMap = null;
    }

    /**
     * @param mapPath chemin de la carte dans {@code assets}
     * @return la carte chargée
     * @throws IllegalArgumentException si le chemin est vide
     */
    public TiledMap load(String mapPath) {
        validateMapPath(mapPath);

        TiledMap newMap = tiledLoader.load(mapPath);

        if (currentMap != null) {
            currentMap.dispose();
        }

        currentMap = newMap;

        return currentMap;
    }

    /** @return la dernière carte chargée, ou {@code null} */
    public TiledMap getCurrentMap() {
        return currentMap;
    }

    /** Libère la carte courante. */
    public void dispose() {
        if (currentMap != null) {
            currentMap.dispose();
            currentMap = null;
        }
    }

    private void validateMapPath(String mapPath) {
        if (mapPath == null || mapPath.isBlank()) {
            throw new IllegalArgumentException(
                "Map path cannot be empty."
            );
        }

        if (!mapPath.endsWith(".tmx")) {
            throw new IllegalArgumentException(
                "Map file must have a .tmx extension."
            );
        }
    }
}
