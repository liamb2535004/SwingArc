package swingarc.environment;

public enum TerrainType {
    FAIRWAY(0.05, 0.35),
    ROUGH(0.14, 0.15),
    SAND(0.55, 0.08),
    WATER(1.00, 0.00),
    WALL(0.05, 0.30);

    private final double friction;
    private final double bounce;

    TerrainType(double friction, double bounce) {
        this.friction = friction;
        this.bounce = bounce;
    }

    public double getFriction() {
        return friction;
    }

    public double getBounce() {
        return bounce;
    }
}
