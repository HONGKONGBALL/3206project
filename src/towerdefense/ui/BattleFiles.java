/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Handles the campaign's save, load and leaderboard controls.
 */
package towerdefense.ui;

import java.io.File;
import java.io.IOException;
import towerdefense.core.GameConfig;
import towerdefense.core.GameState;
import towerdefense.core.World;
import towerdefense.io.SaveData;
import towerdefense.io.SaveGameStore;
import towerdefense.exception.GameException;

/** File operations invoked from the campaign battle. */
final class BattleFiles {
    private final World world;
    private final SidePanel sidePanel;

    BattleFiles(World world, SidePanel sidePanel) {
        this.world = world;
        this.sidePanel = sidePanel;
    }

    void recordScore(GamePanel panel, ScoreBoard scores) {
        int score;
        int waves;
        synchronized (world) {
            score = world.getPlayer().getScore();
            waves = world.getStats().getWavesCleared();
        }
        try {
            scores.record(panel, score, waves);
        } catch (GameException | IOException e) {
            sidePanel.showMessage("High scores: " + e.getMessage());
        }
    }

    void saveGame() {
        try {
            SaveData snapshot;
            synchronized (world) {
                snapshot = world.createSaveData();
            }
            SaveGameStore.save(new File(GameConfig.SAVE_FILE), snapshot);
            sidePanel.showMessage("Game saved.");
        } catch (GameException | IOException e) {
            sidePanel.showMessage(e.getMessage());
        }
    }

    boolean loadGame() {
        synchronized (world) {
            if (world.getState() != GameState.BUILD) {
                sidePanel.showMessage("Loading requires the build phase.");
                return false;
            }
        }
        try {
            SaveData snapshot = SaveGameStore.load(new File(GameConfig.SAVE_FILE));
            synchronized (world) {
                world.restore(snapshot);
            }
            sidePanel.showMessage("Game loaded.");
            return true;
        } catch (GameException | IOException e) {
            sidePanel.showMessage(e.getMessage());
            return false;
        }
    }

}
