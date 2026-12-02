/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Verifies hit geometry, spawn health and tower clocks.
 */
package towerdefense.test;

import java.util.List;
import towerdefense.climb.ClimbConfig.Form;
import towerdefense.climb.tower.ClimbTower;
import towerdefense.climb.tower.ClimbTowerConfig;
import towerdefense.climb.tower.ClimbWeapons;
import towerdefense.climb.tower.Mastery;
import towerdefense.core.GameConfig;
import towerdefense.core.Modifier;
import towerdefense.core.SpawnGroup;
import towerdefense.core.World;
import towerdefense.entity.enemy.DamageKind;
import towerdefense.entity.enemy.Enemy;
import towerdefense.entity.tower.Tower;
import towerdefense.entity.tower.TowerType;
import static towerdefense.entity.tower.TowerType.*;
import static towerdefense.test.WeaponFixture.*;

/** Exercises the combat examples from the run specification through a World. */
final class BattleRevisionChecks {
    private BattleRevisionChecks() { }

    static void run() throws Exception {
        healingAndHealth();
        pierceAndSweep();
        freezeClock();
        frostbite();
        bannerSale();
        FloorBoundaryChecks.run();
    }

    static World board(List<SpawnGroup> waves, Modifier modifier) {
        List<TowerType> roster = List.of(BALLISTA, TESLA_COIL, CHILL_BEACON, VENOM_SPIRE, WAR_BANNER);
        return World.climb(field().getMap(), waves, modifier, 1, 20, false, roster);
    }

    static World activeBoard() {
        World world = board(List.of(new SpawnGroup(1, Form.IMP, 1, 0, 100, 1, false)), Modifier.NONE);
        world.getPlayer().earn(2000);
        return world;
    }

    static Tower max(World world, TowerType type, int x, int y) throws Exception {
        Tower tower = world.placeTower(type, x, y);
        world.upgradeTower(tower);
        world.upgradeTower(tower);
        return tower;
    }

    private static void healingAndHealth() {
        World world = field();
        Enemy healer = Form.SHAMAN.spawn(world.getMap().getRoute(), 1, 1, 1, 0);
        Enemy treant = Form.ELDER_TREANT.spawn(world.getMap().getRoute(), 3, 4, 1, 0);
        Enemy bearer = Form.SHIELDBEARER.spawn(world.getMap().getRoute(), 5, 5, 1, 0);
        for (Enemy enemy : List.of(healer, treant, bearer)) world.addEnemy(enemy);
        world.update(2);
        world.damageEnemy(treant, 10);
        world.damageEnemy(bearer, 30);
        near(treant.getExactHp(), 2390);
        world.update(GameConfig.STEP);
        near(treant.getExactHp(), 2400);
        near(bearer.getExactMaxHp(), 568);
        near(bearer.getShield(), 262 - 30);
        world.update(GameConfig.STEP);
        near(treant.getExactHp(), 2400);
        Enemy imp = Form.IMP.spawn(world.getMap().getRoute(), 7, 1, 1.2 * 1.10, 1);
        imp.makeChampion();
        near(imp.getExactHp(), 214);
        bearer.makeChampion();
        near(bearer.getExactMaxHp(), 2271);
        near(bearer.getShieldCapacity(), 262);
        lowHpTreant();
        System.out.println("C56 PASS");
    }

    private static void lowHpTreant() {
        World world = field();
        Enemy treant = Form.ELDER_TREANT.spawn(world.getMap().getRoute(), 3, 4, 1, 0);
        world.addEnemy(treant);
        world.damageEnemy(treant, 2374.1, DamageKind.HIT, null);
        ClimbWeapons.fire(tower(world, BALLISTA, null), treant, world);
        world.update(GameConfig.STEP);
        near(treant.getExactHp(), 25.9);
        world.update(GameConfig.STEP);
        assert treant.isAlive();
        near(treant.getExactHp(), .1);
    }

    private static void pierceAndSweep() {
        for (int i = 0; i < 3; i++) {
            World world = field();
            ClimbTower gun = tower(world, BALLISTA, i == 2 ? Mastery.REPEATER : null);
            if (i == 1) { gun.upgrade(); gun.upgrade(); }
            List<Enemy> line = List.of(target(world, 1), target(world, 2), target(world, 3));
            ClimbWeapons.fire(gun, line.get(0), world);
            world.update(1);
            double damage = i == 0 ? ClimbTowerConfig.bolt(1) : ClimbTowerConfig.bolt(3) * (i == 1 ? 1 : .6);
            int victims = new int[] {2, 3, 1}[i];
            for (int j = 0; j < line.size(); j++) near(lost(line.get(j)), j < victims ? damage : 0);
        }
        for (double offset : new double[] {.34, .36}) {
            World world = field();
            ClimbTower siege = tower(world, SIEGE_ENGINE, null);
            Enemy aim = target(world, 4);
            Enemy beside = target(world, lane(2, true), 5 + offset, 0);
            Enemy bystander = target(world, lane(2, true), 5 + offset + 1.2, 0);
            ClimbWeapons.fire(siege, aim, world);
            aim.markDead();
            world.update(1);
            near(lost(beside), offset < .35 ? 110 : 0);
            near(lost(bystander), 0);
            assert world.getProjectiles().isEmpty();
        }
        World order = field();
        Enemy aim = target(order, 4);
        target(order, lane(2,true), 5.2, 0);
        Enemy firstContact = target(order, 2.04);
        Enemy edge = target(order, 3.10);
        ClimbWeapons.fire(tower(order,SIEGE_ENGINE,null), aim, order);
        aim.markDead();
        order.update(1);
        near(lost(firstContact), 110);
        near(lost(edge), 0);
        System.out.println("C57 PASS");
    }

    private static void freezeClock() throws Exception {
        World world = activeBoard();
        ClimbTower beacon = (ClimbTower) max(world, CHILL_BEACON, 0, 5);
        world.masterTower(beacon, Mastery.DEEP_FREEZE);
        Tower banner = max(world, WAR_BANNER, 1, 5);
        world.update(1);
        int period = Boolean.getBoolean("climb.baseline") ? 360 : 180;
        assert beacon.getCooldownTicks() == period;
        world.startNextWave();
        world.update((period - 60) * GameConfig.STEP);
        banner.freeze(1.5);
        beacon = (ClimbTower) world.fuseTowers(beacon, banner);
        assert beacon.getCreationId() == 2 && beacon.getFrozenTicks() == 90;
        world.update(1.5);
        assert beacon.getCooldownTicks() == 60 && !beacon.isFrozen();
        Enemy probe = target(world, world.getMap().getRoute(), 1, 1);
        probe.freeze(1);
        world.update(1);
        assert beacon.getCooldownTicks() == 0 && probe.getCurrentSpeed() > 0;
        world.update(GameConfig.STEP);
        near(probe.getCurrentSpeed(), 0);
        assert beacon.getCooldownTicks() == period - 1;
        world.update((period - 1) * GameConfig.STEP);
        assert beacon.getCooldownTicks() == 0;
        world.update(GameConfig.STEP);
        assert beacon.getCooldownTicks() == period - 1;
        frozenRailgun();
        System.out.println("C58 PASS");
    }

    private static void frozenRailgun() throws Exception {
        World world = activeBoard();
        Tower bolt = max(world, BALLISTA, 0, 5);
        Tower coil = max(world, TESLA_COIL, 1, 5);
        world.startNextWave();
        bolt.freeze(1.5);
        ClimbTower rail = (ClimbTower) world.fuseTowers(bolt, coil);
        assert rail.getCreationId() == 2 && rail.getFrozenTicks() == 90;
        Enemy probe = target(world, 1);
        world.update(1.5);
        assert rail.getCooldownTicks() == 132 && !rail.isFrozen();
        world.update(132 * GameConfig.STEP);
        near(lost(probe), 0);
        world.update(GameConfig.STEP);
        near(lost(probe), 150);
    }

    private static void frostbite() throws Exception {
        World world = activeBoard();
        Tower first = world.fuseTowers(max(world, CHILL_BEACON, 1, 4), max(world, VENOM_SPIRE, 1, 3));
        world.fuseTowers(max(world, CHILL_BEACON, 2, 4), max(world, VENOM_SPIRE, 2, 3));
        world.startNextWave();
        Enemy target = target(world, 1);
        world.update(1);
        near(lost(target), 28.8);
        world.damageEnemy(target, target.getExactHp() - .1, DamageKind.POISON, null);
        world.update(GameConfig.STEP);
        assert target.getKiller() == first;
        System.out.println("C59 PASS");
    }

    private static void bannerSale() throws Exception {
        World world = activeBoard();
        ClimbTower gun = (ClimbTower) world.placeTower(BALLISTA, 0, 5);
        Tower banner = max(world, WAR_BANNER, 0, 4);
        target(world, 2);
        world.startNextWave();
        world.update(20 * GameConfig.STEP);
        assert gun.getCooldownTicks() == 31;
        world.sellTower(banner);
        world.update(31 * GameConfig.STEP);
        assert gun.getCooldownTicks() == 0;
        world.update(GameConfig.STEP);
        assert gun.getCooldownTicks() == 65;
        world.update(65 * GameConfig.STEP);
        assert gun.getCooldownTicks() == 0;
        world.update(GameConfig.STEP);
        assert gun.getCooldownTicks() == 65;
        System.out.println("C60 PASS");
    }
}
