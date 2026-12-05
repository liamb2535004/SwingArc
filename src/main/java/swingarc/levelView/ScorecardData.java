package swingarc.levelView;

public final class ScorecardData {
    public static final int TOTAL_HOLES = 9;
    private static final int[] pars = new int[TOTAL_HOLES];
    private static final int[] strokes = new int[TOTAL_HOLES];

    private ScorecardData() {}

    public static void reset() {
        for (int i = 0; i < TOTAL_HOLES; i++) {
            pars[i] = 0;
            strokes[i] = 0;
        }
    }

    public static void recordHole(int holeNumber, int par, int holeStrokes) {
        if (holeNumber >= 1 && holeNumber <= TOTAL_HOLES) {
            pars[holeNumber - 1] = par;
            strokes[holeNumber - 1] = holeStrokes;
        }
    }

    public static int getPar(int holeNumber) {
        return pars[holeNumber - 1];
    }

    public static int getStrokes(int holeNumber) {
        return strokes[holeNumber - 1];
    }

    public static int getTotalPar() {
        int sum = 0;
        for (int p : pars) sum += p;
        return sum;
    }

    public static int getTotalStrokes() {
        int sum = 0;
        for (int s : strokes) sum += s;
        return sum;
    }

    public static int getRelativeScore() {
        return getTotalStrokes() - getTotalPar();
    }
}