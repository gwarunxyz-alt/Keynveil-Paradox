package kp.game.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;

public class PlayerHUD {

    // =====================================================
    // TEXTURES
    // =====================================================

    private final Texture hudTexture;
    private final Texture pixel;

    private final OrthographicCamera uiCamera;


    // =====================================================
    // HUD POSITION AND SIZE
    // =====================================================

    private static final float HUD_X = 15f;
    private static final float HUD_Y = 590f;

    private static final float HUD_WIDTH = 440f;
    private static final float HUD_HEIGHT = 136f;


    // =====================================================
    // BAR POSITION
    // =====================================================

    private static final float BAR_X =
        HUD_X + 124f;

    // Upper bar
    private static final float HEALTH_Y =
        HUD_Y + 72f;

    // Lower bar
    private static final float MANA_Y =
        HUD_Y + 35f;

    private static final float BAR_WIDTH = 280f;

    private static final float BAR_HEIGHT = 19f;


    // =====================================================
    // BLACK BACKGROUND
    //
    // Slightly larger than colored bars.
    // This completely hides the transparent game background.
    // =====================================================

    private static final float BLACK_X =
        BAR_X - 3f;

    private static final float BLACK_WIDTH =
        BAR_WIDTH + 6f;

    private static final float BLACK_HEIGHT =
        BAR_HEIGHT + 6f;

    private static final float BLACK_HEALTH_Y =
        HEALTH_Y - 3f;

    private static final float BLACK_MANA_Y =
        MANA_Y - 3f;


    // =====================================================
    // CONSTRUCTOR
    // =====================================================

    public PlayerHUD() {

        // Load transparent HUD frame
        hudTexture = new Texture(
            "ui/PlayerHudUI.png"
        );

        hudTexture.setFilter(
            Texture.TextureFilter.Nearest,
            Texture.TextureFilter.Nearest
        );


        // =================================================
        // CREATE WHITE PIXEL
        //
        // We can recolor this pixel to create rectangles.
        // =================================================

        Pixmap pixmap = new Pixmap(
            1,
            1,
            Pixmap.Format.RGBA8888
        );

        pixmap.setColor(Color.WHITE);
        pixmap.fill();

        pixel = new Texture(pixmap);

        pixel.setFilter(
            Texture.TextureFilter.Nearest,
            Texture.TextureFilter.Nearest
        );

        pixmap.dispose();


        // =================================================
        // UI CAMERA
        // =================================================

        uiCamera = new OrthographicCamera();

        uiCamera.setToOrtho(
            false,
            1280f,
            720f
        );

        uiCamera.update();
    }


    // =====================================================
    // RENDER
    // =====================================================

    public void render(
        SpriteBatch batch,
        float health,
        float maxHealth,
        float mana,
        float maxMana
    ) {

        // =================================================
        // CALCULATE HEALTH %
        // =================================================

        float healthPercent =
            maxHealth > 0
                ? health / maxHealth
                : 0f;

        healthPercent = MathUtils.clamp(
            healthPercent,
            0f,
            1f
        );


        // =================================================
        // CALCULATE MANA %
        // =================================================

        float manaPercent =
            maxMana > 0
                ? mana / maxMana
                : 0f;

        manaPercent = MathUtils.clamp(
            manaPercent,
            0f,
            1f
        );


        // =================================================
        // UI CAMERA
        // =================================================

        batch.setProjectionMatrix(
            uiCamera.combined
        );

        batch.begin();


        // =================================================
        // BLACK BACKGROUND BEHIND HEALTH SLOT
        // =================================================

        batch.setColor(
            0f,
            0f,
            0f,
            1f
        );

        batch.draw(
            pixel,
            BLACK_X,
            BLACK_HEALTH_Y,
            BLACK_WIDTH,
            BLACK_HEIGHT
        );


        // =================================================
        // BLACK BACKGROUND BEHIND MANA SLOT
        // =================================================

        batch.draw(
            pixel,
            BLACK_X,
            BLACK_MANA_Y,
            BLACK_WIDTH,
            BLACK_HEIGHT
        );


        // =================================================
        // RED HEALTH
        // =================================================

        batch.setColor(
            0.90f,
            0.03f,
            0.03f,
            1f
        );

        batch.draw(
            pixel,
            BAR_X,
            HEALTH_Y,
            BAR_WIDTH * healthPercent,
            BAR_HEIGHT
        );


        // =================================================
        // BLUE MANA
        // =================================================

        batch.setColor(
            0.02f,
            0.45f,
            0.95f,
            1f
        );

        batch.draw(
            pixel,
            BAR_X,
            MANA_Y,
            BAR_WIDTH * manaPercent,
            BAR_HEIGHT
        );


        // =================================================
        // RESET COLOR
        // =================================================

        batch.setColor(Color.WHITE);


        // =================================================
        // DRAW TRANSPARENT HUD PNG LAST
        //
        // The black rectangles remain behind the transparent
        // bar slots while the wooden frame appears on top.
        // =================================================

        batch.draw(
            hudTexture,
            HUD_X,
            HUD_Y,
            HUD_WIDTH,
            HUD_HEIGHT
        );


        batch.end();
    }


    // =====================================================
    // DISPOSE
    // =====================================================

    public void dispose() {

        hudTexture.dispose();
        pixel.dispose();
    }
}
