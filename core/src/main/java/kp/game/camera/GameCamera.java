package kp.game.camera;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.MathUtils;

import kp.game.constant.GameConstants;
import kp.game.entity.Player;

public class GameCamera {

    // =====================================================
    // CAMERA
    // =====================================================

    private final OrthographicCamera camera;


    // =====================================================
    // INTRO ZOOM
    // =====================================================

    private static final float INTRO_START_ZOOM = 0.2f;
    private static final float NORMAL_ZOOM = 0.3f;

    // Same duration as Orion's portal entrance
    private static final float ZOOM_DURATION = 1.6f;

    private float zoomTimer = 0f;
    private boolean introZoomFinished = false;


    // =====================================================
    // LANDING SHAKE
    // =====================================================

    private float shakeTimer = 0f;

    private static final float SHAKE_DURATION = 0.20f;
    private static final float SHAKE_STRENGTH = 2.5f;


    // =====================================================
    // CONSTRUCTOR
    // =====================================================

    public GameCamera(Player player) {

        camera = new OrthographicCamera();

        camera.setToOrtho(
            false,
            1280,
            720
        );

        // Start zoomed in
        camera.zoom = INTRO_START_ZOOM;

        camera.position.set(
            player.getX() + 16,
            player.getY() + 16,
            0
        );

        camera.update();
    }


    // =====================================================
    // UPDATE
    // =====================================================

    public void update(
        float delta,
        Player player
    ) {

        // =============================================
        // INTRO ZOOM
        // =============================================

        if (!introZoomFinished) {

            zoomTimer += delta;

            float progress =
                MathUtils.clamp(
                    zoomTimer / ZOOM_DURATION,
                    0f,
                    1f
                );


            // Smoothstep:
            // slow -> faster -> slow

            float smoothProgress =
                progress
                    * progress
                    * (3f - 2f * progress);


            camera.zoom =
                MathUtils.lerp(
                    INTRO_START_ZOOM,
                    NORMAL_ZOOM,
                    smoothProgress
                );


            if (progress >= 1f) {

                camera.zoom = NORMAL_ZOOM;

                introZoomFinished = true;
            }
        }


        // =============================================
        // CHECK ORION LANDING
        // =============================================

        if (player.consumeEntranceLanding()) {

            // Finish zoom exactly

            camera.zoom = NORMAL_ZOOM;

            introZoomFinished = true;


            // Start small shake

            shakeTimer = SHAKE_DURATION;
        }


        // =============================================
        // CAMERA FOLLOW
        // =============================================

        float halfWidth =
            camera.viewportWidth
                * camera.zoom
                / 2f;


        float halfHeight =
            camera.viewportHeight
                * camera.zoom
                / 2f;


        camera.position.x =
            MathUtils.clamp(
                player.getX() + 16,
                halfWidth,
                GameConstants.WORLD_WIDTH - halfWidth
            );


        camera.position.y =
            MathUtils.clamp(
                player.getY() + 16,
                halfHeight,
                GameConstants.WORLD_HEIGHT - halfHeight
            );


        // =============================================
        // LANDING SHAKE
        // =============================================

        if (shakeTimer > 0f) {

            shakeTimer -= delta;


            float progress =
                MathUtils.clamp(
                    shakeTimer / SHAKE_DURATION,
                    0f,
                    1f
                );


            float currentStrength =
                SHAKE_STRENGTH * progress;


            camera.position.x +=
                MathUtils.random(
                    -currentStrength,
                    currentStrength
                );


            camera.position.y +=
                MathUtils.random(
                    -currentStrength,
                    currentStrength
                );
        }


        camera.update();
    }


    // =====================================================
    // GET CAMERA
    // =====================================================

    public OrthographicCamera getCamera() {

        return camera;
    }


    // =====================================================
    // MANUAL SHAKE
    //
    // Useful later for:
    // - Boss attacks
    // - Explosions
    // - Heavy sword attacks
    // =====================================================

    public void shake() {

        shakeTimer = SHAKE_DURATION;
    }


    // =====================================================
    // CUSTOM SHAKE
    // =====================================================

    public void shake(float duration) {

        shakeTimer = duration;
    }


    // =====================================================
    // RESIZE
    // =====================================================

    public void resize(
        int width,
        int height
    ) {

        // You can add viewport handling later
        // if you switch to FitViewport.
    }
}
