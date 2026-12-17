package kp.game.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

import kp.game.audio.AudioManager;
import kp.game.camera.GameCamera;
import kp.game.entity.NPC;
import kp.game.entity.Player;
import kp.game.entity.enemy.EnemyManager;
import kp.game.input.InputHandler;
import kp.game.interaction.InteractionManager;
import kp.game.manager.EntityRenderManager;
import kp.game.manager.NPCManager;
import kp.game.map.MapManager;
import kp.game.state.GameState;
import kp.game.state.GameStateManager;
import kp.game.ui.DialogueUI;
import kp.game.ui.GameMenuUI;
import kp.game.ui.InteractionPromptUI;
import kp.game.ui.PlayerHUD;
import kp.game.combat.PlayerDamageSystem;

public class FirstScreen implements Screen {

    private Player player;

    private NPCManager npcManager;
    private EntityRenderManager entityRenderManager;
    private MapManager mapManager;
    private PlayerDamageSystem playerDamageSystem;
    private InteractionManager interactionManager;
    private InteractionPromptUI interactionPromptUI;

    private GameStateManager gameState;

    private AudioManager audioManager;

    private GameCamera gameCamera;

    private OrthographicCamera camera;

    private InputHandler inputHandler;

    private SpriteBatch batch;

    private DialogueUI dialogueUI;

    private GameMenuUI gameMenuUI;

    private PlayerHUD playerHUD;

    private NPC currentNPC = null;

    private String message = "";

    private boolean showDialogue = false;

    private BitmapFont debugFont;

    private float fpsTimer = 0f;

    private int frames = 0;

    private int fps = 0;

    private long drawTime = 0;
    private EnemyManager enemyManager;

    // =====================================================
    // SHOW
    // =====================================================

    @Override
    public void show() {
        entityRenderManager = new EntityRenderManager();
        enemyManager = new EnemyManager();

        playerDamageSystem =  new PlayerDamageSystem();

        // =============================================
        // RENDERING
        // =============================================

        batch = new SpriteBatch();


        // =============================================
        // GAME STATE
        // =============================================

        gameState = new GameStateManager();


        // =============================================
        // AUDIO
        // =============================================

        audioManager = new AudioManager();

        audioManager.playMusic();
        // =============================================
        // MAP
        // =============================================

        mapManager = new MapManager();

        // =============================================
        // INTERACTION
        // =============================================

        interactionManager = new InteractionManager();

        // =============================================
        // NPC MANAGER
        // =============================================

        npcManager = new NPCManager();

        // =============================================
        // PLAYER
        // =============================================

        player = new Player();

        // INPUT

        inputHandler =new InputHandler();

        Gdx.input.setInputProcessor(
            inputHandler
        );

        // CAMERA

        gameCamera =  new GameCamera( player );

        camera = gameCamera.getCamera();

        // UI

        dialogueUI = new DialogueUI();
        gameMenuUI = new GameMenuUI();
        playerHUD = new PlayerHUD();
        interactionPromptUI = new InteractionPromptUI();

        // =============================================
        // DEBUG FONT
        // =============================================

        debugFont =   new BitmapFont();


        debugFont.getData().setScale(0.7f );
    }


    // =====================================================
    // RENDER
    // =====================================================

    @Override
    public void render(float delta) {

        long startTime =
            System.nanoTime();

        // =================================================
        // FPS
        // =================================================

        updateFPS(delta);
// PLAYER DAMAGE SYSTEM
        playerDamageSystem.update(delta);

        // MENU INPUT

        handleMenu();

        // UPDATE GAME

        updateGame(delta);

        // HANDLE INTERACTION

        handleInteraction();

        // UPDATE CAMERA

        gameCamera.update( delta,player );

        // CLEAR SCREEN

        Gdx.gl.glClearColor( 0f,0f,0f, 1f );


        Gdx.gl.glClear(  GL20.GL_COLOR_BUFFER_BIT );

        // RENDER WORLD

        renderWorld();

        // RENDER UI

        renderUI();

        if (Gdx.input.isKeyJustPressed(Input.Keys.H)) {
            playerDamageSystem.damagePlayer(player, 10f);
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.M)) {
            player.getStats().useMana(10f);
        }

        // DRAW TIME

        drawTime = (System.nanoTime() - startTime )/ 1_000_000;
    }
    // UPDATE GAME

    private void updateGame(float delta) {

        // ONLY UPDATE WHILE PLAYING
        if (!gameState.is(GameState.PLAYING)) {
            return;
        }

        // PLAYER
        player.update(delta, inputHandler, mapManager, audioManager, npcManager.getNPCs(), enemyManager);
        // NPCS
        npcManager.update(delta);
        // ENEMIES
        enemyManager.update(delta, player);
        // COMBAT HIT DETECTION
        enemyManager.updateCombat(player);

    }
    // =====================================================
    // HANDLE MENU
    // =====================================================

    private void handleMenu() {

        if (!inputHandler.menu) {
            return;
        }
        inputHandler.menu = false;

        // =============================================
        // OPEN MENU
        // =============================================

        if (gameState.is(GameState.PLAYING)) {

            if ( player.isPortalEntrance() ) {
                return;
            }

            gameState.setState(GameState.MENU );

            return;
        }

        // =============================================
        // CLOSE MENU
        // =============================================

        if ( gameState.is(  GameState.MENU ) ) {

            gameState.setState( GameState.PLAYING);
        }
    }

    // HANDLE INTERACTION

    private void handleInteraction() {

        if (!inputHandler.interact) {
            return;
        }

        // Consume input

        inputHandler.interact =  false;

        if ( player.isPortalEntrance() ) {
            return;
        }
        audioManager.playInteract();


        if ( gameState.is(   GameState.DIALOGUE  ) &&  currentNPC != null ) {
            continueNPCDialogue();
            return;
        }


        if (
            gameState.is(
                GameState.DIALOGUE
            )
        ) {

            closeDialogue();

            return;
        }


        // =================================================
        // START NEW INTERACTION
        // =================================================

        if (
            gameState.is(
                GameState.PLAYING
            )
        ) {

            startInteraction();
        }
    }


    // =====================================================
    // START INTERACTION
    // =====================================================

    private void startInteraction() {

        // =================================================
        // CHECK NPC FIRST
        // =================================================

        NPC nearbyNPC =
            npcManager.getNearbyNPC(
                player
            );


        if (
            nearbyNPC != null
        ) {

            startNPCDialogue(
                nearbyNPC
            );

            return;
        }


        // =================================================
        // CHECK MAP INTERACTION
        // =================================================

        message =interactionManager.interact(player.getBounds(), mapManager.getInteractionObjects());


        if (
            message != null
                &&
                !message.isEmpty()
        ) {

            currentNPC =
                null;


            showDialogue =
                true;


            gameState.setState(
                GameState.DIALOGUE
            );
        }
    }


    // =====================================================
    // START NPC DIALOGUE
    // =====================================================

    private void startNPCDialogue(
        NPC npc
    ) {

        currentNPC =
            npc;


        // NPC faces Orion

        currentNPC.facePlayer(
            player
        );


        // Refresh direction frame

        currentNPC.update(
            0f
        );


        // Get first dialogue

        message =
            currentNPC
                .getCurrentDialogue();


        showDialogue =
            true;


        gameState.setState(
            GameState.DIALOGUE
        );
    }


    // =====================================================
    // CONTINUE NPC DIALOGUE
    // =====================================================

    private void continueNPCDialogue() {

        currentNPC.interact( player );


        // =================================================
        // DIALOGUE FINISHED
        // =================================================

        if (currentNPC.isDialogueFinished() ) {

            // =============================================
            // HOODED MAN SPECIAL EVENT
            // =============================================

            if ( currentNPC ==npcManager.getHoodedMan() ) {

                npcManager.getHoodedMan().hide();
            }

            closeDialogue();

            return;
        }

        // =================================================
        // GET NEXT DIALOGUE
        // =================================================

        message =currentNPC.getCurrentDialogue();
    }


    // CLOSE DIALOGUE

    private void closeDialogue() {
        showDialogue =false;
        message =  "";
        currentNPC =  null;
        gameState.setState( GameState.PLAYING );
    }

    // RENDER WORLD

    private void renderWorld() {

        // =====================================================
        // MAP
        // =====================================================

        mapManager.getRenderer().setView(camera);

        mapManager.getRenderer().render();


        // =====================================================
        // SET WORLD CAMERA
        // =====================================================

        batch.setProjectionMatrix(camera.combined);

        // =====================================================
        // START DRAWING ENTITIES
        // =====================================================

        batch.begin();


        // =====================================================
        // NPCS
        // =====================================================

        entityRenderManager.render(
            batch,
            player,
            npcManager,
            enemyManager
        );

        // =====================================================
        // DEBUG INFO
        // =====================================================

        debugFont.draw(
            batch,
            "FPS : " + fps,
            camera.position.x - 180,
            camera.position.y + 150
        );


        debugFont.draw(
            batch,
            "Draw Time : "
                + drawTime
                + " ms",
            camera.position.x - 180,
            camera.position.y + 130
        );


        // =====================================================
        // STOP DRAWING
        // =====================================================

        batch.end();

        enemyManager.renderHealthBars(camera.combined);
    }



    // =====================================================
    // RENDER UI
    // =====================================================

    private void renderUI() {

        // =============================================
        // PLAYER HUD
        // =============================================

        playerHUD.render(batch, player.getStats().getHealth(), player.getStats().getMaxHealth(), player.getStats().getMana(), player.getStats().getMaxMana());

        interactionPromptUI.render(batch, player, npcManager, mapManager, gameState);
        // =============================================
        // DIALOGUE
        // =============================================

        String speakerName = currentNPC != null ? currentNPC.getName() : "";

        dialogueUI.render(batch,showDialogue, message, speakerName);
        // =============================================
        // MENU
        // =============================================

        gameMenuUI.render(batch, gameState.is(GameState.MENU));
    }

    // =====================================================
    // UPDATE FPS
    // =====================================================

    private void updateFPS(float delta) {
        fpsTimer += delta;
        frames++;

        if (fpsTimer >= 1f) {
            fps = frames;
            frames = 0;
            fpsTimer = 0f;
        }
    }

    // =====================================================
    // RESIZE
    // =====================================================

    @Override
    public void resize(int width, int height) {
        gameCamera.resize(width,height);
        dialogueUI.resize(width, height);
        gameMenuUI.resize(width, height);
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

    }


    // =====================================================
    // DISPOSE
    // =====================================================

    @Override
    public void dispose() {


        if (dialogueUI != null) {
            dialogueUI.dispose();
        }

        if (interactionPromptUI != null) {
            interactionPromptUI.dispose();
        }

        if (gameMenuUI != null) {
            gameMenuUI.dispose();
        }

        if (playerHUD != null) {
            playerHUD.dispose();
        }



        if (player != null) {
            player.dispose();
        }


        if (npcManager != null) {
            npcManager.dispose();
        }

        if (enemyManager != null) {
            enemyManager.dispose();
        }

        if (audioManager != null) {
            audioManager.dispose();
        }


        if (batch != null) {
            batch.dispose();
        }


        if (mapManager != null) {
            mapManager.dispose();
        }


        if (debugFont != null) {
            debugFont.dispose();
        }
    }
}
