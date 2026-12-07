package swingarc.physics;

import java.util.List;

import swingarc.environment.Obstacle;
import swingarc.environment.TerrainSegment;
import swingarc.environment.TerrainType;
import swingarc.environment.Vector2D;

/**
 * Handles collision detection and resolution between a Ball, segmented
 * TerrainSegment surfaces, rectangular/hazard Obstacles, and the cup.
 */
public class CollisionDetector {

    public static final double GROUND_EPSILON = 1.5;
    public static final double STICK_SPEED = 60.0;
    public static final double DEFAULT_CUP_RADIUS = 14.0;

    /**
     * Resolves terrain and obstacle collisions for the given ball in order.
     * Stops early if the ball enters water during terrain resolution.
     *
     * @param ball      the ball to resolve collisions for
     * @param terrain   the hole's terrain segments
     * @param obstacles the hole's obstacles and hazards
     */
    public void resolve(Ball ball, List<TerrainSegment> terrain, List<Obstacle> obstacles) {
        if (ball == null) {
            return;
        }

        if (terrain != null && !terrain.isEmpty()) {
            resolveTerrain(ball, terrain);
            if (ball.isInWater()) {
                return;
            }
        }

        if (obstacles != null && !obstacles.isEmpty()) {
            resolveObstacles(ball, obstacles);
        }
    }

    /**
     * Checks whether the ball is within #DEFAULT_CUP_RADIUS of the cup.
     *
     * @param ball        the ball to check
     * @param cupPosition the cup center in world space
     * @return {@code true} if the ball is within the default cup radius
     */
    public boolean isInCup(Ball ball, Vector2D cupPosition) {
        return isInCup(ball, cupPosition, DEFAULT_CUP_RADIUS);
    }

    /**
     * Checks whether the ball's center is within cupRadius of cupPosition.
     *
     * @param ball        the ball to check
     * @param cupPosition the cup center in world space
     * @param cupRadius   positive capture radius threshold
     * @return true if the ball lies inside the cup capture radius
     */
    public boolean isInCup(Ball ball, Vector2D cupPosition, double cupRadius) {
        if (ball == null || cupPosition == null || cupRadius <= 0.0) {
            return false;
        }
        return ball.getPosition().distance(cupPosition) <= cupRadius;
    }

    /**
     * Resolves ground contact, water hazards, rolling friction, and bounce for the
     * terrain segment beneath the ball's horizontal position.
     *
     * @param ball    the ball being evaluated
     * @param terrain the list of terrain segments
     */
    void resolveTerrain(Ball ball, List<TerrainSegment> terrain) {
        Vector2D position = ball.getPosition();
        TerrainSegment segment = findSegmentAtX(terrain, position.getX());
        if (segment == null) {
            ball.setGrounded(false);
            return;
        }

        double groundY = heightOnSegment(segment, position.getX());
        double bottomY = position.getY() + ball.getRadius();
        Vector2D normal = upwardNormal(segment);
        TerrainType type = segment.getType() != null ? segment.getType() : TerrainType.FAIRWAY;

        if (type == TerrainType.WATER && bottomY >= groundY - GROUND_EPSILON) {
            sinkInWater(ball);
            return;
        }

        if (bottomY >= groundY - GROUND_EPSILON) {
            // Snap ball bottom to surface to prevent gradual sinking across frames
            position.setY(groundY - ball.getRadius());

            Vector2D velocity = ball.getVelocity();
            double intoGround = velocity.dot(normal.negate());

            // Bounce on high-speed impacts when surface elasticity is positive; otherwise roll
            if (intoGround > STICK_SPEED && type.getBounce() > 0.0) {
                reflect(velocity, normal, type.getBounce());
                ball.setGrounded(false);
            } else {
                removeNormalComponent(velocity, normal);
                ball.setGrounded(true);
                ball.setSurfaceFriction(type.getFriction());
            }
        } else {
            ball.setGrounded(false);
        }
    }

    /**
     * Resolves collisions against axis-aligned bounding boxes of obstacles,
     * handling water hazards, sand traps, and solid walls.
     *
     * @param ball      the ball being evaluated
     * @param obstacles the list of obstacles to test
     */
    void resolveObstacles(Ball ball, List<Obstacle> obstacles) {
        Vector2D position = ball.getPosition();
        double r = ball.getRadius();

        for (Obstacle obstacle : obstacles) {
            if (obstacle == null) {
                continue;
            }

            String type = obstacle.getType() == null ? "" : obstacle.getType().trim().toUpperCase();

            if (!obstacle.intersectsCircle(position.getX(), position.getY(), r)) {
                continue;
            }

            if ("WATER".equals(type)) {
                sinkInWater(ball);
                return;
            }

            if ("SAND".equals(type) || "SANDTRAP".equals(type)) {
                ball.setSurfaceFriction(Math.max(ball.getSurfaceFriction(), obstacle.getFriction()));
                if (ball.getVelocity().getY() > 0) {
                    ball.getVelocity().setY(ball.getVelocity().getY() * obstacle.getBounce());
                }
                ball.setGrounded(true);
                continue;
            }

            resolveWall(ball, obstacle);
        }
    }

    /**
     * Pushes a penetrating ball out of a solid wall rectangle and reflects its velocity.
     *
     * @param ball the colliding ball
     * @param wall the solid obstacle acting as a wall
     */
    void resolveWall(Ball ball, Obstacle wall) {
        if (ball == null || wall == null) {
            return;
        }

        double left;
        double right;
        double top;
        double bottom;

        List<Vector2D> verts = wall.getVertices();
        if (wall.getWidth() > 0.0 && wall.getHeight() > 0.0) {
            left = wall.getX();
            right = wall.getX() + wall.getWidth();
            top = wall.getY();
            bottom = wall.getY() + wall.getHeight();
        } else if (verts != null && !verts.isEmpty()) {
            // Derive bounding box when obstacle was loaded from polygon vertices alone
            left = Double.POSITIVE_INFINITY;
            right = Double.NEGATIVE_INFINITY;
            top = Double.POSITIVE_INFINITY;
            bottom = Double.NEGATIVE_INFINITY;
            for (Vector2D v : verts) {
                if (v == null) {
                    continue;
                }
                if (v.getX() < left) left = v.getX();
                if (v.getX() > right) right = v.getX();
                if (v.getY() < top) top = v.getY();
                if (v.getY() > bottom) bottom = v.getY();
            }
            if (left > right || top > bottom) {
                return;
            }
        } else {
            return;
        }

        Vector2D position = ball.getPosition();
        Vector2D velocity = ball.getVelocity();
        double r = ball.getRadius();

        double closestX = clamp(position.getX(), left, right);
        double closestY = clamp(position.getY(), top, bottom);
        double dx = position.getX() - closestX;
        double dy = position.getY() - closestY;
        double distSq = dx * dx + dy * dy;

        double bounce = wall.getBounce() > 0.0 ? wall.getBounce() : TerrainType.WALL.getBounce();

        if (distSq == 0.0) {
            double penLeft = position.getX() - left;
            double penRight = right - position.getX();
            double penTop = position.getY() - top;
            double penBottom = bottom - position.getY();
            double minPen = Math.min(Math.min(penLeft, penRight), Math.min(penTop, penBottom));

            if (minPen == penLeft) {
                position.setX(left - r);
                velocity.setX(-Math.abs(velocity.getX()) * bounce);
            } else if (minPen == penRight) {
                position.setX(right + r);
                velocity.setX(Math.abs(velocity.getX()) * bounce);
            } else if (minPen == penTop) {
                position.setY(top - r);
                velocity.setY(-Math.abs(velocity.getY()) * bounce);
            } else {
                position.setY(bottom + r);
                velocity.setY(Math.abs(velocity.getY()) * bounce);
            }
            ball.setGrounded(false);
            return;
        }

        double dist = Math.sqrt(distSq);
        if (dist >= r) {
            return;
        }

        double nx = dx / dist;
        double ny = dy / dist;
        double penetration = r - dist;
        position.setX(position.getX() + nx * penetration);
        position.setY(position.getY() + ny * penetration);

        Vector2D normal = new Vector2D(nx, ny);
        reflect(velocity, normal, bounce);
        ball.setGrounded(false);
    }

    /**
     * Marks the ball as submerged in water and halts its movement.
     *
     * @param ball the ball entering water
     */
    void sinkInWater(Ball ball) {
        ball.setInWater(true);
        ball.setGrounded(false);
        ball.stop();
    }

    /**
     * Finds the first terrain segment whose horizontal span covers x.
     *
     * @param terrain list of terrain segments
     * @param x       horizontal coordinate to query
     * @return matching TerrainSegment, or null if none covers x
     */
    public TerrainSegment findSegmentAtX(List<TerrainSegment> terrain, double x) {
        for (TerrainSegment segment : terrain) {
            if (segment == null || segment.getStart() == null || segment.getEnd() == null) {
                continue;
            }
            double x0 = segment.getStart().getX();
            double x1 = segment.getEnd().getX();
            double minX = Math.min(x0, x1);
            double maxX = Math.max(x0, x1);
            if (x >= minX && x <= maxX) {
                return segment;
            }
        }
        return null;
    }

    /**
     * Interpolates the terrain surface y height at horizontal coordinate x.
     *
     * @param segment the terrain segment to evaluate
     * @param x       the horizontal position along the segment
     * @return the surface y coordinate at x
     */
    double heightOnSegment(TerrainSegment segment, double x) {
        Vector2D start = segment.getStart();
        Vector2D end = segment.getEnd();
        double dx = end.getX() - start.getX();
        // Avoid division by zero on vertical segments
        if (Math.abs(dx) < 1e-9) {
            return start.getY();
        }
        double t = (x - start.getX()) / dx;
        t = clamp(t, 0.0, 1.0);
        return start.getY() + t * (end.getY() - start.getY());
    }

    /**
     * Computes the unit normal vector pointing upward (negative y in screen space)
     * perpendicular to the given terrain segment.
     *
     * @param segment the terrain segment
     * @return normalized upward-facing normal vector
     */
    Vector2D upwardNormal(TerrainSegment segment) {
        double dx = segment.getEnd().getX() - segment.getStart().getX();
        double dy = segment.getEnd().getY() - segment.getStart().getY();
        Vector2D n1 = new Vector2D(-dy, dx);
        Vector2D n2 = new Vector2D(dy, -dx);
        // In screen coordinates Y increases downward, so smaller Y points upward
        Vector2D chosen = (n1.getY() <= n2.getY()) ? n1 : n2;
        return chosen.normalize();
    }

    /**
     * Reflects velocity across unit normal and scales by bounce
     * if the ball is moving into the surface.
     *
     * @param velocity velocity vector modified in place
     * @param normal   unit surface normal
     * @param bounce   restitution multiplier applied after reflection
     */
    void reflect(Vector2D velocity, Vector2D normal, double bounce) {
        double vn = velocity.dot(normal);
        if (vn >= 0.0) {
            return;
        }
        velocity.setX(velocity.getX() - 2.0 * vn * normal.getX());
        velocity.setY(velocity.getY() - 2.0 * vn * normal.getY());
        velocity.scaleInPlace(bounce);
    }

    /**
     * Removes any velocity component directed into the surface normal so the ball
     * slides smoothly along the ground without bouncing.
     *
     * @param velocity velocity vector modified in place
     * @param normal   unit surface normal
     */
    void removeNormalComponent(Vector2D velocity, Vector2D normal) {
        double vn = velocity.dot(normal);
        if (vn < 0.0) {
            velocity.setX(velocity.getX() - vn * normal.getX());
            velocity.setY(velocity.getY() - vn * normal.getY());
        }
    }

    /**
     * Tests whether a circle overlaps an axis-aligned rectangle [x, x+w] x [y, y+h].
     *
     * @param cx     circle center X
     * @param cy     circle center Y
     * @param radius circle radius
     * @param x      rectangle left X
     * @param y      rectangle top Y
     * @param w      rectangle width
     * @param h      rectangle height
     * @return true if the circle and rectangle intersect
     */
    boolean circleOverlapsAabb(double cx, double cy, double radius,
                               double x, double y, double w, double h) {
        double closestX = clamp(cx, x, x + w);
        double closestY = clamp(cy, y, y + h);
        double dx = cx - closestX;
        double dy = cy - closestY;
        return (dx * dx + dy * dy) <= radius * radius;
    }

    /**
     * Clamps value to the inclusive range {@code [min, max]}.
     *
     * @param value value to clamp
     * @param min   lower bound
     * @param max   upper bound
     * @return clamped value
     */
    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
}