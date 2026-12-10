package swingarc.environment;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * Model representing a single golf hole, including course metadata, wind,
 * tee and cup coordinates, terrain segments, obstacles, and world width.
 *
 * @author Liam
 */
public class Level {
    @Getter
    @Setter
    private int holeNumber;
    @Setter
    @Getter
    private int par;
    @Setter
    @Getter
    private String name;
    @Setter
    @Getter
    private double wind;
    @Setter
    @Getter
    private Vector2D teePosition;
    @Setter
    @Getter
    private Vector2D cupPosition;
    @Setter
    @Getter
    private List<TerrainSegment> terrain;
    @Setter
    @Getter
    private List<Obstacle> obstacles;
    private double courseWidth = 1920.0;

    /**
     * Constructs an empty {@code Level} with initialized terrain and obstacle lists.
     */
    public Level() {
        this.terrain = new ArrayList<>();
        this.obstacles = new ArrayList<>();
    }

    /**
     * Constructs a {@code Level} with the specified hole attributes and geometry.
     * Null terrain or obstacle lists default to empty lists.
     *
     * @param holeNumber  the 1-based hole index
     * @param par         the target number of strokes for the hole
     * @param name        the display name of the hole
     * @param wind        the horizontal wind factor applied during flight
     * @param teePosition the starting tee coordinates in world space
     * @param cupPosition the target cup coordinates in world space
     * @param terrain     the ordered list of ground segments forming the hole
     * @param obstacles   the list of hazards and solid obstacles on the hole
     */
    public Level(int holeNumber, int par, String name, double wind,
                 Vector2D teePosition, Vector2D cupPosition,
                 List<TerrainSegment> terrain, List<Obstacle> obstacles) {
        this.holeNumber = holeNumber;
        this.par = par;
        this.name = name;
        this.wind = wind;
        this.teePosition = teePosition;
        this.cupPosition = cupPosition;
        this.terrain = (terrain != null) ? terrain : new ArrayList<>();
        this.obstacles = (obstacles != null) ? obstacles : new ArrayList<>();
    }

    /**
     * Returns the total horizontal width of the course, falling back to the
     * standard viewport width if non-positive.
     *
     * @return the course width in world units
     */
    public double getCourseWidth() {
        return courseWidth > 0 ? courseWidth : 1920.0;
    }

    /**
     * @return a human-readable summary of this level's key properties
     */
    @Override
    public String toString() {
        return "Level{" +
                "holeNumber=" + holeNumber +
                ", par=" + par +
                ", name='" + name + '\'' +
                ", wind=" + wind +
                ", teePosition=" + teePosition +
                ", cupPosition=" + cupPosition +
                ", terrainCount=" + (terrain != null ? terrain.size() : 0) +
                ", obstaclesCount=" + (obstacles != null ? obstacles.size() : 0) +
                '}';
    }
}