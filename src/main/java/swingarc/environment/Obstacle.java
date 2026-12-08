package swingarc.environment;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents an in-level obstacle or hazard, supporting either an axis-aligned
 * rectangle (via position and dimensions) or a closed polygon (via vertices).
 *
 * @author Liam
 */
public class Obstacle {
    private String type;
    private List<Vector2D> vertices;
    private double x;
    private double y;
    private double width;
    private double height;
    private double friction;
    private double bounce;

    /**
     * Creates an empty Obstacle instance, primarily for deserialization.
     */
    public Obstacle() {
    }

    /**
     * Creates a rectangular Obstacle with explicit bounds and surface properties.
     *
     * @param type     obstacle category identifier (e.g., wall, sand, water)
     * @param x        leftmost x-coordinate of the rectangle
     * @param y        topmost y-coordinate of the rectangle
     * @param width    width of the rectangle
     * @param height   height of the rectangle
     * @param friction surface friction coefficient
     * @param bounce   restitution/bounce coefficient
     */
    public Obstacle(String type, double x, double y, double width, double height, double friction, double bounce) {
        this.type = type;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.friction = friction;
        this.bounce = bounce;
    }

    /**
     * Creates a polygonal Obstacle defined by an ordered list of vertices.
     *
     * @param type     obstacle category identifier
     * @param vertices ordered polygon vertices in world coordinates
     * @param friction surface friction coefficient
     * @param bounce   restitution/bounce coefficient
     */
    public Obstacle(String type, List<Vector2D> vertices, double friction, double bounce) {
        this.type = type;
        this.vertices = vertices;
        this.friction = friction;
        this.bounce = bounce;
    }

    /**
     * Returns the obstacle type identifier.
     *
     * @return obstacle type string
     */
    public String getType() {
        return type;
    }

    /**
     * Sets the obstacle type identifier.
     *
     * @param type obstacle type string
     */
    public void setType(String type) {
        this.type = type;
    }

    /**
     * Returns explicit polygon vertices if present, or synthesizes four corner
     * vertices from x, y, width, and height.
     *
     * @return list of obstacle vertices, or null if neither polygon nor positive dimensions exist
     */
    public List<Vector2D> getVertices() {
        if (vertices != null && !vertices.isEmpty()) {
            return vertices;
        }
        // Synthesize a clockwise rectangle when only AABB dimensions are provided
        if (width > 0 && height > 0) {
            List<Vector2D> rect = new ArrayList<>(4);
            rect.add(new Vector2D(x, y));
            rect.add(new Vector2D(x + width, y));
            rect.add(new Vector2D(x + width, y + height));
            rect.add(new Vector2D(x, y + height));
            return rect;
        }
        return vertices;
    }

    /**
     * Sets the polygon vertices for this obstacle.
     *
     * @param vertices list of vertices in world coordinates
     */
    public void setVertices(List<Vector2D> vertices) {
        this.vertices = vertices;
    }

    /**
     * Returns the x-coordinate of the obstacle's bounding box origin.
     *
     * @return x-coordinate
     */
    public double getX() {
        return x;
    }

    /**
     * Sets the x-coordinate of the obstacle's bounding box origin.
     *
     * @param x x-coordinate
     */
    public void setX(double x) {
        this.x = x;
    }

    /**
     * Returns the y-coordinate of the obstacle's bounding box origin.
     *
     * @return y-coordinate
     */
    public double getY() {
        return y;
    }

    /**
     * Sets the y-coordinate of the obstacle's bounding box origin.
     *
     * @param y y-coordinate
     */
    public void setY(double y) {
        this.y = y;
    }

    /**
     * Returns the width of the rectangular obstacle.
     *
     * @return width value
     */
    public double getWidth() {
        return width;
    }

    /**
     * Sets the width of the rectangular obstacle.
     *
     * @param width width value
     */
    public void setWidth(double width) {
        this.width = width;
    }

    /**
     * Returns the height of the rectangular obstacle.
     *
     * @return height value
     */
    public double getHeight() {
        return height;
    }

    /**
     * Sets the height of the rectangular obstacle.
     *
     * @param height height value
     */
    public void setHeight(double height) {
        this.height = height;
    }

    /**
     * Returns the friction coefficient of this obstacle.
     *
     * @return friction value
     */
    public double getFriction() {
        return friction;
    }

    /**
     * Sets the friction coefficient of this obstacle.
     *
     * @param friction friction value
     */
    public void setFriction(double friction) {
        this.friction = friction;
    }

    /**
     * Returns the bounce coefficient of this obstacle.
     *
     * @return bounce value
     */
    public double getBounce() {
        return bounce;
    }

    /**
     * Sets the bounce coefficient of this obstacle.
     *
     * @param bounce bounce value
     */
    public void setBounce(double bounce) {
        this.bounce = bounce;
    }

    /**
     * Checks whether a point lies inside the polygon (via ray casting) or within
     * the rectangular bounds when no polygon vertices are defined.
     *
     * @param pointX x-axis coordinate of the test point
     * @param pointY y-axis coordinate of the test point
     * @return true if the point is inside the obstacle bounds, {@code false} otherwise
     */
    public boolean contains(double pointX, double pointY) {
        if (vertices != null && vertices.size() >= 3) {
            boolean inside = false;
            for (int i = 0, j = vertices.size() - 1; i < vertices.size(); j = i++) {
                double xi = vertices.get(i).getX();
                double yi = vertices.get(i).getY();
                double xj = vertices.get(j).getX();
                double yj = vertices.get(j).getY();

                // Small epsilon (1e-9) avoids division by zero on horizontal edges
                boolean intersect = ((yi > pointY) != (yj > pointY))
                        && (pointX < (xj - xi) * (pointY - yi) / (yj - yi + 1e-9) + xi);
                if (intersect) {
                    inside = !inside;
                }
            }
            return inside;
        }
        return pointX >= x && pointX <= (x + width) &&
                pointY >= y && pointY <= (y + height);
    }

    /**
     * Checks if a circle (such as the golf ball) contains or touches any edge of this obstacle.
     *
     * @param centerX x-coordinate of the circle center
     * @param centerY y-coordinate of the circle center
     * @param radius  radius of the circle
     * @return true if the circle overlaps or touches the obstacle, {@code false} otherwise
     */
    public boolean intersectsCircle(double centerX, double centerY, double radius) {
        if (contains(centerX, centerY)) {
            return true;
        }
        List<Vector2D> poly = getVertices();
        if (poly == null || poly.size() < 3) {
            return false;
        }
        double radiusSq = radius * radius;
        for (int i = 0; i < poly.size(); i++) {
            Vector2D a = poly.get(i);
            Vector2D b = poly.get((i + 1) % poly.size());
            if (distanceSquaredToSegment(centerX, centerY, a.getX(), a.getY(), b.getX(), b.getY()) <= radiusSq) {
                return true;
            }
        }
        return false;
    }

    /**
     * Computes the squared Euclidean distance from a point to a line segment.
     */
    private double distanceSquaredToSegment(double px, double py, double x1, double y1, double x2, double y2) {
        double dx = x2 - x1;
        double dy = y2 - y1;
        double lenSq = dx * dx + dy * dy;
        if (lenSq == 0.0) {
            // Degenerate zero-length segment reduces to point-to-point distance
            return (px - x1) * (px - x1) + (py - y1) * (py - y1);
        }
        // Clamp projection factor t to [0, 1] so the closest point stays on the segment
        double t = Math.max(0.0, Math.min(1.0, ((px - x1) * dx + (py - y1) * dy) / lenSq));
        double projX = x1 + t * dx;
        double projY = y1 + t * dy;
        return (px - projX) * (px - projX) + (py - projY) * (py - projY);
    }

    /**
     * Returns a string representation of this obstacle's key fields.
     *
     * @return formatted string describing the obstacle
     */
    @Override
    public String toString() {
        return "Obstacle{" +
                "type='" + type + '\'' +
                ", x=" + x +
                ", y=" + y +
                ", width=" + width +
                ", height=" + height +
                ", friction=" + friction +
                ", bounce=" + bounce +
                '}';
    }
}