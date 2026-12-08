package swingarc.controllers;

import java.io.IOException;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.input.MouseEvent;
import swingarc.level.LevelLoader;

/**
 * Controller for the level selection screen, allowing players to pick a specific
 * golf hole or return to the main menu.
 */
public class LevelSelectController extends BaseController {

    /** Button used to navigate back to the main menu. */
    @FXML
    private Button menuButton;

    /**
     * Parses the selected hole number from the clicked level node's FX ID and loads the game scene.
     *
     * @param event the mouse click event originating from a level selection node
     * @throws IOException if loading the game scene fails
     */
    @FXML
    void loadLevel(MouseEvent event) throws IOException {
        Node clickedNode = (Node) event.getSource();
        // Expects FX IDs formatted as "levelImage<number>" (e.g., "levelImage3")
        String id = clickedNode.getId();

        int holeNumber = Integer.parseInt(id.replace("levelImage", ""));
        LevelLoader.setSelectedHole(holeNumber);
        masterController.loadScene("/scenes/game.fxml", "Game");
    }

    /**
     * Navigates back to the main menu scene.
     *
     * @param event the action event triggered by the menu button
     * @throws IOException if loading the main menu scene fails
     */
    @FXML
    void returnToMenu(ActionEvent event) throws IOException {
        masterController.loadScene("/scenes/main-menu.fxml", "Main menu");
    }
}