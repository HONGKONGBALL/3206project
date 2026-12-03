/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Connects a tower's build information to its constructor.
 */
package towerdefense.entity.tower;

import towerdefense.climb.tower.ClimbTower;
import towerdefense.climb.tower.ClimbTowerConfig;
import towerdefense.core.Modifier;
import towerdefense.entity.Sprite;

/** The build choices available to the player. */
public enum TowerType {
    BALLISTA("Ballista", ClimbTowerConfig.BALLISTA, Sprite.BALLISTA, Sprite.BALLISTA_MASTERED),
    TESLA_COIL("Tesla Coil", ClimbTowerConfig.TESLA_COIL, Sprite.TESLA_COIL, Sprite.TESLA_COIL_MASTERED),
    CHILL_BEACON("Chill Beacon", ClimbTowerConfig.CHILL_BEACON, Sprite.CHILL_BEACON, Sprite.CHILL_BEACON_MASTERED),
    BOMBARD("Bombard", ClimbTowerConfig.BOMBARD, Sprite.BOMBARD, Sprite.BOMBARD_MASTERED),
    VENOM_SPIRE("Venom Spire", ClimbTowerConfig.VENOM_SPIRE, Sprite.VENOM_SPIRE, Sprite.VENOM_SPIRE_MASTERED),
    WAR_BANNER("War Banner", ClimbTowerConfig.WAR_BANNER, Sprite.WAR_BANNER, Sprite.WAR_BANNER_MASTERED),
    RAILGUN("Railgun", ClimbTowerConfig.RAILGUN, Sprite.RAILGUN),
    SIEGE_ENGINE("Siege Engine", ClimbTowerConfig.SIEGE_ENGINE, Sprite.SIEGE_ENGINE),
    ARC_BLIGHT("Arc Blight", ClimbTowerConfig.ARC_BLIGHT, Sprite.ARC_BLIGHT),
    CRYO_MORTAR("Cryo Mortar", ClimbTowerConfig.CRYO_MORTAR, Sprite.CRYO_MORTAR),
    FROSTBITE_SPIRE("Frostbite Spire", ClimbTowerConfig.FROSTBITE_SPIRE, Sprite.FROSTBITE_SPIRE);

    private final String displayName;
    private final int cost;
    private final double range;
    private final Sprite turretSprite;
    private final Sprite eliteTurretSprite;

    private final ClimbTowerConfig stats;

    TowerType(String displayName, ClimbTowerConfig stats, Sprite sprite) {
        this(displayName, stats, sprite, sprite);
    }

    TowerType(String displayName, ClimbTowerConfig stats, Sprite sprite, Sprite upgradedSprite) {
        this.displayName = displayName;
        this.stats = stats;
        this.cost = stats.cost();
        this.range = stats.range(1);
        this.turretSprite = sprite;
        this.eliteTurretSprite = upgradedSprite;
    }

    /** Returns this climb tower's level table. */
    public ClimbTowerConfig stats() {
        return stats;
    }

    /** Identifies a fixed-stat recipe result. */
    public boolean isHybrid() {
        return stats.cost() == 0;
    }

    /** Identifies a purchasable climb roster entry. */
    public boolean isClimbBase() {
        return !isHybrid();
    }

    /** Returns the name shown to the player. */
    public String getDisplayName() {
        return displayName;
    }

    /** Returns the price for building this tower. */
    public int getCost() {
        return cost;
    }

    /** Returns the level-one range in tiles. */
    public double getRange() {
        return range;
    }

    /** Returns the plinth drawn beneath this turret. */
    public Sprite getBaseSprite() {
        return Sprite.CLIMB_TOWER_BASE;
    }

    /** Returns the rotating turret image. */
    public Sprite getTurretSprite() {
        return turretSprite;
    }

    /** Returns the turret image for a fused tower. */
    public Sprite getEliteTurretSprite() {
        return eliteTurretSprite;
    }

    /** Constructs this kind of tower on the chosen tile. */
    public Tower create(int col, int row) {
        return create(col, row, Modifier.NONE);
    }

    /** Constructs this kind of tower using the supplied rules. */
    public Tower create(int col, int row, Modifier modifier) {
        return new ClimbTower(col, row, this, modifier);
    }
}
