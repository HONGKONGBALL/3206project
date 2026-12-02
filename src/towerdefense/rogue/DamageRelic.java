/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Increases damage for one tower type.
 */
package towerdefense.rogue;

import static towerdefense.core.GameConfig.ROGUE_PERCENT;

import towerdefense.entity.Sprite;
import towerdefense.entity.tower.TowerType;

/** Increases damage for one tower type. */
public final class DamageRelic extends Relic {
    private final TowerType type;
    private final int percent;

    /** Creates the relic with its card details and effect. */
    public DamageRelic(String title, String description, Sprite icon,
                      TowerType type, int percent) {
        super(title, description, icon);
        this.type = type;
        this.percent = percent;
    }

    /** Returns the damage for the attacking tower. */
    @Override
    public int towerDamage(TowerType type, int damage) {
        if (type == this.type) {
            return (int) Math.round(damage * (ROGUE_PERCENT + percent) / (double) ROGUE_PERCENT);
        }
        return damage;
    }
}
