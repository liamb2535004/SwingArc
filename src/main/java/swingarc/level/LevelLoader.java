package swingarc.level;

import com.google.gson.Gson;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import lombok.Getter;
import lombok.Setter;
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
 * Controller for active golf holes: loads hole JSON resources via Gson,
 * maintains hole gameplay and pause state, routes canvas input events, and
 * delegates rendering to LevelView.
 */
public class LevelLoader extends BaseController {

    private static final Gson GSON = new Gson();

    @Getter
    private static int selectedHole = 1;
    @Getter
    private static int lastVisitedHole = 1;
    @Setter
    private static boolean hasActiveGame = false;

    @FXML
    private AnchorPane rootPane;
    @Getter
    private Canvas gameCanvas;
    private LevelView levelView;
    private GameController gameController;
    @Getter
    private Level currentLevel;
    @Setter
    @Getter
    private Vector2D ballPos;
    @Setter
    private List<Vector2D> trajectoryDots = Collections.emptyList();
    private double powerRatio = 0.0;
    @Setter
    @Getter
    private int strokes = 0;
    @Setter
    @Getter
    private int totalScore = 0;
    @Getter
    private boolean isPaused = false;

    /**
     * Default no-argument constructor required by javafx.fxml.FXMLLoader.
     */
    public LevelLoader() {
    }

    /**
     * Updates the selected hole number (clamped to at least 1) and records
     * it as the last visited hole.
     *
     * @param holeNumber target 1-based hole number
     */
    public static void setSelectedHole(int holeNumber) {
        selectedHole = Math.max(1, holeNumber);
        lastVisitedHole = selectedHole;
    }

    /**
     * Deserializes a hole JSON definition from /levels/hole{@code <n>}.json.
     *
     * @param holeNumber 1-based hole number corresponding to the JSON resource
     * @return parsed Level instance
     * @throws IllegalArgumentException if the resource file is missing
     * @throws RuntimeException         if the JSON is empty or malformed
     */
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

    public static boolean hasActiveGame() {
        return hasActiveGame;
    }

    /**
     * Initializes the responsive game Canvas, LevelView,
     * GameController, mouse/pause event handlers, and initial hole state.
     */
    @FXML
    private void initialize() {
        if (rootPane == null) return;

        // Create canvas first so size bindings and input listeners attach to a valid target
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

        // ESC toggles the pause menu. The scene is created after the FXML is loaded,
        // so the handler is attached as soon as the root pane joins a scene.
        rootPane.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) {
                newScene.addEventHandler(KeyEvent.KEY_PRESSED, this::onKeyPressed);
            }
        });
        if (rootPane.getScene() != null) {
            rootPane.getScene().addEventHandler(KeyEvent.KEY_PRESSED, this::onKeyPressed);
        }

        // Handle top-right pause toggle and pause-menu scene transitions
        gameCanvas.addEventHandler(MouseEvent.MOUSE_CLICKED, e -> {
            if (!isPaused && isRectClicked(e.getX(), e.getY(), PAUSE_BTN_X, PAUSE_BTN_Y, PAUSE_BTN_SIZE, PAUSE_BTN_SIZE)) {
                togglePause();
            } else if (isPaused) {
                if (isRectClicked(e.getX(), e.getY(), MENU_BTN_X, RESUME_BTN_Y, MENU_BTN_WIDTH, MENU_BTN_HEIGHT)) {
                    togglePause();
                } else if (masterController != null) {
                    if (isRectClicked(e.getX(), e.getY(), MENU_BTN_X, HOW_TO_PLAY_BTN_Y, MENU_BTN_WIDTH, MENU_BTN_HEIGHT)) {
                        gameController.stop();
                        masterController.loadScene("/scenes/how-to-play.fxml", "How to Play");
                    } else if (isRectClicked(e.getX(), e.getY(), MENU_BTN_X, MAIN_MENU_BTN_Y, MENU_BTN_WIDTH, MENU_BTN_HEIGHT)) {
                        gameController.stop();
                        masterController.loadScene("/scenes/main-menu.fxml", "Main menu");
                    }
                }
            }
        });

        rootPane.getChildren().setAll(gameCanvas);

        // Load hole state before starting the physics loop, then schedule an initial paint
        startHole(selectedHole);
        gameController.start();
        Platform.runLater(this::render);
    }

    /**
     * Handles keyboard input for the hole scene. ESC pauses the game, or resumes it
     * when the pause menu is already showing.
     *
     * @param e the key-pressed event
     */
    private void onKeyPressed(KeyEvent e) {
        if (e.getCode() == KeyCode.ESCAPE) {
            togglePause();
            e.consume();
        }
    }

    /**
     * Pauses the game, or resumes it if it is already paused, then redraws. Pausing
     * cancels an aim in progress without taking a stroke and is ignored while a
     * hazard reset or hole-completion transition is playing.
     */
    public void togglePause() {
        if (isPaused) {
            isPaused = false;
        } else {
            if (gameController != null) {
                if (!gameController.canPause()) return;
                gameController.cancelAim();
            }
            isPaused = true;
        }
        render();
    }

    /**
     * Loads the specified hole, places the ball on the tee, resets per-hole
     * counters, synchronizes GameController, and triggers a render.
     *
     * @param holeNumber 1-based hole number to start
     */
    public void startHole(int holeNumber) {
        // Current-run score relative to par (negative = under par, 0 = even, positive = over par)
        totalScore = ScorecardData.getTotalScore();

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

    /**
     * Computes horizontal camera scroll so the ball sits near 25% of the virtual
     * width, clamped within the course boundaries.
     *
     * @return horizontal camera offset in virtual coordinates
     */
    public double computeCameraX() {
        if (ballPos == null || currentLevel == null) return 0.0;
        double rawX = ballPos.getX() - (VIRTUAL_WIDTH * 0.25);
        double maxScroll = Math.max(0.0, currentLevel.getCourseWidth() - VIRTUAL_WIDTH);
        return Math.max(0.0, Math.min(rawX, maxScroll));
    }

    /**
     * Maps a screen-space mouse coordinate into virtual 1920x1080 space and checks
     * whether it falls inside a target rectangle.
     *
     * @param mouseX click X in canvas pixels
     * @param mouseY click Y in canvas pixels
     * @param rx     rectangle left X in virtual space
     * @param ry     rectangle top Y in virtual space
     * @param rw     rectangle width in virtual space
     * @param rh     rectangle height in virtual space
     * @return true if the click lies within the rectangle
     */
    private boolean isRectClicked(double mouseX, double mouseY, double rx, double ry, double rw, double rh) {
        double w = gameCanvas.getWidth();
        double h = gameCanvas.getHeight();
        if (w <= 0 || h <= 0) return false;
        double vx = mouseX / (w / VIRTUAL_WIDTH);
        double vy = mouseY / (h / VIRTUAL_HEIGHT);
        return vx >= rx && vx <= rx + rw && vy >= ry && vy <= ry + rh;
    }

    /**
     * Delegates frame rendering to LevelView using the current hole state.
     */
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

    /**
     * Navigates to the end-of-course scorecard scene after completing all holes.
     */
    public void switchToScorecard() {
        if (masterController != null) {
            masterController.loadScene("/scenes/end-screen.fxml", "Scorecard");
        }
    }

    /**
     * Sets the power ratio of the swing.
     *
     * @param powerRatio The power ratio to be set.
     */
    public void setPowerRatio(double powerRatio) {
        this.powerRatio = Math.max(0.0, Math.min(1.0, powerRatio));
    }

}