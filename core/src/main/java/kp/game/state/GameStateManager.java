package kp.game.state;

public class GameStateManager {

    private GameState currentState;

    public GameStateManager() {

        currentState = GameState.PLAYING;

    }

    public GameState getState() {

        return currentState;

    }

    public void setState(GameState state) {

        currentState = state;

    }

    public boolean is(GameState state) {

        return currentState == state;

    }

}
