/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Checks the shield, overlapping-Banner and Overtime tick examples.
 */
package towerdefense.test;

import static towerdefense.climb.ClimbConfig.Form.*;
import static towerdefense.entity.tower.TowerType.*;
import static towerdefense.test.WeaponFixture.near;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import towerdefense.climb.ClimbConfig.Act;
import towerdefense.climb.WaveGenerator;
import towerdefense.climb.run.Difficulty;
import towerdefense.climb.run.Omen;
import towerdefense.climb.run.Relic;
import towerdefense.climb.tower.ClimbAuras;
import towerdefense.climb.tower.ClimbTower;
import towerdefense.core.GameConfig;
import towerdefense.core.GameState;
import towerdefense.core.Modifier;
import towerdefense.core.ModifierSet;
import towerdefense.core.SpawnGroup;
import towerdefense.core.World;
import towerdefense.entity.enemy.Enemy;
import towerdefense.entity.enemy.EnemyFactory;
import towerdefense.entity.tower.Tower;
import towerdefense.io.MapLoader;
import towerdefense.map.GameMap;

/** Reproduces the floor-five shield, overlapping Banners and final Imp examples. */
final class Version24RelicChecks {
    private Version24RelicChecks() { }

    static void run() throws Exception {
        shieldScaling();
        equalBanners();
        finalSpawn();
    }

    private static void shieldScaling() {
        Modifier knight = Difficulty.KNIGHT.modifier(), thick = Omen.THICK_HIDES.modifier();
        Modifier rime = Relic.GIANTS_RIME.newModifier();
        GameMap map = WeaponFixture.field().getMap();
        SpawnGroup group = new SpawnGroup(5, SHIELDBEARER, 1, 1, 0, 5, false);
        EnemyFactory factory = new EnemyFactory(map.getLanes(), new ModifierSet(List.of(knight, thick)), 0);
        Enemy bearer = factory.create(group, 0, 0);
        near(bearer.getExactHp(), 767);
        near(bearer.getShield(), 354);
        factory = new EnemyFactory(map.getLanes(), new ModifierSet(List.of(knight, thick, rime)), 0);
        group = new SpawnGroup(5, SHIELDBEARER, 1, 1, 0, 5, true);
        bearer = factory.create(group, 0, 0);
        near(bearer.getExactHp(), Math.round(260 * 1.56 * 1.4 * 1.35 * 1.1 * 4));
        near(bearer.getShield(), Math.round(120 * 1.56 * 1.4 * 1.35 * 1.1));
    }

    private static void equalBanners() throws Exception {
        World world = World.climb(WeaponFixture.field().getMap(), List.of(), Modifier.NONE,
                1, 20, false, List.of(BALLISTA, WAR_BANNER));
        world.getPlayer().earn(1000);
        ClimbTower gun = (ClimbTower) world.placeTower(BALLISTA, 2, 4);
        for (int col : List.of(1, 3)) {
            Tower banner = world.placeTower(WAR_BANNER, col, 4);
            world.upgradeTower(banner);
            world.upgradeTower(banner);
            ClimbAuras.evaluate(world);
            near(gun.getInterval(), 1.1 / 1.3);
            gun.resetClock(world, true);
            assert gun.getCooldownTicks() == 51;
        }
    }

    private static void finalSpawn() throws Exception {
        GameMap gate = MapLoader.loadClimb(new File("data/maps/climb/spire_gate.txt"));
        List<SpawnGroup> groups = WaveGenerator.generate(10, 6, Act.SUMMIT, 1, false, new Random(0));
        World world = World.climb(gate, groups, Relic.OVERTIME.newModifier(), 10, 20, false, List.of(BALLISTA));
        for (int wave = 1; wave < 6; wave++) {
            world.startNextWave();
            while (world.getState() == GameState.WAVE) {
                world.update(GameConfig.STEP);
                for (Enemy enemy : new ArrayList<>(world.getEnemies())) world.damageEnemy(enemy, 10000);
            }
        }
        world.startNextWave();
        for (int tick = 0; tick < 1002; tick++) advanceSummit(world);
        // The Ballista covers the Warden as he reaches the west portcullis.
        ClimbTower gun = (ClimbTower) world.placeTower(BALLISTA, 2, 9);
        assert gun.getCooldownTicks() == 66;
        for (int tick = 1002; tick < 1068; tick++) advanceSummit(world);
        assert !world.isSpawningFinished() && gun.getCooldownTicks() == 0;
        world.update(GameConfig.STEP);
        assert world.isSpawningFinished() && world.getState() == GameState.WAVE;
        assert world.getEnemies().stream().anyMatch(Enemy::isBoss);
        assert world.getEnemies().stream().anyMatch(Enemy::isSummoned);
        near(gun.getInterval(), 1.1 / 1.25);
        assert gun.getCooldownTicks() == 52;
    }

    private static void advanceSummit(World world) {
        world.update(GameConfig.STEP);
        for (Enemy enemy : world.getEnemies()) {
            if (!enemy.isBoss() && !enemy.isSummoned()) world.damageEnemy(enemy, 10000);
        }
    }
}
