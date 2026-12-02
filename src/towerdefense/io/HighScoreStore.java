/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Reads and writes the ten highest scores in rank order.
 */
package towerdefense.io;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import towerdefense.core.GameConfig;
import towerdefense.exception.ConfigFormatException;

/** The text leaderboard stored between games. */
public final class HighScoreStore {
    private final File file;

    /** Uses the supplied score file. */
    public HighScoreStore(File file) {
        this.file = file;
    }

    /** Reads the leaderboard, returning an empty list before the first game. */
    public List<ScoreEntry> load() throws IOException, ConfigFormatException {
        List<ScoreEntry> entries = new ArrayList<>();
        if (!file.exists()) {
            return entries;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            int line = 0;
            String text;
            while ((text = reader.readLine()) != null) {
                entries.add(parse(text, ++line));
            }
        }
        return ranked(entries);
    }

    private ScoreEntry parse(String text, int line) throws ConfigFormatException {
        String[] fields = text.split(",", -1);
        if (fields.length != 4 || fields[0].trim().isEmpty()) {
            throw new ConfigFormatException(file.getName(), line, "Expected name, score, waves cleared and date.");
        }
        try {
            int score = Integer.parseInt(fields[1].trim());
            int waves = Integer.parseInt(fields[2].trim());
            String date = fields[3].trim();
            if (score < 0 || waves < 0) {
                throw new ConfigFormatException(file.getName(), line, "Score and waves must be nonnegative.");
            }
            return new ScoreEntry(fields[0].trim(), score, waves, date);
        } catch (NumberFormatException e) {
            throw new ConfigFormatException(file.getName(), line, "Invalid score or wave count.");
        }
    }

    private List<ScoreEntry> ranked(List<ScoreEntry> entries) {
        return entries.stream().sorted(Comparator.comparingInt(ScoreEntry::getScore).reversed())
                .limit(GameConfig.HIGH_SCORE_LIMIT).toList();
    }

    /** Adds a result and returns the top ten, with earlier ties ranked first. */
    public List<ScoreEntry> add(ScoreEntry entry) throws IOException, ConfigFormatException {
        List<ScoreEntry> entries = new ArrayList<>(load());
        entries.add(entry);
        List<ScoreEntry> best = ranked(entries);
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            for (ScoreEntry result : best) {
                writer.write(result.getName() + ", " + result.getScore() + ", "
                        + result.getWavesCleared() + ", " + result.getDate());
                writer.newLine();
            }
        }
        return best;
    }
}
