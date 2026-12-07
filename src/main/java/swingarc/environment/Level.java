package swingarc.environment;

import java.util.ArrayList;
import java.util.List;

/**
 * Model representing a single golf hole, including course metadata, wind,
 * tee and cup coordinates, terrain segments, obstacles, and world width.
 *
 * @author Liam
 */
public class Level {
    private int holeNumber;
    private int par;
    private String name;
    private double wind;
    private Vector2D teePosition;
    private Vector2D cupPosition;
    private List<TerrainSegment> terrain;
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
     * @return the 1-based hole number
     */
    public int getHoleNumber() {
        return holeNumber;
    }

    /**
     * @param holeNumber the 1-based hole number to set
     */
    public void setHoleNumber(int holeNumber) {
        this.holeNumber = holeNumber;
    }

    /**
     * @return the par value for this hole
     */
    public int getPar() {
        return par;
    }

    /**
     * @param par the par value to set for this hole
     */
    public void setPar(int par) {
        this.par = par;
    }

    /**
     * @return the hole name
     */
    public String getName() {
        return name;
    }

    /**
     * @param name the hole name to set
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * @return the horizontal wind value
     */
    public double getWind() {
        return wind;
    }

    /**
     * @param wind the horizontal wind value to set
     */
    public void setWind(double wind) {
        this.wind = wind;
    }

    /**
     * @return the tee position vector
     */
    public Vector2D getTeePosition() {
        return teePosition;
    }

    /**
     * @param teePosition the tee position vector to set
     */
    public void setTeePosition(Vector2D teePosition) {
        this.teePosition = teePosition;
    }

    /**
     * @return the cup position vector
     */
    public Vector2D getCupPosition() {
        return cupPosition;
    }

    /**
     * @param cupPosition the cup position vector to set
     */
    public void setCupPosition(Vector2D cupPosition) {
        this.cupPosition = cupPosition;
    }

    /**
     * @return the list of terrain segments
     */
    public List<TerrainSegment> getTerrain() {
        return terrain;
    }

    /**
     * @param terrain the list of terrain segments to set
     */
    public void setTerrain(List<TerrainSegment> terrain) {
        this.terrain = terrain;
    }

    /**
     * @return the list of obstacles
     */
    public List<Obstacle> getObstacles() {
        return obstacles;
    }

    /**
     * @param obstacles the list of obstacles to set
     */
    public void setObstacles(List<Obstacle> obstacles) {
        this.obstacles = obstacles;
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