/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Adds gold at the beginning of each floor.
 */
package towerdefense.rogue;

import towerdefense.entity.Sprite;

/** Adds gold at the beginning of each floor. */
public final class SupplyRelic extends Relic {
    private final int gold;

    /** Creates the relic with its card details and effect. */
    public SupplyRelic(String title, String description, Sprite icon,
                      int gold) {
        super(title, description, icon);
        this.gold = gold;
    }

    /** Returns the starting balance including supplies. */
    @Override
    public int startingGold(int gold) {
        return gold + this.gold;
    }
}
