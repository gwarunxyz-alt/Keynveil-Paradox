package kp.game.map;

import com.badlogic.gdx.maps.MapObjects;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;

public class MapManager {

    private TiledMap map;
    private OrthogonalTiledMapRenderer renderer;

    private MapObjects collisionObjects;
    private MapObjects interactionObjects;   // NEW

    public MapManager() {

        map = new TmxMapLoader().load("maps/Prologue1.tmx");

        renderer = new OrthogonalTiledMapRenderer(map);

        collisionObjects = map.getLayers()
            .get("Collision1")
            .getObjects();

        interactionObjects = map.getLayers()
            .get("Interaction")
            .getObjects();     // NEW

        System.out.println("Objects: " + interactionObjects.getCount());

    }



    public MapObjects getCollisionObjects() {
        return collisionObjects;
    }

    public MapObjects getInteractionObjects() {
        return interactionObjects;
    }

    public OrthogonalTiledMapRenderer getRenderer() {
        return renderer;
    }

    public void dispose() {
        map.dispose();
        renderer.dispose();
    }
}
