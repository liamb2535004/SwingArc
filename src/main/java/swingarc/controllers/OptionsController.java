package swingarc.controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Slider;
import javafx.scene.text.Text;
import swingarc.SoundEffect;
import swingarc.level.LevelLoader;
import swingarc.physics.PhysicsEngine;

/**
 * Controller for the Options/Settings scene.
 * Synchronizes UI sliders and readouts with audio volume and physics engine multipliers,
 * and handles navigation back to an active game or the main menu.
 */
public class OptionsController extends BaseController {

    @FXML
    private Slider volumeSlider;
    @FXML
    private Text volumeText;

    @FXML
    private Slider powerSlider;
    @FXML
    private Text powerText;

    @FXML
    private Slider gravitySlider;
    @FXML
    private Text gravityText;

    @FXML
    private Button returnToGameButton;

    /**
     * Initializes slider positions, text readouts, and value listeners from
     * current sound and physics settings.
     */
    @FXML
    public void initialize() {
        // Only display "Return to Game" when an in-progress round exists
        if (returnToGameButton != null) {
            boolean active = LevelLoader.hasActiveGame();
            returnToGameButton.setVisible(active);
            returnToGameButton.setManaged(active);
        }

        if (volumeSlider != null) {
            double savedPercent = SoundEffect.getVolume() * 100.0;
            volumeSlider.setValue(savedPercent);
            if (volumeText != null) {
                volumeText.setText(Math.round(savedPercent) + "%");
            }

            volumeSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
                double percent = newVal.doubleValue();
                SoundEffect.setVolume(percent / 100.0);
                if (volumeText != null) {
                    volumeText.setText(Math.round(percent) + "%");
                }
            });
        }

        if (powerSlider != null) {
            double savedPower = PhysicsEngine.getPowerMultiplier();
            powerSlider.setValue(savedPower);
            if (powerText != null) {
                powerText.setText(String.format("%.1fx", savedPower));
            }
            powerSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
                double mult = newVal.doubleValue();
                PhysicsEngine.setPowerMultiplier(mult);
                if (powerText != null) {
                    powerText.setText(String.format("%.1fx", mult));
                }
            });
        }

        if (gravitySlider != null) {
            double savedGravity = PhysicsEngine.getGravityMultiplier();
            gravitySlider.setValue(savedGravity);
            if (gravityText != null) {
                gravityText.setText(String.format("%.1fx", savedGravity));
            }
            gravitySlider.valueProperty().addListener((obs, oldVal, newVal) -> {
                double mult = newVal.doubleValue();
                PhysicsEngine.setGravityMultiplier(mult);
                if (gravityText != null) {
                    gravityText.setText(String.format("%.1fx", mult));
                }
            });
        }
    }

    /**
     * Restores the last visited hole and returns to the active gameplay scene.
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

    /**
     * Navigates back to the main menu scene.
     *
     * @param event the action event triggered by the return-to-menu button
     */
    @FXML
    public void returnToMenu(ActionEvent event) {
        if (masterController != null) {
            masterController.loadScene("/scenes/main-menu.fxml", "Main menu");
        }
    }
}