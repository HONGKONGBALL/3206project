/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Exercises live and replay result controls against persistent cutoff ties.
 */
package towerdefense.ui;

import java.awt.Component;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;
import javax.swing.JButton;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import towerdefense.climb.run.ClimbRun;
import towerdefense.climb.run.Difficulty;
import towerdefense.core.World;
import towerdefense.io.ClimbHighScoreStore;
import towerdefense.io.ClimbScore;
import towerdefense.test.ClimbShotWorld;

/** Checks the result presentation and both keyboard paths through the score table. */
public final class ClimbResultChecks {
    private ClimbResultChecks() { }

    static void run() throws Exception {
        ClimbRun run = new ClimbRun(Difficulty.KNIGHT, -1);
        World first = run.enterDoor(0);
        synchronized (first) { ClimbShotWorld.finish(first, true); }
        run.skipSpoils();
        run.leaveCamp();
        World second = run.enterDoor(0);
        synchronized (second) { ClimbShotWorld.finish(second, false); }
        assert run.getFloorsCleared() == 1 && !run.isVictory() && run.getSeed() == -1;
        cutoff(run, false);
        cutoff(run, true);
    }

    private static void cutoff(ClimbRun run, boolean extraFloor) throws Exception {
        Path root = Files.createTempDirectory("climb-cutoff-");
        try {
            Path file = root.resolve("data/climb-scores.txt");
            ClimbHighScoreStore table = new ClimbHighScoreStore(file.toFile());
            List<ClimbScore> original = fill(table, run, extraFloor);
            int[] exits = {0};
            RunResultPanel panel = new RunResultPanel(run, root.resolve("data/climb-scores.txt").toFile(), () -> exits[0]++);
            if (extraFloor) {
                assert panel.entryFocus() instanceof JTextField;
                JTextField field = (JTextField) panel.entryFocus();
                field.setText("Challenger");
                ClimbUiChecks.key(field, "released ENTER");
                assert exits[0] == 0 && !field.isVisible();
            }
            back(panel);
            assert exits[0] == 1;
            RunResultPanel reopened = new RunResultPanel(run, root.resolve("data/climb-scores.txt").toFile(), () -> {});
            assert reopened.entryFocus() instanceof JButton;
            List<ClimbScore> ranking = reopened.displayedScores();
            assert ranking.size() == 10;
            for (int i = 0; i < 9; i++) sameEntry(original.get(i), ranking.get(i));
            sameEntry(extraFloor ? new ClimbScore(run.getScore(), 1, run.getDifficulty(), "Challenger")
                    : original.getLast(), ranking.getLast());
        } finally {
            try (Stream<Path> files = Files.walk(root)) {
                for (Path file : files.sorted(Comparator.reverseOrder()).toList()) Files.delete(file);
            }
        }
    }

    private static List<ClimbScore> fill(ClimbHighScoreStore table, ClimbRun run, boolean extraFloor)
            throws Exception {
        for (int i = 0; i < 9; i++) {
            table.add(new ClimbScore(run.getScore() + 9 - i / 2, 5, Difficulty.SQUIRE, "Prior " + i));
        }
        List<ClimbScore> original = table.add(new ClimbScore(run.getScore(), extraFloor ? 0 : 1,
                Difficulty.WARLORD, "Incumbent"));
        for (int i = 0; i < 9; i++) assert original.get(i).getName().equals("Prior " + i);
        return original;
    }

    private static void sameEntry(ClimbScore expected, ClimbScore actual) {
        assert actual.getName().equals(expected.getName()) && actual.getScore() == expected.getScore();
        assert actual.getFloors() == expected.getFloors() && actual.getDifficulty() == expected.getDifficulty();
    }

    private static void back(RunResultPanel panel) {
        panel.focusName();
        JButton button = (JButton) panel.entryFocus();
        assert button.isFocusable() && button.getText().equals("Back to title");
        ClimbUiChecks.key(button, "ENTER");
        ClimbUiChecks.key(button, "released ENTER");
    }

    /** Opens the actual replay result and exercises its only navigation action. */
    public static void replayed(ClimbRun copy, Path root) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            int[] exits = {0};
            RunResultPanel result = new RunResultPanel(copy, root.resolve("data/climb-scores.txt").toFile(), () -> exits[0]++);
            for (Component item : result.getComponents()) {
                if (item instanceof JTextField field) {
                    assert !field.isVisible();
                    field.postActionEvent();
                }
            }
            back(result);
            assert exits[0] == 1;
        });
    }
}
