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
import towerdefense.core.GameConfig;
import towerdefense.core.Modifier;
import towerdefense.entity.Sprite;

/** The build choices available to the player. */
public enum TowerType {
    ARROW("Arrow", GameConfig.ARROW_COST, GameConfig.arrowRange(1), Sprite.TURRET_ARROW,
            Sprite.TURRET_ARROW_ELITE, ArrowTower::new),
    CANNON("Cannon", GameConfig.CANNON_COST, GameConfig.cannonRange(1), Sprite.TURRET_CANNON,
            Sprite.TURRET_CANNON_ELITE, CannonTower::new),
    ICE("Ice", GameConfig.ICE_COST, GameConfig.iceRange(1), Sprite.TURRET_ICE,
            Sprite.TURRET_ICE_ELITE, IceTower::new),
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
    private final TowerFactory constructor;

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
        this.constructor = (col, row, modifier) -> new ClimbTower(col, row, this, modifier);
    }

    /** Returns the three campaign builds in menu order. */
    public static TowerType[] campaignTypes() {
        return new TowerType[] { ARROW, CANNON, ICE };
    }

    /** Returns this climb tower's level table. */
    public ClimbTowerConfig stats() {
        return stats;
    }

    /** Identifies the climb roster and its fusion products. */
    public boolean isClimb() {
        return stats != null;
    }

    /** Identifies a fixed-stat recipe result. */
    public boolean isHybrid() {
        return isClimb() && stats.cost() == 0;
    }

    /** Identifies a purchasable climb roster entry. */
    public boolean isClimbBase() {
        return isClimb() && !isHybrid();
    }

    TowerType(String displayName, int cost, double range, Sprite turretSprite, Sprite eliteTurretSprite,
              TowerFactory constructor) {
        this.displayName = displayName;
        this.stats = null;
        this.cost = cost;
        this.range = range;
        this.turretSprite = turretSprite;
        this.eliteTurretSprite = eliteTurretSprite;
        this.constructor = constructor;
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
        return isClimb() ? Sprite.CLIMB_TOWER_BASE : Sprite.TOWER_BASE;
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
        return constructor.create(col, row, modifier);
    }
}
