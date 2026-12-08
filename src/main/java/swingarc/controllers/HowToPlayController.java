package swingarc.controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import swingarc.level.LevelLoader;

/**
 * Controller for the "How to Play" instruction screen, handling navigation back
 * to the main menu or resuming an active game session.
 */
public class HowToPlayController extends BaseController {

    /** Optional button shown when an active game session exists to return directly to play. */
    @FXML private Button returnToGameButton;

    /**
     * Navigates back to the main menu scene.
     *
     * @param event the action event triggered by the menu button
     */
    @FXML
    public void returnToMenu(ActionEvent event) {
        if (masterController != null) {
            masterController.loadScene("/scenes/main-menu.fxml", "Main menu");
        }
    }

    /**
     * Updates visibility and layout management for the return-to-game button based on
     * whether a game session is currently active.
     */
    @FXML
    private void setupReturnToGameButton() {
        if (returnToGameButton != null) {
            // Only display and reserve layout space when an active game can be resumed
            boolean active = LevelLoader.hasActiveGame();
            returnToGameButton.setVisible(active);
            returnToGameButton.setManaged(active);
        }
    }

    /**
     * Returns to the game scene on the most recently visited hole.
     *
     * @param event the action event triggered by the return-to-game button
     */
    @FXML
    public void returnToGame(ActionEvent event) {
        if (masterController != null) {
            LevelLoader.setSelectedHole(LevelLoader.getLastVisitedHole());
            masterController.loadScene("/scenes/game.fxml", "Game");
        }
    }
}