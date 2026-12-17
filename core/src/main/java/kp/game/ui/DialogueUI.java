package kp.game.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

public class DialogueUI {

    // =====================================================
    // UI COMPONENTS
    // =====================================================

    private final OrthographicCamera uiCamera;
    private final ShapeRenderer shapeRenderer;
    private final BitmapFont font;


    // =====================================================
    // DIALOGUE BOX SETTINGS
    // =====================================================

    private static final float SCREEN_WIDTH = 1280f;
    private static final float SCREEN_HEIGHT = 720f;

    private static final float BOX_WIDTH = 800f;
    private static final float BOX_HEIGHT = 180f;

    private static final float BOX_Y = 60f;


    // =====================================================
    // CONSTRUCTOR
    // =====================================================

    public DialogueUI() {

        // UI camera
        uiCamera = new OrthographicCamera();

        uiCamera.setToOrtho(
            false,
            SCREEN_WIDTH,
            SCREEN_HEIGHT
        );

        uiCamera.update();


        // Shape renderer
        shapeRenderer = new ShapeRenderer();


        // Font
        font = new BitmapFont();

        font.getData().setScale(
            1.5f
        );
    }


    // =====================================================
    // RENDER
    // =====================================================

    public void render(
        SpriteBatch batch,
        boolean showDialogue,
        String message,
        String speakerName
    ) {

        // Do nothing if there is no dialogue
        if (
            !showDialogue
                ||
                message == null
                ||
                message.isEmpty()
        ) {

            return;
        }


        float boxX =
            (SCREEN_WIDTH - BOX_WIDTH)
                / 2f;


        // =================================================
        // DRAW DIALOGUE BOX
        // =================================================

        drawBackground(
            boxX
        );


        // =================================================
        // DRAW DIALOGUE TEXT
        // =================================================

        drawText(
            batch,
            boxX,
            message,
            speakerName
        );
    }


    // =====================================================
    // DRAW BACKGROUND
    // =====================================================

    private void drawBackground(
        float boxX
    ) {

        // Enable transparency

        Gdx.gl.glEnable(
            GL20.GL_BLEND
        );


        Gdx.gl.glBlendFunc(
            GL20.GL_SRC_ALPHA,
            GL20.GL_ONE_MINUS_SRC_ALPHA
        );


        shapeRenderer.setProjectionMatrix(
            uiCamera.combined
        );


        // =================================================
        // BLACK TRANSPARENT BACKGROUND
        // =================================================

        shapeRenderer.begin(
            ShapeRenderer.ShapeType.Filled
        );


        shapeRenderer.setColor(
            0f,
            0f,
            0f,
            0.80f
        );


        shapeRenderer.rect(
            boxX,
            BOX_Y,
            BOX_WIDTH,
            BOX_HEIGHT
        );


        shapeRenderer.end();


        // =================================================
        // WHITE DOUBLE BORDER
        // =================================================

        shapeRenderer.begin(
            ShapeRenderer.ShapeType.Line
        );


        shapeRenderer.setColor(
            1f,
            1f,
            1f,
            0.9f
        );


        // Outer border

        shapeRenderer.rect(
            boxX,
            BOX_Y,
            BOX_WIDTH,
            BOX_HEIGHT
        );


        // Inner border

        shapeRenderer.rect(
            boxX + 5f,
            BOX_Y + 5f,
            BOX_WIDTH - 10f,
            BOX_HEIGHT - 10f
        );


        shapeRenderer.end();


        Gdx.gl.glDisable(
            GL20.GL_BLEND
        );
    }


    // =====================================================
    // DRAW TEXT
    // =====================================================

    private void drawText(
        SpriteBatch batch,
        float boxX,
        String message,
        String speakerName
    ) {

        batch.setProjectionMatrix(
            uiCamera.combined
        );


        batch.begin();


        // =================================================
        // SPEAKER NAME
        // =================================================

        if (
            speakerName != null
                &&
                !speakerName.isEmpty()
        ) {

            font.draw(
                batch,
                speakerName,
                boxX + 30f,
                BOX_Y
                    + BOX_HEIGHT
                    - 25f
            );
        }


        // =================================================
        // DIALOGUE MESSAGE
        // =================================================

        font.draw(
            batch,

            "\""
                + message
                + "\"",

            boxX + 30f,

            BOX_Y
                + BOX_HEIGHT
                - 70f,

            BOX_WIDTH - 60f,

            -1,

            true
        );


        // =================================================
        // CONTINUE TEXT
        // =================================================

        font.draw(
            batch,
            "Press E to continue",

            boxX
                + BOX_WIDTH
                - 220f,

            BOX_Y + 25f
        );


        batch.end();
    }


    // =====================================================
    // RESIZE
    // =====================================================

    public void resize(
        int width,
        int height
    ) {

        // Can be upgraded later to use a Viewport.
    }


    // =====================================================
    // DISPOSE
    // =====================================================

    public void dispose() {

        font.dispose();

        shapeRenderer.dispose();
    }
}
