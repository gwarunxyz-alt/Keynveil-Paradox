package kp.game.npc;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

import kp.game.constant.GameConstants;
import kp.game.entity.Direction;
import kp.game.entity.NPC;
import kp.game.entity.Player;

public class HoodedMan extends NPC {

    // =====================================================
    // TEXTURES
    // =====================================================

    private final Texture idleTexture;
    private final Texture walkTexture;


    // =====================================================
    // ANIMATIONS
    // =====================================================

    private final Animation<TextureRegion> idleDown;
    private final Animation<TextureRegion> idleLeft;
    private final Animation<TextureRegion> idleRight;
    private final Animation<TextureRegion> idleUp;

    private final Animation<TextureRegion> walkDown;
    private final Animation<TextureRegion> walkLeft;
    private final Animation<TextureRegion> walkRight;
    private final Animation<TextureRegion> walkUp;

    private TextureRegion currentFrame;

    private float stateTime = 0f;


    // =====================================================
    // SPRITE SETTINGS
    // =====================================================

    private static final int FRAME_WIDTH = 64;
    private static final int FRAME_HEIGHT = 64;

    private static final float IDLE_SPEED = 0.40f;
    private static final float WALK_SPEED = 0.15f;

    private static final float RENDER_WIDTH = 25f;
    private static final float RENDER_HEIGHT = 28f;


    // =====================================================
    // STORY EVENT
    // =====================================================

    private boolean metOrion = false;

    private boolean daggerGiven = false;

    private boolean waitingToVanish = false;

    private float vanishTimer = 0f;

    private static final float VANISH_DELAY = 1f;


    // =====================================================
    // CONSTRUCTOR
    // =====================================================

    public HoodedMan() {

        super(
            "???",
            8 * GameConstants.TILE_SIZE,
            17 * GameConstants.TILE_SIZE
        );


        // Hooded Man starts idle

        direction = Direction.DOWN;

        moving = false;


        // =================================================
        // DIALOGUE
        // =====================================================

        setDialogue(new String[] {

            "...",

            "You are very lucky, young boy, that I met you.",

            "But if it had been somebody else...",

            "Take this dagger.",

            "Try to leave this island before it's too late.",

            "And trust nobody."

        });


        // =================================================
        // LOAD TEXTURES
        // =====================================================

        idleTexture = new Texture(
            "npc/HoodedMan/NPC1_IDLE.png"
        );


        walkTexture = new Texture(
            "npc/HoodedMan/NPC1_WALK.png"
        );


        // =================================================
        // SPLIT SPRITESHEETS
        // =====================================================

        TextureRegion[][] idleFrames =
            TextureRegion.split(
                idleTexture,
                FRAME_WIDTH,
                FRAME_HEIGHT
            );


        TextureRegion[][] walkFrames =
            TextureRegion.split(
                walkTexture,
                FRAME_WIDTH,
                FRAME_HEIGHT
            );


        /*
         * SPRITESHEET ROWS
         *
         * 0 = DOWN
         * 1 = LEFT
         * 2 = RIGHT
         * 3 = UP
         */


        // =================================================
        // IDLE ANIMATIONS
        // =====================================================

        idleDown = new Animation<>(
            IDLE_SPEED,
            idleFrames[0]
        );

        idleLeft = new Animation<>(
            IDLE_SPEED,
            idleFrames[1]
        );

        idleRight = new Animation<>(
            IDLE_SPEED,
            idleFrames[2]
        );

        idleUp = new Animation<>(
            IDLE_SPEED,
            idleFrames[3]
        );


        // =================================================
        // WALK ANIMATIONS
        // =====================================================

        walkDown = new Animation<>(
            WALK_SPEED,
            walkFrames[0]
        );

        walkLeft = new Animation<>(
            WALK_SPEED,
            walkFrames[1]
        );

        walkRight = new Animation<>(
            WALK_SPEED,
            walkFrames[2]
        );

        walkUp = new Animation<>(
            WALK_SPEED,
            walkFrames[3]
        );


        // Starting frame

        currentFrame =
            idleDown.getKeyFrame(0f);
    }


    // =====================================================
    // UPDATE
    // =====================================================

    @Override
    public void update(float delta) {

        if (!visible) {
            return;
        }


        stateTime += delta;


        // =================================================
        // WAIT BEFORE VANISHING
        // =====================================================

        if (waitingToVanish) {

            moving = false;

            vanishTimer += delta;


            if (vanishTimer >= VANISH_DELAY) {

                hide();

                waitingToVanish = false;
            }
        }


        updateAnimation();
    }


    // =====================================================
    // UPDATE ANIMATION
    // =====================================================

    private void updateAnimation() {

        // =================================================
        // WALKING
        // =====================================================

        if (moving) {

            switch (direction) {

                case DOWN:

                    currentFrame =
                        walkDown.getKeyFrame(
                            stateTime,
                            true
                        );

                    break;


                case LEFT:

                    currentFrame =
                        walkLeft.getKeyFrame(
                            stateTime,
                            true
                        );

                    break;


                case RIGHT:

                    currentFrame =
                        walkRight.getKeyFrame(
                            stateTime,
                            true
                        );

                    break;


                case UP:

                    currentFrame =
                        walkUp.getKeyFrame(
                            stateTime,
                            true
                        );

                    break;
            }
        }


        // =================================================
        // IDLE
        // =====================================================

        else {

            switch (direction) {

                case DOWN:

                    currentFrame =
                        idleDown.getKeyFrame(
                            stateTime,
                            true
                        );

                    break;


                case LEFT:

                    currentFrame =
                        idleLeft.getKeyFrame(
                            stateTime,
                            true
                        );

                    break;


                case RIGHT:

                    currentFrame =
                        idleRight.getKeyFrame(
                            stateTime,
                            true
                        );

                    break;


                case UP:

                    currentFrame =
                        idleUp.getKeyFrame(
                            stateTime,
                            true
                        );

                    break;
            }
        }
    }


    // =====================================================
    // MEET ORION
    // =====================================================

    public void meetOrion(Player player) {

        if (metOrion) {
            return;
        }


        metOrion = true;


        // Make sure NPC stays still

        stopMoving();


        // Face Orion

        facePlayer(player);


        // Reset animation so correct direction
        // appears immediately

        stateTime = 0f;

        updateAnimation();
    }


    // =====================================================
    // INTERACT
    // =====================================================

    @Override
    public void interact(Player player) {

        if (!visible ||
            !canInteract) {

            return;
        }


        // First interaction

        if (!metOrion) {

            meetOrion(player);
        }


        // Stay idle during dialogue

        stopMoving();


        // Keep facing Orion

        facePlayer(player);


        // Immediately update facing frame

        updateAnimation();


        // Go to next dialogue line

        nextDialogue();
    }


    // =====================================================
    // FINISH MEETING
    //
    // Call this AFTER the final dialogue.
    // =====================================================

    public void finishMeeting() {

        if (daggerGiven) {
            return;
        }


        // Dagger obtained

        daggerGiven = true;


        // Stop interaction

        canInteract = false;


        // Stay still

        stopMoving();


        // Start 1-second timer

        waitingToVanish = true;

        vanishTimer = 0f;
    }


    // =====================================================
    // RENDER
    // =====================================================

    @Override
    public void render(SpriteBatch batch) {

        if (!visible) {
            return;
        }


        batch.draw(
            currentFrame,
            x,
            y,
            RENDER_WIDTH,
            RENDER_HEIGHT
        );
    }


    // =====================================================
    // STORY GETTERS
    // =====================================================

    public boolean hasMetOrion() {

        return metOrion;
    }


    public boolean hasGivenDagger() {

        return daggerGiven;
    }


    public boolean isWaitingToVanish() {

        return waitingToVanish;
    }


    // =====================================================
    // DISPOSE
    // =====================================================

    public void dispose() {

        idleTexture.dispose();

        walkTexture.dispose();
    }
}
