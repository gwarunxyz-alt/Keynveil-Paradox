package kp.game.audio;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;

public class AudioManager {

    private Music backgroundMusic;
    private Music titleMusic;

    private Sound footstep;
    private Sound jumpSound;
    private Sound interact;


    public AudioManager() {

        // =========================================
        // GAME MUSIC
        // =========================================

        backgroundMusic = Gdx.audio.newMusic(
            Gdx.files.internal("Audio/theme1.mp3")
        );

        backgroundMusic.setLooping(true);
        backgroundMusic.setVolume(0.4f);


        // =========================================
        // TITLE SCREEN MUSIC
        // =========================================

        titleMusic = Gdx.audio.newMusic(
            Gdx.files.internal("Audio/TitleScreen.mp3")
        );

        titleMusic.setLooping(true);
        titleMusic.setVolume(0.5f);


        // =========================================
        // SOUND EFFECTS
        // =========================================

        footstep = Gdx.audio.newSound(
            Gdx.files.internal("Audio/sfx/Footstep.mp3")
        );

        jumpSound = Gdx.audio.newSound(
            Gdx.files.internal("Audio/sfx/jump.mp3")
        );

        interact = Gdx.audio.newSound(
            Gdx.files.internal("Audio/sfx/interact1.mp3")
        );
    }


    // =========================================
    // GAME MUSIC
    // =========================================

    public void playMusic() {

        if (!backgroundMusic.isPlaying()) {
            backgroundMusic.play();
        }
    }


    public void stopMusic() {

        if (backgroundMusic.isPlaying()) {
            backgroundMusic.stop();
        }
    }


    // =========================================
    // TITLE MUSIC
    // =========================================

    public void playTitleMusic() {

        if (!titleMusic.isPlaying()) {
            titleMusic.play();
        }
    }


    public void stopTitleMusic() {

        if (titleMusic.isPlaying()) {
            titleMusic.stop();
        }
    }


    // =========================================
    // SOUND EFFECTS
    // =========================================

    public void playFootstep(float volume) {

        footstep.play(volume);
    }


    public void playJump() {

        jumpSound.play(0.7f);
    }


    public void playInteract() {

        interact.play(0.6f);
    }


    // =========================================
    // DISPOSE
    // =========================================

    public void dispose() {

        if (titleMusic != null) {
            titleMusic.stop();
            titleMusic.dispose();
        }

        if (backgroundMusic != null) {
            backgroundMusic.stop();
            backgroundMusic.dispose();
        }

        footstep.dispose();
        jumpSound.dispose();
        interact.dispose();
    }
}
