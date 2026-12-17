package kp.game.input;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;

public class InputHandler extends InputAdapter {

    public boolean up;
    public boolean down;
    public boolean left;
    public boolean right;
    public boolean interact;
    public boolean run;
    public boolean attack;
    public boolean menu;
    public boolean jump;

    @Override
    public boolean keyDown(int keycode) {

        if (keycode == Input.Keys.E) {
            interact = true;
        }

        switch (keycode) {

            case Input.Keys.TAB:
                menu = true;
                break;

            case Input.Keys.SPACE:
                jump = true;
                break;

            case Input.Keys.J:
                attack = true;
                break;

            case Input.Keys.SHIFT_LEFT:
                run = true;
                break;

            case Input.Keys.W:
                up = true;
                break;

            case Input.Keys.S:
                down = true;
                break;

            case Input.Keys.A:
                left = true;
                break;

            case Input.Keys.D:
                right = true;
                break;
        }

        return true;
    }

    @Override
    public boolean keyUp(int keycode) {


        if (keycode == Input.Keys.E) {
            interact = false;
        }

        switch (keycode) {

            case Input.Keys.TAB:
                menu = false;
                break;

                case Input.Keys.SPACE:
                    jump = false;
                    break;
                    
            case Input.Keys.J:
                attack = false;
                break;

            case Input.Keys.SHIFT_LEFT:
                run = false;
                break;

            case Input.Keys.W:
                up = false;
                break;

            case Input.Keys.S:
                down = false;
                break;

            case Input.Keys.A:
                left = false;
                break;

            case Input.Keys.D:
                right = false;
                break;
        }

        return true;
    }
}
