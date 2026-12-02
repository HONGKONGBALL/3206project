/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Resolves straight firing rays and the bolts that travel along them.
 */
package towerdefense.climb.tower;

import static towerdefense.climb.tower.ClimbTowerConfig.*;

import java.awt.Graphics2D;
import towerdefense.entity.Sprite;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import towerdefense.core.GameConfig;
import towerdefense.core.World;
import towerdefense.entity.enemy.DamageKind;
import towerdefense.entity.enemy.Enemy;
import towerdefense.entity.projectile.Projectile;

/** A snapshotted firing ray with collision checks along the distance travelled. */
final class Bolt extends Projectile {
    private final ClimbTower source;
    private final double originX;
    private final double originY;
    private final double dx;
    private final double dy;
    private final double length;
    private final double damage;
    private final double blastRadius;
    private final Set<Enemy> struck = new HashSet<>();
    private int remaining;
    private double distance;

    private Bolt(ClimbTower tower, Enemy target, double length, double damage, int pierce, double blastRadius) {
        super(tower.getX(), tower.getY(), target);
        source = tower;
        originX = getX();
        originY = getY();
        dx = Math.cos(getHeading());
        dy = Math.sin(getHeading());
        this.length = length;
        this.damage = damage;
        remaining = pierce;
        this.blastRadius = blastRadius;
    }

    static void ballista(ClimbTower tower, Enemy target, World world) {
        double damage = ClimbWeapons.base(tower, world, ClimbTowerConfig.bolt(tower.getLevel()));
        int pierce = ClimbTowerConfig.pierce(tower.getLevel());
        if (tower.getMastery() == Mastery.SIEGE_BOLT) {
            damage *= SIEGE_BOLT_FACTOR;
            pierce = Integer.MAX_VALUE;
        } else {
            if (tower.getMastery() == Mastery.REPEATER) {
                damage *= REPEATER_FACTOR;
                pierce = REPEATER_PIERCE;
            }
            pierce = world.getModifier().boltPierce(pierce);
        }
        world.addProjectile(new Bolt(tower, target, tower.getRange(), ClimbWeapons.outgoing(tower, world, damage),
                pierce, 0));
    }

    static void siege(ClimbTower tower, Enemy target, World world) {
        world.addProjectile(new Bolt(tower, target, tower.getRange(),
                ClimbWeapons.outgoing(tower, world, ClimbWeapons.base(tower, world, SIEGE_DAMAGE)), 1, world.getModifier().blastRadius(SIEGE_RADIUS)));
    }

    static void railgun(ClimbTower tower, Enemy target, World world) {
        double angle = Math.atan2(target.getY() - tower.getY(), target.getX() - tower.getX());
        double length = Math.min(edge(tower.getX(), Math.cos(angle), GameConfig.MAP_COLS),
                edge(tower.getY(), Math.sin(angle), GameConfig.MAP_ROWS));
        Bolt ray = new Bolt(tower, target, length, ClimbWeapons.outgoing(tower, world, ClimbWeapons.base(tower, world, RAIL_DAMAGE)),
                Integer.MAX_VALUE, 0);
        WeaponFlash.rail(world, ray.originX, ray.originY, ray.originX + ray.dx * length, ray.originY + ray.dy * length);
        ray.advance(world, length, RAIL_WIDTH);
    }

    private static double edge(double origin, double direction, double bound) {
        if (Math.abs(direction) < EPSILON) {
            return Double.POSITIVE_INFINITY;
        }
        return direction > 0 ? (bound - origin) / direction : -origin / direction;
    }

    private double along(Enemy enemy) {
        return (enemy.getX() - originX) * dx + (enemy.getY() - originY) * dy;
    }

    private boolean siegeContact(World world, double end, double width) {
        Enemy first = null;
        double nearest = Double.POSITIVE_INFINITY;
        for (Enemy enemy : world.getEnemies()) {
            if (!enemy.isTargetable()) continue;
            double parallel = along(enemy);
            double lateral = (enemy.getY() - originY) * dx - (enemy.getX() - originX) * dy;
            if (Math.abs(lateral) > width + EPSILON) continue;
            double halfChord = Math.sqrt(Math.max(0, width * width - lateral * lateral));
            double entry = Math.max(distance, parallel - halfChord);
            if (parallel + halfChord < distance - EPSILON || entry > end + EPSILON) continue;
            entry = Math.min(end, entry);
            if (first == null || entry < nearest || (entry == nearest && enemy.getSpawnId() < first.getSpawnId())) {
                nearest = entry;
                first = enemy;
            }
        }
        if (first == null) return false;
        MortarShell.blast(world, source, originX + dx * nearest, originY + dy * nearest, blastRadius, damage, 0, 0);
        markDead();
        return true;
    }

    private void advance(World world, double end, double width) {
        if (blastRadius > 0) {
            if (!siegeContact(world, end, width)) moveTo(end, world);
            return;
        }
        List<Enemy> contacts = new ArrayList<>();
        for (Enemy enemy : world.getEnemies()) {
            double along = along(enemy);
            double lateral = (enemy.getY() - originY) * dx - (enemy.getX() - originX) * dy;
            double outside = Math.max(distance - along, Math.max(0, along - end));
            boolean contact = outside <= EPSILON && Math.abs(lateral) <= width + EPSILON;
            if (enemy.isTargetable() && !struck.contains(enemy) && contact) {
                contacts.add(enemy);
            }
        }
        contacts.sort(Comparator.comparingDouble(this::along).thenComparingInt(Enemy::getSpawnId));
        for (Enemy enemy : contacts) {
            if (enemy.isTargetable()) {
                struck.add(enemy);
                world.strike(enemy, damage, DamageKind.HIT, source);
                if (--remaining == 0) {
                    markDead();
                    return;
                }
            }
        }
        moveTo(end, world);
    }

    private void moveTo(double end, World world) {
        distance = end;
        setPosition(originX + dx * distance, originY + dy * distance);
        if (distance >= length) {
            onImpact(world);
        }
    }

    /** Advances only along the direction selected at launch. */
    @Override
    public void update(double dt, World world) {
        advance(world, Math.min(length, distance + BOLT_SPEED * dt), BOLT_WIDTH);
    }

    @Override
    protected void onImpact(World world) {
        markDead();
    }

    /** Draws the bolt pointing along its firing ray. */
    @Override
    public void render(Graphics2D g) {
        Sprite.CLIMB_BOLT.draw(g, getX(), getY(), getHeading());
    }
}
