/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Adds gold to each kill reward.
 */
package towerdefense.rogue;

import static towerdefense.core.GameConfig.ROGUE_MIN_BOUNTY;
import static towerdefense.core.GameConfig.ROGUE_PERCENT;

import towerdefense.entity.Sprite;

/** Adds gold to each kill reward. */
public final class BountyRelic extends Relic {
    private final int percent;

    /** Creates the relic with its card details and effect. */
    public BountyRelic(String title, String description, Sprite icon,
                      int percent) {
        super(title, description, icon);
        this.percent = percent;
    }

    /** Returns the kill reward including the bounty. */
    @Override
    public int killReward(int reward) {
        return reward + Math.max(ROGUE_MIN_BOUNTY, reward * percent / ROGUE_PERCENT);
    }
}
