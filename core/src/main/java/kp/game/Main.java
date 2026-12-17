package kp.game;

import com.badlogic.gdx.Game;
import kp.game.screen.FirstScreen;
import kp.game.screen.TitleScreen;

public class Main extends Game {

    @Override
    public void create() {
        setScreen(new TitleScreen(this));
    }

    @Override
    public void dispose() {

        super.dispose();

    }

}


