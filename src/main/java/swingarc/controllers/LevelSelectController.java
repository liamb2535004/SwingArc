package swingarc.controllers;

import java.io.IOException;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.input.MouseEvent;
import swingarc.levelView.LevelLoader;

public class LevelSelectController extends BaseController {

    @FXML
    private Button menuButton;

    @FXML
    void loadLevel(MouseEvent event) throws IOException {
        Node clickedNode = (Node) event.getSource();
        String id = clickedNode.getId(); // e.g. "levelImage3"

        int holeNumber = Integer.parseInt(id.replace("levelImage", ""));
        LevelLoader.setSelectedHole(holeNumber);
        masterController.loadScene("/scenes/game.fxml", "Game");
    }

    @FXML
    void returnToMenu(ActionEvent event) throws IOException {
        masterController.loadScene("/scenes/main-menu.fxml", "Main menu");
    }
}