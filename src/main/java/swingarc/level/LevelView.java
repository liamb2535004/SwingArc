package swingarc.level;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import swingarc.environment.Level;
import swingarc.environment.Obstacle;
import swingarc.environment.TerrainSegment;
import swingarc.environment.TerrainType;
import swingarc.environment.Vector2D;

import java.util.List;

/**
 * View component responsible for rendering the golf course, terrain, hazards,
 * cup and flag, trajectory arc, ball, HUD, power gauge, and pause overlay
 * onto a JavaFX Canvas using a virtual 1920x1080 coordinate space.
 */
public class LevelView {

    public static final double VIRTUAL_WIDTH = 1920.0;
    public static final double VIRTUAL_HEIGHT = 1080.0;
    public static final double BALL_RADIUS = 12.0;
    public static final int TOTAL_HOLES = 9;

    public static final double PAUSE_BTN_X = VIRTUAL_WIDTH - 135;
    public static final double PAUSE_BTN_Y = 50;
    public static final double PAUSE_BTN_SIZE = 65;

    public static final double MENU_BTN_WIDTH = 340;
    public static final double MENU_BTN_HEIGHT = 64;
    public static final double MENU_BTN_X = (VIRTUAL_WIDTH - MENU_BTN_WIDTH) / 2.0;
    public static final double HOW_TO_PLAY_BTN_Y = 500;
    public static final double SETTINGS_BTN_Y = 584;
    public static final double MAIN_MENU_BTN_Y = 668;

    private final Canvas canvas;

    /**
     * Constructs a LevelView bound to the target Canvas.
     *
     * @param canvas the JavaFX canvas on which frames are drawn
     */
    public LevelView(Canvas canvas) {
        this.canvas = canvas;
    }

    /**
     * @return the underlying Canvas
     */
    public Canvas getCanvas() {
        return canvas;
    }

    /**
     * Renders a full frame scaled from virtual 1920x1080 coordinates to the
     * current canvas dimensions.
     *
     * @param currentLevel   active hole level data
     * @param ballPos        current ball position in world space
     * @param trajectoryDots sampled aiming arc points in world space
     * @param powerRatio     normalized shot power in {@code [0.0, 1.0]}
     * @param strokes        current stroke count on the hole
     * @param totalScore     cumulative score relative to par
     * @param isPaused       whether the pause menu overlay should be drawn
     * @param cameraX        horizontal camera scroll offset in world space
     */
    public void render(Level currentLevel,
                       Vector2D ballPos,
                       List<Vector2D> trajectoryDots,
                       double powerRatio,
                       int strokes,
                       int totalScore,
                       boolean isPaused,
                       double cameraX) {
        if (currentLevel == null || canvas == null) return;

        double w = canvas.getWidth();
        double h = canvas.getHeight();
        // Resolve scene dimensions early if bound canvas dimensions are not yet measured
        if (w <= 0 || h <= 0) {
            if (canvas.getScene() == null || canvas.getScene().getWidth() <= 0) return;
            w = canvas.getScene().getWidth();
            h = canvas.getScene().getHeight();
            canvas.widthProperty().unbind();
            canvas.heightProperty().unbind();
            canvas.setWidth(w);
            canvas.setHeight(h);
        }

        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.save();
        gc.scale(w / VIRTUAL_WIDTH, h / VIRTUAL_HEIGHT);

        // Sky backdrop
        gc.setFill(Color.web("#DFF0FF"));
        gc.fillRect(0, 0, VIRTUAL_WIDTH, VIRTUAL_HEIGHT);

        // entities shifted by horizontal camera offset
        gc.save();
        gc.translate(-cameraX, 0);
        drawTerrain(gc, currentLevel.getTerrain());
        drawObstacles(gc, currentLevel.getObstacles());
        drawCupAndFlag(gc, currentLevel.getCupPosition());
        drawTrajectoryArc(gc, trajectoryDots);
        drawBall(gc, ballPos);
        gc.restore();

        // Fixed screen-space HUD and power meter
        drawTopHUD(gc, currentLevel, strokes, totalScore, isPaused);
        drawPowerGauge(gc, powerRatio);

        if (isPaused) {
            drawPauseOverlay(gc);
        }

        gc.restore();
    }

    /**
     * Draws the translucent backdrop, pause card, and navigation buttons.
     *
     * @param gc graphics context in virtual coordinate space
     */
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

    /**
     * Draws a single labeled button inside the pause menu card.
     *
     * @param gc    graphics context in virtual coordinate space
     * @param y     top Y coordinate of the button
     * @param label centered button label text
     */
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

    /**
     * Fills the terrain polygon down to the bottom of the virtual viewport and
     * renders surface styling/labels for fairway, rough, sand, and water segments.
     *
     * @param gc       graphics context in world space
     * @param segments ordered terrain segments for the hole
     */
    private void drawTerrain(GraphicsContext gc, List<TerrainSegment> segments) {
        if (segments == null || segments.isEmpty()) return;

        // Close polygon through the bottom corners of the virtual viewport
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

    /**
     * Draws polygon obstacles on the course.
     *
     * @param gc        graphics context in world space
     * @param obstacles obstacles to render
     */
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

    /**
     * Draws the hole cup, flagpole, and flag pennant at cup.
     *
     * @param gc  graphics context in world space
     * @param cup cup position in world space
     */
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

    /**
     * Draws the dashed aiming arc and accent dots along predicted trajectory points.
     *
     * @param gc             graphics context in world space
     * @param trajectoryDots predicted path coordinates
     */
    private void drawTrajectoryArc(GraphicsContext gc, List<Vector2D> trajectoryDots) {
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
        // Place larger markers on every second sampled node for visual cadence
        for (int i = 1; i < trajectoryDots.size(); i += 2) {
            gc.fillOval(trajectoryDots.get(i).getX() - 4, trajectoryDots.get(i).getY() - 4, 8, 8);
        }
    }

    /**
     * Draws the golf ball at ballPos.
     *
     * @param gc      graphics context in world space
     * @param ballPos ball center coordinates in world space
     */
    private void drawBall(GraphicsContext gc, Vector2D ballPos) {
        if (ballPos == null) return;
        gc.setFill(Color.WHITE);
        gc.setStroke(Color.web("#2D3748"));
        gc.setLineWidth(2.5);
        gc.fillOval(ballPos.getX() - BALL_RADIUS, ballPos.getY() - BALL_RADIUS, BALL_RADIUS * 2, BALL_RADIUS * 2);
        gc.strokeOval(ballPos.getX() - BALL_RADIUS, ballPos.getY() - BALL_RADIUS, BALL_RADIUS * 2, BALL_RADIUS * 2);
    }

    /**
     * Draws the top status bar displaying hole number, par, strokes, wind,
     * cumulative score, and the pause/resume control button.
     *
     * @param gc           graphics context in virtual space
     * @param currentLevel active hole level data
     * @param strokes      current stroke count
     * @param totalScore   cumulative score relative to par
     * @param isPaused     whether the pause state icon (play triangle) should be shown
     */
    private void drawTopHUD(GraphicsContext gc, Level currentLevel, int strokes, int totalScore, boolean isPaused) {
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

    /**
     * Draws the vertical shot power gauge clamped to [0.0, 1.0].
     *
     * @param gc         graphics context in virtual space
     * @param powerRatio fill ratio for the power bar
     */
    private void drawPowerGauge(GraphicsContext gc, double powerRatio) {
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
}