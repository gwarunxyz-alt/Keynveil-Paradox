package kp.game.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;

import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;

import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;

import kp.game.Main;
import kp.game.audio.AudioManager;


public class TitleScreen implements Screen {

    // =====================================================
    // GAME
    // =====================================================

    private final Main game;


    // =====================================================
    // SCREEN SIZE
    // =====================================================

    private static final float SCREEN_WIDTH = 1280f;
    private static final float SCREEN_HEIGHT = 720f;


    // =====================================================
    // RENDERING
    // =====================================================

    private SpriteBatch batch;
    private OrthographicCamera camera;

    private BitmapFont titleFont;
    private BitmapFont menuFont;

    private GlyphLayout titleLayout;
    private GlyphLayout menuLayout;


    // =====================================================
    // BACKGROUND
    // =====================================================

    private Texture backgroundTexture;


    // =====================================================
    // AUDIO
    // =====================================================

    private AudioManager audioManager;

    private float footstepTimer = 0f;

    private static final float FOOTSTEP_INTERVAL = 0.28f;


    // =====================================================
    // ORION TEXTURES
    // =====================================================

    private Texture runTexture;
    private Texture jumpTexture;


    // =====================================================
    // ORION ANIMATIONS
    // =====================================================

    private Animation<TextureRegion> runAnimation;
    private Animation<TextureRegion> jumpAnimation;

    private TextureRegion currentFrame;


    // =====================================================
    // SPRITE SETTINGS
    // =====================================================

    private static final int FRAME_WIDTH = 64;
    private static final int FRAME_HEIGHT = 64;

    private static final float CHARACTER_WIDTH = 128f;
    private static final float CHARACTER_HEIGHT = 128f;


    // =====================================================
    // CHARACTER MOVEMENT
    // =====================================================

    private float characterX;
    private float groundY;
    private float jumpHeight = 0f;

    private static final float RUN_SPEED = 250f;


    // =====================================================
    // ANIMATION TIMER
    // =====================================================

    private float stateTime = 0f;


    // =====================================================
    // JUMP
    // =====================================================

    private boolean jumping = false;

    private float jumpTimer = 0f;

    private static final float JUMP_DURATION = 1.20f;

    private static final float MAX_JUMP_HEIGHT = 250f;

    private static final float JUMP_START_X = 440f;

    private boolean jumpSoundPlayed = false;


    // =====================================================
    // TITLE
    // =====================================================

    private boolean titleRevealed = false;


    // =====================================================
    // PRESS ENTER
    // =====================================================

    private float blinkTimer = 0f;

    private boolean showPressEnter = true;


    // =====================================================
    // CONSTRUCTOR
    // =====================================================

    public TitleScreen(Main game) {

        this.game = game;
    }


    // =====================================================
    // SHOW
    // =====================================================

    @Override
    public void show() {

        // =================================================
        // CAMERA
        // =================================================

        camera = new OrthographicCamera();

        camera.setToOrtho(
            false,
            SCREEN_WIDTH,
            SCREEN_HEIGHT
        );

        camera.update();


        // =================================================
        // SPRITE BATCH
        // =================================================

        batch = new SpriteBatch();


        // =================================================
        // AUDIO
        // =================================================

        audioManager = new AudioManager();

        audioManager.playTitleMusic();


        // =================================================
        // CUSTOM TITLE FONT
        // =================================================

        FreeTypeFontGenerator generator =
            new FreeTypeFontGenerator(
                Gdx.files.internal(
                    "fonts/Kynveil_Paradox_Display.ttf"
                )
            );


        FreeTypeFontGenerator.FreeTypeFontParameter parameter =
            new FreeTypeFontGenerator.FreeTypeFontParameter();


        // Change this if you want title bigger/smaller

        parameter.size = 90;


        titleFont =
            generator.generateFont(
                parameter
            );


        generator.dispose();


        // =================================================
        // NORMAL MENU FONT
        // =================================================

        menuFont = new BitmapFont();

        menuFont
            .getData()
            .setScale(1.5f);


        // =================================================
        // GLYPH LAYOUTS
        //
        // IMPORTANT:
        // Create these AFTER fonts are created.
        // =================================================

        titleLayout =
            new GlyphLayout(
                titleFont,
                "KYNVEIL PARADOX"
            );


        menuLayout =
            new GlyphLayout(
                menuFont,
                "PRESS ENTER TO START"
            );


        // =================================================
        // BACKGROUND
        // =================================================

        backgroundTexture =
            new Texture(
                "TitleScreen.jpg"
            );


        // =================================================
        // ORION SPRITESHEETS
        // =================================================

        runTexture =
            new Texture(
                "player/Run.png"
            );


        jumpTexture =
            new Texture(
                "player/Jump.png"
            );


        // =================================================
        // RUN ANIMATION
        // =================================================

        TextureRegion[][] runFrames =
            TextureRegion.split(
                runTexture,
                FRAME_WIDTH,
                FRAME_HEIGHT
            );


        // Row 2 = RIGHT

        runAnimation =
            new Animation<>(
                0.10f,
                runFrames[2]
            );


        // =================================================
        // JUMP ANIMATION
        // =================================================

        TextureRegion[][] jumpFrames =
            TextureRegion.split(
                jumpTexture,
                FRAME_WIDTH,
                FRAME_HEIGHT
            );


        // Row 2 = RIGHT

        jumpAnimation =
            new Animation<>(
                0.12f,
                jumpFrames[2]
            );


        jumpAnimation.setPlayMode(
            Animation.PlayMode.NORMAL
        );


        // =================================================
        // STARTING POSITION
        // =================================================

        characterX =
            -CHARACTER_WIDTH;


        groundY = 70f;


        currentFrame =
            runAnimation.getKeyFrame(
                0f,
                true
            );
    }


    // =====================================================
    // RENDER
    // =====================================================

    @Override
    public void render(float delta) {

        // =================================================
        // UPDATE TIME
        // =================================================

        stateTime += delta;


        // =================================================
        // BLINK PRESS ENTER
        // =================================================

        blinkTimer += delta;


        if (blinkTimer >= 0.6f) {

            showPressEnter =
                !showPressEnter;

            blinkTimer = 0f;
        }


        // =================================================
        // MOVE ORION
        // =================================================

        characterX +=
            RUN_SPEED * delta;


        // =================================================
        // START JUMP
        // =================================================

        if (
            !jumping
                &&
                characterX >= JUMP_START_X
                &&
                characterX < JUMP_START_X + 40f
        ) {

            jumping = true;

            jumpTimer = 0f;

            jumpSoundPlayed = false;
        }


        // =================================================
        // JUMPING
        // =================================================

        if (jumping) {

            footstepTimer = 0f;


            // =============================================
            // JUMP SOUND
            // =============================================

            if (!jumpSoundPlayed) {

                audioManager.playJump();

                jumpSoundPlayed = true;
            }


            jumpTimer += delta;


            float progress =
                jumpTimer /
                    JUMP_DURATION;


            if (progress > 1f) {

                progress = 1f;
            }


            // =============================================
            // JUMP ARC
            // =============================================

            jumpHeight =
                (float)
                    Math.sin(
                        progress *
                            Math.PI
                    )
                    *
                    MAX_JUMP_HEIGHT;


            // =============================================
            // JUMP ANIMATION
            // =============================================

            float animationTime =
                progress
                    *
                    jumpAnimation
                        .getAnimationDuration();


            currentFrame =
                jumpAnimation.getKeyFrame(
                    animationTime,
                    false
                );


            // =============================================
            // REVEAL TITLE
            // =============================================

            if (progress >= 0.30f) {

                titleRevealed = true;
            }


            // =============================================
            // LAND
            // =============================================

            if (progress >= 1f) {

                jumping = false;

                jumpHeight = 0f;

                jumpTimer = 0f;
            }
        }


        // =================================================
        // RUNNING
        // =================================================

        else {

            currentFrame =
                runAnimation.getKeyFrame(
                    stateTime,
                    true
                );


            // =============================================
            // FOOTSTEP SOUND
            // =============================================

            footstepTimer += delta;


            if (
                footstepTimer >=
                    FOOTSTEP_INTERVAL
            ) {

                audioManager.playFootstep(
                    0.45f
                );

                footstepTimer = 0f;
            }
        }


        // =================================================
        // RESET ORION
        // =================================================

        if (
            characterX >
                SCREEN_WIDTH
                    +
                    CHARACTER_WIDTH
        ) {

            characterX =
                -CHARACTER_WIDTH;


            jumping = false;

            jumpTimer = 0f;

            jumpHeight = 0f;

            jumpSoundPlayed = false;

            footstepTimer = 0f;
        }


        // =================================================
        // ENTER -> FIRST SCREEN
        // =================================================

        if (
            Gdx.input.isKeyJustPressed(
                Input.Keys.ENTER
            )
        ) {

            audioManager.stopTitleMusic();

            game.setScreen(
                new FirstScreen()
            );

            return;
        }


        // =================================================
        // CLEAR
        // =================================================

        Gdx.gl.glClearColor(
            0,
            0,
            0,
            1
        );


        Gdx.gl.glClear(
            GL20.GL_COLOR_BUFFER_BIT
        );


        // =================================================
        // PROJECTION
        // =================================================

        batch.setProjectionMatrix(
            camera.combined
        );


        batch.begin();


        // =================================================
        // 1. BACKGROUND
        // =================================================

        batch.draw(
            backgroundTexture,
            0,
            0,
            SCREEN_WIDTH,
            SCREEN_HEIGHT
        );


        // =================================================
        // 2. ORION
        //
        // Drawn before title so Orion goes
        // behind the title.
        // =================================================

        batch.draw(
            currentFrame,

            characterX,

            groundY
                +
                jumpHeight,

            CHARACTER_WIDTH,

            CHARACTER_HEIGHT
        );


        // =================================================
        // 3. CENTERED GAME TITLE
        // =================================================

        if (titleRevealed) {

            float titleX =
                (
                    SCREEN_WIDTH
                        -
                        titleLayout.width
                )
                    /
                    2f;


            titleFont.draw(
                batch,
                titleLayout,
                titleX,
                520f
            );
        }


        // =================================================
        // 4. CENTERED PRESS ENTER
        // =================================================

        if (
            titleRevealed
                &&
                showPressEnter
        ) {

            float menuX =
                (
                    SCREEN_WIDTH
                        -
                        menuLayout.width
                )
                    /
                    2f;


            menuFont.draw(
                batch,
                menuLayout,
                menuX,
                300f
            );
        }


        batch.end();
    }


    // =====================================================
    // RESIZE
    // =====================================================

    @Override
    public void resize(
        int width,
        int height
    ) {

    }


    // =====================================================
    // PAUSE
    // =====================================================

    @Override
    public void pause() {

    }


    // =====================================================
    // RESUME
    // =====================================================

    @Override
    public void resume() {

    }


    // =====================================================
    // HIDE
    // =====================================================

    @Override
    public void hide() {

        if (audioManager != null) {

            audioManager.stopTitleMusic();
        }
    }


    // =====================================================
    // DISPOSE
    // =====================================================

    @Override
    public void dispose() {

        if (backgroundTexture != null) {

            backgroundTexture.dispose();
        }


        if (runTexture != null) {

            runTexture.dispose();
        }


        if (jumpTexture != null) {

            jumpTexture.dispose();
        }


        if (batch != null) {

            batch.dispose();
        }


        if (titleFont != null) {

            titleFont.dispose();
        }


        if (menuFont != null) {

            menuFont.dispose();
        }


        if (audioManager != null) {

            audioManager.dispose();
        }
    }
}
