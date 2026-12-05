package swingarc.controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import swingarc.levelView.LevelLoader;

public class HowToPlayController extends BaseController {
    @FXML private Button returnToGameButton;

    @FXML
    public void returnToMenu(ActionEvent event) {
        if (masterController != null) {
            masterController.loadScene("/scenes/main-menu.fxml", "Main menu");
        }
    }

    @FXML
    private void setupReturnToGameButton() {
        if (returnToGameButton != null) {
            boolean active = LevelLoader.hasActiveGame();
            returnToGameButton.setVisible(active);
            returnToGameButton.setManaged(active);
        }
    }

    @FXML
    public void returnToGame(ActionEvent event) {
        if (masterController != null) {
            LevelLoader.setSelectedHole(LevelLoader.getLastVisitedHole());
            masterController.loadScene("/scenes/game.fxml", "Game");
        }
    }
}
