/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Stores a ranked Tower Climb result.
 */
package towerdefense.io;

import towerdefense.climb.run.Difficulty;

/** A persisted climb score with its cleared floors, difficulty and player. */
public final class ClimbScore {
    private final int score;
    private final int floors;
    private final Difficulty difficulty;
    private final String name;
    private final long order;

    /** Captures the four values displayed on the leaderboard. */
    public ClimbScore(int score, int floors, Difficulty difficulty, String name) {
        this(score, floors, difficulty, name, -1);
    }

    ClimbScore(int score, int floors, Difficulty difficulty, String name, long order) {
        this.order = order;
        this.score = score;
        this.floors = floors;
        this.difficulty = difficulty;
        String clean = name.replace(',', ' ').replace('\r', ' ').replace('\n', ' ').strip();
        this.name = clean.isEmpty() ? "Player" : clean;
    }

    long order() { return order; }

    /** Returns the final run score. */
    public int getScore() { return score; }

    /** Returns the number of cleared floors. */
    public int getFloors() { return floors; }

    /** Returns the selected difficulty. */
    public Difficulty getDifficulty() { return difficulty; }

    /** Returns the player's name. */
    public String getName() { return name; }
}
