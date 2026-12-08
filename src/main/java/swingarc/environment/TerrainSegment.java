package swingarc.environment;

/**
 * Represents a single ground/floor segment of a golf hole from start to end
 * with an associated TerrainType. Used for rendering terrain polygons and resolving
 * floor collisions.
 *
 * @author Liam
 */
public class TerrainSegment {
    private Vector2D start;
    private Vector2D end;
    private TerrainType type;

    /**
     * Creates an empty TerrainSegment, primarily for deserialization.
     */
    public TerrainSegment() {
    }

    /**
     * Creates a TerrainSegment between two points with the given terrain type.
     *
     * @param start starting coordinate of the segment
     * @param end   ending coordinate of the segment
     * @param type  terrain surface type for the segment
     */
    public TerrainSegment(Vector2D start, Vector2D end, TerrainType type) {
        this.start = start;
        this.end = end;
        this.type = type;
    }

    /**
     * Creates a TerrainSegment from raw coordinates, wrapping them into Vector2D endpoints.
     *
     * @param startX x-coordinate of the start point
     * @param startY y-coordinate of the start point
     * @param endX   x-coordinate of the end point
     * @param endY   y-coordinate of the end point
     * @param type   terrain surface type for the segment
     */
    public TerrainSegment(double startX, double startY, double endX, double endY, TerrainType type) {
        this(new Vector2D(startX, startY), new Vector2D(endX, endY), type);
    }

    /**
     * Returns the starting point of this terrain segment.
     *
     * @return start position vector
     */
    public Vector2D getStart() {
        return start;
    }

    /**
     * Sets the starting point of this terrain segment.
     *
     * @param start start position vector
     */
    public void setStart(Vector2D start) {
        this.start = start;
    }

    /**
     * Returns the ending point of this terrain segment.
     *
     * @return end position vector
     */
    public Vector2D getEnd() {
        return end;
    }

    /**
     * Sets the ending point of this terrain segment.
     *
     * @param end end position vector
     */
    public void setEnd(Vector2D end) {
        this.end = end;
    }

    /**
     * Returns the TerrainType of this segment.
     *
     * @return terrain type
     */
    public TerrainType getType() {
        return type;
    }

    /**
     * Sets the TerrainType of this segment.
     *
     * @param type terrain type
     */
    public void setType(TerrainType type) {
        this.type = type;
    }

    /**
     * Returns a string representation of this terrain segment.
     *
     * @return formatted string with start, end, and terrain type
     */
    @Override
    public String toString() {
        return "TerrainSegment{" +
                "start=" + start +
                ", end=" + end +
                ", type=" + type +
                '}';
    }
}