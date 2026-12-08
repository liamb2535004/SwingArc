package swingarc.environment;

/**
 * Defines surface physics properties (friction and bounce coefficients) for different
 * golf course terrain and barrier types.
 *
 * @author Liam
 */
public enum TerrainType {
    /** Smooth turf with low friction and moderate rebound. */
    FAIRWAY(0.05, 0.35),

    /** Higher-resistance grass that slows rolling speed and reduces bounce. */
    ROUGH(0.14, 0.15),

    /** Bunker sand with heavy deceleration and minimal rebound. */
    SAND(0.55, 0.08),

    /** Water hazard with maximum friction and zero bounce. */
    WATER(1.00, 0.00),

    /** Solid barrier surface with low friction and moderate rebound. */
    WALL(0.05, 0.30);

    private final double friction;
    private final double bounce;

    /**
     * Constructs a TerrainType with the specified friction and bounce factors.
     *
     * @param friction surface friction coefficient
     * @param bounce   restitution/bounce coefficient upon impact
     */
    TerrainType(double friction, double bounce) {
        this.friction = friction;
        this.bounce = bounce;
    }

    /**
     * Returns the friction coefficient for this terrain type.
     *
     * @return friction value
     */
    public double getFriction() {
        return friction;
    }

    /**
     * Returns the bounce coefficient for this terrain type.
     *
     * @return bounce value
     */
    public double getBounce() {
        return bounce;
    }
}