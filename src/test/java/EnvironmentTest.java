import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import swingarc.environment.*;

import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("EnvironmentTest")
public class EnvironmentTest {

    private static final double EPS = 1e-6;

    @Nested
    @DisplayName("Vector2D Tests")
    class Vector2DTests {

        @Test
        @DisplayName("Construct vectors via default, coordinate, copy constructors, and copy()")
        void testConstructorsAndCopy() {
            Vector2D zero = new Vector2D();
            assertEquals(0.0, zero.getX(), EPS);
            assertEquals(0.0, zero.getY(), EPS);

            Vector2D original = new Vector2D(3.5, -7.2);
            Vector2D fromCopyCtor = new Vector2D(original);
            Vector2D fromCopyMethod = original.copy();

            assertEquals(3.5, fromCopyCtor.getX(), EPS);
            assertEquals(-7.2, fromCopyCtor.getY(), EPS);
            assertEquals(3.5, fromCopyMethod.getX(), EPS);
            assertEquals(-7.2, fromCopyMethod.getY(), EPS);

            // Mutating copies must not affect original
            fromCopyCtor.set(10.0, 20.0);
            fromCopyMethod.set(original);
            assertEquals(3.5, original.getX(), EPS);
            assertEquals(-7.2, original.getY(), EPS);
        }

        @Test
        @DisplayName("Perform immutable and in-place vector arithmetic")
        void testArithmeticOperations() {
            Vector2D a = new Vector2D(4.0, 6.0);
            Vector2D b = new Vector2D(1.5, -2.0);

            Vector2D sum = a.add(b);
            assertEquals(5.5, sum.getX(), EPS);
            assertEquals(4.0, sum.getY(), EPS);

            Vector2D diff = a.subtract(b);
            assertEquals(2.5, diff.getX(), EPS);
            assertEquals(8.0, diff.getY(), EPS);

            Vector2D scaled = a.multiply(2.5);
            assertEquals(10.0, scaled.getX(), EPS);
            assertEquals(15.0, scaled.getY(), EPS);

            Vector2D negated = a.negate();
            assertEquals(-4.0, negated.getX(), EPS);
            assertEquals(-6.0, negated.getY(), EPS);

            // In-place operations return 'this' and mutate state
            Vector2D mutable = new Vector2D(2.0, 3.0);
            assertSame(mutable, mutable.addInPlace(new Vector2D(3.0, 4.0)));
            assertEquals(5.0, mutable.getX(), EPS);
            assertEquals(7.0, mutable.getY(), EPS);

            assertSame(mutable, mutable.scaleInPlace(2.0));
            assertEquals(10.0, mutable.getX(), EPS);
            assertEquals(14.0, mutable.getY(), EPS);
        }

        @Test
        @DisplayName("Calculate magnitude, lengthSquared, distance, and dot product")
        void testMetricsAndDotProduct() {
            Vector2D v = new Vector2D(3.0, 4.0);
            assertEquals(5.0, v.magnitude(), EPS);
            assertEquals(25.0, v.lengthSquared(), EPS);

            Vector2D other = new Vector2D(6.0, 8.0);
            assertEquals(5.0, v.distance(other), EPS);
            assertEquals(50.0, v.dot(other), EPS);
        }

        @Test
        @DisplayName("Normalize non-zero and zero-length vectors safely")
        void testNormalization() {
            Vector2D v = new Vector2D(3.0, 4.0);
            Vector2D unit = v.normalized();
            assertEquals(0.6, unit.getX(), EPS);
            assertEquals(0.8, unit.getY(), EPS);
            assertEquals(1.0, unit.magnitude(), EPS);
            // Original remains unchanged
            assertEquals(3.0, v.getX(), EPS);

            assertSame(v, v.normalize());
            assertEquals(0.6, v.getX(), EPS);
            assertEquals(0.8, v.getY(), EPS);

            // Zero-vector guard prevents NaN
            Vector2D zero = new Vector2D(0.0, 0.0);
            Vector2D normZero = zero.normalized();
            assertEquals(0.0, normZero.getX(), EPS);
            assertEquals(0.0, normZero.getY(), EPS);

            zero.normalize();
            assertEquals(0.0, zero.getX(), EPS);
            assertEquals(0.0, zero.getY(), EPS);
        }

        @Test
        @DisplayName("Compare vectors within epsilon tolerance via nearlyEquals")
        void testNearlyEquals() {
            Vector2D a = new Vector2D(10.0, 20.0);
            Vector2D close = new Vector2D(10.0005, 19.9996);
            Vector2D far = new Vector2D(10.01, 20.0);

            assertTrue(a.nearlyEquals(close, 1e-3));
            assertFalse(a.nearlyEquals(far, 1e-3));
            assertTrue(a.toString().contains("x=10.0"));
        }
    }

    @Nested
    @DisplayName("TerrainType & TerrainSegment Tests")
    class TerrainTests {

        @Test
        @DisplayName("Verify friction and bounce constants for all TerrainType values")
        void testTerrainTypePhysicsConstants() {
            assertEquals(0.05, TerrainType.FAIRWAY.getFriction(), EPS);
            assertEquals(0.35, TerrainType.FAIRWAY.getBounce(), EPS);

            assertEquals(0.14, TerrainType.ROUGH.getFriction(), EPS);
            assertEquals(0.15, TerrainType.ROUGH.getBounce(), EPS);

            assertEquals(0.55, TerrainType.SAND.getFriction(), EPS);
            assertEquals(0.08, TerrainType.SAND.getBounce(), EPS);

            assertEquals(1.00, TerrainType.WATER.getFriction(), EPS);
            assertEquals(0.00, TerrainType.WATER.getBounce(), EPS);

            assertEquals(0.05, TerrainType.WALL.getFriction(), EPS);
            assertEquals(0.30, TerrainType.WALL.getBounce(), EPS);
        }

        @Test
        @DisplayName("Construct TerrainSegment using both Vector2D and raw coordinate constructors")
        void testTerrainSegmentConstructorsAndAccessors() {
            TerrainSegment fromCoords = new TerrainSegment(0.0, 800.0, 500.0, 750.0, TerrainType.FAIRWAY);
            assertEquals(0.0, fromCoords.getStart().getX(), EPS);
            assertEquals(800.0, fromCoords.getStart().getY(), EPS);
            assertEquals(500.0, fromCoords.getEnd().getX(), EPS);
            assertEquals(750.0, fromCoords.getEnd().getY(), EPS);
            assertEquals(TerrainType.FAIRWAY, fromCoords.getType());

            TerrainSegment empty = new TerrainSegment();
            empty.setStart(new Vector2D(500.0, 750.0));
            empty.setEnd(new Vector2D(700.0, 760.0));
            empty.setType(TerrainType.SAND);

            assertEquals(500.0, empty.getStart().getX(), EPS);
            assertEquals(760.0, empty.getEnd().getY(), EPS);
            assertEquals(TerrainType.SAND, empty.getType());
            assertTrue(empty.toString().contains("SAND"));
        }
    }

    @Nested
    @DisplayName("Obstacle Tests")
    class ObstacleTests {

        @Test
        @DisplayName("Derive 4 corner vertices automatically for axis-aligned rectangular obstacles")
        void testRectangularGetVertices() {
            Obstacle box = new Obstacle("wall", 100.0, 200.0, 50.0, 80.0, 0.1, 0.5);
            List<Vector2D> verts = box.getVertices();

            assertNotNull(verts);
            assertEquals(4, verts.size());
            assertTrue(verts.get(0).nearlyEquals(new Vector2D(100.0, 200.0), EPS));
            assertTrue(verts.get(1).nearlyEquals(new Vector2D(150.0, 200.0), EPS));
            assertTrue(verts.get(2).nearlyEquals(new Vector2D(150.0, 280.0), EPS));
            assertTrue(verts.get(3).nearlyEquals(new Vector2D(100.0, 280.0), EPS));
        }

        @Test
        @DisplayName("Detect point containment for both rectangular and custom polygon obstacles")
        void testPointContainment() {
            // Rectangular obstacle
            Obstacle rect = new Obstacle("block", 100.0, 200.0, 50.0, 80.0, 0.05, 0.4);
            assertTrue(rect.contains(125.0, 240.0)); // Center
            assertTrue(rect.contains(100.0, 200.0)); // Boundary corner
            assertFalse(rect.contains(99.9, 240.0)); // Outside left
            assertFalse(rect.contains(125.0, 280.1)); // Outside bottom

            // Triangular polygon obstacle
            List<Vector2D> triangle = List.of(
                    new Vector2D(0.0, 0.0),
                    new Vector2D(100.0, 0.0),
                    new Vector2D(50.0, 100.0)
            );
            Obstacle ramp = new Obstacle("ramp", triangle, 0.05, 0.3);
            assertTrue(ramp.contains(50.0, 30.0));
            assertFalse(ramp.contains(10.0, 90.0));
        }

        @Test
        @DisplayName("Detect circle intersection when ball center is inside, touching edge, or outside")
        void testCircleIntersection() {
            Obstacle wall = new Obstacle("wall", 100.0, 200.0, 50.0, 80.0, 0.05, 0.6);
            double ballRadius = 12.0;

            // Center inside obstacle
            assertTrue(wall.intersectsCircle(120.0, 230.0, ballRadius));

            // Center outside, but radius overlaps left edge (100 - 10 = 90)
            assertTrue(wall.intersectsCircle(90.0, 240.0, ballRadius));

            // Touching top-left corner at exact radius distance
            assertTrue(wall.intersectsCircle(100.0 - ballRadius, 200.0, ballRadius));

            // Clearly outside beyond radius
            assertFalse(wall.intersectsCircle(85.0, 240.0, ballRadius));
            assertFalse(wall.intersectsCircle(200.0, 350.0, ballRadius));
        }
    }

    @Nested
    @DisplayName("Level Tests")
    class LevelTests {

        @Test
        @DisplayName("Initialize default and parameterized Level instances cleanly")
        void testLevelConstructorsAndCollections() {
            Level emptyLevel = new Level();
            assertNotNull(emptyLevel.getTerrain());
            assertNotNull(emptyLevel.getObstacles());
            assertTrue(emptyLevel.getTerrain().isEmpty());
            assertTrue(emptyLevel.getObstacles().isEmpty());
            assertEquals(1920.0, emptyLevel.getCourseWidth(), EPS);

            Vector2D tee = new Vector2D(150.0, 700.0);
            Vector2D cup = new Vector2D(1600.0, 700.0);
            Level custom = new Level(3, 4, "Breezy Ridge", -6.5, tee, cup, null, null);

            assertEquals(3, custom.getHoleNumber());
            assertEquals(4, custom.getPar());
            assertEquals("Breezy Ridge", custom.getName());
            assertEquals(-6.5, custom.getWind(), EPS);
            assertSame(tee, custom.getTeePosition());
            assertSame(cup, custom.getCupPosition());
            assertNotNull(custom.getTerrain());
            assertNotNull(custom.getObstacles());
        }

        @Test
        @DisplayName("Update Level fields and format summary in toString")
        void testLevelMutatorsAndToString() {
            Level level = new Level();
            level.setHoleNumber(5);
            level.setPar(3);
            level.setName("Water Hazard");
            level.setWind(4.0);
            level.setTeePosition(new Vector2D(100, 600));
            level.setCupPosition(new Vector2D(1400, 600));
            level.setTerrain(List.of(new TerrainSegment(0, 600, 1920, 600, TerrainType.FAIRWAY)));
            level.setObstacles(List.of(new Obstacle("pillar", 700, 500, 40, 100, 0.1, 0.5)));

            String summary = level.toString();
            assertTrue(summary.contains("holeNumber=5"));
            assertTrue(summary.contains("par=3"));
            assertTrue(summary.contains("Water Hazard"));
            assertTrue(summary.contains("terrainCount=1"));
            assertTrue(summary.contains("obstaclesCount=1"));
        }
    }
}