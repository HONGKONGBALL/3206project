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
            assert best.size() == 10 && best.get(0).getName().equals("Player 9");
            ClimbScore tied = best.get(1);
            assert tied.getScore() == 109 && tied.getFloors() == 10;
            assert tied.getDifficulty() == Difficulty.WARLORD && tied.getName().equals("Visitor");
            assert best.get(9).getScore() == 101;
        } finally {
            Files.deleteIfExists(file);
        }
    }
}
