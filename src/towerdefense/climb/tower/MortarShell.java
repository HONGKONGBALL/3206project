/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Flies to the launch-time lane prediction and resolves a radial impact.
 */
package towerdefense.climb.tower;

import static towerdefense.climb.tower.ClimbTowerConfig.*;

import java.awt.Graphics2D;
import java.awt.geom.Point2D;
import towerdefense.core.World;
import java.awt.Color;
import towerdefense.core.GameConfig;
import towerdefense.entity.enemy.DamageKind;
import towerdefense.entity.enemy.Enemy;
import towerdefense.entity.projectile.Projectile;

/** A fixed-time flight with its own point, source and snapshotted payload. */
final class MortarShell extends Projectile {
    private final ClimbTower source;
    private final Point2D.Double landing;
    private final double radius;
    private final double damage;
    private final double freeze;
    private final double bossFreeze;
    private final double fireRate;
    private int age;

    private MortarShell(ClimbTower tower, Enemy target, Point2D.Double point, double radius,
            double damage, double freeze, double bossFreeze, double fireRate) {
        super(tower.getX(), tower.getY(), target);
        source = tower;
        landing = point;
        this.radius = radius;
        this.damage = damage;
        this.freeze = freeze;
        this.bossFreeze = bossFreeze;
        this.fireRate = fireRate;
    }

    static void bombard(ClimbTower tower, Enemy target, World world) {
        boolean cluster = tower.getMastery() == Mastery.CLUSTER;
        double damage = ClimbWeapons.base(tower, world, ClimbTowerConfig.mortar(tower.getLevel())) * (cluster ? CLUSTER_FACTOR : 1);
        double radius = world.getModifier().blastRadius(ClimbTowerConfig.blast(tower.getLevel()));
        double fire = tower.getMastery() == Mastery.NAPALM ? ClimbWeapons.outgoing(tower, world, ClimbWeapons.base(tower, world, FIRE_RATE)) : 0;
        double prediction = predict(target);
        double[] offsets = cluster ? new double[]{0, -CLUSTER_OFFSET, CLUSTER_OFFSET} : new double[]{0};
        for (double offset : offsets) {
            world.addProjectile(new MortarShell(tower, target, target.getRoute().positionAt(prediction + offset),
                    radius, ClimbWeapons.outgoing(tower, world, damage), 0, 0, fire));
        }
    }

    static void cryo(ClimbTower tower, Enemy target, World world) {
        world.addProjectile(new MortarShell(tower, target, target.getRoute().positionAt(predict(target)),
                world.getModifier().blastRadius(CRYO_RADIUS), ClimbWeapons.outgoing(tower, world, ClimbWeapons.base(tower, world, CRYO_DAMAGE)),
                world.getModifier().controlDuration(CRYO_FREEZE), world.getModifier().controlDuration(CRYO_BOSS_FREEZE), 0));
    }

    private static double predict(Enemy target) {
        double distance = target.getDistanceTravelled() + target.getCurrentSpeed() * FLIGHT_SECONDS;
        return Math.max(0, Math.min(target.getRoute().getLength(), distance));
    }

    /** Moves towards the fixed landing point and resolves the payload on its due tick. */
    @Override
    public void update(double dt, World world) {
        double fraction = ++age / (double) FLIGHT_TICKS;
        setPosition(source.getX() + (landing.x - source.getX()) * fraction,
                source.getY() + (landing.y - source.getY()) * fraction);
        if (age >= FLIGHT_TICKS) {
            onImpact(world);
            markDead();
        }
    }

    @Override
    protected void onImpact(World world) {
        blast(world, source, landing.x, landing.y, radius, damage, freeze, bossFreeze);
        if (fireRate > 0) {
            world.getFireField().add(landing.x, landing.y, FIRE_RADIUS, FIRE_SECONDS, fireRate, source);
            WeaponFlash.fire(world, landing.x, landing.y, FIRE_RADIUS, FIRE_SECONDS);
        }
    }

    static void blast(World world, ClimbTower source, double x, double y, double radius, double damage,
            double freeze, double bossFreeze) {
        world.blast(x, y, radius);
        for (Enemy enemy : world.getEnemies()) {
            if (enemy.isTargetable() && Math.hypot(enemy.getX() - x, enemy.getY() - y) <= radius) {
                world.strike(enemy, damage, DamageKind.HIT, source);
                if (freeze > 0 && enemy.isTargetable()) {
                    enemy.freeze(enemy.isBoss() ? bossFreeze : freeze);
                }
            }
        }
    }

    /** Draws the shell moving towards its predicted impact. */
    @Override
    public void render(Graphics2D g) {
        double progress = age / (double) FLIGHT_TICKS;
        double height = 4 * progress * (1 - progress) * GameConfig.TILE_SIZE;
        int x = (int) Math.round(getX() * GameConfig.TILE_SIZE);
        int y = (int) Math.round(getY() * GameConfig.TILE_SIZE);
        Graphics2D shell = (Graphics2D) g.create();
        shell.setColor(new Color(30, 30, 30, 85));
        shell.fillOval(x - 4, y - 2, 8, 4);
        shell.setColor(freeze > 0 ? new Color(117, 220, 250) : new Color(87, 76, 69));
        shell.fillOval(x - 4, y - (int) height - 4, 9, 9);
        shell.dispose();
    }
}
