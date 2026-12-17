package kp.game.ui;

import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

import kp.game.entity.Player;
import kp.game.manager.NPCManager;
import kp.game.map.MapManager;
import kp.game.state.GameState;
import kp.game.state.GameStateManager;

public class InteractionPromptUI {

    private final OrthographicCamera uiCamera;
    private final BitmapFont font;


    // =====================================================
    // CONSTRUCTOR
    // =====================================================

    public InteractionPromptUI() {

        // UI camera
        uiCamera = new OrthographicCamera();

        uiCamera.setToOrtho(
            false,
            1280,
            720
        );

        uiCamera.update();


        // Font
        font = new BitmapFont();

        font.getData().setScale(
            1.2f
        );
    }


    // =====================================================
    // RENDER
    // =====================================================

    public void render(
        SpriteBatch batch,
        Player player,
        NPCManager npcManager,
        MapManager mapManager,
        GameStateManager gameState
    ) {

        // Check if prompt should appear
        if (
            !shouldShow(
                player,
                npcManager,
                mapManager,
                gameState
            )
        ) {

            return;
        }


        // Use UI camera
        batch.setProjectionMatrix(
            uiCamera.combined
        );


        batch.begin();


        // Draw interaction text
        font.draw(
            batch,
            "Press E",
            610f,
            100f
        );


        batch.end();
    }


    // =====================================================
    // SHOULD SHOW PROMPT?
    // =====================================================

    private boolean shouldShow(
        Player player,
        NPCManager npcManager,
        MapManager mapManager,
        GameStateManager gameState
    ) {

        // =============================================
        // ONLY SHOW WHILE PLAYING
        // =============================================

        if (
            !gameState.is(
                GameState.PLAYING
            )
        ) {

            return false;
        }


        // =============================================
        // DON'T SHOW DURING PORTAL ENTRANCE
        // =============================================

        if (
            player.isPortalEntrance()
        ) {

            return false;
        }


        // =============================================
        // CHECK NEARBY NPC
        // =============================================

        if (
            npcManager.getNearbyNPC(
                player
            )
                != null
        ) {

            return true;
        }


        // =============================================
        // CHECK TILED INTERACTION OBJECTS
        // =============================================

        if (
            mapManager.getInteractionObjects()
                ==
                null
        ) {

            return false;
        }


        for (
            MapObject object :
            mapManager.getInteractionObjects()
        ) {

            if (
                object
                    instanceof
                    RectangleMapObject
            ) {

                Rectangle bounds =
                    (
                        (RectangleMapObject) object
                    )
                        .getRectangle();


                if (
                    player
                        .getBounds()
                        .overlaps(
                            bounds
                        )
                ) {

                    return true;
                }
            }
        }


        return false;
    }


    // =====================================================
    // DISPOSE
    // =====================================================

    public void dispose() {

        font.dispose();
    }
}
