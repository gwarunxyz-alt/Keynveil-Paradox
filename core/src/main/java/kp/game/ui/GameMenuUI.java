package kp.game.ui;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public class GameMenuUI {

    // =====================================================
    // UI
    // =====================================================

    private final OrthographicCamera uiCamera;
    private final BitmapFont font;


    // =====================================================
    // SCREEN SIZE
    // =====================================================

    private static final float SCREEN_WIDTH = 1280f;
    private static final float SCREEN_HEIGHT = 720f;


    // =====================================================
    // CONSTRUCTOR
    // =====================================================

    public GameMenuUI() {

        // Create separate UI camera
        uiCamera = new OrthographicCamera();

        uiCamera.setToOrtho(
            false,
            SCREEN_WIDTH,
            SCREEN_HEIGHT
        );

        uiCamera.update();


        // Create menu font
        font = new BitmapFont();

        font.getData().setScale(
            1.5f
        );
    }


    // =====================================================
    // RENDER MENU
    // =====================================================

    public void render(
        SpriteBatch batch,
        boolean showMenu
    ) {

        // Don't render if menu is closed
        if (!showMenu) {
            return;
        }


        // Use UI camera
        batch.setProjectionMatrix(
            uiCamera.combined
        );


        batch.begin();


        // =================================================
        // GAME TITLE
        // =================================================

        font.draw(
            batch,
            "KYNVEIL PARADOX",
            540f,
            520f
        );


        // =================================================
        // INVENTORY
        // =================================================

        font.draw(
            batch,
            "Inventory",
            580f,
            440f
        );


        // =================================================
        // EQUIPMENT
        // =================================================

        font.draw(
            batch,
            "Equipment",
            580f,
            400f
        );


        // =================================================
        // SKILLS
        // =================================================

        font.draw(
            batch,
            "Skills",
            580f,
            360f
        );


        // =================================================
        // QUESTS
        // =================================================

        font.draw(
            batch,
            "Quests",
            580f,
            320f
        );


        // =================================================
        // CLOSE MESSAGE
        // =================================================

        font.draw(
            batch,
            "Press TAB to close",
            550f,
            200f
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

        // We can add Viewport support later.
    }


    // =====================================================
    // DISPOSE
    // =====================================================

    public void dispose() {

        font.dispose();
    }
}
