package swingarc.controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.layout.GridPane;
import javafx.scene.text.Text;
import swingarc.levelView.LevelLoader;
import swingarc.levelView.ScorecardData;

public class EndScreenController extends BaseController {

    @FXML private Text titleText;
    @FXML private Text summaryText;
    @FXML private GridPane scorecardGrid;
    @FXML private Button nextHoleButton;

    @FXML
    public void initialize() {
        int completedHole = LevelLoader.getSelectedHole();
        int holeStrokes = ScorecardData.getStrokes(completedHole);
        int holePar = ScorecardData.getPar(completedHole);
        int diff = holeStrokes - holePar;

        if (titleText != null) {
            titleText.setText(completedHole >= ScorecardData.TOTAL_HOLES
                    ? "COURSE COMPLETE!"
                    : "HOLE " + completedHole + " COMPLETE!");
        }

        if (summaryText != null) {
            String relText = (diff == 0) ? "even par"
                    : (diff < 0 ? Math.abs(diff) + " under par" : diff + " over par");
            summaryText.setText(holeStrokes + " strokes | " + relText);
        }

        if (nextHoleButton != null && completedHole >= ScorecardData.TOTAL_HOLES) {
            nextHoleButton.setText("Play again");
        }

        if (scorecardGrid != null) {
            for (int hole = 1; hole <= ScorecardData.TOTAL_HOLES; hole++) {
                int p = ScorecardData.getPar(hole);
                int s = ScorecardData.getStrokes(hole);

                Text parCell = createCellText(p > 0 ? String.valueOf(p) : "-", "white");
                Text scoreCell = createCellText(s > 0 ? String.valueOf(s) : "-", "gold");

                scorecardGrid.add(parCell, hole, 1);
                scorecardGrid.add(scoreCell, hole, 2);
            }

            int totalPar = ScorecardData.getTotalPar();
            int totalStrokes = ScorecardData.getTotalStrokes();
            scorecardGrid.add(createCellText(String.valueOf(totalPar), "white"), 10, 1);
            scorecardGrid.add(createCellText(String.valueOf(totalStrokes), "gold"), 10, 2);
        }
    }

    private Text createCellText(String value, String fillColor) {
        Text text = new Text(value);
        text.setStyle("-fx-fill: " + fillColor + "; -fx-font-family: Outfit; -fx-font-weight: bold; -fx-font-size: 20;");
        return text;
    }

    @FXML
    public void advanceHole(ActionEvent event) {
        int nextHole = LevelLoader.getSelectedHole() + 1;
        if (nextHole <= ScorecardData.TOTAL_HOLES) {
            LevelLoader.setSelectedHole(nextHole);
        } else {
            ScorecardData.reset();
            LevelLoader.setSelectedHole(1);
        }
        masterController.loadScene("/scenes/game.fxml", "Game");
    }

    @FXML
    public void returnToMenu(ActionEvent event) {
        ScorecardData.reset();
        masterController.loadScene("/scenes/main-menu.fxml", "Main menu");
    }
}