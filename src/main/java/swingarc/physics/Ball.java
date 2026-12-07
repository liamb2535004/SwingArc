package swingarc.physics;

import swingarc.environment.Vector2D;

/**
 * Physics model for the golf ball, encapsulating position, velocity, radius,
 * contact/hazard flags, and surface friction state.
 */
public class Ball {
    private final Vector2D position;
    private final Vector2D velocity;
    private double radius;
    private boolean moving;
    private boolean grounded;
    private boolean inWater;
    private double surfaceFriction;

    /**
     * Constructs a stationary ball at (0, 0) with a default radius of 8.0.
     */
    public Ball() {
        this(new Vector2D(), 8.0);
    }

    /**
     * Constructs a stationary ball at a copy of position with the given radius.
     *
     * @param position initial world position
     * @param radius   ball collision radius
     */
    public Ball(Vector2D position, double radius) {
        this.position = new Vector2D(position);
        this.velocity = new Vector2D();
        this.radius = radius;
        this.moving = false;
        this.grounded = true;
        this.inWater = false;
        this.surfaceFriction = 0.0;
    }

    /**
     * Constructs a stationary ball at (x, y) with the given radius.
     *
     * @param x      initial horizontal position
     * @param y      initial vertical position
     * @param radius ball collision radius
     */
    public Ball(double x, double y, double radius) {
        this(new Vector2D(x, y), radius);
    }

    /**
     * @return the ball's current position vector
     */
    public Vector2D getPosition() {
        return position;
    }

    /**
     * @return the ball's current velocity vector
     */
    public Vector2D getVelocity() {
        return velocity;
    }

    /**
     * @return the ball's radius
     */
    public double getRadius() {
        return radius;
    }

    /**
     * @param radius the ball's radius to set
     */
    public void setRadius(double radius) {
        this.radius = radius;
    }

    /**
     * @return true if the ball is currently in motion
     */
    public boolean isMoving() {
        return moving;
    }

    /**
     * @param moving whether the ball is in motion
     */
    public void setMoving(boolean moving) {
        this.moving = moving;
    }

    /**
     * @return true if the ball is resting on or rolling along a surface
     */
    public boolean isGrounded() {
        return grounded;
    }

    /**
     * @param grounded whether the ball is grounded
     */
    public void setGrounded(boolean grounded) {
        this.grounded = grounded;
    }

    /**
     * @return the current surface friction coefficient affecting rolling damping
     */
    public double getSurfaceFriction() {
        return surfaceFriction;
    }

    /**
     * @param surfaceFriction the surface friction coefficient to set
     */
    public void setSurfaceFriction(double surfaceFriction) {
        this.surfaceFriction = surfaceFriction;
    }

    /**
     * @return {@code true} if the ball has entered a water hazard
     */
    public boolean isInWater() {
        return inWater;
    }

    /**
     * @param inWater whether the ball is in water
     */
    public void setInWater(boolean inWater) {
        this.inWater = inWater;
    }

    /**
     * Updates the ball's position coordinates in place.
     *
     * @param x new horizontal position
     * @param y new vertical position
     */
    public void setPosition(double x, double y) {
        this.position.set(x, y);
    }

    /**
     * Updates the ball's velocity components in place.
     *
     * @param x new horizontal velocity
     * @param y new vertical velocity
     */
    public void setVelocity(double x, double y) {
        this.velocity.set(x, y);
    }

    /**
     * Zeroes velocity and marks the ball as no longer moving.
     */
    public void stop() {
        this.velocity.set(0.0, 0.0);
        this.moving = false;
    }

    /**
     * Launches the ball with the given velocity vector and clears airborne/water flags.
     *
     * @param launchVelocity initial velocity vector
     */
    public void launch(Vector2D launchVelocity) {
        this.velocity.set(launchVelocity);
        this.moving = true;
        this.grounded = false;
        this.inWater = false;
    }

    /**
     * Launches the ball with horizontal and vertical velocity components.
     *
     * @param vx initial horizontal velocity
     * @param vy initial vertical velocity
     */
    public void launch(double vx, double vy) {
        launch(new Vector2D(vx, vy));
    }

    /**
     * @return string representation of the ball's state
     */
    @Override
    public String toString() {
        return "Ball{" +
                "position=" + position +
                ", velocity=" + velocity +
                ", radius=" + radius +
                ", moving=" + moving +
                ", grounded=" + grounded +
                ", inWater=" + inWater +
                '}';
    }
}