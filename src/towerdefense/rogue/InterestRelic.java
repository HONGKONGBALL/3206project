/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Pays capped interest on gold when a wave clears.
 */
package towerdefense.rogue;

import static towerdefense.core.GameConfig.ROGUE_PERCENT;

import towerdefense.entity.Sprite;

/** Pays capped interest on gold when a wave clears. */
public final class InterestRelic extends Relic {
    private final int percent;
    private final int cap;

    /** Creates the relic with its card details and effect. */
    public InterestRelic(String title, String description, Sprite icon,
                      int percent, int cap) {
        super(title, description, icon);
        this.percent = percent;
        this.cap = cap;
    }

    /** Returns the wave bonus including interest. */
    @Override
    public int waveBonus(int bonus, int goldBeforeBonus) {
        return bonus + Math.min(cap, goldBeforeBonus * percent / ROGUE_PERCENT);
    }
}
