package swingarc.controllers;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import swingarc.SoundEffect;
import swingarc.levelView.LevelLoader;

public class MainMenuController extends BaseController {

    @FXML private Button playButton;
    @FXML private Button levelSelectButton;
    @FXML private Button optionsButton;
    @FXML private Button quitButton;

    @FXML
    public void initialize() {
        if (playButton != null) {
            playButton.setText("PLAY - Level " + LevelLoader.getLastVisitedHole());
        }
    }

    @FXML
    public void switchToGame(ActionEvent event) {
        LevelLoader.setSelectedHole(LevelLoader.getLastVisitedHole());
        masterController.loadScene("/scenes/game.fxml", "Game");
    }

    @FXML
    public void switchToLevels(ActionEvent event) {
        masterController.loadScene("/scenes/level-select.fxml", "Level Select");
    }

    @FXML
    public void switchToOptions(ActionEvent event) {
        masterController.loadScene("/scenes/options.fxml", "Options");
    }

    @FXML
    public void quit(ActionEvent event) {
        SoundEffect.stopBackgroundMusic();
        Platform.exit();
    }
}