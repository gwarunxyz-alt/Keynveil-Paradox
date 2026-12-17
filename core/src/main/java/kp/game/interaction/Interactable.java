package kp.game.interaction;

import com.badlogic.gdx.math.Rectangle;

public interface Interactable {

    Rectangle getBounds();

    void interact();

}
