/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Handles tower range, attack timing and turret orientation.
 */
package towerdefense.entity.tower;

import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;
import towerdefense.core.GameConfig;
import towerdefense.core.World;
import towerdefense.entity.GameObject;
import towerdefense.entity.Sprite;
import towerdefense.entity.enemy.Enemy;

/** A stationary tower whose subclass supplies the attack. */
public abstract class Tower extends GameObject {
    private final int col;
    private final int row;
    private final int level = 1;
    private final double range;
    private final double interval;
    private final Sprite turretSprite;
    private final TargetingStrategy targetingStrategy = Targeting.FIRST;
    private double cooldown;
    private double aimAngle;
    private double buildAge;
    private double recoilLeft;

    /** Places a tower with its initial range, firing interval and turret sprite. */
    protected Tower(int col, int row, double range, double interval, Sprite turretSprite) {
        super(col + 0.5, row + 0.5);
        this.col = col;
        this.row = row;
        this.range = range;
        this.interval = interval;
        this.turretSprite = turretSprite;
    }

    /** Advances the cooldown and attacks if a living enemy is within range. */
    @Override
    public final void update(double dt, World world) {
        cooldown = Math.max(0, cooldown - dt);
        buildAge = Math.min(GameConfig.BUILD_POP_TIME, buildAge + dt);
        recoilLeft = Math.max(0, recoilLeft - dt);
        List<Enemy> inRange = new ArrayList<>();
        for (Enemy enemy : world.getEnemies()) {
            if (enemy.isAlive() && Math.hypot(enemy.getX() - getX(), enemy.getY() - getY()) <= range) {
                inRange.add(enemy);
            }
        }
        if (inRange.isEmpty()) {
            return;
        }
        if (cooldown <= GameConfig.TIME_EPSILON) {
            attack(inRange, world);
            cooldown = interval;
            recoilLeft = GameConfig.RECOIL_TIME;
        } else {
            targetingStrategy.select(inRange, this).ifPresent(this::aimAt);
        }
    }

    /** Performs the tower's attack on the enemies currently in range. */
    protected abstract void attack(List<Enemy> inRange, World world);

    /** Turns the turret towards the selected enemy. */
    protected void aimAt(Enemy enemy) {
        aimAngle = Math.atan2(enemy.getY() - getY(), enemy.getX() - getX());
    }

    /** Returns the rule used to choose an attack target. */
    protected TargetingStrategy getTargetingStrategy() {
        return targetingStrategy;
    }

    /** Draws the platform and tracking turret with their build and recoil offsets. */
    @Override
    public void render(Graphics2D g) {
        double scale = buildScale();
        double recoil = GameConfig.RECOIL_DISTANCE * recoilLeft / GameConfig.RECOIL_TIME;
        Sprite.TOWER_BASE.draw(g, getX(), getY(), 0, scale);
        turretSprite.draw(g, getX() - recoil * Math.cos(aimAngle),
                getY() - recoil * Math.sin(aimAngle), aimAngle, scale);
    }

    private double buildScale() {
        if (buildAge < GameConfig.BUILD_POP_PEAK_TIME) {
            double progress = buildAge / GameConfig.BUILD_POP_PEAK_TIME;
            return GameConfig.BUILD_START_SCALE + progress * (GameConfig.BUILD_PEAK_SCALE - GameConfig.BUILD_START_SCALE);
        }
        double remaining = (GameConfig.BUILD_POP_TIME - buildAge)
                / (GameConfig.BUILD_POP_TIME - GameConfig.BUILD_POP_PEAK_TIME);
        return 1 + remaining * (GameConfig.BUILD_PEAK_SCALE - 1);
    }

    /** Returns the occupied column. */
    public int getCol() {
        return col;
    }

    /** Returns the occupied row. */
    public int getRow() {
        return row;
    }

    /** Returns the tower's current level. */
    public int getLevel() {
        return level;
    }

    /** Returns the attack range in tiles. */
    public double getRange() {
        return range;
    }
}
