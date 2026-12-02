/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Moves towards a target and delegates impact behavior to its subclass.
 */
package towerdefense.entity.projectile;

import towerdefense.core.GameConfig;
import towerdefense.core.World;
import towerdefense.entity.GameObject;
import towerdefense.entity.enemy.Enemy;

/** A projectile with an aim point and a flight direction in screen radians. */
public abstract class Projectile extends GameObject {
    private final Enemy target;
    private double aimX;
    private double aimY;
    private double heading;

    /** Launches from the given position towards the target's current centre. */
    protected Projectile(double x, double y, Enemy target) {
        super(x, y);
        this.target = target;
        aimX = target.getX();
        aimY = target.getY();
        heading = Math.atan2(aimY - y, aimX - x);
    }

    /** Tracks the target and resolves impact when this step reaches the aim point. */
    @Override
    public void update(double dt, World world) {
        if (target.isAlive()) {
            aimX = target.getX();
            aimY = target.getY();
        } else if (!fliesOnWithoutTarget()) {
            markDead();
            return;
        }
        double dx = aimX - getX();
        double dy = aimY - getY();
        double distance = Math.hypot(dx, dy);
        double step = GameConfig.PROJECTILE_SPEED * dt;
        heading = Math.atan2(dy, dx);
        if (step >= distance) {
            setPosition(aimX, aimY);
            onImpact(world);
            markDead();
        } else {
            setPosition(getX() + step * dx / distance, getY() + step * dy / distance);
        }
    }

    /** Applies the projectile's effect at its impact position. */
    protected abstract void onImpact(World world);

    /** Returns whether this projectile continues to its aim point after losing its target. */
    protected boolean fliesOnWithoutTarget() {
        return false;
    }

    /** Returns the enemy selected at launch. */
    protected Enemy getTarget() {
        return target;
    }

    /** Returns the direction of flight in radians. */
    protected double getHeading() {
        return heading;
    }
}
