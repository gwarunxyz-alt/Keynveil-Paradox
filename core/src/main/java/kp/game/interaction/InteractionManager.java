package kp.game.interaction;

import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.MapObjects;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.math.Rectangle;

public class InteractionManager {

    public String interact(Rectangle playerBounds, MapObjects interactionObjects) {

        for (MapObject object : interactionObjects) {

            RectangleMapObject rectObject = (RectangleMapObject) object;

            if (playerBounds.overlaps(rectObject.getRectangle())) {

                if ("Portal".equals(object.getName())) {

                    return "The portal's energy has completely vanished.\n"
                        + "Looks like I'm trapped on this island.\n\n"
                        + "Press E to close";

                }
            }
        }

        return "";

    }
}
