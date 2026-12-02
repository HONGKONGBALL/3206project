/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Extends the range of every tower.
 */
package towerdefense.rogue;

import towerdefense.entity.Sprite;
import towerdefense.entity.tower.TowerType;

/** Extends the range of every tower. */
public final class RangeRelic extends Relic {
    private final double bonus;

    /** Creates the relic with its card details and effect. */
    public RangeRelic(String title, String description, Sprite icon,
                      double bonus) {
        super(title, description, icon);
        this.bonus = bonus;
    }

    /** Returns the extended tower range. */
    @Override
    public double towerRange(TowerType type, double range) {
        return range + bonus;
    }
}
