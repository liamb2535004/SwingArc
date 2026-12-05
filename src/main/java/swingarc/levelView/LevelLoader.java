package swingarc.levelView;

import com.google.gson.Gson;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import swingarc.controllers.BaseController;
import swingarc.controllers.GameController;
import swingarc.environment.*;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;

/**
 * Controller and rendering engine for levels.
 * Draws the course, hazards, HUD, power gauge, and pause menu onto a JavaFX Canvas.
 * Pulls JSON data.
 */
public class LevelLoader extends BaseController {

    private static final Gson GSON = new Gson();
    private static final double VIRTUAL_WIDTH = 1920.0;
    private static final double VIRTUAL_HEIGHT = 1080.0;
    private static final double BALL_RADIUS = 12.0;
    private static final int TOTAL_HOLES = 9;

    private static final double PAUSE_BTN_X = VIRTUAL_WIDTH - 135;
    private static final double PAUSE_BTN_Y = 50;
    private static final double PAUSE_BTN_SIZE = 65;

    private static final double MENU_BTN_WIDTH = 340;
    private static final double MENU_BTN_HEIGHT = 64;
    private static final double MENU_BTN_X = (VIRTUAL_WIDTH - MENU_BTN_WIDTH) / 2.0;
    private static final double HOW_TO_PLAY_BTN_Y = 500;
    private static final double SETTINGS_BTN_Y = 584;
    private static final double MAIN_MENU_BTN_Y = 668;

    private static int selectedHole = 1;
    private static int lastVisitedHole = 1;
    private static boolean hasActiveGame = false;

    @FXML
    private AnchorPane rootPane;
    private Canvas gameCanvas;
    private GameController gameController;
    private Level currentLevel;
    private Vector2D ballPos;
    private List<Vector2D> trajectoryDots = Collections.emptyList();
    private double powerRatio = 0.0;
    private int strokes = 0;
    private int totalScore = 0;
    private boolean isPaused = false;

    /**
     * Default no-argument constructor required by javafx.fxml.FXMLLoader (prevents crashes).
     * Scene and gameplay fields are initialized in initialize().
     */
    public LevelLoader() {}

    /**
     * @return the currently selected hole number to be loaded.
     */
    public static int getSelectedHole() { return selectedHole; }

    /**
     * Sets the hole number to be loaded when the game scene starts.
     * Values below 1 are set to 1.
     *
     * @param holeNumber the hole number (1 to 9)
     */
    public static void setSelectedHole(int holeNumber) {
        selectedHole = Math.max(1, holeNumber);
        lastVisitedHole = selectedHole;
    }

    /**
     * Initializes the game canvas, fixes dimensions to the root pane,
     * sets resize and mouse click listeners, and loads the selected hole.
     */
    @FXML
    private void initialize() {
        if (rootPane == null) return;

        // 1. Create the canvas FIRST before attaching listeners
        gameCanvas = new Canvas(VIRTUAL_WIDTH, VIRTUAL_HEIGHT);
        gameCanvas.widthProperty().bind(rootPane.widthProperty());
        gameCanvas.heightProperty().bind(rootPane.heightProperty());
        gameCanvas.widthProperty().addListener((obs, o, n) -> render());
        gameCanvas.heightProperty().addListener((obs, o, n) -> render());

        // 2. Initialize GameController and attach slingshot mouse handlers
        gameController = new GameController(this);
        gameCanvas.setOnMousePressed(gameController::onMousePressed);
        gameCanvas.setOnMouseDragged(gameController::onMouseDragged);
        gameCanvas.setOnMouseReleased(gameController::onMouseReleased);

        // 3. Pause menu & HUD click handler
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

        // 4. Load the level first, then start the physics loop
        startHole(selectedHole);
        gameController.start();
        Platform.runLater(this::render);
    }

    /**
     * Loads the indicated hole, places the ball on the tee, resets per-hole
     * gameplay state, and triggers an initial render.
     *
     * @param holeNumber the 1-based hole number to start
     */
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

    /**
     * Parses a hole JSON resource file into a Level object.
     *
     * @param holeNumber the hole number corresponding to hole#.json.
     * @return the parsed Level instance.
     * @throws IllegalArgumentException if the JSON resource file cannot be found.
     * @throws RuntimeException         if the JSON cannot be parsed into a valid Level.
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

    /**
     * Calculates the horizontal camera offset so the ball remains framed
     * roughly 25% from the left edge of the viewport, clamped to course bounds.
     *
     * @return the horizontal camera scroll offset in virtual coordinates
     */
    public double computeCameraX() {
        if (ballPos == null || currentLevel == null) return 0.0;
        double rawX = ballPos.getX() - (VIRTUAL_WIDTH * 0.25);
        double maxScroll = Math.max(0.0, currentLevel.getCourseWidth() - VIRTUAL_WIDTH);
        return Math.max(0.0, Math.min(rawX, maxScroll));
    }

    /**
     * Determines whether a mouse click in screen pixel coordinates falls within
     * a rectangle defined in 1920x1080 virtual coordinates.
     *
     * @param mouseX the X coordinate of the mouse click in canvas pixels
     * @param mouseY the Y coordinate of the mouse click in canvas pixels
     * @param rx     the left X coordinate of the target rectangle in virtual space
     * @param ry     the top Y coordinate of the target rectangle in virtual space
     * @param rw     the width of the target rectangle in virtual space
     * @param rh     the height of the target rectangle in virtual space
     * @return {@code true} if the click is inside the rectangle; {@code false} otherwise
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
     * Renders a complete frame of the game world, HUD, power gauge, and
     * pause overlay (if paused) scaled to the current canvas size.
     */
    public void render() {
        if (currentLevel == null || gameCanvas == null) return;

        double w = gameCanvas.getWidth();
        double h = gameCanvas.getHeight();
        if (w <= 0 || h <= 0) {
            if (gameCanvas.getScene() == null || gameCanvas.getScene().getWidth() <= 0) return;
            w = gameCanvas.getScene().getWidth();
            h = gameCanvas.getScene().getHeight();
            gameCanvas.widthProperty().unbind();
            gameCanvas.heightProperty().unbind();
            gameCanvas.setWidth(w);
            gameCanvas.setHeight(h);
        }

        GraphicsContext gc = gameCanvas.getGraphicsContext2D();
        gc.save();
        gc.scale(w / VIRTUAL_WIDTH, h / VIRTUAL_HEIGHT);

        // Sky
        gc.setFill(Color.web("#DFF0FF"));
        gc.fillRect(0, 0, VIRTUAL_WIDTH, VIRTUAL_HEIGHT);

        // World (translated by camera offset)
        gc.save();
        gc.translate(-computeCameraX(), 0);
        drawTerrain(gc, currentLevel.getTerrain());
        drawObstacles(gc, currentLevel.getObstacles());
        drawCupAndFlag(gc, currentLevel.getCupPosition());
        drawTrajectoryArc(gc);
        drawBall(gc);
        gc.restore();

        // HUD
        drawTopHUD(gc);
        drawPowerGauge(gc);

        if (isPaused) {
            drawPauseOverlay(gc);
        }

        gc.restore();
    }

    private void drawPauseOverlay(GraphicsContext gc) {
        gc.setFill(Color.rgb(15, 23, 42, 0.55));
        gc.fillRect(0, 0, VIRTUAL_WIDTH, VIRTUAL_HEIGHT);

        double cardW = 460;
        double cardH = 440;
        double cardX = (VIRTUAL_WIDTH - cardW) / 2.0;
        double cardY = 340;
        gc.setFill(Color.web("#2E3744"));
        gc.fillRoundRect(cardX, cardY, cardW, cardH, 20, 20);
        gc.setStroke(Color.web("#4A5568"));
        gc.setLineWidth(2.0);
        gc.strokeRoundRect(cardX, cardY, cardW, cardH, 20, 20);

        gc.setFill(Color.WHITE);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(Font.font("Outfit", FontWeight.BOLD, 46));
        gc.fillText("PAUSED", VIRTUAL_WIDTH / 2.0, 415);
        gc.setFill(Color.web("#9AA5B4"));
        gc.setFont(Font.font("Outfit", FontWeight.NORMAL, 18));
        gc.fillText("Click play in the top-right to resume", VIRTUAL_WIDTH / 2.0, 455);

        drawPauseMenuButton(gc, HOW_TO_PLAY_BTN_Y, "HOW TO PLAY");
        drawPauseMenuButton(gc, SETTINGS_BTN_Y, "SETTINGS");
        drawPauseMenuButton(gc, MAIN_MENU_BTN_Y, "RETURN TO MENU");

        gc.setTextAlign(TextAlignment.LEFT);
    }

    private void drawPauseMenuButton(GraphicsContext gc, double y, String label) {
        gc.setFill(Color.web("#3B4656"));
        gc.fillRoundRect(MENU_BTN_X, y, MENU_BTN_WIDTH, MENU_BTN_HEIGHT, 12, 12);
        gc.setStroke(Color.web("#5A687D"));
        gc.setLineWidth(2.0);
        gc.strokeRoundRect(MENU_BTN_X, y, MENU_BTN_WIDTH, MENU_BTN_HEIGHT, 12, 12);

        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Outfit", FontWeight.BOLD, 22));
        gc.fillText(label, VIRTUAL_WIDTH / 2.0, y + 40);
    }

    private void drawTerrain(GraphicsContext gc, List<TerrainSegment> segments) {
        if (segments == null || segments.isEmpty()) return;

        int n = segments.size() + 3;
        double[] xs = new double[n];
        double[] ys = new double[n];
        for (int i = 0; i < segments.size(); i++) {
            xs[i] = segments.get(i).getStart().getX();
            ys[i] = segments.get(i).getStart().getY();
        }
        TerrainSegment last = segments.get(segments.size() - 1);
        xs[segments.size()] = last.getEnd().getX();
        ys[segments.size()] = last.getEnd().getY();
        xs[segments.size() + 1] = last.getEnd().getX();
        ys[segments.size() + 1] = VIRTUAL_HEIGHT;
        xs[segments.size() + 2] = segments.get(0).getStart().getX();
        ys[segments.size() + 2] = VIRTUAL_HEIGHT;

        gc.setFill(Color.web("#66BB55"));
        gc.fillPolygon(xs, ys, n);

        gc.setTextAlign(TextAlignment.CENTER);
        for (TerrainSegment seg : segments) {
            double x1 = seg.getStart().getX(), y1 = seg.getStart().getY();
            double x2 = seg.getEnd().getX(), y2 = seg.getEnd().getY();
            TerrainType type = seg.getType() != null ? seg.getType() : TerrainType.FAIRWAY;

            if (type == TerrainType.WATER || type == TerrainType.SAND) {
                boolean isWater = type == TerrainType.WATER;
                gc.setFill(isWater ? Color.web("#3B8AD9") : Color.web("#E6CE7D"));
                gc.fillPolygon(new double[]{x1, x2, x2, x1}, new double[]{y1, y2, y2 + 30, y1 + 30}, 4);
                gc.setFill(isWater ? Color.WHITE : Color.web("#7A6220"));
                gc.setFont(Font.font("Outfit", FontWeight.NORMAL, 16));
                gc.fillText(isWater ? "water" : "sand", (x1 + x2) / 2.0, (y1 + y2) / 2.0 + 20);
            } else {
                gc.setStroke(type == TerrainType.ROUGH ? Color.web("#38A169") : Color.web("#2B6E1F"));
                gc.setLineWidth(4.0);
                gc.strokeLine(x1, y1, x2, y2);
            }
        }
        gc.setTextAlign(TextAlignment.LEFT);
    }

    private void drawObstacles(GraphicsContext gc, List<Obstacle> obstacles) {
        if (obstacles == null) return;
        gc.setFill(Color.web("#4A5568"));
        for (Obstacle obs : obstacles) {
            List<Vector2D> verts = obs.getVertices();
            if (verts == null || verts.isEmpty()) continue;
            double[] xs = verts.stream().mapToDouble(Vector2D::getX).toArray();
            double[] ys = verts.stream().mapToDouble(Vector2D::getY).toArray();
            gc.fillPolygon(xs, ys, verts.size());
        }
    }

    private void drawCupAndFlag(GraphicsContext gc, Vector2D cup) {
        if (cup == null) return;
        gc.setFill(Color.web("#144210"));
        gc.fillOval(cup.getX() - 12, cup.getY() - 12, 24, 24);
        gc.setStroke(Color.web("#8C5828"));
        gc.setLineWidth(5.0);
        gc.strokeLine(cup.getX(), cup.getY(), cup.getX(), cup.getY() - 105);
        gc.setFill(Color.web("#E0483E"));
        gc.fillPolygon(
                new double[]{cup.getX(), cup.getX() + 62, cup.getX()},
                new double[]{cup.getY() - 105, cup.getY() - 86, cup.getY() - 67}, 3
        );
    }

    private void drawTrajectoryArc(GraphicsContext gc) {
        if (trajectoryDots == null || trajectoryDots.size() < 2) return;
        gc.setStroke(Color.web("#4A5568"));
        gc.setLineWidth(3.0);
        gc.setLineDashes(12, 10);
        for (int i = 0; i < trajectoryDots.size() - 1; i++) {
            gc.strokeLine(trajectoryDots.get(i).getX(), trajectoryDots.get(i).getY(),
                    trajectoryDots.get(i + 1).getX(), trajectoryDots.get(i + 1).getY());
        }
        gc.setLineDashes(0);
        gc.setFill(Color.web("#4A5568"));
        for (int i = 1; i < trajectoryDots.size(); i += 2) {
            gc.fillOval(trajectoryDots.get(i).getX() - 4, trajectoryDots.get(i).getY() - 4, 8, 8);
        }
    }

    private void drawBall(GraphicsContext gc) {
        if (ballPos == null) return;
        gc.setFill(Color.WHITE);
        gc.setStroke(Color.web("#2D3748"));
        gc.setLineWidth(2.5);
        gc.fillOval(ballPos.getX() - BALL_RADIUS, ballPos.getY() - BALL_RADIUS, BALL_RADIUS * 2, BALL_RADIUS * 2);
        gc.strokeOval(ballPos.getX() - BALL_RADIUS, ballPos.getY() - BALL_RADIUS, BALL_RADIUS * 2, BALL_RADIUS * 2);
    }

    private void drawTopHUD(GraphicsContext gc) {
        gc.setFill(Color.web("#2E3744"));
        gc.fillRect(45, 35, VIRTUAL_WIDTH - 90, 95);

        double wind = currentLevel.getWind();
        String windText = (wind > 0 ? "→ " : wind < 0 ? "← " : "") + Math.round(Math.abs(wind)) + " mph";
        String[] labels = {"HOLE", "PAR", "STROKES", "WIND", "SCORE"};
        String[] values = {
                currentLevel.getHoleNumber() + " / " + TOTAL_HOLES,
                String.valueOf(currentLevel.getPar()),
                String.valueOf(strokes),
                windText,
                (totalScore > 0 ? "+" : "") + totalScore
        };

        double colWidth = (VIRTUAL_WIDTH - 260) / 5.0;
        gc.setTextAlign(TextAlignment.CENTER);
        for (int i = 0; i < 5; i++) {
            double cx = 70 + colWidth * (i + 0.5);
            gc.setFill(Color.web("#9AA5B4"));
            gc.setFont(Font.font("Outfit", FontWeight.NORMAL, 16));
            gc.fillText(labels[i], cx, 68);
            gc.setFill(Color.WHITE);
            gc.setFont(Font.font("Outfit", FontWeight.BOLD, 28));
            gc.fillText(values[i], cx, 105);
        }
        gc.setTextAlign(TextAlignment.LEFT);

        gc.setFill(Color.web("#3B4656"));
        gc.fillRect(PAUSE_BTN_X, PAUSE_BTN_Y, PAUSE_BTN_SIZE, PAUSE_BTN_SIZE);
        gc.setFill(Color.WHITE);
        if (isPaused) {
            double cx = PAUSE_BTN_X + PAUSE_BTN_SIZE / 2.0, cy = PAUSE_BTN_Y + PAUSE_BTN_SIZE / 2.0;
            gc.fillPolygon(new double[]{cx - 9, cx + 13, cx - 9}, new double[]{cy - 12, cy, cy + 12}, 3);
        } else {
            double sx = PAUSE_BTN_X + (PAUSE_BTN_SIZE / 2.0) - 9, sy = PAUSE_BTN_Y + (PAUSE_BTN_SIZE - 22) / 2.0;
            gc.fillRect(sx, sy, 6, 22);
            gc.fillRect(sx + 12, sy, 6, 22);
        }
    }

    private void drawPowerGauge(GraphicsContext gc) {
        double barX = VIRTUAL_WIDTH - 125, barY = 550, barW = 56, barH = 340;
        gc.setFill(Color.web("#1E2530"));
        gc.fillRect(barX, barY, barW, barH);

        double fillH = (barH - 16) * Math.max(0.0, Math.min(1.0, powerRatio));
        gc.setFill(Color.web("#1BC45D"));
        gc.fillRect(barX + 8, barY + barH - 8 - fillH, barW - 16, fillH);

        gc.save();
        gc.translate(barX + (barW / 2.0) + 5, barY + 48);
        gc.rotate(-90);
        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Outfit", FontWeight.BOLD, 14));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText("POWER", 0, 0);
        gc.restore();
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