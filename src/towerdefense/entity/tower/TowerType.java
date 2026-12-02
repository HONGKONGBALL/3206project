/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Connects a tower's build information to its constructor.
 */
package towerdefense.entity.tower;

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
            Sprite.TURRET_ICE_ELITE, IceTower::new);

    private final String displayName;
    private final int cost;
    private final double range;
    private final Sprite turretSprite;
    private final Sprite eliteTurretSprite;
    private final TowerFactory constructor;

    TowerType(String displayName, int cost, double range, Sprite turretSprite, Sprite eliteTurretSprite,
              TowerFactory constructor) {
        this.displayName = displayName;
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
