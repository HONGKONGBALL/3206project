/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Strengthens the slowing effect of Ice towers.
 */
package towerdefense.rogue;

import static towerdefense.core.GameConfig.ROGUE_PERCENT;

import towerdefense.entity.Sprite;

/** Strengthens the slowing effect of Ice towers. */
public final class FrostRelic extends Relic {
    private final int percent;

    /** Creates the relic with its card details and effect. */
    public FrostRelic(String title, String description, Sprite icon,
                      int percent) {
        super(title, description, icon);
        this.percent = percent;
    }

    /** Returns the remaining speed under an Ice pulse. */
    @Override
    public double slowFactor(double factor) {
        return factor * (ROGUE_PERCENT - percent) / ROGUE_PERCENT;
    }
}
