package swingarc;

import lombok.Getter;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class PlayerDataManager {
    private static final String PATH_STRING = "/playerData/saves.csv";
    private static final Path PATH = Path.of(PATH_STRING);

    // Single global instance
    private static PlayerDataManager instance;

    @Getter
    private final List<Integer> scores = new ArrayList<>();

    private PlayerDataManager() {
        if (!Files.exists(PATH)) {
            return;
        }

        String content = "";
        try {
            content = Files.readString(PATH).trim();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        if (!content.isEmpty()) {
            for (String s : content.split(",")) {
                scores.add(Integer.parseInt(s.trim()));
            }
        }
    }

    /**
     * PlayerDataManager access point.
     *
     * @return The PlayerDataManager instance.
     */
    public static PlayerDataManager getInstance() {
        if (instance == null) {
            instance = new PlayerDataManager();
        }
        return instance;
    }

    /**
     * Saves a hole score into the saves.csv file.
     *
     * @param holeNum The hole number of the score.
     * @param score   The score itself.
     */
    public void saveHoleScore(int holeNum, int score) {
        int idx = holeNum - 1;
        scores.add(idx, score);
        saveScores();
    }

    /**
     * Helper method to save scores into saves.csv all at once.
     */
    private void saveScores() {
        String csvRow = scores.stream()
                .map(String::valueOf)
                .collect(Collectors.joining(","));
        try {
            Files.writeString(PATH, csvRow);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
