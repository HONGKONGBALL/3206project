/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Grants lives when the player acquires the relic.
 */
package towerdefense.rogue;

import towerdefense.entity.Sprite;

/** Grants lives when the player acquires the relic. */
public final class HeartRelic extends Relic {
    private final int lives;

    /** Creates the relic with its card details and effect. */
    public HeartRelic(String title, String description, Sprite icon,
                      int lives) {
        super(title, description, icon);
        this.lives = lives;
    }

    /** Adds the relic's lives to this run. */
    @Override
    public void onAcquire(RunState run) {
        run.gainLives(lives);
    }
}
