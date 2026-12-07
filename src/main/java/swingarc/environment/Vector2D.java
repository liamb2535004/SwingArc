package swingarc.environment;

/**
 * Two-dimensional Cartesian vector utility supporting immutable arithmetic
 * operations, in-place mutations, norms, dot products, and normalization.
 */
public class Vector2D {
    private double x;
    private double y;

    /**
     * Constructs a zero vector {@code (0.0, 0.0)}.
     */
    public Vector2D() {
        this(0.0, 0.0);
    }

    /**
     * Constructs a vector with the given {@code x} and {@code y} components.
     *
     * @param x the horizontal component
     * @param y the vertical component
     */
    public Vector2D(double x, double y) {
        this.x = x;
        this.y = y;
    }

    /**
     * Constructs a copy of another {@code Vector2D}.
     *
     * @param other the vector to copy
     */
    public Vector2D(Vector2D other) {
        this(other.x, other.y);
    }

    /**
     * @return the {@code x} component
     */
    public double getX() {
        return x;
    }

    /**
     * @return the {@code y} component
     */
    public double getY() {
        return y;
    }

    /**
     * @param x the new {@code x} component
     */
    public void setX(double x) {
        this.x = x;
    }

    /**
     * @param y the new {@code y} component
     */
    public void setY(double y) {
        this.y = y;
    }

    /**
     * Updates both {@code x} and {@code y} components in place.
     *
     * @param x the new {@code x} component
     * @param y the new {@code y} component
     */
    public void set(double x, double y) {
        this.x = x;
        this.y = y;
    }

    /**
     * Copies the components from another vector into this vector.
     *
     * @param other the source vector
     */
    public void set(Vector2D other) {
        this.x = other.x;
        this.y = other.y;
    }

    /**
     * @return a new {@code Vector2D} with identical components
     */
    public Vector2D copy() {
        return new Vector2D(this.x, this.y);
    }

    /**
     * Returns a new vector equal to {@code this + other}.
     *
     * @param other the vector to add
     * @return the sum vector
     */
    public Vector2D add(Vector2D other) {
        return new Vector2D(this.x + other.x, this.y + other.y);
    }

    /**
     * Returns a new vector equal to {@code this - other}.
     *
     * @param other the vector to subtract
     * @return the difference vector
     */
    public Vector2D subtract(Vector2D other) {
        return new Vector2D(this.x - other.x, this.y - other.y);
    }

    /**
     * Returns a new vector scaled by a scalar factor.
     *
     * @param scalar the multiplier applied to both components
     * @return the scaled vector
     */
    public Vector2D multiply(double scalar) {
        return new Vector2D(this.x * scalar, this.y * scalar);
    }

    /**
     * Adds another vector to this vector in place.
     *
     * @param other the vector to add
     * @return this mutated vector instance
     */
    public Vector2D addInPlace(Vector2D other) {
        this.x += other.x;
        this.y += other.y;
        return this;
    }

    /**
     * Scales this vector by a scalar factor in place.
     *
     * @param scalar the multiplier applied to both components
     * @return this mutated vector instance
     */
    public Vector2D scaleInPlace(double scalar) {
        this.x *= scalar;
        this.y *= scalar;
        return this;
    }

    /**
     * @return the Euclidean length (magnitude) of this vector
     */
    public double magnitude() {
        return Math.sqrt(this.x * this.x + this.y * this.y);
    }

    /**
     * @return the squared Euclidean length, avoiding a square root
     */
    public double lengthSquared() {
        return this.x * this.x + this.y * this.y;
    }

    /**
     * Computes Euclidean distance between this point and {@code other}.
     *
     * @param other the target point vector
     * @return the distance between both vectors
     */
    public double distance(Vector2D other) {
        double dx = this.x - other.x;
        double dy = this.y - other.y;
        return Math.sqrt(dx * dx + dy * dy);
    }

    /**
     * Computes the 2D dot product {@code this.x * other.x + this.y * other.y}.
     *
     * @param other the second operand vector
     * @return the scalar dot product
     */
    public double dot(Vector2D other) {
        return this.x * other.x + this.y * other.y;
    }

    /**
     * Returns a unit-length copy of this vector, or {@code (0.0, 0.0)} if zero-length.
     *
     * @return a normalized copy of this vector
     */
    public Vector2D normalized() {
        double mag = magnitude();
        // Guard against division by zero on zero-length vectors
        if (mag == 0.0) {
            return new Vector2D(0.0, 0.0);
        }
        return new Vector2D(this.x / mag, this.y / mag);
    }

    /**
     * Normalizes this vector in place if its magnitude is non-zero.
     *
     * @return this vector instance
     */
    public Vector2D normalize() {
        double mag = magnitude();
        if (mag != 0.0) {
            this.x /= mag;
            this.y /= mag;
        }
        return this;
    }

    /**
     * @return a new vector with both components negated
     */
    public Vector2D negate() {
        return new Vector2D(-this.x, -this.y);
    }

    /**
     * Checks whether both components are within {@code epsilon} of {@code other}.
     *
     * @param other   the vector to compare against
     * @param epsilon non-negative tolerance threshold
     * @return {@code true} if both {@code x} and {@code y} differences are within {@code epsilon}
     */
    public boolean nearlyEquals(Vector2D other, double epsilon) {
        return Math.abs(this.x - other.x) <= epsilon
                && Math.abs(this.y - other.y) <= epsilon;
    }

    /**
     * @return string representation of this vector's coordinates
     */
    @Override
    public String toString() {
        return "Vector2D{" + "x=" + x + ", y=" + y + '}';
    }
}