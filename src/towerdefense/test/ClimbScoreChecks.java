/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Exercises persistent score ranking and the four stored result fields.
 */
package towerdefense.test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import towerdefense.climb.run.Difficulty;
import towerdefense.io.ClimbHighScoreStore;
import towerdefense.io.ClimbScore;

/** Verifies persistent climb ranking and earlier ties. */
final class ClimbScoreChecks {
    private ClimbScoreChecks() { }

    static void run() throws Exception {
        Path file = Files.createTempFile("climb-scores-", ".txt");
        try {
            ClimbHighScoreStore store = new ClimbHighScoreStore(file.toFile());
            assert store.load().isEmpty();
            for (int i = 0; i < 10; i++) {
                store.add(new ClimbScore(100 + i, i, Difficulty.KNIGHT, "Player " + i));
            }
            store.add(new ClimbScore(109, 10, Difficulty.WARLORD, "Visitor"));
            List<ClimbScore> best = new ClimbHighScoreStore(file.toFile()).load();
            assert best.size() == 10 && best.get(1).getName().equals("Player 9");
            ClimbScore tied = best.get(0);
            assert tied.getScore() == 109 && tied.getFloors() == 10;
            assert tied.getDifficulty() == Difficulty.WARLORD && tied.getName().equals("Visitor");
            assert best.get(9).getScore() == 101;
            assert !store.qualifies(101, 1) && store.qualifies(101, 2);
            store.add(new ClimbScore(108, 8, Difficulty.SQUIRE, "Later tie"));
            assert !store.qualifies(102, 2) && store.qualifies(102, 3);
            store.add(new ClimbScore(102, 3, Difficulty.KNIGHT, "Cutoff"));
            List<ClimbScore> restarted = new ClimbHighScoreStore(file.toFile()).load();
            assert restarted.getLast().getName().equals("Cutoff");
            assert restarted.get(2).getName().equals("Player 8") && restarted.get(3).getName().equals("Later tie");
        } finally {
            Files.deleteIfExists(file);
        }
    }
}
