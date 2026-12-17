package kp.game.collision;

import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.MapObjects;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.math.Rectangle;

public class CollisionManager {

    public static boolean isBlocked(Rectangle playerBounds,
                                      MapObjects objects){

        for(MapObject object : objects){

            RectangleMapObject rectangle =
                (RectangleMapObject)object;

            if(playerBounds.overlaps(rectangle.getRectangle())){
                return true;
            }
        }

        return false;
    }
}
