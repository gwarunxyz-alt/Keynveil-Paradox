package kp.game.entity;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;

public abstract class NPC {

    // =====================================================
    // BASIC NPC DATA
    // =====================================================

    protected String name;

    protected float x;
    protected float y;

    protected Direction direction;

    protected boolean moving;
    protected boolean visible;
    protected boolean canInteract;


    // =====================================================
    // COLLISION
    // =====================================================

    protected Rectangle bounds;

    // Collision around the NPC's lower body / feet
    protected static final float COLLISION_OFFSET_X = 3f;
    protected static final float COLLISION_OFFSET_Y = 0f;

    protected static final float COLLISION_WIDTH = 22f;
    protected static final float COLLISION_HEIGHT = 14f;


    // =====================================================
    // INTERACTION
    // =====================================================

    protected float interactionRange = 40f;


    // =====================================================
    // DIALOGUE
    // =====================================================

    protected String[] dialogue;

    protected int dialogueIndex = 0;


    // =====================================================
    // CONSTRUCTOR
    // =====================================================

    public NPC(
        String name,
        float x,
        float y
    ) {

        this.name = name;

        this.x = x;
        this.y = y;

        direction = Direction.DOWN;

        moving = false;

        visible = true;

        canInteract = true;


        // Create collision box
        bounds = new Rectangle(
            x + COLLISION_OFFSET_X,
            y + COLLISION_OFFSET_Y,
            COLLISION_WIDTH,
            COLLISION_HEIGHT
        );
    }


    // =====================================================
    // METHODS EACH NPC MUST HAVE
    // =====================================================

    public abstract void update(float delta);


    public abstract void render(
        SpriteBatch batch
    );


    public abstract void interact(
        Player player
    );


    // =====================================================
    // FACE PLAYER
    // =====================================================

    public void facePlayer(Player player) {

        if (player == null) {
            return;
        }


        float differenceX =
            player.getX() - x;


        float differenceY =
            player.getY() - y;


        // Check which axis has the bigger distance
        if (Math.abs(differenceX) >
            Math.abs(differenceY)) {

            // Player is mostly left/right

            if (differenceX > 0) {

                direction =
                    Direction.RIGHT;

            } else {

                direction =
                    Direction.LEFT;
            }

        } else {

            // Player is mostly above/below

            if (differenceY > 0) {

                direction =
                    Direction.UP;

            } else {

                direction =
                    Direction.DOWN;
            }
        }


        // NPC stops during interaction
        moving = false;
    }


    // =====================================================
    // CHECK IF PLAYER IS NEARBY
    // =====================================================

    public boolean isPlayerNearby(
        Player player
    ) {

        if (!visible ||
            !canInteract ||
            player == null) {

            return false;
        }


        // Use the center of both collision boxes

        Rectangle playerBounds =
            player.getBounds();


        Rectangle npcBounds =
            getBounds();


        float playerCenterX =
            playerBounds.x +
                playerBounds.width / 2f;


        float playerCenterY =
            playerBounds.y +
                playerBounds.height / 2f;


        float npcCenterX =
            npcBounds.x +
                npcBounds.width / 2f;


        float npcCenterY =
            npcBounds.y +
                npcBounds.height / 2f;


        float differenceX =
            Math.abs(
                playerCenterX -
                    npcCenterX
            );


        float differenceY =
            Math.abs(
                playerCenterY -
                    npcCenterY
            );


        return differenceX <= interactionRange
            && differenceY <= interactionRange;
    }


    // =====================================================
    // SET DIALOGUE
    // =====================================================

    protected void setDialogue(
        String[] dialogue
    ) {

        this.dialogue = dialogue;

        dialogueIndex = 0;
    }


    // =====================================================
    // GET CURRENT DIALOGUE
    // =====================================================

    public String getCurrentDialogue() {

        if (dialogue == null ||
            dialogue.length == 0) {

            return "";
        }


        if (dialogueIndex < 0 ||
            dialogueIndex >= dialogue.length) {

            return "";
        }


        return dialogue[
            dialogueIndex
            ];
    }


    // =====================================================
    // NEXT DIALOGUE
    // =====================================================

    protected void nextDialogue() {

        if (dialogue == null ||
            dialogue.length == 0) {

            return;
        }


        if (dialogueIndex <
            dialogue.length) {

            dialogueIndex++;
        }
    }


    // =====================================================
    // IS CURRENT LINE THE LAST LINE?
    // =====================================================

    public boolean isLastDialogue() {

        if (dialogue == null ||
            dialogue.length == 0) {

            return true;
        }


        return dialogueIndex ==
            dialogue.length - 1;
    }


    // =====================================================
    // IS THE ENTIRE CONVERSATION FINISHED?
    // =====================================================

    public boolean isDialogueFinished() {

        if (dialogue == null ||
            dialogue.length == 0) {

            return true;
        }


        return dialogueIndex >=
            dialogue.length;
    }


    // =====================================================
    // RESET CONVERSATION
    // =====================================================

    public void resetDialogue() {

        dialogueIndex = 0;
    }


    // =====================================================
    // COLLISION BOUNDS
    // =====================================================

    protected void updateBounds() {

        bounds.set(
            x + COLLISION_OFFSET_X,
            y + COLLISION_OFFSET_Y,
            COLLISION_WIDTH,
            COLLISION_HEIGHT
        );
    }


    public Rectangle getBounds() {

        updateBounds();

        return bounds;
    }


    // =====================================================
    // SHOW NPC
    // =====================================================

    public void show() {

        visible = true;

        canInteract = true;
    }


    // =====================================================
    // HIDE NPC
    // =====================================================

    public void hide() {

        visible = false;

        moving = false;

        canInteract = false;
    }


    // =====================================================
    // STOP MOVING
    // =====================================================

    protected void stopMoving() {

        moving = false;
    }


    // =====================================================
    // INTERACTION CONTROL
    // =====================================================

    public void setCanInteract(
        boolean canInteract
    ) {

        this.canInteract =
            canInteract;
    }


    public boolean canInteract() {

        return canInteract;
    }


    // =====================================================
    // GETTERS
    // =====================================================

    public String getName() {

        return name;
    }


    public float getX() {

        return x;
    }


    public float getY() {

        return y;
    }


    public Direction getDirection() {

        return direction;
    }


    public boolean isMoving() {

        return moving;
    }


    public boolean isVisible() {

        return visible;
    }
}
