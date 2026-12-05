package swingarc.controllers;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.PauseTransition;
import javafx.animation.Timeline;
import javafx.util.Duration;
import swingarc.environment.Level;
import swingarc.environment.Vector2D;
import swingarc.levelView.LevelLoader;
import swingarc.levelView.ScorecardData;
import swingarc.physics.Ball;
import swingarc.physics.PhysicsEngine;

import java.util.List;

public class GameController {

    private static final double VIRTUAL_HEIGHT = 1080.0;
    private static final double FIXED_DT = 1.0 / 60.0;

    private static final int TOTAL_HOLES = 9;

    private final LevelLoader view;
    private final PhysicsEngine physicsEngine;
    private final Ball ball;
    private final Timeline physicsTimeline;

    private Vector2D lastSafePosition;
    private boolean isTransitioning = false;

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
        isTransitioning = false;

        view.setBallPos(ball.getPosition());
        view.setPowerRatio(0.0);
        view.setTrajectoryDots(List.of());
        view.render();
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
}