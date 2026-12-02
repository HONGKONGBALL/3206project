/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Matches unordered pairs of climb towers to fusion products.
 */
package towerdefense.climb.tower;

import static towerdefense.entity.tower.TowerType.*;
import towerdefense.entity.tower.TowerType;

/** Fixed recipes in shop order. */
enum FusionRecipe {
    RAIL(BALLISTA, TESLA_COIL, RAILGUN),
    SIEGE(BALLISTA, BOMBARD, SIEGE_ENGINE),
    ARC(TESLA_COIL, VENOM_SPIRE, ARC_BLIGHT),
    CRYO(CHILL_BEACON, BOMBARD, CRYO_MORTAR),
    FROST(CHILL_BEACON, VENOM_SPIRE, FROSTBITE_SPIRE);

    private final TowerType first;
    private final TowerType second;
    private final TowerType product;

    FusionRecipe(TowerType first, TowerType second, TowerType product) {
        this.first = first;
        this.second = second;
        this.product = product;
    }

    static TowerType product(TowerType a, TowerType b) {
        if (a == b) return null;
        if (a == WAR_BANNER) return b;
        if (b == WAR_BANNER) return a;
        for (FusionRecipe recipe : values()) {
            if ((a == recipe.first && b == recipe.second) || (a == recipe.second && b == recipe.first)) {
                return recipe.product;
            }
        }
        return null;
    }
}
