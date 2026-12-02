/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Checks climb tower tables, target priorities, projections and fixed-step clocks.
 */
package towerdefense.test;

import static towerdefense.entity.tower.TowerType.*;
import java.io.File;
import java.util.List;
import towerdefense.climb.ClimbConfig.Form;
import towerdefense.climb.tower.ClimbAuras;
import towerdefense.climb.tower.ClimbTower;
import towerdefense.climb.tower.Mastery;
import towerdefense.core.GameConfig;
import towerdefense.core.Modifier;
import towerdefense.core.World;
import towerdefense.entity.enemy.DamageKind;
import towerdefense.entity.enemy.Enemy;
import towerdefense.entity.tower.Targeting;
import towerdefense.entity.tower.Tower;
import towerdefense.entity.tower.TowerType;
import towerdefense.io.MapLoader;
import towerdefense.map.GameMap;

/** Independent tower fixtures on the summit's two real lanes. */
final class TowerChecks {
    private static final List<TowerType> BASES = List.of(BALLISTA, TESLA_COIL, CHILL_BEACON,
            BOMBARD, VENOM_SPIRE, WAR_BANNER);

    private TowerChecks() { }

    static void run() throws Exception {
        GameMap map = MapLoader.load(new File("data/maps/climb/spire_gate.txt"));
        TowerPaintChecks.run();
        levels();
        recipes();
        modes(map);
        ringAndVenom(map);
        beacons(map);
        banners(map);
        standard(map);
        frostbite(map);
        clocks(map);
        masteryPulse(map);
    }

    private static World board(GameMap map) {
        World world = World.climb(map, List.of(), Modifier.NONE, 1, 20, false, BASES);
        world.getPlayer().earn(5000);
        return world;
    }

    private static ClimbTower tower(TowerType type, int x, int y) {
        return (ClimbTower) type.create(x, y);
    }

    private static ClimbTower max(TowerType type, int x, int y) {
        ClimbTower result = tower(type, x, y);
        result.upgrade();
        result.upgrade();
        return result;
    }

    private static Enemy enemy(World world, Form form, int lane, double distance) {
        Enemy enemy = form.spawn(world.getMap().getLanes().get(lane), 1, 1, 1, 1);
        world.addEnemy(enemy);
        enemy.finishStep(distance / enemy.getSpeed(), world);
        return enemy;
    }

    private static void levels() throws Exception {
        boolean baseline = Boolean.getBoolean("climb.baseline");
        int[] costs = {60, 80, 70, 110, 75, 90};
        double[][] ranges = {{3.5, 3.75, 4}, baseline ? new double[]{2.5, 2.75, 3} : new double[]{4, 4.25, 4.5},
                baseline ? new double[]{2, 2.25, 2.5} : new double[]{3, 3.25, 3.5}, {5, 5.5, 6},
                {3, 3.25, 3.5}, {Math.sqrt(2), Math.sqrt(2), Math.sqrt(2)}};
        int[][] upgrades = {{45, 70}, {60, 90}, {CHILL_BEACON.stats().upgrade(1), CHILL_BEACON.stats().upgrade(2)}, {BOMBARD.stats().upgrade(1), BOMBARD.stats().upgrade(2)},
                {VENOM_SPIRE.stats().upgrade(1), VENOM_SPIRE.stats().upgrade(2)}, {70, 100}};
        double[] intervals = {1.1, TESLA_COIL.stats().interval(), 0, 2.4, .6, 0};
        int[] fees = {baseline ? 90 : 45, baseline ? 90 : 45, 110, 110, 100, 100, baseline ? 140 : 35, baseline ? 140 : 35, 100, 100, 120, 40};
        for (int i = 0; i < BASES.size(); i++) {
            TowerType type = BASES.get(i);
            assert type.getCost() == costs[i];
            ClimbTower tower = tower(type, 9, 4);
            for (int level = 0; level < 3; level++) {
                near(tower.getInterval(), intervals[i]);
                near(tower.getRange(), ranges[i][level]);
                if (level < 2) {
                    assert tower.getUpgradeCost() == upgrades[i][level];
                    tower.upgrade();
                }
            }
        }
        for (Mastery mastery : Mastery.values()) {
            ClimbTower tower = max(mastery.getType(), 9, 4);
            tower.selectMastery(mastery);
            assert tower.getMastery() == mastery && mastery.getCost() == fees[mastery.ordinal()];
        }
        TowerLevelChecks.run();
        System.out.println("C30 PASS");
    }

    private static void recipes() {
        TowerType[][] recipes = {{BALLISTA, TESLA_COIL, RAILGUN}, {BALLISTA, BOMBARD, SIEGE_ENGINE},
                {TESLA_COIL, VENOM_SPIRE, ARC_BLIGHT}, {BOMBARD, CHILL_BEACON, CRYO_MORTAR},
                {VENOM_SPIRE, CHILL_BEACON, FROSTBITE_SPIRE}};
        for (TowerType[] recipe : recipes) {
            ClimbTower a = max(recipe[0], 9, 4);
            ClimbTower b = max(recipe[1], 10, 4);
            ClimbTower product = ClimbTower.fusionOf(b, a);
            assert product.getType() == recipe[2] && product.getCol() == 10 && product.isMaxLevel();
            assert !ClimbTower.canFuse(product, a) && product.hasTargetModes();
            assert product.getTargeting() == Targeting.FIRST;
        }
        assert !ClimbTower.canFuse(max(BALLISTA, 9, 4), max(TESLA_COIL, 10, 3));
        System.out.println("C31 PASS");
    }

    private static void modes(GameMap map) {
        World world = board(map);
        ClimbTower tower = tower(TESLA_COIL, 9, 4);
        Enemy wraith = enemy(world, Form.WRAITH, 1, 13);
        Enemy bearer = enemy(world, Form.SHIELDBEARER, 0, 13);
        wraith.takeDamage(40);
        bearer.takeDamage(90);
        bearer.takeDamage(190, DamageKind.POISON, null, 0);
        near(wraith.getX(), 9.5);
        near(wraith.getY(), 6.5);
        near(bearer.getY(), 5.5);
        near(wraith.getExactHp(), 100);
        near(bearer.getExactHp(), 70);
        near(bearer.getShield(), 30);
        List<Enemy> reversed = List.of(bearer, wraith);
        for (Enemy expected : List.of(bearer, wraith, wraith, bearer)) {
            assert tower.selectTarget(reversed).orElseThrow() == expected;
            tower.cycleTargeting();
        }
        for (int i = 1; i < 120; i++) wraith.finishStep(0, world);
        assert !wraith.isTargetable();
        for (int i = 0; i < 4; i++) {
            assert tower.selectTarget(reversed).orElseThrow() == bearer;
            tower.cycleTargeting();
        }
        bearer.markDead();
        tower.update(GameConfig.STEP, world);
        assert tower.getFocus() == null && tower.getCooldownTicks() == 0;
        Tower campaign = ARROW.create(0, 0);
        for (int i = 0; i < 3; i++) campaign.cycleTargeting();
        assert campaign.getTargeting() == Targeting.FIRST;
        System.out.println("C32 PASS");
    }

    private static void ringAndVenom(GameMap map) {
        World world = board(map);
        Enemy near = enemy(world, Form.GOBLIN, 0, 13);
        Enemy far = enemy(world, Form.GOBLIN, 1, 13);
        ClimbTower mortar = tower(BOMBARD, 9, 4);
        assert mortar.selectTarget(world.getEnemies()).orElseThrow() == far;
        ClimbTower venom = tower(VENOM_SPIRE, 9, 4);
        assert venom.selectTarget(world.getEnemies()).orElseThrow() == near;
        int firstDose = Boolean.getBoolean("climb.baseline") ? 8 : 12;
        near.getStatus().poison(firstDose, 3, false, venom);
        assert venom.selectTarget(world.getEnemies()).orElseThrow() == far;
        far.getStatus().poison(firstDose, 4, false, venom);
        assert venom.selectTarget(world.getEnemies()).orElseThrow() == near;
        ClimbTower carrier = ClimbTower.fusionOf(max(VENOM_SPIRE, 9, 4), max(WAR_BANNER, 10, 4));
        carrier.cycleTargeting();
        assert carrier.selectTarget(world.getEnemies()).orElseThrow() == near;
        near.getStatus().poison(firstDose, 4, false, venom);
        assert carrier.selectTarget(world.getEnemies()).orElseThrow() == far;
        System.out.println("C33 PASS");
    }

    private static void beacons(GameMap map) throws Exception {
        World world = board(map);
        ClimbTower beacon = (ClimbTower) world.placeTower(CHILL_BEACON, 9, 4);
        ClimbTower brittle = (ClimbTower) world.placeTower(CHILL_BEACON, 10, 4);
        brittle.upgrade();
        brittle.upgrade();
        brittle.selectMastery(Mastery.BRITTLE);
        Enemy raider = enemy(world, Form.RAIDER, 0, 13);
        Enemy giant = enemy(world, Form.FROST_GIANT, 0, 13);
        ClimbAuras.evaluate(world);
        near(raider.getCurrentSpeed(), raider.getSpeed() * .60);
        near(giant.getCurrentSpeed(), giant.getSpeed());
        double hp = raider.getExactHp();
        raider.takeDamage(13);
        near(raider.getExactHp(), hp - 14);
        hp = giant.getExactHp();
        giant.takeDamage(10, DamageKind.BYPASS_ARMOR, beacon, 0);
        near(giant.getExactHp(), hp - 14);
        brittle.freeze(1);
        raider.finishStep(0, world);
        ClimbAuras.evaluate(world);
        near(raider.getCurrentSpeed(), raider.getSpeed() * .75);
        System.out.println("C34 PASS");
    }

    private static void banners(GameMap map) throws Exception {
        World world = board(map);
        ClimbTower gun = (ClimbTower) world.placeTower(BALLISTA, 9, 4);
        world.placeTower(WAR_BANNER, 8, 4);
        ClimbTower drums = (ClimbTower) world.placeTower(WAR_BANNER, 10, 4);
        drums.upgrade(); drums.upgrade();
        drums.selectMastery(Mastery.WAR_DRUMS);
        ClimbAuras.evaluate(world);
        near(gun.getInterval(), 1.1 / 1.3);
        near(gun.getRange(), 4);
        drums.freeze(1);
        ClimbAuras.evaluate(world);
        near(gun.getInterval(), 1.1 / 1.15);
        near(gun.getRange(), 3.5);
        System.out.println("C35 PASS");
    }

    private static void standard(GameMap map) throws Exception {
        World world = board(map);
        ClimbTower staff = (ClimbTower) world.placeTower(WAR_BANNER, 9, 4);
        ClimbTower venom = (ClimbTower) world.placeTower(VENOM_SPIRE, 10, 4);
        staff.upgrade(); staff.upgrade(); staff.selectMastery(Mastery.TITHE);
        venom.upgrade(); venom.upgrade(); venom.selectMastery(Mastery.PLAGUE);
        assert ClimbAuras.tithe(world, venom);
        ClimbTower standard = (ClimbTower) world.fuseTowers(staff, venom);
        ClimbTower neighbour = (ClimbTower) world.placeTower(TESLA_COIL, 10, 4);
        ClimbAuras.evaluate(world);
        near(standard.getInterval(), .6 / 1.3);
        near(neighbour.getInterval(), TESLA_COIL.stats().interval() / 1.3);
        assert standard.isStandard() && standard.getMastery() == Mastery.PLAGUE;
        assert !ClimbAuras.tithe(world, neighbour);
        System.out.println("C36 PASS");
    }

    private static void frostbite(GameMap map) throws Exception {
        World world = board(map);
        ClimbTower chill = (ClimbTower) world.placeTower(CHILL_BEACON, 9, 4);
        ClimbTower venom = (ClimbTower) world.placeTower(VENOM_SPIRE, 10, 4);
        chill.upgrade(); chill.upgrade(); venom.upgrade(); venom.upgrade();
        ClimbTower aura = (ClimbTower) world.fuseTowers(chill, venom);
        Enemy a = enemy(world, Form.RAIDER, 0, 13);
        Enemy b = enemy(world, Form.RAIDER, 1, 13);
        double hp = a.getExactHp();
        world.update(GameConfig.STEP);
        near(a.getExactHp(), hp - .24);
        near(b.getExactHp(), hp - .24);
        assert aura.getFocus() == a;
        aura.cycleTargeting();
        world.update(GameConfig.STEP);
        assert aura.getFocus() == b;
        System.out.println("C37 PASS");
    }

    private static void clocks(GameMap map) {
        World world = board(map);
        Enemy target = enemy(world, Form.SHIELDBEARER, 0, 13);
        ClimbTower gun = tower(TESLA_COIL, 9, 4);
        gun.resetClock(world, true);
        int intervalTicks = (int)Math.ceil(60 * TESLA_COIL.stats().interval());
        for (int i = 0; i < intervalTicks - 1; i++) gun.update(GameConfig.STEP, world);
        near(target.getShield(), 120);
        assert gun.getCooldownTicks() == 1;
        gun.freeze(GameConfig.STEP);
        gun.update(GameConfig.STEP, world);
        assert gun.getCooldownTicks() == 1;
        gun.advanceFreeze();
        gun.update(GameConfig.STEP, world);
        near(target.getShield(), 120);
        assert gun.getCooldownTicks() == 0;
        gun.update(GameConfig.STEP, world);
        near(target.getShield(), 106);
        assert gun.getCooldownTicks() == intervalTicks - 1;
        gun.resetClock(world, false);
        assert gun.getCooldownTicks() == 0;
        System.out.println("C38 PASS");
    }

    private static void masteryPulse(GameMap map) {
        World world = board(map);
        ClimbTower beacon = max(CHILL_BEACON, 9, 4);
        beacon.selectMastery(Mastery.DEEP_FREEZE);
        beacon.resetClock(world, true);
        world.startNextWave();
        Enemy a = enemy(world, Form.GOBLIN, 0, 13);
        for (int i = 0; i < (Boolean.getBoolean("climb.baseline") ? 360 : 180); i++) beacon.update(GameConfig.STEP, world);
        near(a.getCurrentSpeed(), a.getSpeed());
        beacon.update(GameConfig.STEP, world);
        near(a.getCurrentSpeed(), 0);
        for (int i = 0; i < 72; i++) a.finishStep(0, world);
        near(a.getCurrentSpeed(), a.getSpeed());
        System.out.println("C39 PASS");
    }

    private static void near(double actual, double expected) {
        assert Math.abs(actual - expected) < 1e-8 : actual + " expected " + expected;
    }
}
