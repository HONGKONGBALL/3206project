/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Represents a priced relic or blueprint on a camp card.
 */
package towerdefense.climb.run;

import towerdefense.entity.tower.TowerType;

/** One item on a numbered shop card. */
public final class CampOffer {
    private final Relic relic;
    private final TowerType blueprint;

    CampOffer(Relic relic) { this.relic = relic; blueprint = null; }

    CampOffer(TowerType blueprint) { this.blueprint = blueprint; relic = null; }

    /** Returns the relic on a relic card. */
    public Relic getRelic() { return relic; }

    /** Returns the tower on a blueprint card. */
    public TowerType getBlueprint() { return blueprint; }

    /** Returns the displayed price in shards. */
    public int getPrice() { return relic == null ? RunConfig.BLUEPRINT_PRICE : RunConfig.price(relic.getRarity()); }

    void grant(RunInventory inventory) {
        if (relic == null) inventory.unlock(blueprint);
        else inventory.acquire(relic);
    }
}
