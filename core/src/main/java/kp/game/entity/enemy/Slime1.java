package kp.game.entity.enemy;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;

import kp.game.entity.Player;

public class Slime1 implements Enemy {

    private Animation<TextureRegion> deathAnimation;

    private boolean dead = false;
    private boolean remove = false;

    private float deathStateTime = 0f;
    // =====================================================
    // POSITION / SIZE
    // =====================================================

    private float x;
    private float y;
    private final EnemyStats stats;
    private static final float DRAW_WIDTH = 48f;
    private static final float DRAW_HEIGHT = 48f;


    // =====================================================
    // AI SETTINGS
    // =====================================================

    private static final float DETECTION_RANGE = 220f;
    private static final float RUN_RANGE = 100f;
    private static final float ATTACK_RANGE = 4f;

    private static final float WALK_SPEED = 22f;
    private static final float RUN_SPEED = 42f;


    // =====================================================
    // ATTACK SETTINGS
    // =====================================================

    private static final float ATTACK_COOLDOWN = 1.2f;

    private static final int DAMAGE_FRAME = 6;

    private float attackCooldownTimer = 0f;

    private boolean damageTriggered = false;
    private boolean damageAvailable = false;


    // =====================================================
    // STATE
    // =====================================================

    private State state = State.IDLE;

    private enum State {

        IDLE,
        WALKING,
        RUNNING,
        ATTACKING
    }


    // =====================================================
    // DIRECTION
    // =====================================================

    private Direction direction = Direction.DOWN;

    private enum Direction {

        DOWN,
        UP,
        LEFT,
        RIGHT
    }


    // =====================================================
    // TEXTURES
    // =====================================================

    private final Texture idleSheet;
    private final Texture walkSheet;
    private final Texture runSheet;
    private final Texture attackSheet;
    private float hitFlashTimer = 0f;

    private static final float HIT_FLASH_DURATION =
        0.15f;

    // =====================================================
    // IDLE ANIMATIONS
    // =====================================================

    private final Animation<TextureRegion> idleDown;
    private final Animation<TextureRegion> idleUp;
    private final Animation<TextureRegion> idleLeft;
    private final Animation<TextureRegion> idleRight;


    // =====================================================
    // WALK ANIMATIONS
    // =====================================================

    private final Animation<TextureRegion> walkDown;
    private final Animation<TextureRegion> walkUp;
    private final Animation<TextureRegion> walkLeft;
    private final Animation<TextureRegion> walkRight;


    // =====================================================
    // RUN ANIMATIONS
    // =====================================================

    private final Animation<TextureRegion> runDown;
    private final Animation<TextureRegion> runUp;
    private final Animation<TextureRegion> runLeft;
    private final Animation<TextureRegion> runRight;


    // =====================================================
    // ATTACK ANIMATIONS
    // =====================================================

    private final Animation<TextureRegion> attackDown;
    private final Animation<TextureRegion> attackUp;
    private final Animation<TextureRegion> attackLeft;
    private final Animation<TextureRegion> attackRight;


    // =====================================================
    // ANIMATION TIME
    // =====================================================

    private float animationTime = 0f;


    // =====================================================
    // COLLISION
    // =====================================================

    private final Rectangle bounds;


    // =====================================================
    // CONSTRUCTOR
    // =====================================================

    public Slime1(float x, float y) {

        this.x = x;
        this.y = y;

        stats = new EnemyStats(
            1,      // Slime level
            50f,    // Base health
            5f      // Base damage
        );
        ;


        // =================================================
        // LOAD TEXTURES
        // =================================================

        idleSheet = loadTexture(
            "enemy/slime/Slime1_Idle_with_shadow.png"
        );

        walkSheet = loadTexture(
            "enemy/slime/Slime1_Walk_with_shadow.png"
        );

        runSheet = loadTexture(
            "enemy/slime/Slime1_Run_with_shadow.png"
        );

        attackSheet = loadTexture(
            "enemy/slime/Slime1_Attack_with_shadow.png"
        );



        // =================================================
        // SPLIT SPRITE SHEETS
        // =================================================

        // Idle = 6 columns x 4 rows

        TextureRegion[][] idleFrames =
            TextureRegion.split(
                idleSheet,
                idleSheet.getWidth() / 6,
                idleSheet.getHeight() / 4
            );


        // Walk = 8 columns x 4 rows

        TextureRegion[][] walkFrames =
            TextureRegion.split(
                walkSheet,
                walkSheet.getWidth() / 8,
                walkSheet.getHeight() / 4
            );


        // Run = 8 columns x 4 rows

        TextureRegion[][] runFrames =
            TextureRegion.split(
                runSheet,
                runSheet.getWidth() / 8,
                runSheet.getHeight() / 4
            );


        Texture deathTexture = new Texture("enemy/slime/Slime1_Death_with_shadow.png");

        TextureRegion[][] deathFrames = TextureRegion.split(
            deathTexture,
            deathTexture.getWidth() / 10,
            deathTexture.getHeight() / 4
        );
        deathAnimation = new Animation<>(
            0.10f,
            deathFrames[0][4],
            deathFrames[0][5],
            deathFrames[0][6],
            deathFrames[0][7],
            deathFrames[0][8],
            deathFrames[0][9]
        );

        // Attack = 10 columns x 4 rows

        TextureRegion[][] attackFrames =
            TextureRegion.split(
                attackSheet,
                attackSheet.getWidth() / 10,
                attackSheet.getHeight() / 4
            );


        // =================================================
        // CREATE IDLE ANIMATIONS
        // =================================================

        idleDown =
            createLoopAnimation(
                idleFrames[0],
                0.15f
            );

        idleUp =
            createLoopAnimation(
                idleFrames[1],
                0.15f
            );

        idleLeft =
            createLoopAnimation(
                idleFrames[2],
                0.15f
            );

        idleRight =
            createLoopAnimation(
                idleFrames[3],
                0.15f
            );


        // =================================================
        // CREATE WALK ANIMATIONS
        // =================================================

        walkDown =
            createLoopAnimation(
                walkFrames[0],
                0.13f
            );

        walkUp =
            createLoopAnimation(
                walkFrames[1],
                0.13f
            );

        walkLeft =
            createLoopAnimation(
                walkFrames[2],
                0.13f
            );

        walkRight =
            createLoopAnimation(
                walkFrames[3],
                0.13f
            );


        // =================================================
        // CREATE RUN ANIMATIONS
        // =================================================

        runDown =
            createLoopAnimation(
                runFrames[0],
                0.08f
            );

        runUp =
            createLoopAnimation(
                runFrames[1],
                0.08f
            );

        runLeft =
            createLoopAnimation(
                runFrames[2],
                0.08f
            );

        runRight =
            createLoopAnimation(
                runFrames[3],
                0.08f
            );


        // =================================================
        // CREATE ATTACK ANIMATIONS
        // =================================================

        attackDown =
            createAttackAnimation(
                attackFrames[0]
            );

        attackUp =
            createAttackAnimation(
                attackFrames[1]
            );

        attackLeft =
            createAttackAnimation(
                attackFrames[2]
            );

        attackRight =
            createAttackAnimation(
                attackFrames[3]
            );


        // =================================================
        // COLLISION BOX
        //
        // Only the bottom/body area is solid.
        // This gives better top-down RPG collision.
        // =================================================

        bounds = new Rectangle();

        updateBounds();
    }


    // =====================================================
    // LOAD TEXTURE
    // =====================================================

    private Texture loadTexture(String path) {

        Texture texture =
            new Texture(path);

        texture.setFilter(
            Texture.TextureFilter.Nearest,
            Texture.TextureFilter.Nearest
        );

        return texture;
    }


    // =====================================================
    // LOOPING ANIMATION
    // =====================================================

    private Animation<TextureRegion> createLoopAnimation(
        TextureRegion[] frames,
        float frameDuration
    ) {

        Animation<TextureRegion> animation =
            new Animation<>(
                frameDuration,
                frames
            );

        animation.setPlayMode(
            Animation.PlayMode.LOOP
        );

        return animation;
    }


    // =====================================================
    // ATTACK ANIMATION
    // =====================================================

    private Animation<TextureRegion> createAttackAnimation(
        TextureRegion[] frames
    ) {

        Animation<TextureRegion> animation =
            new Animation<>(
                0.09f,
                frames
            );

        animation.setPlayMode(
            Animation.PlayMode.NORMAL
        );

        return animation;
    }


    // =====================================================
    // UPDATE
    // =====================================================

    @Override
    public void update(float delta, Player player) {

        if (hitFlashTimer > 0f) {
            hitFlashTimer -= delta;
        }

        if (player == null) {
            return;
        }


        // =================================================
        // ATTACK COOLDOWN
        // =================================================

        if (attackCooldownTimer > 0f) {

            attackCooldownTimer -= delta;
        }

        if (dead) {

            deathStateTime += delta;

            if (deathAnimation.isAnimationFinished(deathStateTime)) {
                remove = true;
            }

            return;
        }
        // =================================================
        // PLAYER BOUNDS
        // =================================================

        Rectangle playerBounds =
            player.getBounds();


        float playerCenterX =
            playerBounds.x
                +
                playerBounds.width / 2f;


        float playerCenterY =
            playerBounds.y
                +
                playerBounds.height / 2f;


        // =================================================
        // SLIME CENTER
        // =================================================

        float slimeCenterX =
            bounds.x
                +
                bounds.width / 2f;


        float slimeCenterY =
            bounds.y
                +
                bounds.height / 2f;


        // =================================================
        // DISTANCE
        // =================================================

        float dx =
            playerCenterX
                -
                slimeCenterX;


        float dy =
            playerCenterY
                -
                slimeCenterY;


        // Edge-to-edge distance between collision boxes.
        // Prevents different-looking X/Y stopping gaps.
        float gapX = Math.max(
            0f,
            Math.max(
                playerBounds.x - (bounds.x + bounds.width),
                bounds.x - (playerBounds.x + playerBounds.width)
            )
        );

        float gapY = Math.max(
            0f,
            Math.max(
                playerBounds.y - (bounds.y + bounds.height),
                bounds.y - (playerBounds.y + playerBounds.height)
            )
        );

        float distance =
            (float) Math.sqrt(
                gapX * gapX +
                gapY * gapY
            );


        // =================================================
        // CURRENTLY ATTACKING
        // =================================================

        if (state == State.ATTACKING) {

            animationTime += delta;


            // =============================================
            // CHECK DAMAGE FRAME
            // =============================================

            int currentFrame =
                getCurrentAttackAnimation()
                    .getKeyFrameIndex(
                        animationTime
                    );


            if (
                currentFrame >= DAMAGE_FRAME
                    &&
                    !damageTriggered
            ) {

                damageTriggered = true;


                // Player must still be near the slime.

                if (
                    distance
                        <=
                        ATTACK_RANGE + 12f
                ) {

                    damageAvailable = true;
                }
            }


            // =============================================
            // ATTACK FINISHED
            // =============================================

            if (
                getCurrentAttackAnimation()
                    .isAnimationFinished(
                        animationTime
                    )
            ) {

                state =
                    State.IDLE;

                animationTime =
                    0f;

                attackCooldownTimer =
                    ATTACK_COOLDOWN;
            }


            return;
        }


        // =================================================
        // PLAYER OUTSIDE DETECTION RANGE
        // =================================================

        if (
            distance
                >
                DETECTION_RANGE
        ) {

            changeState(
                State.IDLE
            );

            animationTime += delta;

            return;
        }


        // =================================================
        // FACE PLAYER
        // =================================================

        updateDirection(
            dx,
            dy
        );


        // =================================================
        // ATTACK PLAYER
        // =================================================

        if (
            distance <= ATTACK_RANGE
                &&
                attackCooldownTimer <= 0f
        ) {

            startAttack();

            return;
        }


        // =================================================
        // WAIT DURING ATTACK COOLDOWN
        // =================================================

        if (
            distance
                <=
                ATTACK_RANGE
        ) {

            changeState(
                State.IDLE
            );

            animationTime += delta;

            return;
        }


        // =================================================
        // CHOOSE WALK OR RUN
        // =================================================

        float currentSpeed;


        if (
            distance
                <=
                RUN_RANGE
        ) {

            changeState(
                State.RUNNING
            );

            currentSpeed =
                RUN_SPEED;

        } else {

            changeState(
                State.WALKING
            );

            currentSpeed =
                WALK_SPEED;
        }


        // =================================================
        // NORMALIZE MOVEMENT
        // =================================================

        float length =
            (float)
                Math.sqrt(
                    dx * dx
                        +
                        dy * dy
                );


        if (length <= 0f) {

            animationTime += delta;

            return;
        }


        dx /= length;

        dy /= length;


        // =================================================
        // MOVEMENT AMOUNT
        // =================================================

        float moveX =
            dx
                *
                currentSpeed
                *
                delta;


        float moveY =
            dy
                *
                currentSpeed
                *
                delta;


        // =================================================
        // MOVE X
        //
        // Stop slime from entering player.
        // =================================================

        float oldX = x;


        x += moveX;


        updateBounds();


        if (
            bounds.overlaps(
                playerBounds
            )
        ) {

            x = oldX;

            updateBounds();
        }


        // =================================================
        // MOVE Y
        // =================================================

        float oldY = y;


        y += moveY;


        updateBounds();


        if (
            bounds.overlaps(
                playerBounds
            )
        ) {

            y = oldY;

            updateBounds();
        }


        animationTime += delta;
    }


    // =====================================================
    // START ATTACK
    // =====================================================

    private void startAttack() {

        state =
            State.ATTACKING;

        animationTime =
            0f;

        damageTriggered =
            false;

        damageAvailable =
            false;
    }


    // =====================================================
    // DAMAGE EVENT
    //
    // Returns TRUE only once for every attack.
    // =====================================================

    public boolean shouldDealDamage() {

        if (!damageAvailable) {

            return false;
        }


        damageAvailable =
            false;


        return true;
    }


    // =====================================================
    // CHANGE STATE
    // =====================================================

    private void changeState(
        State newState
    ) {

        if (
            state
                ==
                newState
        ) {

            return;
        }


        state =
            newState;


        animationTime =
            0f;
    }


    // =====================================================
    // UPDATE DIRECTION
    // =====================================================

    private void updateDirection(
        float dx,
        float dy
    ) {

        if (
            Math.abs(dx)
                >
                Math.abs(dy)
        ) {

            if (dx > 0f) {

                direction =
                    Direction.RIGHT;

            } else {

                direction =
                    Direction.LEFT;
            }

        } else {

            if (dy > 0f) {

                direction =
                    Direction.UP;

            } else {

                direction =
                    Direction.DOWN;
            }
        }
    }


    // =====================================================
    // UPDATE COLLISION BOX
    // =====================================================

    private void updateBounds() {
        bounds.set(
            x + 18f,   // left
            y + 9f,    // bottom
            16f,       // width
            18f        // height
        );
    }

    // =====================================================
    // CURRENT ATTACK ANIMATION
    // =====================================================

    private Animation<TextureRegion>
    getCurrentAttackAnimation() {

        switch (direction) {

            case UP:

                return attackUp;


            case LEFT:

                return attackLeft;


            case RIGHT:

                return attackRight;


            case DOWN:

            default:

                return attackDown;
        }
    }


    // =====================================================
    // CURRENT FRAME
    // =====================================================

    private TextureRegion getCurrentFrame() {

        switch (state) {


            // =================================================
            // ATTACK
            // =================================================

            case ATTACKING:

                return getCurrentAttackAnimation()
                    .getKeyFrame(
                        animationTime
                    );


            // =================================================
            // RUN
            // =================================================

            case RUNNING:

                switch (direction) {

                    case UP:

                        return runUp.getKeyFrame(
                            animationTime
                        );


                    case LEFT:

                        return runLeft.getKeyFrame(
                            animationTime
                        );


                    case RIGHT:

                        return runRight.getKeyFrame(
                            animationTime
                        );


                    case DOWN:

                    default:

                        return runDown.getKeyFrame(
                            animationTime
                        );
                }


                // =================================================
                // WALK
                // =================================================

            case WALKING:

                switch (direction) {

                    case UP:

                        return walkUp.getKeyFrame(
                            animationTime
                        );


                    case LEFT:

                        return walkLeft.getKeyFrame(
                            animationTime
                        );


                    case RIGHT:

                        return walkRight.getKeyFrame(
                            animationTime
                        );


                    case DOWN:

                    default:

                        return walkDown.getKeyFrame(
                            animationTime
                        );
                }


                // =================================================
                // IDLE
                // =================================================

            case IDLE:

            default:

                switch (direction) {

                    case UP:

                        return idleUp.getKeyFrame(
                            animationTime
                        );


                    case LEFT:

                        return idleLeft.getKeyFrame(
                            animationTime
                        );


                    case RIGHT:

                        return idleRight.getKeyFrame(
                            animationTime
                        );


                    case DOWN:

                    default:

                        return idleDown.getKeyFrame(
                            animationTime
                        );
                }
        }
    }


    // =====================================================
    // RENDER
    // =====================================================

    @Override
    public void render(SpriteBatch batch) {

        if (dead) {

            TextureRegion frame =
                deathAnimation.getKeyFrame(deathStateTime);

            batch.draw(frame, x, y);

            return;
        }
        if (hitFlashTimer > 0f) {
            batch.setColor(1f, 0.25f, 0.25f, 1f);
        } else {
            batch.setColor(Color.WHITE);
        }

        batch.draw(
            getCurrentFrame(),
            x,
            y,
            DRAW_WIDTH,
            DRAW_HEIGHT
        );

        // Reset so NPCs/player don't also turn red
        batch.setColor(Color.WHITE);
    }

    public Rectangle getAttackBounds() {

        float range = 8f;

        switch (direction) {

            case UP:
                return new Rectangle(
                    bounds.x,
                    bounds.y + bounds.height,
                    bounds.width,
                    range
                );

            case DOWN:
                return new Rectangle(
                    bounds.x,
                    bounds.y - range,
                    bounds.width,
                    range
                );

            case LEFT:
                return new Rectangle(
                    bounds.x - range,
                    bounds.y,
                    range,
                    bounds.height
                );

            case RIGHT:
                return new Rectangle(
                    bounds.x + bounds.width,
                    bounds.y,
                    range,
                    bounds.height
                );

            default:
                return bounds;
        }
    }
    // =====================================================
    // GET BOUNDS
    // =====================================================

    @Override
    public Rectangle getBounds() {

        return bounds;
    }


    // =====================================================
    // GETTERS
    // =====================================================

    public float getX() {

        return x;
    }


    public float getY() {

        return y;
    }


    public boolean isAttacking() {

        return state
            ==
            State.ATTACKING;
    }

    @Override
    public void triggerHitEffect() {
        hitFlashTimer = HIT_FLASH_DURATION;
    }

    // =====================================================
    // DISPOSE
    // =====================================================
    public void die() {
        if (dead) return;

        dead = true;
        deathStateTime = 0f;
    }

    public boolean isDead() {
        return dead;
    }

    public boolean shouldRemove() {
        return remove;
    }


    @Override
    public void dispose() {

        idleSheet.dispose();

        walkSheet.dispose();

        runSheet.dispose();

        attackSheet.dispose();
    }

    @Override
    public EnemyStats getStats() {
        return stats;
    }
}
