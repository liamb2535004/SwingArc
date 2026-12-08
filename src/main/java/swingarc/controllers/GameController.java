package swingarc.controllers;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.PauseTransition;
import javafx.animation.Timeline;
import javafx.scene.input.MouseEvent;
import javafx.util.Duration;
import swingarc.PlayerDataManager;
import swingarc.SoundEffect;
import swingarc.environment.Level;
import swingarc.environment.Vector2D;
import swingarc.level.LevelLoader;
import swingarc.level.ScorecardData;
import swingarc.physics.Ball;
import swingarc.physics.PhysicsEngine;

import java.util.ArrayList;
import java.util.List;

/**
 * Controller managing the fixed-timestep gameplay loop, slingshot aiming input,
 * trajectory preview calculation, water hazard recovery, and hole completion flow.
 */
public class GameController {

    private static final double VIRTUAL_WIDTH = 1920.0;
    private static final double VIRTUAL_HEIGHT = 1080.0;
    private static final double FIXED_DT = 1.0 / 60.0;

    private static final double MAX_DRAG_DISTANCE = 260.0;
    private static final double MAX_LAUNCH_SPEED = 1350.0;
    private static final int TOTAL_HOLES = 9;

    private final LevelLoader view;
    private final PhysicsEngine physicsEngine;
    private final Ball ball;
    private final Timeline physicsTimeline;
    private final SoundEffect hardHitSound = new SoundEffect("/sounds/hit.mp3");
    private final SoundEffect inHoleSound = new SoundEffect("/sounds/in_hole.mp3");
    private final SoundEffect puttSound = new SoundEffect("/sounds/putt.mp3");
    private final SoundEffect splashSound = new SoundEffect("/sounds/splash.mp3");
    private Vector2D lastSafePosition;
    private Vector2D pendingLaunchVelocity = null;
    private boolean isAiming = false;
    private boolean isTransitioning = false;

    /**
     * Constructs a {@code GameController} bound to the given {@link LevelLoader}
     * and initializes a 60 FPS fixed-timestep simulation {@link Timeline}.
     *
     * @param view the level controller/view coordinating hole state and rendering
     */
    public GameController(LevelLoader view) {
        this.view = view;
        this.physicsEngine = new PhysicsEngine();
        this.ball = new Ball(new Vector2D(200, 770), 12.0);

        this.physicsTimeline = new Timeline(
                new KeyFrame(Duration.seconds(FIXED_DT), e -> stepSimulation())
        );
        this.physicsTimeline.setCycleCount(Animation.INDEFINITE);
    }

    /**
     * Synchronizes the ball to the current hole's tee and starts the physics loop.
     */
    public void start() {
        syncBallToCurrentHole();
        physicsTimeline.play();
    }

    /**
     * Stops the physics simulation loop.
     */
    public void stop() {
        physicsTimeline.stop();
    }

    /**
     * Reports whether the game may be paused right now. Pausing is refused while a
     * hazard reset or hole-completion transition is playing, so the pause menu can
     * never interrupt those timed sequences.
     *
     * @return {@code true} if no transition is in progress
     */
    public boolean canPause() {
        return !isTransitioning;
    }

    /**
     * Cancels an aim in progress (for example when the game is paused mid-drag)
     * without taking a stroke, and clears the trajectory preview and power gauge.
     */
    public void cancelAim() {
        if (!isAiming) return;
        isAiming = false;
        pendingLaunchVelocity = null;
        view.setTrajectoryDots(List.of());
        view.setPowerRatio(0.0);
    }

    /**
     * Resets ball motion, hazard flags, aiming state, and position to the active
     * hole's tee coordinates, then refreshes the view.
     */
    public void syncBallToCurrentHole() {
        Level level = view.getCurrentLevel();
        if (level == null) return;

        Vector2D tee = level.getTeePosition();
        double startX = (tee != null) ? tee.getX() : 200.0;
        double startY = (tee != null) ? tee.getY() - ball.getRadius() : 770.0;

        ball.stop();
        ball.setInWater(false);
        ball.setGrounded(true);
        ball.setPosition(startX, startY);

        lastSafePosition = new Vector2D(startX, startY);
        isAiming = false;
        isTransitioning = false;
        pendingLaunchVelocity = null;

        view.setBallPos(ball.getPosition());
        view.setPowerRatio(0.0);
        view.setTrajectoryDots(List.of());
        view.render();
    }

    /**
     * Begins slingshot aiming when the player presses the mouse outside the top HUD bar
     * while the ball is stationary and gameplay is active.
     *
     * @param e the mouse-pressed event in canvas coordinates
     */
    public void onMousePressed(MouseEvent e) {
        if (e.isConsumed() || ball.isMoving() || isTransitioning || view.isPaused()) return;

        Vector2D mouseWorld = screenToWorld(e.getX(), e.getY());
        // Ignore clicks overlapping the top status bar region
        if (mouseWorld.getY() < 140) return;

        isAiming = true;
        updateAim(mouseWorld);
        view.render();
    }

    /**
     * Updates power ratio and predicted trajectory dots while dragging the slingshot.
     *
     * @param e the mouse-dragged event in canvas coordinates
     */
    public void onMouseDragged(MouseEvent e) {
        if (!isAiming || ball.isMoving() || isTransitioning || view.isPaused()) return;
        updateAim(screenToWorld(e.getX(), e.getY()));
        view.render();
    }

    /**
     * Launches the ball and increments the stroke count if the pull exceeds the
     * minimum launch threshold, then clears aiming visuals.
     *
     * @param e the mouse-released event in canvas coordinates
     */
    public void onMouseReleased(MouseEvent e) {
        if (!isAiming) return;
        isAiming = false;
        view.setTrajectoryDots(List.of());
        view.setPowerRatio(0.0);

        // Require a minimum drag speed so accidental micro-clicks do not register a stroke
        if (pendingLaunchVelocity != null && pendingLaunchVelocity.magnitude() > 25.0) {
            lastSafePosition = new Vector2D(ball.getPosition());
            physicsEngine.launch(ball, pendingLaunchVelocity);

            if (pendingLaunchVelocity.magnitude() < 500.0) {
                puttSound.play();
            } else {
                hardHitSound.play();
            }

            view.setStrokes(view.getStrokes() + 1);
        }
        pendingLaunchVelocity = null;
        view.render();
    }

    /**
     * Computes slingshot pull vector (inverted toward the target direction), clamped
     * power ratio, launch velocity, and trajectory preview dots.
     *
     * @param mouseWorld the pointer position converted into virtual world coordinates
     */
    private void updateAim(Vector2D mouseWorld) {
        double dx = ball.getPosition().getX() - mouseWorld.getX();
        double dy = ball.getPosition().getY() - mouseWorld.getY();
        double dragDist = Math.hypot(dx, dy);

        if (dragDist < 5.0) {
            pendingLaunchVelocity = null;
            view.setPowerRatio(0.0);
            view.setTrajectoryDots(List.of());
            return;
        }

        double clampedDist = Math.min(dragDist, MAX_DRAG_DISTANCE);
        double ratio = clampedDist / MAX_DRAG_DISTANCE;
        double speed = ratio * MAX_LAUNCH_SPEED;

        double nx = dx / dragDist;
        double ny = dy / dragDist;
        pendingLaunchVelocity = new Vector2D(nx * speed, ny * speed);

        view.setPowerRatio(ratio);
        view.setTrajectoryDots(predictTrajectory(pendingLaunchVelocity));
    }

    /**
     * Simulates a temporary ghost ball forward to generate trajectory preview points.
     *
     * @param launchVel the initial launch velocity vector before physics multipliers
     * @return a sampled list of predicted world positions along the path
     */
    private List<Vector2D> predictTrajectory(Vector2D launchVel) {
        Level level = view.getCurrentLevel();
        if (level == null) return List.of();

        Ball ghost = new Ball(new Vector2D(ball.getPosition()), ball.getRadius());
        physicsEngine.launch(ghost, launchVel);

        List<Vector2D> dots = new ArrayList<>();
        for (int step = 0; step < 45; step++) {
            physicsEngine.update(ghost, FIXED_DT, level);
            if (step % 3 == 0) {
                dots.add(new Vector2D(ghost.getPosition()));
            }
            if (ghost.isInWater() || !ghost.isMoving()) break;
        }
        return dots;
    }

    /**
     * Advances the active ball physics by {@code FIXED_DT} and checks for water
     * hazards, out-of-bounds falls, and cup completion.
     */
    private void stepSimulation() {
        if (view.isPaused() || isTransitioning || !ball.isMoving()) return;

        Level level = view.getCurrentLevel();
        if (level == null) return;

        physicsEngine.update(ball, FIXED_DT, level);
        view.setBallPos(ball.getPosition());
        view.render();

        if (ball.isInWater() || ball.getPosition().getY() > VIRTUAL_HEIGHT + 50.0) {
            handleWaterHazard();
            return;
        }

        // Cap capture speed so fast shots roll past or bounce rather than teleporting in
        if (physicsEngine.getCollisionDetector().isInCup(ball, level.getCupPosition(), 20.0)
                && ball.getVelocity().magnitude() < 420.0) {
            handleHoleCompleted(level);
        }
    }

    /**
     * Pauses active play briefly on a water hazard, then restores the ball to its last
     * safe position with a one-stroke penalty.
     */
    private void handleWaterHazard() {
        ball.stop();
        isTransitioning = true;

        PauseTransition hazardDelay = new PauseTransition(Duration.millis(450));
        hazardDelay.setOnFinished(event -> {
            ball.setInWater(false);
            ball.setGrounded(true);
            ball.setPosition(lastSafePosition.getX(), lastSafePosition.getY());
            view.setBallPos(ball.getPosition());
            view.setStrokes(view.getStrokes() + 1);
            isTransitioning = false;
            view.render();
        });

        splashSound.play();
        hazardDelay.play();
    }

    /**
     * Records hole results on the scorecard and transitions to the next hole or
     * end-of-course screen after a short delay.
     *
     * @param level the level model for the hole that was just completed
     */
    private void handleHoleCompleted(Level level) {
        ball.stop();
        isTransitioning = true;

        int score = view.getStrokes() - level.getPar();
        PlayerDataManager.getInstance().saveHoleScore(view.getCurrentLevel().getHoleNumber(), score);
        view.setTotalScore(view.getTotalScore() + score);

        ScorecardData.recordHole(level.getHoleNumber(), level.getPar(), view.getStrokes());

        PauseTransition holeDelay = new PauseTransition(Duration.millis(650));
        holeDelay.setOnFinished(event -> {
            int nextHole = level.getHoleNumber() + 1;
            if (nextHole <= TOTAL_HOLES) {
                view.switchToScorecard();
                syncBallToCurrentHole();
            } else {
                stop();
                view.switchToScorecard();
            }
        });

        inHoleSound.play();
        holeDelay.play();
    }

    /**
     * Converts canvas screen coordinates into virtual 1920x1080 world coordinates,
     * accounting for viewport scaling and horizontal camera scroll.
     *
     * @param screenX the X coordinate in canvas pixel space
     * @param screenY the Y coordinate in canvas pixel space
     * @return the corresponding position in virtual world space
     */
    private Vector2D screenToWorld(double screenX, double screenY) {
        double w = view.getGameCanvas().getWidth();
        double h = view.getGameCanvas().getHeight();
        // Fall back to virtual dimensions before layout bounds are measured
        if (w <= 0 || h <= 0) {
            w = VIRTUAL_WIDTH;
            h = VIRTUAL_HEIGHT;
        }
        double vx = screenX / (w / VIRTUAL_WIDTH);
        double vy = screenY / (h / VIRTUAL_HEIGHT);
        return new Vector2D(vx + view.computeCameraX(), vy);
    }
}