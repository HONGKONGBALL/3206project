/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Damages enemies within the blast radius at impact.
 */
package towerdefense.entity.projectile;

import java.awt.Graphics2D;
import towerdefense.core.GameConfig;
import towerdefense.core.World;
import towerdefense.entity.Sprite;
import towerdefense.entity.enemy.Enemy;

/** A cannon projectile that can finish its flight after its target dies. */
public final class Shell extends Projectile {
    private final int damage;
    private final double knockback;

    /** Launches a shell with the firing tower's current damage. */
    public Shell(double x, double y, Enemy target, int damage, double knockback) {
        super(x, y, target);
        this.damage = damage;
        this.knockback = knockback;
    }

    @Override
    protected boolean fliesOnWithoutTarget() {
        return true;
    }

    @Override
    protected void onImpact(World world) {
        world.blast(getX(), getY());
        double radius = world.getModifier().blastRadius(GameConfig.BLAST_RADIUS);
        for (Enemy enemy : world.getEnemies()) {
            if (enemy.isAlive() && Math.hypot(enemy.getX() - getX(), enemy.getY() - getY()) <= radius) {
                world.damageEnemy(enemy, damage);
                enemy.knockBack(knockback);
            }
        }
    }

    /** Draws the shell along its current flight direction. */
    @Override
    public void render(Graphics2D g) {
        Sprite.SHELL.draw(g, getX(), getY(), getHeading());
    }
}
