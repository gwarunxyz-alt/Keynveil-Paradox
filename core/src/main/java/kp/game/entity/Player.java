package kp.game.entity;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;

import kp.game.animation.PlayerAnimation;
import kp.game.animation.PlayerState;
import kp.game.audio.AudioManager;
import kp.game.collision.CollisionManager;
import kp.game.constant.GameConstants;
import kp.game.entity.components.PlayerStats;
import kp.game.input.InputHandler;
import kp.game.map.MapManager;
import kp.game.entity.enemy.EnemyManager;

public class Player {

    // =====================================================
    // POSITION
    // =====================================================

    private float x;
    private float y;

    // Visual height used for jumping
    private float z = 0f;


    // =====================================================
    // MOVEMENT
    // =====================================================

    private final float walkSpeed = 45f;
    private final float runSpeed = 70f;

    private Direction direction;
    private PlayerState state;

    private boolean moving;
    private boolean running;
    private float hitFlashTimer = 0f;
    private static final float HIT_FLASH_DURATION = 0.15f;

    // =====================================================
    // ATTACK
    // =====================================================

    private boolean attacking = false;

    private boolean attack2Queued = false;

    private float comboTimer = 0f;

    private static final float COMBO_WINDOW = 1.0f;
    // Combat damage
    private static final float ATTACK_1_DAMAGE = 10f;
    private static final float ATTACK_2_DAMAGE = 15f;

    // Frame where sword can deal damage
    private static final int ATTACK_DAMAGE_FRAME = 3;

    // Prevent the same swing from hitting repeatedly
    private boolean attackDamageTriggered = false;

    private final PlayerStats stats;

    private boolean jumping = false;

    private float jumpTimer = 0f;

    private float startX;
    private float startY;

    private float targetX;
    private float targetY;

    private static final float JUMP_DURATION = 0.45f;

    private static final float JUMP_HEIGHT = 12f;

    private boolean portalEntrance = true;


    private float entranceTimer = 0f;
    // Starting position inside the portal

    private float entranceStartX;
    private float entranceStartY;


    // Position where Orion lands

    private float entranceTargetX;
    private float entranceTargetY;


    private static final float ENTRANCE_DURATION = 1.0f;

    private static final float ENTRANCE_JUMP_HEIGHT = 35f;

    private boolean entranceJumpSoundPlayed = false;

    private float footstepTimer = 0f;

    private Rectangle createBounds(float posX, float posY) {
        return new Rectangle(
            posX + 7f,
            posY + 1f,
            18f,
            10f
        );
    }
    private final PlayerAnimation animation;

    public Player() {

        stats = new PlayerStats(100f, 100f);

        // =================================================
        // PORTAL POSITION
        // =================================================

        x = 5 * GameConstants.TILE_SIZE;

        y = 21 * GameConstants.TILE_SIZE;


        direction = Direction.DOWN;


        state = PlayerState.JUMP;


        moving = false;

        running = false;


        animation =
            new PlayerAnimation();


        // =================================================
        // SAVE PORTAL START POSITION
        // =================================================

        entranceStartX = x;

        entranceStartY = y;


        // =================================================
        // LANDING POSITION
        // =================================================

        /*
         * Orion moves DOWN from the portal.
         *
         * Increase 45f if you want him to jump
         * farther away from the portal.
         */

        entranceTargetX =
            entranceStartX;


        entranceTargetY =
            entranceStartY - 45f;

    }

    private boolean entranceLanding = false;

    public boolean consumeEntranceLanding() {
        if (entranceLanding) {
            entranceLanding = false;
            return true;
        }
        return false;
    }

    // =====================================================
    // UPDATE
    // =====================================================

    public void update(
        float delta,
        InputHandler input,
        MapManager mapManager,
        AudioManager audioManager,
        Array<NPC> npcs,
        EnemyManager enemyManager
    ) {

        if (hitFlashTimer > 0f) {
            hitFlashTimer -= delta;
        }

        // =================================================
        // PORTAL ENTRANCE
        // =================================================

        if (portalEntrance) {

            updatePortalEntrance(
                delta,
                audioManager
            );

            return;
        }


        // =================================================
        // START NORMAL JUMP
        // =================================================

        if (
            input.jump
                &&
                !jumping
                &&
                !attacking
        ) {

            float newTargetX = x;

            float newTargetY = y;


            // =============================================
            // JUMP DIRECTION
            // =============================================

            if (input.up) {

                newTargetY += GameConstants.TILE_SIZE;
                direction = Direction.UP;

            } else if (input.down) {

                newTargetY -= GameConstants.TILE_SIZE;
                direction = Direction.DOWN;

            } else if (input.left) {
                newTargetX -= GameConstants.TILE_SIZE;
                direction = Direction.LEFT;

            } else if (input.right) {
                newTargetX += GameConstants.TILE_SIZE;
                direction = Direction.RIGHT;
            }

            // =============================================
            // DESTINATION COLLISION BOX
            // =============================================

            Rectangle destinationBounds = createBounds(newTargetX, newTargetY);

            // =============================================
            // MAP COLLISION
            // =============================================

            boolean blockedByMap = CollisionManager.isBlocked(destinationBounds, mapManager.getCollisionObjects());

            // =============================================
            // NPC COLLISION
            // =============================================

            boolean blockedByNPC =
                false;

            for (NPC npc : npcs) {

                if (
                    npc.isVisible()
                        &&
                        destinationBounds.overlaps(
                            npc.getBounds()
                        )
                ) {

                    blockedByNPC =
                        true;

                    break;
                }
            }

            // =============================================
            // ENEMY COLLISION
            // =============================================

            boolean blockedByEnemy =
                enemyManager.collidesWithEnemy(destinationBounds);

            // =============================================
            // START JUMP
            // =============================================

            if (!blockedByMap && !blockedByNPC && !blockedByEnemy) {
                jumping = true;

                jumpTimer = 0f;

                startX = x;
                startY = y;

                targetX = newTargetX;
                targetY = newTargetY;

                // Play once

                audioManager.playJump();
            }

            input.jump = false;
        }

        // =================================================
        // NORMAL JUMPING
        // =================================================

        if (jumping) {

            jumpTimer += delta;

            float t = jumpTimer / JUMP_DURATION;

            if (t > 1f) {
                t = 1f;
            }

            // =============================================
            // MOVE TOWARD DESTINATION
            // =============================================

            x = startX + (targetX - startX) * t;

            y = startY + (targetY - startY) * t;

            // =============================================
            // JUMP ARC
            // =============================================

            z =
                (float)
                    Math.sin(
                        t
                            *
                            Math.PI
                    )
                    *
                    JUMP_HEIGHT;


            // =============================================
            // JUMP ANIMATION
            // =============================================

            animation.update(
                delta,
                direction,
                PlayerState.JUMP
            );


            // =============================================
            // LAND
            // =============================================

            if (t >= 1f) {

                jumping =
                    false;

                z =
                    0f;


                state =
                    PlayerState.IDLE;
            }


            input.jump =
                false;


            return;
        }


        // =================================================
        // ATTACK INPUT
        // =================================================

        if (input.attack) {

            input.attack =
                false;


            // =============================================
            // ATTACK 1
            // =============================================

            if (!attacking) {

                attacking = true;
                attack2Queued = false;
                attackDamageTriggered = false;

                comboTimer = 0f;
                state = PlayerState.ATTACK;

                animation.update(0f, direction, PlayerState.ATTACK);
            }

            // =============================================
            // QUEUE ATTACK 2
            // =============================================

            else if (
                state ==
                    PlayerState.ATTACK
                    &&
                    comboTimer <=
                        COMBO_WINDOW
            ) {

                attack2Queued =
                    true;
            }
        }


        // =================================================
        // ATTACK ANIMATION
        // =================================================

        if (attacking) {

            comboTimer +=
                delta;


            animation.update(
                delta,
                direction,
                state
            );


            // =============================================
            // CURRENT ATTACK FINISHED
            // =============================================

            if (
                animation.isFinished()
            ) {


                // =========================================
                // ATTACK 1 -> ATTACK 2
                // =========================================

                if (state == PlayerState.ATTACK && attack2Queued) {

                    attack2Queued = false;
                    state = PlayerState.ATTACK_2;

                    attackDamageTriggered = false;
                    animation.update(
                        0f,
                        direction,
                        PlayerState.ATTACK_2
                    );
                }

                // COMBO FINISHED

                else {

                    attacking = false;


                    attack2Queued = false;


                    comboTimer = 0f;
                }
            }
            return;
        }


        // NORMAL MOVEMENT

        running = input.run;
        float speed = running ? runSpeed : walkSpeed;

        moving = false;

        float nextX = x;
        float nextY = y;

        // UP
        if (input.up) {

            nextY += speed * delta;


            direction = Direction.UP;
            moving = true;
        }


        if (input.left) {

            nextX -=
                speed
                    *
                    delta;

            direction =Direction.LEFT;
            moving = true;
        }

        // =================================================
        // DOWN
        // =================================================

        if (input.down) {            nextY -= speed *delta;
            direction = Direction.DOWN;
            moving = true;
        }

        // =================================================
        // RIGHT
        // =================================================

        if (input.right) {
            nextX += speed * delta;
            direction = Direction.RIGHT;
            moving = true;
        }


        // =================================================
        // PLAYER COLLISION BOX
        // =================================================

        Rectangle playerBounds = createBounds(nextX, nextY);


        // =================================================
        // MAP COLLISION
        // =================================================

        boolean blockedByMap =
            CollisionManager.isBlocked(
                playerBounds,
                mapManager.getCollisionObjects()
            );


        // =================================================
        // NPC COLLISION
        // =================================================

        boolean blockedByNPC =
            false;


        for (NPC npc : npcs) {

            if (
                npc.isVisible()
                    &&
                    playerBounds.overlaps(
                        npc.getBounds()
                    )
            ) {

                blockedByNPC =
                    true;

                break;
            }
        }


        // =================================================
        // ENEMY COLLISION
        // =================================================

        boolean blockedByEnemy =
            enemyManager.collidesWithEnemy(playerBounds);

        // =================================================
        // APPLY MOVEMENT
        // =================================================

        if (
            !blockedByMap
                &&
                !blockedByNPC
                &&
                !blockedByEnemy
        ) {

            x =
                nextX;

            y =
                nextY;
        }


        // =================================================
        // FOOTSTEPS
        // =================================================

        updateFootsteps(
            delta,
            audioManager
        );


        // =================================================
        // UPDATE STATE
        // =================================================

        updateState();
        // =================================================
        // UPDATE ANIMATION
        // =================================================
        animation.update(
            delta,
            direction,
            state
        );
    }
    // =====================================================
    // PORTAL ENTRANCE
    // =====================================================
    private void updatePortalEntrance( float delta, AudioManager audioManager  ) {
        // =================================================
        // PLAY JUMP SOUND ONCE
        // =================================================
        entranceLanding = true;

        if (
            !entranceJumpSoundPlayed
        ) {

            audioManager.playJump();

            entranceJumpSoundPlayed =
                true;
        }


        // =================================================
        // UPDATE TIMER
        // =================================================

        entranceTimer +=
            delta;


        float t =
            entranceTimer
                /
                ENTRANCE_DURATION;


        if (t > 1f) {

            t = 1f;
        }


        // =================================================
        // MOVE OUT OF PORTAL
        // =================================================

        x =
            entranceStartX
                +
                (
                    entranceTargetX
                        -
                        entranceStartX
                )
                    *
                    t;


        y =
            entranceStartY
                +
                (
                    entranceTargetY
                        -
                        entranceStartY
                )
                    *
                    t;


        // =================================================
        // CINEMATIC JUMP ARC
        // =================================================

        z =
            (float)
                Math.sin(
                    t
                        *
                        Math.PI
                )
                *
                ENTRANCE_JUMP_HEIGHT;


        // =================================================
        // FACE DOWN
        // =================================================

        direction =
            Direction.DOWN;


        state =
            PlayerState.JUMP;


        // =================================================
        // PLAY JUMP ANIMATION
        // =================================================

        animation.update(
            delta,
            direction,
            PlayerState.JUMP
        );


        // =================================================
        // ENTRANCE FINISHED
        // =================================================

        if (t >= 1f) {

            // Exact landing position

            x =
                entranceTargetX;


            y =
                entranceTargetY;


            // Back on ground

            z =
                0f;


            // Unlock controls

            portalEntrance =
                false;


            // Return to idle

            jumping =
                false;


            moving =
                false;


            state =
                PlayerState.IDLE;


            // Immediately update idle animation

            animation.update(
                0f,
                direction,
                PlayerState.IDLE
            );
        }
    }


    // =====================================================
    // UPDATE STATE
    // =====================================================

    private void updateState() {

        if (jumping) {

            state =
                PlayerState.JUMP;

            return;
        }


        if (attacking) {

            if (
                state !=
                    PlayerState.ATTACK_2
            ) {

                state =
                    PlayerState.ATTACK;
            }

            return;
        }


        if (!moving) {

            state =
                PlayerState.IDLE;

        } else if (running) {

            state =
                PlayerState.RUN;

        } else {

            state =
                PlayerState.WALK;
        }
    }


    // =====================================================
    // FOOTSTEPS
    // =====================================================

    private void updateFootsteps(
        float delta,
        AudioManager audioManager
    ) {

        if (!moving) {

            footstepTimer =
                0f;

            return;
        }


        footstepTimer +=
            delta;


        float interval =
            running
                ? 0.23f
                : 0.35f;


        if (
            footstepTimer >=
                interval
        ) {

            audioManager.playFootstep(
                0.45f
            );


            footstepTimer =
                0f;
        }
    }


    // =====================================================
    // RENDER
    // =====================================================

    public void render(SpriteBatch batch) {

        // Red flash when Orion gets hit
        if (hitFlashTimer > 0f) {
            batch.setColor(
                1f,
                0.25f,
                0.25f,
                1f
            );
        }

        animation.render(
            batch,
            x,
            y + z
        );

        // IMPORTANT: reset color for all other entities
        batch.setColor(
            1f,
            1f,
            1f,
            1f
        );
    }

    // =====================================================
    // GET BOUNDS
    // =====================================================

    public Rectangle getBounds() {

        return createBounds(x, y);
    }

    public float getX() {
        return x;
    }

    public void triggerHitEffect() {
        hitFlashTimer = HIT_FLASH_DURATION;
    }

    public float getY() {

        return y;
    }


    public Direction getDirection() {

        return direction;
    }


    public PlayerState getState() {

        return state;
    }


    public boolean isMoving() {

        return moving;
    }

    public PlayerStats getStats() {

        return stats;
    }
    public boolean isRunning() {

        return running;
    }


    public boolean isPortalEntrance() {

        return portalEntrance;
    }


    //attacktrigger

    // =====================================================
// COMBAT
// =====================================================

    public boolean isAttacking() {
        return attacking;
    }


    public boolean canDealAttackDamage() {

        if (!attacking) {
            return false;
        }

        if (attackDamageTriggered) {
            return false;
        }

        int frame =
            animation.getCurrentFrameIndex();

        return frame >= ATTACK_DAMAGE_FRAME;
    }


    public void markAttackDamageTriggered() {
        attackDamageTriggered = true;
    }


    public float getAttackDamage() {

        if (state == PlayerState.ATTACK_2) {
            return ATTACK_2_DAMAGE;
        }

        return ATTACK_1_DAMAGE;
    }


    public Rectangle getAttackBounds() {

        Rectangle body = getBounds();

        float range = 13f;
        float thickness = 16f;

        switch (direction) {

            case UP:
                return new Rectangle(
                    body.x + body.width / 2f - thickness / 2f,
                    body.y + body.height,
                    thickness,
                    range
                );

            case DOWN:
                return new Rectangle(
                    body.x + body.width / 2f - thickness / 2f,
                    body.y - range,
                    thickness,
                    range
                );

            case LEFT:
                return new Rectangle(
                    body.x - range,
                    body.y + body.height / 2f - thickness / 2f,
                    range,
                    thickness
                );

            case RIGHT:
                return new Rectangle(
                    body.x + body.width,
                    body.y + body.height / 2f - thickness / 2f,
                    range,
                    thickness
                );

            default:
                return body;
        }
    }

    // =====================================================
    // DISPOSE
    // =====================================================

    public void dispose() {

        animation.dispose();
    }
}
