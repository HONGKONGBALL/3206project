/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Dispatches climb tower attacks and snapshots the firing stats.
 */
package towerdefense.climb.tower;

import static towerdefense.climb.tower.ClimbTowerConfig.*;

import java.util.EnumMap;
import java.util.HashSet;
import java.util.Set;
import towerdefense.core.World;
import towerdefense.entity.enemy.DamageKind;
import towerdefense.entity.enemy.Enemy;
import towerdefense.entity.tower.TowerType;

/** Launches each weapon with the tower's current damage and geometry. */
public final class ClimbWeapons {
    private interface Attack {
        void fire(ClimbTower tower, Enemy target, World world);
    }

    private static final EnumMap<TowerType, Attack> ATTACKS = new EnumMap<>(TowerType.class);

    static {
        ATTACKS.put(TowerType.BALLISTA, Bolt::ballista);
        ATTACKS.put(TowerType.SIEGE_ENGINE, Bolt::siege);
        ATTACKS.put(TowerType.RAILGUN, Bolt::railgun);
        ATTACKS.put(TowerType.TESLA_COIL, ClimbWeapons::tesla);
        ATTACKS.put(TowerType.ARC_BLIGHT, ClimbWeapons::blight);
        ATTACKS.put(TowerType.VENOM_SPIRE, ClimbWeapons::venom);
        ATTACKS.put(TowerType.BOMBARD, MortarShell::bombard);
        ATTACKS.put(TowerType.CRYO_MORTAR, MortarShell::cryo);
    }

    private ClimbWeapons() { }

    /** Fires the carried weapon at the selected living, solid target. */
    public static void fire(ClimbTower tower, Enemy target, World world) {
        world.towerFired(tower, target);
        ATTACKS.get(tower.getType()).fire(tower, target, world);
    }

    /** Describes the weapon payload at the current level and mastery. */
    public static String describe(ClimbTower tower) {
        return WeaponDescription.describe(tower);
    }

    static int base(ClimbTower tower, World world, int damage) {
        return world.getModifier().towerDamage(tower.getType(), damage);
    }

    static double outgoing(ClimbTower tower, World world, double amount) {
        return world.getModifier().outgoingDamage(tower, world, amount);
    }

    private static void tesla(ClimbTower tower, Enemy target, World world) {
        double damage = base(tower, world, ClimbTowerConfig.tesla(tower.getLevel()));
        if (tower.getMastery() == Mastery.OVERLOAD) {
            WeaponFlash.lightning(world, tower.getX(), tower.getY(), target);
            world.strike(target, outgoing(tower, world, damage * OVERLOAD_FACTOR), DamageKind.HIT, tower);
            target.stun(world.getModifier().controlDuration(target.isBoss() ? BOSS_STUN : STUN));
            return;
        }
        boolean storm = tower.getMastery() == Mastery.STORM_COIL;
        chain(tower, target, world, damage, storm ? STORM_JUMPS : ClimbTowerConfig.jumps(tower.getLevel()),
                storm ? ARC_DECAY : TESLA_DECAY, 0);
    }

    private static void blight(ClimbTower tower, Enemy target, World world) {
        chain(tower, target, world, base(tower, world, BLIGHT_DAMAGE), BLIGHT_JUMPS, ARC_DECAY, base(tower, world, BLIGHT_POISON));
    }

    private static void chain(ClimbTower tower, Enemy target, World world, double baseDamage,
            int baseJumps, double decay, double basePoison) {
        double damage = outgoing(tower, world, baseDamage);
        double poison = outgoing(tower, world, basePoison);
        double duration = world.getModifier().poisonDuration(DOSE_SECONDS);
        int jumps = world.getModifier().lightningJumps(baseJumps);
        Set<Enemy> struck = new HashSet<>();
        double x = tower.getX();
        double y = tower.getY();
        for (int index = 0; index <= jumps && target != null; index++) {
            struck.add(target);
            WeaponFlash.lightning(world, x, y, target);
            world.strike(target, damage, DamageKind.HIT, tower);
            if (poison > 0 && target.isTargetable()) {
                target.getStatus().poison(poison, duration, false, tower, false);
            }
            x = target.getX();
            y = target.getY();
            target = nearestJump(world, x, y, struck);
            damage *= decay;
        }
    }

    private static Enemy nearestJump(World world, double x, double y, Set<Enemy> struck) {
        Enemy next = null;
        double nearest = JUMP_RADIUS;
        for (Enemy enemy : world.getEnemies()) {
            if (enemy.isTargetable() && !struck.contains(enemy)) {
                double gap = Math.hypot(enemy.getX() - x, enemy.getY() - y);
                if (gap < nearest || (gap == nearest && (next == null || enemy.getSpawnId() < next.getSpawnId()))) {
                    nearest = gap;
                    next = enemy;
                }
            }
        }
        return next;
    }

    static double doseRate(ClimbTower tower, World world) {
        double rate = tower.rules().towerDamage(tower.getType(), ClimbTowerConfig.venom(tower.getLevel()));
        if (tower.getMastery() == Mastery.CORROSION) rate *= CORROSION_FACTOR;
        return world == null ? rate : outgoing(tower, world, rate);
    }

    private static void venom(ClimbTower tower, Enemy target, World world) {
        boolean corrosion = tower.getMastery() == Mastery.CORROSION;
        WeaponFlash.venom(world, tower, target);
        world.strike(target, 0, DamageKind.HIT, tower);
        target.getStatus().poison(doseRate(tower, world),
                world.getModifier().poisonDuration(DOSE_SECONDS), corrosion, tower, tower.getMastery() == Mastery.PLAGUE);
    }
}
