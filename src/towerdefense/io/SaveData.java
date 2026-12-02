/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Stores the values needed to resume a build phase.
 */
package towerdefense.io;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** A build-phase snapshot in tower placement order. */
public final class SaveData implements Serializable {
    private static final long serialVersionUID = 1L;
    private final int wave;
    private final int gold;
    private final int lives;
    private final int score;
    private final int kills;
    private final int escaped;
    private final int wavesCleared;
    private final List<SavedTower> towers;

    /** Creates the value from its stored fields. */
    public SaveData(int wave, int gold, int lives, int score,
                    int kills, int escaped, int wavesCleared, List<SavedTower> towers) {
        this.wave = wave;
        this.gold = gold;
        this.lives = lives;
        this.score = score;
        this.kills = kills;
        this.escaped = escaped;
        this.wavesCleared = wavesCleared;
        this.towers = new ArrayList<>(towers);
    }

    /** Returns the saved wave. */
    public int getWave() {
        return wave;
    }

    /** Returns the saved gold. */
    public int getGold() {
        return gold;
    }

    /** Returns the saved lives. */
    public int getLives() {
        return lives;
    }

    /** Returns the saved score. */
    public int getScore() {
        return score;
    }

    /** Returns the saved kills. */
    public int getKills() {
        return kills;
    }

    /** Returns the saved escape count. */
    public int getEscaped() {
        return escaped;
    }

    /** Returns the saved number of cleared waves. */
    public int getWavesCleared() {
        return wavesCleared;
    }

    /** Returns the saved towers. */
    public List<SavedTower> getTowers() {
        return Collections.unmodifiableList(towers);
    }
}
