/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Lists the relics available in a new run.
 */
package towerdefense.rogue;

import java.util.ArrayList;
import java.util.List;
import towerdefense.entity.Sprite;
import towerdefense.entity.tower.TowerType;

/** Builds the ordered catalogue of Tower Climb relics. */
public final class RelicCatalog {
    private RelicCatalog() {
    }

    /** Returns a fresh catalogue in the initial draw order. */
    public static List<Relic> all() {
        List<Relic> relics = new ArrayList<>();
        relics.add(new DamageRelic("Sharpened Arrows", "Arrow towers deal 30% more damage.",
                Sprite.RELIC_ARROWS, TowerType.ARROW, 30));
        relics.add(new DamageRelic("Heavy Shells", "Cannon towers deal 30% more damage.",
                Sprite.RELIC_SHELLS, TowerType.CANNON, 30));
        relics.add(new RangeRelic("Eagle Eye", "Every tower reaches 0.5 tiles farther.",
                Sprite.RELIC_EYE, 0.5));
        relics.add(new HasteRelic("Rapid Fire", "Arrow towers shoot 20% faster.",
                Sprite.RELIC_RAPID, TowerType.ARROW, 20));
        relics.add(new HasteRelic("Quick Fuse", "Cannon towers reload 20% faster.",
                Sprite.RELIC_FUSE, TowerType.CANNON, 20));
        relics.add(new HasteRelic("Cold Snap", "Ice towers pulse 30% more often.",
                Sprite.RELIC_COLD, TowerType.ICE, 30));
        relics.add(new FrostRelic("Deep Frost", "Ice towers slow enemies 20% harder.",
                Sprite.RELIC_FROST, 20));
        relics.add(new BlastRelic("Big Bang", "Shell blasts are 0.5 tiles wider.",
                Sprite.RELIC_BLAST, 0.5));
        relics.add(new PriceRelic("Bargain", "Towers cost 15% less to build.",
                Sprite.RELIC_BARGAIN, 85, 100, 0));
        relics.add(new PriceRelic("Engineer", "Upgrades cost 25% less.",
                Sprite.RELIC_ENGINEER, 100, 75, 0));
        relics.add(new PriceRelic("Salvage", "Selling a tower refunds its full price.",
                Sprite.RELIC_SALVAGE, 100, 100, 100));
        relics.add(new BountyRelic("Bounty", "Kills pay 30% more gold.",
                Sprite.RELIC_BOUNTY, 30));
        relics.add(new InterestRelic("Interest", "Each cleared wave pays 10% of your gold, up to 40.",
                Sprite.RELIC_INTEREST, 10, 40));
        relics.add(new SupplyRelic("War Chest", "Start every floor with 80 more gold.",
                Sprite.RELIC_CHEST, 80));
        relics.add(new HeartRelic("Fortify", "Gain 6 lives now.",
                Sprite.RELIC_HEART, 6));
        return relics;
    }
}
