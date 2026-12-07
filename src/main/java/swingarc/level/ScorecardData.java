package swingarc.level;

import swingarc.PlayerDataManager;

import java.util.List;

/**
 * Scorecard store tracking par and stroke counts across all nine holes
 * and computing course totals and score relative to par.
 */
public final class ScorecardData {
    public static final int TOTAL_HOLES = 9;
    private static final int[] pars = new int[TOTAL_HOLES];
    private static final int[] strokes = new int[TOTAL_HOLES];

    private ScorecardData() {
    }

    /**
     * Populates the strokes array from PlayerDataManager's saved scores.
     */
    public static void loadFromSave() {
        List<Integer> savedScores = PlayerDataManager.getInstance().getScores();
        int count = Math.min(savedScores.size(), TOTAL_HOLES);
        for (int i = 0; i < count; i++) {
            strokes[i] = savedScores.get(i);
        }
    }

    /**
     * Clears recorded par and stroke values for all holes in memory and in saves.csv.
     */
    public static void reset() {
        for (int i = 0; i < TOTAL_HOLES; i++) {
            pars[i] = 0;
            strokes[i] = 0;
            PlayerDataManager.getInstance().saveHoleScore(i + 1, 0);
        }
    }

    /**
     * Records the par and stroke count for a 1-based hole number and saves to CSV.
     * Out-of-range hole numbers are ignored.
     *
     * @param holeNumber  1-based hole index ({@code 1} to {@link #TOTAL_HOLES})
     * @param par         par value for the hole
     * @param holeStrokes strokes taken to complete the hole
     */
    public static void recordHole(int holeNumber, int par, int holeStrokes) {
        if (holeNumber >= 1 && holeNumber <= TOTAL_HOLES) {
            pars[holeNumber - 1] = par;
            strokes[holeNumber - 1] = holeStrokes;
            PlayerDataManager.getInstance().saveHoleScore(holeNumber, holeStrokes);
        }
    }

    /**
     * Returns the recorded par for the given 1-based hole number.
     *
     * @param holeNumber 1-based hole index ({@code 1} to {@link #TOTAL_HOLES})
     * @return recorded par value
     */
    public static int getPar(int holeNumber) {
        return pars[holeNumber - 1];
    }

    /**
     * Returns the recorded stroke count for the given 1-based hole number.
     *
     * @param holeNumber 1-based hole index ({@code 1} to {@link #TOTAL_HOLES})
     * @return recorded stroke count
     */
    public static int getStrokes(int holeNumber) {
        return strokes[holeNumber - 1];
    }

    /**
     * @return sum of recorded par values across all holes
     */
    public static int getTotalPar() {
        int sum = 0;
        for (int p : pars) sum += p;
        return sum;
    }

    /**
     * @return sum of recorded stroke counts across all holes
     */
    public static int getTotalStrokes() {
        int sum = 0;
        for (int s : strokes) sum += s;
        return sum;
    }

    /**
     * @return total strokes minus total par (negative means under par)
     */
    public static int getTotalScore() {
        return getTotalStrokes() - getTotalPar();
    }
}
