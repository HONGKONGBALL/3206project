/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Adjusts construction prices, upgrade prices and tower refunds.
 */
package towerdefense.rogue;

import static towerdefense.core.GameConfig.ROGUE_PERCENT;

import towerdefense.entity.Sprite;
import towerdefense.entity.tower.TowerType;

/** Adjusts construction prices, upgrade prices and tower refunds. */
public final class PriceRelic extends Relic {
    private final int buildPercent;
    private final int upgradePercent;
    private final int minSellPercent;

    /** Creates the relic with its card details and effect. */
    public PriceRelic(String title, String description, Sprite icon,
                      int buildPercent, int upgradePercent, int minSellPercent) {
        super(title, description, icon);
        this.buildPercent = buildPercent;
        this.upgradePercent = upgradePercent;
        this.minSellPercent = minSellPercent;
    }

    /** Returns the adjusted build cost. */
    @Override
    public int buildCost(TowerType type, int cost) {
        return cost * buildPercent / ROGUE_PERCENT;
    }

    /** Returns the adjusted upgrade cost. */
    @Override
    public int upgradeCost(TowerType type, int cost) {
        return cost * upgradePercent / ROGUE_PERCENT;
    }

    /** Returns the refund percentage with the relic minimum. */
    @Override
    public int sellPercent(int percent) {
        return Math.max(percent, minSellPercent);
    }
}
