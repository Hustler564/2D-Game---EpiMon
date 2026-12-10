package com.shadowforge.view.audio;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;

/**
 * Joue la musique du jeu : une piste à la fois, en boucle.
 *
 * <p>Si un fichier audio manque ou ne peut pas être lu, le jeu continue
 * simplement sans musique.</p>
 */
public class MusicPlayer {

    /** Musique du menu et de l'exploration. */
    public static final String EXPLORATION = "explore.ogg";

    /** Musique des combats. */
    public static final String BATTLE = "battle.ogg";

    private static final String FOLDER = "audio/";
    private static final float VOLUME = 0.4f;

    private Music current;
    private String currentFile;
    private boolean muted;

    /**
     * Lance une piste en boucle. Ne fait rien si elle est déjà en cours.
     *
     * @param file nom du fichier dans {@code assets/audio}
     */
    public void play(String file) {
        if (file.equals(currentFile)) {
            return;
        }

        stop();
        currentFile = file;

        try {
            current = Gdx.audio.newMusic(Gdx.files.internal(FOLDER + file));
            current.setLooping(true);
            current.setVolume(muted ? 0f : VOLUME);
            current.play();
        } catch (RuntimeException exception) {
            Gdx.app.error("MusicPlayer", "Cannot play " + file, exception);
            current = null;
        }
    }

    /** Coupe ou remet le son. */
    public void toggleMute() {
        muted = !muted;
        if (current != null) {
            current.setVolume(muted ? 0f : VOLUME);
        }
    }

    /** Arrête la musique et libère le fichier. À appeler à la fermeture du jeu. */
    public void dispose() {
        stop();
    }

    private void stop() {
        if (current != null) {
            current.stop();
            current.dispose();
            current = null;
        }
    }
}
