/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Draws an arrow in flight and damages its target on impact.
 */
package towerdefense.entity.projectile;

import java.awt.Graphics2D;
import towerdefense.core.World;
import towerdefense.entity.enemy.DamageKind;
import towerdefense.entity.tower.Tower;
import towerdefense.entity.Sprite;
import towerdefense.entity.enemy.Enemy;
import towerdefense.entity.fx.Particles;

/** A homing projectile that damages one enemy. */
public final class Arrow extends Projectile {
    private final Tower source;
    private final int damage;

    /** Launches an arrow carrying the firing tower's damage. */
    public Arrow(double x, double y, Enemy target, int damage) {
        this(x, y, target, damage, null);
    }

    /** Launches a projectile credited to its firing tower. */
    public Arrow(double x, double y, Enemy target, int damage, Tower source) {
        super(x, y, target);
        this.source = source;
        this.damage = damage;
    }

    /** Deals damage through the world's kill and reward rules. */
    @Override
    protected void onImpact(World world) {
        world.damageEnemy(getTarget(), damage, DamageKind.HIT, source);
        world.addEffect(Particles.hit(getX(), getY(), world.getHitVariant()));
    }

    /** Draws an arrow pointing along its flight direction. */
    @Override
    public void render(Graphics2D g) {
        Sprite.ARROW.draw(g, getX(), getY(), getHeading());
    }
}
