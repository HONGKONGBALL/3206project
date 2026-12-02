/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Finds a complete winning command stream from the competent balance player.
 */
package towerdefense.climb.sim;

import java.io.IOException;
import towerdefense.climb.run.ClimbRun;
import towerdefense.climb.run.Difficulty;
import towerdefense.exception.GameException;

/** The competent reference player's winning inputs for the shipping screens. */
public final class JourneyPolicy {
    private JourneyPolicy() { }

    /** Plays ascending main-cohort seeds and returns the first actual win. */
    public static ClimbRun firstWin(Difficulty difficulty) throws IOException, GameException {
        for (int seed = 0; seed < 200; seed++) {
            Trial trial = new Trial(true, difficulty, seed, "", false);
            trial.play();
            if (trial.won()) return trial.completedRun();
        }
        throw new IllegalStateException("The competent " + difficulty + " player lost all 200 main-cohort seeds.");
    }
}
