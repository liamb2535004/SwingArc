package swingarc.controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.layout.GridPane;
import javafx.scene.text.Text;
import swingarc.PlayerDataManager;
import swingarc.level.LevelLoader;
import swingarc.level.ScorecardData;

import java.util.List;

/**
 * Controller for the post-hole and end-of-course scorecard screen.
 * Displays hole/course completion status, relative par summary, and per-hole
 * par, stroke, and best-score totals, and handles advancing or returning to the main menu.
 */
public class EndScreenController extends BaseController {

    @FXML
    private Text titleText;
    @FXML
    private Text summaryText;
    @FXML
    private GridPane scorecardGrid;
    @FXML
    private Button nextHoleButton;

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

        // Ensure the completed hole's score is persisted if it's a new best
        if (holeStrokes > 0) {
            PlayerDataManager.getInstance().saveHoleScore(completedHole, holeStrokes);
        }

        List<Integer> bestScores = PlayerDataManager.getInstance().getScores();
        int savedBest = (completedHole >= 1 && completedHole <= bestScores.size())
                ? bestScores.get(completedHole - 1)
                : holeStrokes;

        // Show course-level completion once the final hole is finished
        if (titleText != null) {
            titleText.setText(completedHole >= ScorecardData.TOTAL_HOLES
                    ? "COURSE COMPLETE!"
                    : "HOLE " + completedHole + " COMPLETE!");
        }

        // Format score relative to par and indicate personal best status
        if (summaryText != null) {
            String relText = (diff == 0) ? "even par"
                    : (diff < 0 ? Math.abs(diff) + " under par" : diff + " over par");
            String bestTag = (holeStrokes > 0 && holeStrokes <= savedBest)
                    ? " | NEW BEST!"
                    : (savedBest > 0 ? " | Best: " + savedBest : "");
            summaryText.setText(holeStrokes + " strokes (" + relText + ")" + bestTag);
        }

        // Switch CTA label after the final hole so players can restart cleanly
        if (nextHoleButton != null && completedHole >= ScorecardData.TOTAL_HOLES) {
            nextHoleButton.setText("Play again");
        }

        if (scorecardGrid != null) {
            int totalBest = 0;

            // Populate columns 1..TOTAL_HOLES with par (row 1), current strokes (row 2), and bests (row 3)
            for (int hole = 1; hole <= ScorecardData.TOTAL_HOLES; hole++) {
                int p = ScorecardData.getPar(hole);
                int s = ScorecardData.getStrokes(hole);
                int b = (hole <= bestScores.size()) ? bestScores.get(hole - 1) : 0;
                totalBest += b;

                Text parCell = createCellText(p > 0 ? String.valueOf(p) : "-", "white");
                Text scoreCell = createCellText(s > 0 ? String.valueOf(s) : "-", "gold");
                Text bestCell = createCellText(b > 0 ? String.valueOf(b) : "-", "lightgreen");

                scorecardGrid.add(parCell, hole, 1);
                scorecardGrid.add(scoreCell, hole, 2);
                scorecardGrid.add(bestCell, hole, 3);
            }

            // Append course totals in column 10
            int totalPar = ScorecardData.getTotalPar();
            int totalStrokes = ScorecardData.getTotalStrokes();
            scorecardGrid.add(createCellText(String.valueOf(totalPar), "white"), 10, 1);
            scorecardGrid.add(createCellText(String.valueOf(totalStrokes), "gold"), 10, 2);
            scorecardGrid.add(createCellText(totalBest > 0 ? String.valueOf(totalBest) : "-", "lightgreen"), 10, 3);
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
     * Advances to the next hole or resets the session scorecard to hole 1 after the final hole,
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
            // Reset current-round scorecard only (all-time bests remain safe in PlayerDataManager)
            ScorecardData.reset();
            LevelLoader.setSelectedHole(1);
        }
        masterController.loadScene("/scenes/game.fxml", "Game");
    }

    /**
     * Resets session scorecard data and navigates back to the main menu scene.
     *
     * @param event the action event triggered by the return-to-menu button
     */
    @FXML
    public void returnToMenu(ActionEvent event) {
        ScorecardData.reset();
        masterController.loadScene("/scenes/main-menu.fxml", "Main menu");
    }
}
