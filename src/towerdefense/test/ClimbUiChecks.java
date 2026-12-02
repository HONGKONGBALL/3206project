/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Starts the standalone climb interface regression checks.
 */
package towerdefense.test;

import java.io.File;
import towerdefense.core.GameConfig;
import towerdefense.entity.Sprite;

/** Command-line entry point for the off-screen Swing fixtures. */
public final class ClimbUiChecks {
    private ClimbUiChecks() { }

    /** Loads the game art and runs the interface checks with assertions enabled. */
    public static void main(String[] args) throws Exception {
        System.setProperty("java.awt.headless", "true");
        if (!ClimbUiChecks.class.desiredAssertionStatus()) throw new AssertionError("Run ClimbUiChecks with -ea.");
        Sprite.loadAll(new File(GameConfig.SPRITE_DIR));
        ClimbEnemyPaintChecks.run();
        towerdefense.ui.ClimbUiChecks.run();
    }
}
