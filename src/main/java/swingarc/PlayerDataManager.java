package swingarc;

import lombok.Getter;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class PlayerDataManager {
    private static final String RESOURCE_PATH = "/playerData/saves.csv";
    private static final Path SAVE_DIR = Path.of(System.getProperty("user.home"), ".swingarc");
    private static final Path SAVE_PATH = SAVE_DIR.resolve("saves.csv");

    private static PlayerDataManager instance;

    @Getter
    private final List<Integer> scores = new ArrayList<>();

    private PlayerDataManager() {
        loadScores();
    }

    public static PlayerDataManager getInstance() {
        if (instance == null) {
            instance = new PlayerDataManager();
        }
        return instance;
    }

    private void loadScores() {
        try {
            if (!Files.exists(SAVE_DIR)) {
                Files.createDirectories(SAVE_DIR);
            }

            // Copy starter template from resources if no save file exists yet
            if (!Files.exists(SAVE_PATH)) {
                try (InputStream defaultStream = getClass().getResourceAsStream(RESOURCE_PATH)) {
                    if (defaultStream != null) {
                        Files.copy(defaultStream, SAVE_PATH);
                    }
                }
            }

            if (Files.exists(SAVE_PATH)) {
                String content = Files.readString(SAVE_PATH).trim();
                if (!content.isEmpty()) {
                    for (String s : content.split(",")) {
                        scores.add(Integer.parseInt(s.trim()));
                    }
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to load player scores", e);
        }
    }

    /**
     * Saves a hole score into saves.csv only if it beats the existing best score
     * (lower stroke count) or if no score has been recorded for that hole yet.
     *
     * @param holeNum The 1-based hole number.
     * @param score   The stroke count for that hole (must be > 0 to count as a valid score).
     */
    public void saveHoleScore(int holeNum, int score) {
        if (holeNum < 1) {
            throw new IllegalArgumentException("holeNum must be >= 1");
        }
        // Ignore 0 or negative strokes so resets/unplayed holes don't overwrite high scores
        if (score <= 0) {
            return;
        }

        int idx = holeNum - 1;

        // Pad unplayed earlier holes with 0 so index is always valid
        while (scores.size() <= idx) {
            scores.add(0);
        }

        int currentBest = scores.get(idx);

        // In golf, a lower stroke count is a better score (0 means unplayed)
        if (currentBest == 0 || score < currentBest) {
            scores.set(idx, score);
            saveScores();
        }
    }

    private void saveScores() {
        String csvRow = scores.stream()
                .map(String::valueOf)
                .collect(Collectors.joining(","));
        try {
            Files.writeString(SAVE_PATH, csvRow);
        } catch (IOException e) {
            throw new RuntimeException("Failed to save player scores", e);
        }
    }
}
