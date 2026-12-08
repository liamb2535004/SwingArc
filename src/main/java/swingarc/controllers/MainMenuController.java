package swingarc.controllers;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import swingarc.SoundEffect;
import swingarc.level.LevelLoader;

/**
 * Controller for the main menu screen, managing primary navigation into gameplay,
 * level selection, options, and application exit.
 */
public class MainMenuController extends BaseController {

    @FXML private Button playButton;
    @FXML private Button levelSelectButton;
    @FXML private Button optionsButton;
    @FXML private Button quitButton;

    /**
     * Initializes the main menu view after FXML injection, labeling the play button
     * with the last visited hole number.
     */
    @FXML
    public void initialize() {
        if (playButton != null) {
            playButton.setText("PLAY - Level " + LevelLoader.getLastVisitedHole());
        }
    }

    /**
     * Starts or resumes gameplay at the last visited hole.
     *
     * @param event the action event triggered by the play button
     */
    @FXML
    public void switchToGame(ActionEvent event) {
        LevelLoader.setSelectedHole(LevelLoader.getLastVisitedHole());
        masterController.loadScene("/scenes/game.fxml", "Game");
    }

    /**
     * Opens the level selection screen.
     *
     * @param event the action event triggered by the level select button
     */
    @FXML
    public void switchToLevels(ActionEvent event) {
        masterController.loadScene("/scenes/level-select.fxml", "Level Select");
    }

    /**
     * Opens the options and settings screen.
     *
     * @param event the action event triggered by the options button
     */
    @FXML
    public void switchToOptions(ActionEvent event) {
        masterController.loadScene("/scenes/options.fxml", "Options");
    }

    /**
     * Stops background audio playback and exits the JavaFX application.
     *
     * @param event the action event triggered by the quit button
     */
    @FXML
    public void quit(ActionEvent event) {
        // Stop background music before terminating the JavaFX runtime
        SoundEffect.stopBackgroundMusic();
        Platform.exit();
    }
}