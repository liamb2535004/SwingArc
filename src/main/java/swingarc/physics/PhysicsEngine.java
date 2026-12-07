package swingarc.physics;

import java.util.List;
import swingarc.environment.Level;
import swingarc.environment.Obstacle;
import swingarc.environment.TerrainSegment;
import swingarc.environment.Vector2D;

/**
 * Simulation engine responsible for advancing Ball kinematics over fixed
 * time steps, applying gravity, wind, and surface friction multipliers, launching
 * shots, and delegating collision checks to CollisionDetector.
 */
public class PhysicsEngine {

    public static final double GRAVITY = 980.0;
    public static final double STOP_SPEED = 8.0;
    public static final double WIND_SCALE = 40.0;

    private static double powerMultiplier = 1.0;
    private static double gravityMultiplier = 1.0;

    private final CollisionDetector collisionDetector;

    /**
     * Constructs a PhysicsEngine with a default CollisionDetector.
     */
    public PhysicsEngine() {
        this(new CollisionDetector());
    }

    /**
     * Constructs a PhysicsEngine using the provided collision detector,
     * falling back to a default instance if null.
     *
     * @param collisionDetector collision resolver used during simulation steps
     */
    public PhysicsEngine(CollisionDetector collisionDetector) {
        this.collisionDetector = collisionDetector != null
                ? collisionDetector
                : new CollisionDetector();
    }

    /**
     * @return the active shot power multiplier applied on launch
     */
    public static double getPowerMultiplier() {
        return powerMultiplier;
    }

    /**
     * Sets the shot power multiplier, clamping to a minimum of 0.1.
     *
     * @param multiplier desired power multiplier
     */
    public static void setPowerMultiplier(double multiplier) {
        powerMultiplier = Math.max(0.1, multiplier);
    }

    /**
     * @return the active gravity multiplier applied during airborne integration
     */
    public static double getGravityMultiplier() {
        return gravityMultiplier;
    }

    /**
     * Sets the gravity multiplier, clamping to a minimum of 0.1.
     *
     * @param multiplier desired gravity multiplier
     */
    public static void setGravityMultiplier(double multiplier) {
        gravityMultiplier = Math.max(0.1, multiplier);
    }

    /**
     * @return the CollisionDetector used by this engine
     */
    public CollisionDetector getCollisionDetector() {
        return collisionDetector;
    }

    /**
     * Advances ball physics for a single step using the supplied Level's
     * wind, terrain, and obstacles (or zero wind if level is null).
     *
     * @param ball  the ball to update
     * @param dt    elapsed time step in seconds
     * @param level active hole environment
     */
    public void update(Ball ball, double dt, Level level) {
        if (level == null) {
            update(ball, dt, 0.0);
            return;
        }
        update(ball, dt, level.getWind(), level.getTerrain(), level.getObstacles());
    }

    /**
     * Integrates ball motion, resolves terrain and obstacle collisions, and stops
     * slow-rolling grounded balls below #STOP_SPEED.
     *
     * @param ball      the ball to update
     * @param dt        elapsed time step in seconds
     * @param wind      horizontal wind factor
     * @param terrain   terrain segments for collision resolution
     * @param obstacles obstacles for collision resolution
     */
    public void update(Ball ball, double dt, double wind,
                       List<TerrainSegment> terrain, List<Obstacle> obstacles) {
        if (ball == null || dt <= 0.0 || !ball.isMoving() || ball.isInWater()) {
            return;
        }

        integrate(ball, dt, wind);
        collisionDetector.resolve(ball, terrain, obstacles);

        if (ball.isInWater()) {
            return;
        }

        if (ball.isGrounded() && ball.getVelocity().magnitude() < STOP_SPEED) {
            ball.stop();
        }
    }

    /**
     * Integrates ball motion with wind and no terrain/obstacle collision checks.
     *
     * @param ball the ball to update
     * @param dt   elapsed time step in seconds
     * @param wind horizontal wind factor
     */
    public void update(Ball ball, double dt, double wind) {
        if (ball == null || dt <= 0.0 || !ball.isMoving() || ball.isInWater()) {
            return;
        }

        integrate(ball, dt, wind);

        if (ball.getVelocity().magnitude() < STOP_SPEED) {
            ball.stop();
        }
    }

    /**
     * Applies gravity and wind when airborne or rolling friction when grounded,
     * then advances position by velocity * dt.
     *
     * @param ball the ball being integrated
     * @param dt   elapsed time step in seconds
     * @param wind horizontal wind factor
     */
    private void integrate(Ball ball, double dt, double wind) {
        Vector2D velocity = ball.getVelocity();

        if (!ball.isGrounded()) {
            velocity.setY(velocity.getY() + (GRAVITY * gravityMultiplier) * dt);
            velocity.setX(velocity.getX() + wind * WIND_SCALE * dt);
        } else {
            applyFriction(ball, dt);
        }

        Vector2D position = ball.getPosition();
        position.setX(position.getX() + velocity.getX() * dt);
        position.setY(position.getY() + velocity.getY() * dt);
    }

    /**
     * Applies exponential velocity damping based on the ball's current surface friction
     * and snaps near-zero speeds to a full stop.
     *
     * @param ball the grounded ball
     * @param dt   elapsed time step in seconds
     */
    void applyFriction(Ball ball, double dt) {
        Vector2D velocity = ball.getVelocity();
        double speed = velocity.magnitude();
        if (speed == 0.0) {
            return;
        }

        double friction = Math.max(0.0, ball.getSurfaceFriction());
        double damping = Math.exp(-friction * 6.0 * dt);
        velocity.scaleInPlace(damping);

        if (velocity.magnitude() < STOP_SPEED) {
            velocity.set(0.0, 0.0);
        }
    }

    /**
     * Scales launchVelocity by #powerMultiplier and launches the ball.
     *
     * @param ball           the ball to launch
     * @param launchVelocity base launch velocity vector
     */
    public void launch(Ball ball, Vector2D launchVelocity) {
        if (ball == null || launchVelocity == null) {
            return;
        }
        ball.launch(launchVelocity.multiply(powerMultiplier));
    }
}