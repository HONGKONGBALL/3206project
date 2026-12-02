/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Stores one result on the high-score table.
 */
package towerdefense.io;

/** An immutable result from a completed game. */
public final class ScoreEntry {
    private final String name;
    private final int score;
    private final int wavesCleared;
    private final String date;

    /** Creates the value from its stored fields. */
    public ScoreEntry(String name, int score, int wavesCleared, String date) {
        this.name = name;
        this.score = score;
        this.wavesCleared = wavesCleared;
        this.date = date;
    }

    /** Returns the saved name. */
    public String getName() {
        return name;
    }

    /** Returns the saved score. */
    public int getScore() {
        return score;
    }

    /** Returns the saved number of cleared waves. */
    public int getWavesCleared() {
        return wavesCleared;
    }

    /** Returns the saved date. */
    public String getDate() {
        return date;
    }
}
