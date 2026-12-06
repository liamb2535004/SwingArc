package swingarc.level;

import com.google.gson.Gson;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import swingarc.controllers.BaseController;
import swingarc.controllers.GameController;
import swingarc.environment.Level;
import swingarc.environment.Vector2D;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;

import static swingarc.level.LevelView.*;

/**
 * Controller for levels: loads JSON data, manages hole state and input events,
 * and delegates rendering to LevelView.
 */
public class LevelLoader extends BaseController {

    private static final Gson GSON = new Gson();

    private static int selectedHole = 1;
    private static int lastVisitedHole = 1;
    private static boolean hasActiveGame = false;

    @FXML
    private AnchorPane rootPane;
    private Canvas gameCanvas;
    private LevelView levelView;
    private GameController gameController;
    private Level currentLevel;
    private Vector2D ballPos;
    private List<Vector2D> trajectoryDots = Collections.emptyList();
    private double powerRatio = 0.0;
    private int strokes = 0;
    private int totalScore = 0;
    private boolean isPaused = false;

    public LevelLoader() {}

    public static int getSelectedHole() { return selectedHole; }

    public static void setSelectedHole(int holeNumber) {
        selectedHole = Math.max(1, holeNumber);
        lastVisitedHole = selectedHole;
    }

    @FXML
    private void initialize() {
        if (rootPane == null) return;

        gameCanvas = new Canvas(VIRTUAL_WIDTH, VIRTUAL_HEIGHT);
        levelView = new LevelView(gameCanvas);

        gameCanvas.widthProperty().bind(rootPane.widthProperty());
        gameCanvas.heightProperty().bind(rootPane.heightProperty());
        gameCanvas.widthProperty().addListener((obs, o, n) -> render());
        gameCanvas.heightProperty().addListener((obs, o, n) -> render());

        gameController = new GameController(this);
        gameCanvas.setOnMousePressed(gameController::onMousePressed);
        gameCanvas.setOnMouseDragged(gameController::onMouseDragged);
        gameCanvas.setOnMouseReleased(gameController::onMouseReleased);

        gameCanvas.addEventHandler(MouseEvent.MOUSE_CLICKED, e -> {
            if (isRectClicked(e.getX(), e.getY(), PAUSE_BTN_X, PAUSE_BTN_Y, PAUSE_BTN_SIZE, PAUSE_BTN_SIZE)) {
                isPaused = !isPaused;
                render();
            } else if (isPaused && masterController != null) {
                if (isRectClicked(e.getX(), e.getY(), MENU_BTN_X, HOW_TO_PLAY_BTN_Y, MENU_BTN_WIDTH, MENU_BTN_HEIGHT)) {
                    gameController.stop();
                    masterController.loadScene("/scenes/how-to-play.fxml", "How to Play");
                } else if (isRectClicked(e.getX(), e.getY(), MENU_BTN_X, SETTINGS_BTN_Y, MENU_BTN_WIDTH, MENU_BTN_HEIGHT)) {
                    gameController.stop();
                    masterController.loadScene("/scenes/options.fxml", "Options");
                } else if (isRectClicked(e.getX(), e.getY(), MENU_BTN_X, MAIN_MENU_BTN_Y, MENU_BTN_WIDTH, MENU_BTN_HEIGHT)) {
                    gameController.stop();
                    masterController.loadScene("/scenes/main-menu.fxml", "Main menu");
                }
            }
        });

        rootPane.getChildren().setAll(gameCanvas);

        startHole(selectedHole);
        gameController.start();
        Platform.runLater(this::render);
    }

    public void startHole(int holeNumber) {
        totalScore = ScorecardData.getRelativeScore();
        selectedHole = Math.max(1, holeNumber);
        lastVisitedHole = selectedHole;
        hasActiveGame = true;
        currentLevel = loadLevel(selectedHole);

        Vector2D tee = currentLevel.getTeePosition();
        ballPos = (tee != null)
                ? new Vector2D(tee.getX(), tee.getY() - BALL_RADIUS)
                : new Vector2D(200.0, 770.0);

        strokes = 0;
        powerRatio = 0.0;
        trajectoryDots = Collections.emptyList();
        isPaused = false;

        if (gameController != null) {
            gameController.syncBallToCurrentHole();
        }
        render();
    }

    public static Level loadLevel(int holeNumber) {
        String path = "/levels/hole" + holeNumber + ".json";
        InputStream stream = LevelLoader.class.getResourceAsStream(path);
        if (stream == null) {
            throw new IllegalArgumentException("Could not find level resource: " + path);
        }
        try (InputStreamReader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
            Level level = GSON.fromJson(reader, Level.class);
            if (level == null) throw new IllegalStateException("Empty level JSON: " + path);
            return level;
        } catch (Exception e) {
            throw new RuntimeException("Error loading level " + holeNumber, e);
        }
    }

    public double computeCameraX() {
        if (ballPos == null || currentLevel == null) return 0.0;
        double rawX = ballPos.getX() - (VIRTUAL_WIDTH * 0.25);
        double maxScroll = Math.max(0.0, currentLevel.getCourseWidth() - VIRTUAL_WIDTH);
        return Math.max(0.0, Math.min(rawX, maxScroll));
    }

    private boolean isRectClicked(double mouseX, double mouseY, double rx, double ry, double rw, double rh) {
        double w = gameCanvas.getWidth();
        double h = gameCanvas.getHeight();
        if (w <= 0 || h <= 0) return false;
        double vx = mouseX / (w / VIRTUAL_WIDTH);
        double vy = mouseY / (h / VIRTUAL_HEIGHT);
        return vx >= rx && vx <= rx + rw && vy >= ry && vy <= ry + rh;
    }

    public void render() {
        if (levelView == null) return;
        levelView.render(
                currentLevel,
                ballPos,
                trajectoryDots,
                powerRatio,
                strokes,
                totalScore,
                isPaused,
                computeCameraX()
        );
    }

    public void onCourseCompleted() {
        if (masterController != null) {
            masterController.loadScene("/scenes/end-screen.fxml", "Scorecard");
        }
    }

    public Canvas getGameCanvas() { return gameCanvas; }
    public Level getCurrentLevel() { return currentLevel; }
    public Vector2D getBallPos() { return ballPos; }
    public void setBallPos(Vector2D ballPos) { this.ballPos = ballPos; }
    public void setTrajectoryDots(List<Vector2D> trajectoryDots) { this.trajectoryDots = trajectoryDots; }
    public void setPowerRatio(double powerRatio) { this.powerRatio = Math.max(0.0, Math.min(1.0, powerRatio)); }
    public int getStrokes() { return strokes; }
    public void setStrokes(int strokes) { this.strokes = strokes; }
    public int getTotalScore() { return totalScore; }
    public void setTotalScore(int totalScore) { this.totalScore = totalScore; }
    public boolean isPaused() { return isPaused; }
    public static int getLastVisitedHole() { return lastVisitedHole; }
    public static boolean hasActiveGame() { return hasActiveGame; }
    public static void setHasActiveGame(boolean active) { hasActiveGame = active; }
}