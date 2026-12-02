package swingarc.controllers;

import java.io.IOException;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import swingarc.levelView.LevelLoader;

public class MainMenuController extends BaseController {

    @FXML
    private Button playButton;
    @FXML
    private Button levelSelectButton;
    @FXML
    private Button optionsButton;
    @FXML
    private Button quitButton;

    @FXML
    private void initialize() {
        // TODO for liam: hook this up
        int level = 1;
        playButton.setText(String.format("PLAY - Level %d", level));
    }

    @FXML
    private void switchToGame(ActionEvent event) throws IOException {
        LevelLoader.setSelectedHole(1);
        masterController.loadScene("/scenes/game.fxml", "Game");
    }

    @FXML
    private void switchToLevels(ActionEvent event) throws IOException {
        masterController.loadScene("/scenes/level-select.fxml", "Level select");
    }

    @FXML
    private void switchToOptions(ActionEvent event) throws IOException {
        masterController.loadScene("/scenes/options.fxml", "Options");
    }

    @FXML
    private void quit(ActionEvent event) {
        Platform.exit();
    }
}
