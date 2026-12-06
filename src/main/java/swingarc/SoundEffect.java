package swingarc;

import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.util.Duration;

import java.net.URL;

public class SoundEffect {
    private static MediaPlayer bgmPlayer;
    private static double masterVolume = 1.0;

    private MediaPlayer mediaPlayer;

    public SoundEffect(String resourcePath) {
        URL resource = getClass().getResource(resourcePath);
        if (resource == null) {
            System.err.println("Sound resource not found: " + resourcePath);
            return;
        }

        Media sound = new Media(resource.toExternalForm());
        mediaPlayer = new MediaPlayer(sound);
        mediaPlayer.setVolume(masterVolume);
    }

    /**
     * Plays the instance's audio from the start at the current master volume.
     */
    public void play() {
        if (mediaPlayer != null) {
            mediaPlayer.setVolume(masterVolume);
            mediaPlayer.seek(Duration.ZERO);
            mediaPlayer.play();
        }
    }

    /**
     * Stops the instance's audio playback.
     */
    public void stop() {
        if (mediaPlayer != null) {
            mediaPlayer.stop();
        }
    }

    /**
     * Starts looping background music once across all scenes.
     */
    public static void startBackgroundMusic(String resourcePath) {
        if (bgmPlayer != null) {
            return;
        }
        URL resource = SoundEffect.class.getResource(resourcePath);
        if (resource == null) {
            System.err.println("Background music resource not found: " + resourcePath);
            return;
        }

        Media music = new Media(resource.toExternalForm());
        bgmPlayer = new MediaPlayer(music);
        bgmPlayer.setCycleCount(MediaPlayer.INDEFINITE);
        bgmPlayer.setVolume(masterVolume);
        bgmPlayer.play();
    }

    /**
     * Updates the global volume (0.0 to 1.0) for background music and future SFX.
     */
    public static void setVolume(double volumeZeroToOne) {
        masterVolume = Math.max(0.0, Math.min(1.0, volumeZeroToOne));
        if (bgmPlayer != null) {
            bgmPlayer.setVolume(masterVolume);
        }
    }

    /**
     * @return the current global volume in the range [0.0, 1.0]
     */
    public static double getVolume() {
        return masterVolume;
    }

    /**
     * Stops and releases the background music player.
     */
    public static void stopBackgroundMusic() {
        if (bgmPlayer != null) {
            bgmPlayer.stop();
            bgmPlayer.dispose();
            bgmPlayer = null;
        }
    }
}