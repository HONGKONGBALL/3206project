/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Reads and ranks the climb leaderboard in its own file.
 */
package towerdefense.io;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.AtomicMoveNotSupportedException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import towerdefense.climb.run.Difficulty;
import towerdefense.core.GameConfig;
import towerdefense.exception.ConfigFormatException;

/** The climb leaderboard with stable order for tied scores. */
public final class ClimbHighScoreStore {
    private final File file;

    /** Opens the leaderboard at the given location. */
    public ClimbHighScoreStore(File file) {
        this.file = file;
    }

    /** Loads the top ten entries, highest score first. */
    public List<ClimbScore> load() throws IOException, ConfigFormatException {
        List<ClimbScore> entries = new ArrayList<>();
        if (file.exists()) {
            int line = 0;
            for (String text : Files.readAllLines(file.toPath())) {
                entries.add(parse(text, ++line));
            }
        }
        return ranked(entries);
    }

    private ClimbScore parse(String text, int line) throws ConfigFormatException {
        String[] parts = text.split(",", -1);
        try {
            if ((parts.length == 4 || parts.length == 5) && !parts[3].isBlank()) {
                int score = Integer.parseInt(parts[0].strip());
                int floors = Integer.parseInt(parts[1].strip());
                Difficulty difficulty = Difficulty.valueOf(parts[2].strip().toUpperCase(Locale.ROOT));
                if (score >= 0 && floors >= 0) {
                    return new ClimbScore(score, floors, difficulty, parts[3].strip(),
                            parts.length == 4 ? line : Long.parseLong(parts[4].strip()));
                }
            }
        } catch (IllegalArgumentException e) {
            throw new ConfigFormatException(file.getName(), line, "Invalid score, floor count or difficulty.");
        }
        throw new ConfigFormatException(file.getName(), line, "Expected score, floors, difficulty and name.");
    }

    private List<ClimbScore> ranked(List<ClimbScore> entries) {
        return entries.stream().sorted(Comparator.comparingInt(ClimbScore::getScore).reversed()
                .thenComparing(Comparator.comparingInt(ClimbScore::getFloors).reversed())
                .thenComparingLong(ClimbScore::order))
                .limit(GameConfig.HIGH_SCORE_LIMIT).toList();
    }

    /** Returns whether a new result belongs in the top ten before prompting for its name. */
    public boolean qualifies(int score, int floors) throws IOException, ConfigFormatException {
        List<ClimbScore> entries = load();
        if (entries.size() < GameConfig.HIGH_SCORE_LIMIT) return true;
        ClimbScore last = entries.getLast();
        return score > last.getScore() || score == last.getScore() && floors > last.getFloors();
    }

    /** Saves a qualifying result and returns the ranking. */
    public List<ClimbScore> add(ClimbScore entry) throws IOException, ConfigFormatException {
        List<ClimbScore> entries = new ArrayList<>(load());
        long next = entries.stream().mapToLong(ClimbScore::order).max().orElse(0) + 1;
        ClimbScore candidate = new ClimbScore(entry.getScore(), entry.getFloors(), entry.getDifficulty(), entry.getName(), next);
        entries.add(candidate);
        List<ClimbScore> best = ranked(entries);
        if (!best.contains(candidate)) return best;
        Path destination = file.toPath().toAbsolutePath();
        Files.createDirectories(destination.getParent());
        Path writing = Files.createTempFile(destination.getParent(), "climb-score", ".tmp");
        try {
            Files.write(writing, best.stream().map(result -> result.getScore() + ", " + result.getFloors()
                    + ", " + result.getDifficulty().getTitle() + ", " + result.getName() + ", " + result.order()).toList());
            replace(writing, destination);
        } catch (IOException e) {
            Files.deleteIfExists(writing);
            throw e;
        }
        return best;
    }
    private void replace(Path writing, Path destination) throws IOException {
        try {
            Files.move(writing, destination, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(writing, destination, StandardCopyOption.REPLACE_EXISTING);
        }
    }

}
