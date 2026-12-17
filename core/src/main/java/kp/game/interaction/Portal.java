package kp.game.interaction;

import com.badlogic.gdx.math.Rectangle;

public class Portal {

    private Rectangle bounds;

    public Portal(float x, float y, float width, float height) {
        bounds = new Rectangle(x, y, width, height);
    }

    public Rectangle getBounds() {
        return bounds;
    }

    public void interact() {

        System.out.println("The portal is unstable...");
        System.out.println("There is no way back.");

    }
}
