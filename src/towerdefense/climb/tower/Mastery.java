/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Lists each permanent level-three specialization and its price.
 */
package towerdefense.climb.tower;

import towerdefense.entity.tower.TowerType;

/** Permanent specializations in tower roster and shop order. */
public enum Mastery {
    SIEGE_BOLT("Siege Bolt", TowerType.BALLISTA, ClimbTowerConfig.BALLISTA_MASTERY_COST),
    REPEATER("Repeater", TowerType.BALLISTA, ClimbTowerConfig.BALLISTA_MASTERY_COST),
    STORM_COIL("Storm Coil", TowerType.TESLA_COIL, ClimbTowerConfig.TESLA_COIL_MASTERY_COST),
    OVERLOAD("Overload", TowerType.TESLA_COIL, ClimbTowerConfig.TESLA_COIL_MASTERY_COST),
    DEEP_FREEZE("Deep Freeze", TowerType.CHILL_BEACON, ClimbTowerConfig.CHILL_BEACON_MASTERY_COST),
    BRITTLE("Brittle", TowerType.CHILL_BEACON, ClimbTowerConfig.CHILL_BEACON_MASTERY_COST),
    NAPALM("Napalm", TowerType.BOMBARD, ClimbTowerConfig.BOMBARD_MASTERY_COST),
    CLUSTER("Cluster", TowerType.BOMBARD, ClimbTowerConfig.BOMBARD_MASTERY_COST),
    PLAGUE("Plague", TowerType.VENOM_SPIRE, ClimbTowerConfig.VENOM_SPIRE_MASTERY_COST),
    CORROSION("Corrosion", TowerType.VENOM_SPIRE, ClimbTowerConfig.VENOM_SPIRE_MASTERY_COST),
    WAR_DRUMS("War Drums", TowerType.WAR_BANNER, ClimbTowerConfig.WAR_DRUMS_MASTERY_COST),
    TITHE("Tithe", TowerType.WAR_BANNER, ClimbTowerConfig.TITHE_MASTERY_COST);

    private final String label;
    private final TowerType type;
    private final int cost;

    Mastery(String label, TowerType type, int cost) {
        this.label = label;
        this.type = type;
        this.cost = cost;
    }

    /** Returns the compatible base tower. */
    public TowerType getType() { return type; }
    /** Returns the mastery fee before discounts. */
    public int getCost() { return cost; }
    /** Returns the shop label. */
    @Override
    public String toString() { return label; }
}
