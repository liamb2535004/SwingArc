package swingarc.controllers;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.PauseTransition;
import javafx.animation.Timeline;
import javafx.scene.input.MouseEvent;
import javafx.util.Duration;
import swingarc.environment.Level;
import swingarc.environment.Vector2D;
import swingarc.levelView.LevelLoader;
import swingarc.levelView.ScorecardData;
import swingarc.physics.Ball;
import swingarc.physics.PhysicsEngine;

import java.util.ArrayList;
import java.util.List;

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

    private Vector2D lastSafePosition;
    private boolean isAiming = false;
    private boolean isTransitioning = false;
    private Vector2D pendingLaunchVelocity = null;

    public GameController(LevelLoader view) {
        this.view = view;
        this.physicsEngine = new PhysicsEngine();
        this.ball = new Ball(new Vector2D(200, 770), 12.0);

        this.physicsTimeline = new Timeline(
                new KeyFrame(Duration.seconds(FIXED_DT), e -> stepSimulation())
        );
        this.physicsTimeline.setCycleCount(Animation.INDEFINITE);
    }

    public void start() {
        syncBallToCurrentHole();
        physicsTimeline.play();
    }

    public void stop() {
        physicsTimeline.stop();
    }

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

    public void onMousePressed(MouseEvent e) {
        if (e.isConsumed() || ball.isMoving() || isTransitioning || view.isPaused()) return;

        Vector2D mouseWorld = screenToWorld(e.getX(), e.getY());
        if (mouseWorld.getY() < 140) return; // Ignore clicks on top HUD bar

        isAiming = true;
        updateAim(mouseWorld);
        view.render();
    }

    public void onMouseDragged(MouseEvent e) {
        if (!isAiming || ball.isMoving() || isTransitioning || view.isPaused()) return;
        updateAim(screenToWorld(e.getX(), e.getY()));
        view.render();
    }

    public void onMouseReleased(MouseEvent e) {
        if (!isAiming) return;
        isAiming = false;
        view.setTrajectoryDots(List.of());
        view.setPowerRatio(0.0);

        if (pendingLaunchVelocity != null && pendingLaunchVelocity.magnitude() > 25.0) {
            lastSafePosition = new Vector2D(ball.getPosition());
            physicsEngine.launch(ball, pendingLaunchVelocity);
            view.setStrokes(view.getStrokes() + 1);
        }
        pendingLaunchVelocity = null;
        view.render();
    }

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

    private List<Vector2D> predictTrajectory(Vector2D launchVel) {
        Level level = view.getCurrentLevel();
        if (level == null) return List.of();

        Ball ghost = new Ball(new Vector2D(ball.getPosition()), ball.getRadius());
        ghost.launch(launchVel);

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

        if (physicsEngine.getCollisionDetector().isInCup(ball, level.getCupPosition(), 20.0)
                && ball.getVelocity().magnitude() < 420.0) {
            handleHoleCompleted(level);
        }
    }

    private void handleWaterHazard() {
        ball.stop();
        isTransitioning = true;

        PauseTransition hazardDelay = new PauseTransition(Duration.millis(450));
        hazardDelay.setOnFinished(event -> {
            ball.setInWater(false);
            ball.setGrounded(true);
            ball.setPosition(lastSafePosition.getX(), lastSafePosition.getY());
            view.setBallPos(ball.getPosition());
            view.setStrokes(view.getStrokes() + 1); // +1 penalty stroke
            isTransitioning = false;
            view.render();
        });
        hazardDelay.play();
    }

    private void handleHoleCompleted(Level level) {
        ball.stop();
        isTransitioning = true;

        int holeDiff = view.getStrokes() - level.getPar();
        view.setTotalScore(view.getTotalScore() + holeDiff);
        ScorecardData.recordHole(level.getHoleNumber(), level.getPar(), view.getStrokes());

        PauseTransition holeDelay = new PauseTransition(Duration.millis(650));
        holeDelay.setOnFinished(event -> {
            int nextHole = level.getHoleNumber() + 1;
            if (nextHole <= TOTAL_HOLES) {
                view.startHole(nextHole);
                syncBallToCurrentHole();
            } else {
                stop();
                view.onCourseCompleted();
            }
        });
        holeDelay.play();
    }

    private Vector2D screenToWorld(double screenX, double screenY) {
        double w = view.getGameCanvas().getWidth();
        double h = view.getGameCanvas().getHeight();
        if (w <= 0 || h <= 0) {
            w = VIRTUAL_WIDTH;
            h = VIRTUAL_HEIGHT;
        }
        double vx = screenX / (w / VIRTUAL_WIDTH);
        double vy = screenY / (h / VIRTUAL_HEIGHT);
        return new Vector2D(vx + view.computeCameraX(), vy);
    }
}