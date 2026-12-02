/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Defines starting lives, health, shard and score factors.
 */
package towerdefense.climb.run;

import static towerdefense.climb.run.RelicConfig.*;
import towerdefense.core.Modifier;

/** Difficulty rules for one climb. */
public enum Difficulty {
    SQUIRE("Squire", SQUIRE_LIVES, SQUIRE_HP, 1, SQUIRE_SCORE),
    KNIGHT("Knight", KNIGHT_LIVES, 1, 1, 1),
    WARLORD("Warlord", WARLORD_LIVES, WARLORD_HP, WARLORD_SHARDS, WARLORD_SCORE);

    private final String title;
    private final int lives;
    private final double health;
    private final double shards;
    private final double score;

    Difficulty(String title, int lives, double health, double shards, double score) {
        this.title = title;
        this.lives = lives;
        this.health = health;
        this.shards = shards;
        this.score = score;
    }

    /** Returns the name on the difficulty card. */
    public String getTitle() { return title; }

    /** Returns the run's initial lives. */
    public int getLives() { return lives; }

    /** Returns the spawn health factor. */
    public double getHpFactor() { return health; }

    /** Returns the final shard multiplier. */
    public double getShardFactor() { return shards; }

    /** Returns the final score multiplier. */
    public double getScoreFactor() { return score; }

    /** Builds the difficulty's battle rules. */
    public Modifier modifier() { return new SpawnModifier(health, 1); }
}
