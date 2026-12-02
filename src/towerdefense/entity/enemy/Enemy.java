/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Moves a walking enemy along the route and charges lives when it reaches the base.
 */
package towerdefense.entity.enemy;

import java.awt.geom.Point2D;
import towerdefense.core.GameConfig;
import towerdefense.core.World;
import towerdefense.entity.GameObject;
import towerdefense.map.PathRoute;

/** Shared statistics and route movement for enemies. */
public abstract class Enemy extends GameObject {
    private final int maxHp;
    private int hp;
    private final double speed;
    private final int reward;
    private final int livesCost;
    private double distanceTravelled;

    /** Creates an enemy at the spawn centre and scales its initial HP for the wave. */
    protected Enemy(Point2D.Double spawn, int wave, int baseHp, double speed,
                    int reward, int livesCost) {
        super(spawn.x, spawn.y);
        double multiplier = 1 + GameConfig.HP_GROWTH_PER_WAVE * (wave - GameConfig.FIRST_WAVE);
        maxHp = (int) Math.round(baseHp * multiplier);
        hp = maxHp;
        this.speed = speed;
        this.reward = reward;
        this.livesCost = livesCost;
    }

    /** Advances along the world's route and applies the escape cost at its end. */
    @Override
    public void update(double dt, World world) {
        PathRoute route = world.getMap().getRoute();
        distanceTravelled += speed * dt;
        if (distanceTravelled >= route.getLength()) {
            world.getPlayer().loseLives(livesCost);
            markDead();
        }
        Point2D.Double position = route.positionAt(distanceTravelled);
        setPosition(position.x, position.y);
    }

    /** Returns the distance travelled from spawn in tiles. */
    public double getDistanceTravelled() {
        return distanceTravelled;
    }

    /** Returns the current hit points. */
    public int getHp() {
        return hp;
    }

    /** Returns the hit points at spawn. */
    public int getMaxHp() {
        return maxHp;
    }

    /** Returns the walking speed in tiles per second. */
    public double getSpeed() {
        return speed;
    }

    /** Returns the gold awarded for defeating the enemy. */
    public int getReward() {
        return reward;
    }

    /** Returns the number of lives an escape costs. */
    public int getLivesCost() {
        return livesCost;
    }
}
