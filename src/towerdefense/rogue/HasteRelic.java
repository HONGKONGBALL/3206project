/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Shortens the attack interval for one tower type.
 */
package towerdefense.rogue;

import static towerdefense.core.GameConfig.ROGUE_PERCENT;

import towerdefense.entity.Sprite;
import towerdefense.entity.tower.TowerType;

/** Shortens the attack interval for one tower type. */
public final class HasteRelic extends Relic {
    private final TowerType type;
    private final int percent;

    /** Creates the relic with its card details and effect. */
    public HasteRelic(String title, String description, Sprite icon,
                      TowerType type, int percent) {
        super(title, description, icon);
        this.type = type;
        this.percent = percent;
    }

    /** Returns the interval for the attacking tower. */
    @Override
    public double towerInterval(TowerType type, double interval) {
        if (type == this.type) {
            return interval * (ROGUE_PERCENT - percent) / ROGUE_PERCENT;
        }
        return interval;
    }
}
