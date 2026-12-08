import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import swingarc.environment.Level;
import swingarc.level.ScorecardData;
import swingarc.environment.Vector2D;
import swingarc.level.LevelLoader;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("LevelLoaderTest")
public class LevelLoaderTest {

    private LevelLoader loader;

    @BeforeEach
    void setUp() {
        ScorecardData.reset();
        LevelLoader.setSelectedHole(1);
        LevelLoader.setHasActiveGame(false);
        loader = new LevelLoader();
    }

    @Test
    @DisplayName("Load all 9 valid hole JSON files with required course data")
    void testLoadLevelValidHoles() {
        for (int hole = 1; hole <= 9; hole++) {
            Level level = LevelLoader.loadLevel(hole);
            assertNotNull(level, "Level " + hole + " should not be null");
            assertEquals(hole, level.getHoleNumber(), "Parsed holeNumber should match file index");
            assertTrue(level.getPar() > 0, "Hole " + hole + " should have a positive par");
            assertNotNull(level.getTeePosition(), "Hole " + hole + " should define a tee position");
            assertNotNull(level.getCupPosition(), "Hole " + hole + " should define a cup position");
            assertNotNull(level.getTerrain(), "Hole " + hole + " should define terrain segments");
            assertFalse(level.getTerrain().isEmpty(), "Hole " + hole + " terrain should not be empty");
        }
    }

    @Test
    @DisplayName("Throw IllegalArgumentException when loading non-existent hole numbers")
    void testLoadLevelNonExistentThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> LevelLoader.loadLevel(0));
        assertThrows(IllegalArgumentException.class, () -> LevelLoader.loadLevel(10));
        assertThrows(IllegalArgumentException.class, () -> LevelLoader.loadLevel(-5));
    }

    @Test
    @DisplayName("Clamp selectedHole to minimum 1 and sync lastVisitedHole")
    void testSetSelectedHoleClampsAndUpdatesLastVisitedHole() {
        LevelLoader.setSelectedHole(5);
        assertEquals(5, LevelLoader.getSelectedHole());
        assertEquals(5, LevelLoader.getLastVisitedHole());

        // Values below 1 must clamp to 1
        LevelLoader.setSelectedHole(0);
        assertEquals(1, LevelLoader.getSelectedHole());
        assertEquals(1, LevelLoader.getLastVisitedHole());

        LevelLoader.setSelectedHole(-3);
        assertEquals(1, LevelLoader.getSelectedHole());
        assertEquals(1, LevelLoader.getLastVisitedHole());
    }

    @Test
    @DisplayName("Toggle and query active game state flag")
    void testActiveGameFlagToggle() {
        assertFalse(LevelLoader.hasActiveGame());

        LevelLoader.setHasActiveGame(true);
        assertTrue(LevelLoader.hasActiveGame());

        LevelLoader.setHasActiveGame(false);
        assertFalse(LevelLoader.hasActiveGame());
    }

    @Test
    @DisplayName("Initialize hole state, cumulative score, and ball tee placement on startHole")
    void testStartHoleInitializesStateAndPlacesBallOnTee() {
        ScorecardData.recordHole(1, 3, 2); // -1 relative score
        loader.startHole(2);

        Level loaded = loader.getCurrentLevel();
        assertNotNull(loaded);
        assertEquals(2, loaded.getHoleNumber());
        assertEquals(2, LevelLoader.getSelectedHole());
        assertEquals(2, LevelLoader.getLastVisitedHole());
        assertTrue(LevelLoader.hasActiveGame());

        // Ball should rest BALL_RADIUS (12.0) above the tee's Y coordinate
        Vector2D tee = loaded.getTeePosition();
        Vector2D ball = loader.getBallPos();
        assertNotNull(ball);
        assertEquals(tee.getX(), ball.getX(), 1e-6);
        assertEquals(tee.getY() - 12.0, ball.getY(), 1e-6);

        // Per-hole counters and flags reset properly
        assertEquals(0, loader.getStrokes());
        assertEquals(-1, loader.getTotalScore());
        assertFalse(loader.isPaused());
    }

    @Test
    @DisplayName("Clamp invalid hole numbers to Hole 1 when calling startHole")
    void testStartHoleClampsInvalidHoleToOne() {
        loader.startHole(-2);

        assertEquals(1, LevelLoader.getSelectedHole());
        assertEquals(1, LevelLoader.getLastVisitedHole());
        assertNotNull(loader.getCurrentLevel());
        assertEquals(1, loader.getCurrentLevel().getHoleNumber());
    }

    @Test
    @DisplayName("Clamp horizontal camera offset within left and right course boundaries")
    void testComputeCameraXClampsWithinCourseBounds() {
        // Before any level is loaded, camera offset should default to 0.0
        assertEquals(0.0, loader.computeCameraX(), 1e-6);

        loader.startHole(1);
        Level level = loader.getCurrentLevel();
        double maxScroll = Math.max(0.0, level.getCourseWidth() - 1920.0);

        // Ball near left edge -> camera clamps at 0.0
        loader.setBallPos(new Vector2D(100.0, 500.0));
        assertEquals(0.0, loader.computeCameraX(), 1e-6);

        // Ball well past right edge -> camera clamps at maxScroll
        loader.setBallPos(new Vector2D(level.getCourseWidth() + 500.0, 500.0));
        assertEquals(maxScroll, loader.computeCameraX(), 1e-6);

        // Ball in mid-course (if course is wider than 1920) -> framed 25% from left
        if (maxScroll > 100.0) {
            double midBallX = (1920.0 * 0.25) + 50.0;
            loader.setBallPos(new Vector2D(midBallX, 500.0));
            assertEquals(50.0, loader.computeCameraX(), 1e-6);
        }
    }

    @Test
    @DisplayName("Update and retrieve strokes, totalScore, ball position, and clamped power ratio")
    void testGettersAndSetters() {
        loader.setStrokes(4);
        assertEquals(4, loader.getStrokes());

        loader.setTotalScore(-2);
        assertEquals(-2, loader.getTotalScore());

        Vector2D pos = new Vector2D(450.5, 620.0);
        loader.setBallPos(pos);
        assertEquals(450.5, loader.getBallPos().getX(), 1e-6);
        assertEquals(620.0, loader.getBallPos().getY(), 1e-6);

        // Ensure setPowerRatio doesn't throw for out-of-bounds values
        assertDoesNotThrow(() -> {
            loader.setPowerRatio(-0.5);
            loader.setPowerRatio(0.75);
            loader.setPowerRatio(1.8);
            loader.setTrajectoryDots(List.of(new Vector2D(0, 0), new Vector2D(10, 10)));
        });
    }

    @Test
    @DisplayName("togglePause pauses and resumes, and startHole clears the pause flag")
    void testTogglePauseSwitchesStateAndStartHoleResumes() {
        loader.startHole(1);
        assertFalse(loader.isPaused());

        loader.togglePause();
        assertTrue(loader.isPaused());

        loader.togglePause();
        assertFalse(loader.isPaused());

        loader.togglePause();
        loader.startHole(2);
        assertFalse(loader.isPaused());
    }
}
