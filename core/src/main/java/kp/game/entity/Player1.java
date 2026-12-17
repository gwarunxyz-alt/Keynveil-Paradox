package kp.game.entity;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import kp.game.audio.AudioManager;
import kp.game.collision.CollisionManager;
import com.badlogic.gdx.math.Rectangle;
import kp.game.constant.GameConstants;
import kp.game.input.InputHandler;
import kp.game.map.MapManager;

public class Player1 {

    private float x;
    private float y;
    private Texture texture;
    private float walkSpeed;

    private float runSpeed;
    private Direction direction;
    private boolean moving;

    private Animation<TextureRegion> walkDown;
    private Animation<TextureRegion> walkLeft;
    private Animation<TextureRegion> walkRight;
    private Animation<TextureRegion> walkUp;

    private Animation<TextureRegion> idleDown;
    private Animation<TextureRegion> idleLeft;
    private Animation<TextureRegion> idleRight;
    private Animation<TextureRegion> idleUp;

    private Animation<TextureRegion> runDown;
    private Animation<TextureRegion> runLeft;
    private Animation<TextureRegion> runRight;
    private Animation<TextureRegion> runUp;
    private Texture runTexture;
    private TextureRegion currentFrame;
    private float stateTime;

    private float footstepTimer = 0;

    public Player1() {


        x = 8 * GameConstants.TILE_SIZE;
        y = 18 * GameConstants.TILE_SIZE;
        walkSpeed = 45f;
        runSpeed=70f;

        direction = Direction.DOWN;

        moving = false;

        texture = new Texture("player/PlayerWalk.png");
        TextureRegion[][] frames =
            TextureRegion.split(texture,64,64);

        walkDown = new Animation<>(0.15f,frames[0]);

        walkLeft = new Animation<>(0.15f,frames[1]);

        walkRight = new Animation<>(0.15f,frames[2]);

        walkUp = new Animation<>(0.15f,frames[3]);

        currentFrame = frames[0][0];

        Texture idleTexture = new Texture("player/playerIdle.png");

        TextureRegion[][] idleFrames =
            TextureRegion.split(idleTexture,64,64);

        idleDown = new Animation<>(0.4f,idleFrames[0]);

        idleLeft = new Animation<>(0.4f,idleFrames[1]);

        idleRight = new Animation<>(0.4f,idleFrames[2]);

        idleUp = new Animation<>(0.4f,idleFrames[3]);

        runTexture = new Texture("player/PlayerRun.png");

        TextureRegion[][] runFrames =
            TextureRegion.split(runTexture, 64, 64);

        runDown = new Animation<>(0.10f, runFrames[0]);
        runLeft = new Animation<>(0.10f, runFrames[1]);
        runRight = new Animation<>(0.10f, runFrames[2]);
        runUp = new Animation<>(0.10f, runFrames[3]);

    }




    public void update(
        float delta,
        InputHandler input,
        MapManager mapManager,
        AudioManager audioManager) {

        float speed = input.run ? runSpeed : walkSpeed;

        moving = false;
        float nextX = x;
        float nextY = y;

        if (input.up) {
            nextY += speed * delta;
            direction = Direction.UP;
            moving = true;
        }

        if (input.down) {
            nextY -= speed * delta;
            direction = Direction.DOWN;
            moving = true;
        }

        if (input.left) {
            nextX -= speed * delta;
            direction = Direction.LEFT;
            moving = true;
        }

        if (input.right) {
            nextX += speed * delta;
            direction = Direction.RIGHT;
            moving = true;
        }

        footstepTimer += delta;

        if (moving) {

            float interval;

            if (input.run) {

                interval = 0.23f;      // about 1.5× faster than walking

            } else {

                interval = 0.35f;

            }

            if (footstepTimer >= interval) {

                audioManager.playFootstep(0.45f);

                footstepTimer = 0;
            }

        } else {

            footstepTimer = 0;

        }

        Rectangle playerBounds = new Rectangle(
            nextX + 4,
            nextY,
            20,
            12
        );

        //  THIS ALSO GOES HERE
        if (!CollisionManager.isBlocked( playerBounds, mapManager.getCollisionObjects())) {

            x = nextX;
            y = nextY;
        }


        stateTime += delta;

        switch(direction){

            case DOWN:

                if (moving) {

                    if (input.run)
                        currentFrame = runDown.getKeyFrame(stateTime, true);
                    else
                        currentFrame = walkDown.getKeyFrame(stateTime, true);

                } else {

                    currentFrame = idleDown.getKeyFrame(stateTime, true);

                }
                break;

            case LEFT:

                if (moving) {

                    if (input.run)
                        currentFrame = runLeft.getKeyFrame(stateTime, true);
                    else
                        currentFrame = walkLeft.getKeyFrame(stateTime, true);

                } else {

                    currentFrame = idleLeft.getKeyFrame(stateTime, true);

                }
                break;

            case RIGHT:

                if (moving) {

                    if (input.run)
                        currentFrame = runRight.getKeyFrame(stateTime, true);
                    else
                        currentFrame = walkRight.getKeyFrame(stateTime, true);

                } else {

                    currentFrame = idleRight.getKeyFrame(stateTime, true);

                }
                break;

            case UP:

                if (moving) {

                    if (input.run)
                        currentFrame = runUp.getKeyFrame(stateTime, true);
                    else
                        currentFrame = walkUp.getKeyFrame(stateTime, true);

                } else {

                    currentFrame = idleUp.getKeyFrame(stateTime, true);

                }
                break;
        }
    }

    public Direction getDirection() {
        return direction;
    }

    public boolean isMoving() {
        return moving;
    }


    public float getX() {
        return x;
    }

    public float getY() {
        return y;

    }
    public void render(SpriteBatch batch){

        batch.draw(currentFrame, x, y, 25, 28);

    }
    public void dispose(){

        texture.dispose();
        runTexture.dispose();

    }

    public Rectangle getBounds() {
        return new Rectangle(
            x + 4,
            y,
            20,
            12
        );
    }

}
