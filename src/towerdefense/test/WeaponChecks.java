/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Exercises climb weapon contacts, payloads, timing and mastery variants.
 */
package towerdefense.test;

import java.util.ArrayList;
import java.util.List;
import towerdefense.climb.ClimbConfig.Form;
import towerdefense.climb.tower.ClimbTower;
import towerdefense.climb.tower.ClimbTowerConfig;
import towerdefense.climb.tower.ClimbWeapons;
import towerdefense.climb.tower.Mastery;
import towerdefense.core.GameConfig;
import towerdefense.core.World;
import towerdefense.entity.enemy.DamageKind;
import towerdefense.entity.enemy.Enemy;
import towerdefense.entity.tower.TowerType;
import static towerdefense.test.WeaponFixture.*;

/** Contact and mastery fixtures C21 through C29. */
final class WeaponChecks {
    private WeaponChecks() { }

    static void run() {
        bolts();
        lightning();
        shells();
        venom();
        boltMasteries();
        lightningMasteries();
        mortarMasteries();
        hybrids();
        railgun();
    }

    private static void bolts() {
        for (int level = 1; level <= 3; level++) {
            World world = field();
            ClimbTower gun = tower(world, TowerType.BALLISTA, null);
            for (int i = 1; i < level; i++) gun.upgrade();
            Enemy last = target(world, 2);
            Enemy outside = target(world, lane(1, true), 5.351, 0);
            Enemy edge = target(world, lane(1, true), 5.35, 0);
            Enemy first = target(world, 0.5);
            ClimbWeapons.fire(gun, last, world);
            world.update(0.5);
            double damage = ClimbTowerConfig.bolt(level);
            near(lost(edge), damage);
            near(lost(first), damage);
            near(lost(last), level == 3 ? damage : 0);
            near(lost(outside), 0);
        }
        System.out.println("C21 PASS");
    }

    private static void lightning() {
        World world = field();
        ClimbTower gun = tower(world, TowerType.TESLA_COIL, null);
        Enemy initial = target(world, 2);
        Enemy firstTie = target(world, 3);
        Enemy secondTie = target(world, 1);
        Enemy next = target(world, 4.5);
        Enemy tooFar = target(world, 6.1);
        ClimbWeapons.fire(gun, initial, world);
        near(lost(initial), 14);
        near(lost(firstTie), 9.8);
        near(lost(next), 6.86);
        near(lost(secondTie), 0);
        near(lost(tooFar), 0);
        System.out.println("C22 PASS");
    }

    private static void shells() {
        World world = field();
        ClimbTower mortar = tower(world, TowerType.BOMBARD, null);
        Enemy inner = target(world, 1.49);
        Enemy fast = target(world, world.getMap().getRoute(), 2, 4);
        assert mortar.selectTarget(List.of(inner)).isEmpty();
        assert mortar.selectTarget(List.of(inner, fast)).orElseThrow() == fast;
        Enemy marker = target(world, 5.2);
        ClimbWeapons.fire(mortar, fast, world);
        fast.freeze(2);
        world.update(48 * GameConfig.STEP);
        near(lost(marker), 0);
        world.update(GameConfig.STEP);
        near(lost(marker), 45);
        near(lost(fast), 0);

        System.out.println("C23 PASS");
    }

    private static void venom() {
        World world = field();
        Enemy near = target(world, 1);
        Enemy far = target(world, 2);
        ClimbTower base = tower(world, TowerType.VENOM_SPIRE, null);
        ClimbTower strong = tower(world, TowerType.VENOM_SPIRE, Mastery.CORROSION);
        assert base.selectTarget(world.getEnemies()).orElseThrow() == near;
        ClimbWeapons.fire(strong, near, world);
        assert base.selectTarget(world.getEnemies()).orElseThrow() == far;
        world.update(1);
        ClimbWeapons.fire(base, far, world);
        assert base.selectTarget(world.getEnemies()).orElseThrow() == far;
        ClimbWeapons.fire(base, near, world);
        near(near.getStatus().getPoisonLeft(), 3);
        assert near.getStatus().isCorroded();
        near(lost(near), Boolean.getBoolean("climb.baseline") ? 21.25 : 27.5);
        ClimbTower replacement = tower(world, TowerType.VENOM_SPIRE, Mastery.CORROSION);
        ClimbWeapons.fire(replacement, near, world);
        near(near.getStatus().getPoisonLeft(), 4);
        world.damageEnemy(near, near.getExactHp() - 0.1, DamageKind.POISON, base);
        world.update(GameConfig.STEP);
        assert near.getKiller() == replacement;
        System.out.println("C24 PASS");
    }

    private static void boltMasteries() {
        for (Mastery mastery : List.of(Mastery.SIEGE_BOLT, Mastery.REPEATER)) {
            World world = field();
            ClimbTower gun = tower(world, TowerType.BALLISTA, mastery);
            List<Enemy> line = new ArrayList<>();
            for (int i = 0; i < 8; i++) line.add(target(world, 1 + i * 0.4));
            ClimbWeapons.fire(gun, line.get(0), world);
            world.update(0.5);
            boolean siege = mastery == Mastery.SIEGE_BOLT;
            near(gun.getInterval(), siege ? (Boolean.getBoolean("climb.baseline") ? 1.4 : 1.05) : 0.45);
            for (int i = 0; i < line.size(); i++) near(lost(line.get(i)), ClimbTowerConfig.bolt(3) * (siege ? 1.5 : i == 0 ? .60 : 0));
        }
        System.out.println("C25 PASS");
    }

    private static void lightningMasteries() {
        World world = field();
        List<Enemy> line = new ArrayList<>();
        for (int i = 0; i < 8; i++) line.add(target(world, i + 1));
        ClimbWeapons.fire(tower(world, TowerType.TESLA_COIL, Mastery.STORM_COIL), line.get(0), world);
        for (int i = 0; i < line.size(); i++) near(lost(line.get(i)), i < 7 ? 28 * Math.pow(.85, i) : 0);

        world = field();
        Enemy runner = target(world, world.getMap().getRoute(), 2, 1);
        Enemy neighbour = target(world, 3);
        ClimbWeapons.fire(tower(world, TowerType.TESLA_COIL, Mastery.OVERLOAD), runner, world);
        near(lost(runner), 89.6);
        near(lost(neighbour), 0);
        world.update(.35);
        near(runner.getDistanceTravelled(), 2);
        near(runner.getCurrentSpeed(), 1);
        System.out.println("C26 PASS");
    }

    private static void mortarMasteries() {
        World world = field();
        Enemy centre = target(world, 4);
        Enemy before = target(world, 2);
        Enemy after = target(world, 6);
        ClimbWeapons.fire(tower(world, TowerType.BOMBARD, Mastery.CLUSTER), centre, world);
        world.update(49 * GameConfig.STEP);
        double clusterDamage = Boolean.getBoolean("climb.baseline") ? 49.5 : 76.5;
        near(lost(centre), 3 * clusterDamage);
        near(lost(before), clusterDamage);
        near(lost(after), clusterDamage);

        world = field();
        centre = target(world, 4);
        ClimbTower oldest = tower(world, TowerType.BOMBARD, Mastery.NAPALM);
        ClimbWeapons.fire(oldest, centre, world);
        ClimbWeapons.fire(tower(world, TowerType.BOMBARD, Mastery.NAPALM), centre, world);
        world.update(108 * GameConfig.STEP);
        near(lost(centre), 180 + (Boolean.getBoolean("climb.baseline") ? 12 : 24));
        world.damageEnemy(centre, centre.getExactHp() - 0.1, DamageKind.POISON, null);
        world.update(GameConfig.STEP);
        assert centre.getKiller() == oldest;
        Enemy survivor = target(world, 4);
        world.getFireField().add(survivor.getX(), survivor.getY(), 1, 1, 24, oldest);
        world.update(1);
        near(lost(survivor), 24);
        System.out.println("C27 PASS");
    }

    private static void hybrids() {
        World world = field();
        Enemy first = target(world, 1.5);
        Enemy splash = target(world, lane(2, true), 6, 0);
        Enemy far = target(world, 4);
        ClimbWeapons.fire(tower(world, TowerType.SIEGE_ENGINE, null), far, world);
        world.update(.6);
        near(lost(first), 110);
        near(lost(splash), 110);
        near(lost(far), 0);
        world = field();
        List<Enemy> victims = new ArrayList<>();
        for (int i = 0; i < 7; i++) victims.add(target(world, i + 1));
        ClimbWeapons.fire(tower(world, TowerType.ARC_BLIGHT, null), victims.get(0), world);
        world.update(1);
        for (int i = 0; i < victims.size(); i++) near(lost(victims.get(i)), i < 6 ? 30 * Math.pow(.85, i) + 14 : 0);

        world = field();
        Enemy moving = target(world, world.getMap().getRoute(), 2, 1);
        ClimbWeapons.fire(tower(world, TowerType.CRYO_MORTAR, null), moving, world);
        world.update(49 * GameConfig.STEP);
        near(lost(moving), 80);
        near(moving.getCurrentSpeed(), 0);
        world.update(59 * GameConfig.STEP);
        near(moving.getCurrentSpeed(), 1);
        System.out.println("C28 PASS");
    }

    private static void railgun() {
        World world = field();
        ClimbTower gun = tower(world, TowerType.RAILGUN, null);
        Enemy initial = target(world, 2);
        Enemy endpoint = target(world, 19);
        Enemy edge = target(world, lane(16, true), 5.4, 0);
        Enemy outside = target(world, lane(16, true), 5.401, 0);
        ClimbWeapons.fire(gun, initial, world);
        near(lost(endpoint), 150);
        near(lost(edge), 150);
        near(lost(outside), 0);
        for (boolean enraged : List.of(false, true)) {
            for (boolean brittle : List.of(false, true)) {
                world = field();
                Enemy boss = Form.SPIRE_WARDEN.spawn(lane(2, true), 1, 1, 1, 1);
                world.addEnemy(boss);
                if (enraged) world.damageEnemy(boss, boss.getExactMaxHp()/2, DamageKind.BYPASS_ARMOR, null);
                if (brittle) boss.getStatus().expose(.4, 1);
                double before = boss.getExactHp();
                ClimbWeapons.fire(gun, boss, world);
                double dps = (before - boss.getExactHp()) / gun.getInterval();
                near(Math.round(dps * 100) / 100.0, enraged ? (brittle ? 95.45 : 68.18) : (brittle ? 90.36 : 64.55));
            }
        }
        System.out.println("C29 PASS");
    }
}
