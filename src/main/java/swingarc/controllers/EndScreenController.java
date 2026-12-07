package swingarc.controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.layout.GridPane;
import javafx.scene.text.Text;
import swingarc.level.LevelLoader;
import swingarc.level.ScorecardData;

/**
 * Controller for the post-hole and end-of-course scorecard screen.
 * Displays hole/course completion status, relative par summary, and per-hole
 * par and stroke totals, and handles advancing or returning to the main menu.
 */
public class EndScreenController extends BaseController {

    @FXML private Text titleText;
    @FXML private Text summaryText;
    @FXML private GridPane scorecardGrid;
    @FXML private Button nextHoleButton;

    /**
     * Populates the completion banner, relative-to-par summary, button label,
     * and full scorecard grid when the end-screen scene is initialized.
     */
    @FXML
    public void initialize() {
        int completedHole = LevelLoader.getSelectedHole();
        int holeStrokes = ScorecardData.getStrokes(completedHole);
        int holePar = ScorecardData.getPar(completedHole);
        int diff = holeStrokes - holePar;

        // Show course-level completion once the final hole is finished
        if (titleText != null) {
            titleText.setText(completedHole >= ScorecardData.TOTAL_HOLES
                    ? "COURSE COMPLETE!"
                    : "HOLE " + completedHole + " COMPLETE!");
        }

        // Format score relative to par with clear phrasing for even, under, and over par
        if (summaryText != null) {
            String relText = (diff == 0) ? "even par"
                    : (diff < 0 ? Math.abs(diff) + " under par" : diff + " over par");
            summaryText.setText(holeStrokes + " strokes | " + relText);
        }

        // Switch CTA label after the final hole so players can restart cleanly
        if (nextHoleButton != null && completedHole >= ScorecardData.TOTAL_HOLES) {
            nextHoleButton.setText("Play again");
        }

        if (scorecardGrid != null) {
            // Populate columns 1..TOTAL_HOLES with par (row 1) and strokes (row 2)
            for (int hole = 1; hole <= ScorecardData.TOTAL_HOLES; hole++) {
                int p = ScorecardData.getPar(hole);
                int s = ScorecardData.getStrokes(hole);

                Text parCell = createCellText(p > 0 ? String.valueOf(p) : "-", "white");
                Text scoreCell = createCellText(s > 0 ? String.valueOf(s) : "-", "gold");

                scorecardGrid.add(parCell, hole, 1);
                scorecardGrid.add(scoreCell, hole, 2);
            }

            // Append course totals in column 10
            int totalPar = ScorecardData.getTotalPar();
            int totalStrokes = ScorecardData.getTotalStrokes();
            scorecardGrid.add(createCellText(String.valueOf(totalPar), "white"), 10, 1);
            scorecardGrid.add(createCellText(String.valueOf(totalStrokes), "gold"), 10, 2);
        }
    }

    /**
     * Creates a styled Text node for a scorecard table cell.
     *
     * @param value     the text content to display in the cell
     * @param fillColor the CSS color name or hex string used for the text fill
     * @return a configured {@code Text} node
     */
    private Text createCellText(String value, String fillColor) {
        Text text = new Text(value);
        text.setStyle("-fx-fill: " + fillColor + "; -fx-font-family: Outfit; -fx-font-weight: bold; -fx-font-size: 20;");
        return text;
    }

    /**
     * Advances to the next hole or resets the scorecard to hole 1 after the final hole,
     * then loads the gameplay scene.
     *
     * @param event the action event triggered by the advance/play-again button
     */
    @FXML
    public void advanceHole(ActionEvent event) {
        int nextHole = LevelLoader.getSelectedHole() + 1;
        if (nextHole <= ScorecardData.TOTAL_HOLES) {
            LevelLoader.setSelectedHole(nextHole);
        } else {
            // Reset accumulated hole records before starting a new full-course run
            ScorecardData.reset();
            LevelLoader.setSelectedHole(1);
        }
        masterController.loadScene("/scenes/game.fxml", "Game");
    }

    /**
     * Resets scorecard data and navigates back to the main menu scene.
     *
     * @param event the action event triggered by the return-to-menu button
     */
    @FXML
    public void returnToMenu(ActionEvent event) {
        ScorecardData.reset();
        masterController.loadScene("/scenes/main-menu.fxml", "Main menu");
    }
}