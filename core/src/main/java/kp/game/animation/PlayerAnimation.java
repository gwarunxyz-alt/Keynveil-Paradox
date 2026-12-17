package kp.game.animation;

import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import kp.game.entity.Direction;

public class PlayerAnimation {

    private static final float IDLE_SPEED = 0.40f;
    private static final float WALK_SPEED = 0.12f;
    private static final float RUN_SPEED = 0.08f;
    private static final float JUMP_SPEED = 0.10f;
    private static final float ATTACK_SPEED = 0.08f;
    private static final float HURT_SPEED = 0.12f;
    private static final float DEATH_SPEED = 0.18f;
    private static final float COMBAT_IDLE_SPEED = 0.15f;
    private Direction currentDirection = Direction.DOWN;
    private static final float RENDER_WIDTH = 25f;
    private static final float RENDER_HEIGHT = 28f;

    private final AnimationManager animationManager;

    private TextureRegion currentFrame;

    private float stateTime;

    private PlayerState currentState = PlayerState.IDLE;

    public PlayerAnimation() {

        animationManager = new AnimationManager();

        AnimationLoader loader = new AnimationLoader();

        animationManager.register(
            PlayerState.IDLE,
            loader.loadDirectional("player/Idle.png", IDLE_SPEED));

        animationManager.register(
            PlayerState.WALK,
            loader.loadDirectional("player/Walk.png", WALK_SPEED));

        animationManager.register(
            PlayerState.RUN,
            loader.loadDirectional("player/Run.png", RUN_SPEED));

        animationManager.register(
            PlayerState.JUMP,
            loader.loadDirectional("player/Jump.png", JUMP_SPEED));

        //animationManager.register(
            //PlayerState.COMBAT_IDLE,
           // loader.loadDirectional("player/CombatIdle.png", COMBAT_IDLE_SPEED));

       animationManager.register(
            PlayerState.ATTACK,
            loader.loadDirectional("player/Dagger.png", ATTACK_SPEED));

        animationManager.register(
            PlayerState.ATTACK_2,
            loader.loadDirectional(
                "player/Dagger2.png",
                ATTACK_SPEED
            )
        );

        //animationManager.register(
          // PlayerState.HURT,
            //loader.loadDirectional("player/hurt.png", HURT_SPEED));

       // animationManager.register(
          //  PlayerState.DEAD,
          //  loader.loadDirectional("player/death.png", DEATH_SPEED));

        currentFrame =
            animationManager.get(
                    PlayerState.IDLE,
                    Direction.DOWN)
                .getKeyFrame(0);

    }

    public void update(float delta,
                       Direction direction,
                       PlayerState state) {

        currentDirection = direction;

        if (state != currentState) {

            currentState = state;
            stateTime = 0;

        }

        stateTime += delta;

        Animation<TextureRegion> animation =
            animationManager.get(state, direction);

        if (animation == null) {

            animation =
                animationManager.get(
                    PlayerState.IDLE,
                    direction);

        }

        if (animation == null) {

            animation =
                animationManager.get(
                    PlayerState.IDLE,
                    Direction.DOWN);

        }

        boolean looping =
            state != PlayerState.DEAD &&
                state != PlayerState.ATTACK &&
                state != PlayerState.ATTACK_2 &&
                state != PlayerState.HURT &&
                state != PlayerState.JUMP;

        currentFrame =
            animation.getKeyFrame(
                stateTime,
                looping);

    }

    public boolean isFinished() {

        Animation<TextureRegion> animation =
            animationManager.get(
                currentState,
                currentDirection);

        if (animation == null)
            return true;

        return animation.isAnimationFinished(stateTime);

    }

    public void render(SpriteBatch batch,
                       float x,
                       float y) {

        batch.draw(
            currentFrame,
            x,
            y,
            RENDER_WIDTH,
            RENDER_HEIGHT);

    }

    public int getCurrentFrameIndex() {

        Animation<TextureRegion> animation =
            animationManager.get(
                currentState,
                currentDirection
            );

        if (animation == null) {
            return 0;
        }

        return animation.getKeyFrameIndex(stateTime);
    }


    public float getStateTime() {
        return stateTime;
    }
    
    public void dispose() {

        animationManager.dispose();

    }

}
