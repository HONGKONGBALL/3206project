/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Verifies clearance, sale proceeds and the priorities at the Spire Gate.
 */
package towerdefense.test;

import java.io.File;
import java.util.List;
import java.util.Random;
import towerdefense.climb.ClimbConfig.Act;
import towerdefense.climb.ClimbConfig.Form;
import towerdefense.climb.WaveGenerator;
import towerdefense.climb.tower.ClimbTower;
import towerdefense.core.GameConfig;
import towerdefense.core.GameState;
import towerdefense.core.Modifier;
import towerdefense.core.SpawnGroup;
import towerdefense.core.World;
import towerdefense.entity.enemy.Enemy;
import towerdefense.entity.tower.Tower;
import towerdefense.io.MapLoader;
import towerdefense.map.GameMap;
import static towerdefense.entity.tower.TowerType.*;
import static towerdefense.test.WeaponFixture.*;

/** Checks final snapshots and the gate using real tower transactions and fixed combat steps. */
final class FloorBoundaryChecks {
    private static final Modifier FULL_REFUND = new Modifier() {
        /** Quotes a full refund for the sale fixtures. */
        @Override public int sellPercent(int rate) { return 100; }
    };

    private FloorBoundaryChecks() { }

    /** Runs the standalone regression checks. */
    public static void main(String[] args) throws Exception { run(); }

    static void run() throws Exception {
        waveBoundary();
        saleTiming();
        finalLeak();
        summit();
        SummitEncounterChecks.run();
        simultaneousGate();
    }

    private static void waveBoundary() throws Exception {
        SpawnGroup first = new SpawnGroup(1, Form.IMP, 1, 0, 0, 1, false);
        SpawnGroup next = new SpawnGroup(2, Form.GOBLIN, 1, 0, 0, 1, false);
        World world = BattleRevisionChecks.board(List.of(first, next), Modifier.NONE);
        ClimbTower gun = (ClimbTower) world.placeTower(BALLISTA, 3, 5);
        world.startNextWave();
        world.update(GameConfig.STEP);
        Enemy victim = world.getEnemies().get(0);
        assert world.getProjectiles().size() == 1 && gun.getCooldownTicks() > 0;
        world.getFireField().add(victim.getX(), victim.getY(), 1, 4, 12, gun);
        world.damageEnemy(victim, 1000);
        world.update(GameConfig.STEP);
        assert world.getState() == GameState.BUILD && world.getProjectiles().isEmpty();
        assert gun.getCooldownTicks() == 0;
        world.startNextWave();
        world.update(GameConfig.STEP);
        near(lost(world.getEnemies().get(0)), 0);
        assert world.getProjectiles().size() == 1 && gun.getCooldownTicks() > 0;
        System.out.println("C61 PASS");
    }

    private static void saleTiming() throws Exception {
        for (boolean duringWave : List.of(false, true)) {
            SpawnGroup group = new SpawnGroup(2, Form.IMP, 1, 0, 0, 1, false);
            World world = BattleRevisionChecks.board(List.of(group), FULL_REFUND);
            Tower bolt = world.placeTower(BALLISTA, 0, 0);
            Tower coil = world.placeTower(TESLA_COIL, 1, 0);
            world.upgradeTower(coil);
            world.startNextWave();
            world.update(GameConfig.STEP);
            world.getPlayer().spend(world.getPlayer().getGold());
            world.update(6);
            if (duringWave) world.startNextWave();
            assert world.sellTower(bolt) == (duringWave ? 42 : 60);
            assert world.sellTower(coil) == (duringWave ? 98 : 140);
            if (!duringWave) world.startNextWave();
            world.update(10);
            assert world.getState() == GameState.VICTORY;
            assert world.getPlayer().getGold() == (duringWave ? 140 : 200) + 35;
            assert world.getStats().getEligibleGold() == 0;
        }
        undo(false);
        undo(true);
        brittleSale();
        System.out.println("C62 PASS");
    }

    private static void undo(boolean mixed) throws Exception {
        SpawnGroup group = new SpawnGroup(2, Form.IMP, 1, 0, 0, 1, false);
        World world = BattleRevisionChecks.board(List.of(group), FULL_REFUND);
        Tower old = world.placeTower(BALLISTA, 0, 0);
        world.startNextWave();
        world.getPlayer().spend(world.getPlayer().getGold() - (mixed ? 130 : 170));
        if (mixed) {
            assert world.sellTower(old) == 42;
            world.getPlayer().spend(2);
        }
        world.update(GameConfig.STEP);
        assert world.getPlayer().getGold() == 200;
        Tower bolt = world.placeTower(BALLISTA, 2, 0);
        Tower intervening = world.placeTower(TESLA_COIL, 3, 0);
        assert world.sellTower(bolt) == 60;
        assert world.sellTower(intervening) == 80;
        world.update(6);
        world.startNextWave();
        world.update(10);
        assert world.getStats().getEligibleGold() == (mixed ? 160 : 200);
    }

    private static void brittleSale() throws Exception {
        World world = BattleRevisionChecks.board(List.of(), FULL_REFUND);
        world.getPlayer().earn(500);
        Tower old = BattleRevisionChecks.max(world, CHILL_BEACON, 2, 4);
        world.masterTower(old, towerdefense.climb.tower.Mastery.BRITTLE);
        world.startNextWave();
        int before = world.getPlayer().getGold();
        int paid = CHILL_BEACON.getCost() + CHILL_BEACON.stats().upgrade(1)
                + CHILL_BEACON.stats().upgrade(2) + towerdefense.climb.tower.Mastery.BRITTLE.getCost();
        int refund = paid * 7 / 10;
        assert old.getSellValue() == refund && world.sellTower(old) == refund;
        Tower rebuilt = BattleRevisionChecks.max(world, CHILL_BEACON, 3, 4);
        world.masterTower(rebuilt, towerdefense.climb.tower.Mastery.BRITTLE);
        assert world.getPlayer().getGold() == before - paid + refund;
    }

    private static void finalLeak() throws Exception {
        SpawnGroup finalBoss = new SpawnGroup(4, Form.ELDER_TREANT, 1, 0, 0, 3, false);
        World world = World.climb(field().getMap(), List.of(finalBoss), FULL_REFUND,
                3, 20, false, List.of(BALLISTA, WAR_BANNER));
        Tower banner = world.placeTower(WAR_BANNER, 0, 0);
        for (int wave = 1; wave <= 3; wave++) {
            world.startNextWave();
            world.update(GameConfig.STEP);
        }
        world.update(6);
        world.startNextWave();
        world.getPlayer().spend(world.getPlayer().getGold() - 120);
        assert world.sellTower(banner) == 63;
        world.placeTower(BALLISTA, 0, 0);
        world.update(32);
        assert world.getState() == GameState.GAME_OVER;
        assert world.getStats().getEscaped() == 1 && !world.getStats().wasBossKilled();
        assert world.getPlayer().getLives() == 0;
        System.out.println("C63 PASS");
    }

    private static void summit() throws Exception {
        GameMap map = MapLoader.loadClimb(new File("data/maps/climb/spire_gate.txt"));
        List<SpawnGroup> groups = WaveGenerator.generate(10, 6, Act.SUMMIT, 1, false, new Random(0));
        World world = World.climb(map, groups, Modifier.NONE, 10, 20, false,
                List.of(BALLISTA, TESLA_COIL, CHILL_BEACON, BOMBARD, VENOM_SPIRE, WAR_BANNER));
        GameMap active = world.getMap();
        assert active.cols() == 30 && active.rows() == 18 && active.phaseWave() == 4;
        // The outer west entrance has a build site that becomes citadel wall.
        Tower survivor = world.placeTower(BALLISTA, 4, 9);
        var opening = active.getLanes();
        for (int wave = 1; wave <= 6; wave++) {
            world.startNextWave();
            while (world.getState() == GameState.WAVE) {
                assert (active.getLanes() == opening) == (wave <= 3);
                world.update(GameConfig.STEP);
                for (Enemy enemy : List.copyOf(world.getEnemies())) {
                    if (!enemy.isSummoned()) {
                        int lane = enemy.isBoss() || enemy instanceof towerdefense.climb.enemy.Envoy ? 0 : (wave - 1) % active.getLanes().size();
                        assert enemy.getRoute() == active.getLanes().get(lane);
                    }
                    if (wave < 6 || enemy.endsRunAtGate() || enemy instanceof towerdefense.climb.enemy.Envoy) world.damageEnemy(enemy, 10000);
                }
            }
            assert (active.getLanes() == opening) == (wave < 3);
            if (wave == 3) {
                assert world.getState() == GameState.BUILD && world.getEnemies().isEmpty();
                assert active.getLanes().stream().map(route -> (int) route.getLength()).toList().equals(List.of(36, 30, 18));
                assert world.getTowers().isEmpty() && !survivor.isAlive() && world.getPlayer().getLives() == 20;
                assert active.getTile(4, 9) == towerdefense.map.TileType.BLOCKED;
            }
            assert world.getStats().getWavesCleared() == wave;
        }
        assert world.getStats().wasBossKilled() && world.getState() == GameState.VICTORY;
        assert world.getEnemies().isEmpty() && world.isSpawningFinished();
        // Waves 2, 3, 5 and 6 earn the early-call bonus; wave 1 and the citadel's wave 4 open untimed, so they pay none.
        assert world.getStats().getEligibleGold() == towerdefense.climb.ClimbConfig.BASE_GOLD + 9 * towerdefense.climb.ClimbConfig.FLOOR_GOLD + 905 + 200 + 4 * 15 - BALLISTA.getCost() + 7 * 30;
        int score = world.getPlayer().getScore();
        int gold = world.getPlayer().getGold();
        world.update(30);
        assert world.getStats().getWavesCleared() == 6 && world.getPlayer().getScore() == score;
        assert world.getPlayer().getGold() == gold;
        SummitBattleChecks.run();
        System.out.println("C64 PASS");
    }

    private static void simultaneousGate() throws Exception {
        GameMap map = MapLoader.loadClimb(new File("data/maps/climb/spire_gate.txt"));
        map.switchPhase();
        SpawnGroup pending = new SpawnGroup(1, Form.IMP, 2, 1, 200, 10, false);
        for (boolean kill : List.of(false, true)) {
            Modifier secondWind = new Modifier() {
                /** Detects an ordinary lethal escape on a Warden terminal tick. */
                @Override public int rescueLives(int lives) { throw new AssertionError("gate priority"); }
            };
            World world = World.climb(map, List.of(pending), secondWind, 10, 1, false, List.of(BALLISTA));
            world.startNextWave();
            Enemy ordinary = target(world, map.getRoute(), map.getRoute().getLength() - .001, 1);
            Enemy boss = Form.SPIRE_WARDEN.spawn(map.getRoute(), 10, 6, 1, 1);
            world.addEnemy(boss);
            boss.finishStep((map.getRoute().getLength() - .001) / boss.getSpeed(), world);
            if (kill) {
                world.queueEnemy(Form.WRAITH.spawn(map.getRoute(), 10, 6, 1, 1));
                boss.getStatus().poison(1e6, 1, false, null);
            }
            world.update(GameConfig.STEP);
            assert world.getState() == (kill ? GameState.VICTORY : GameState.GAME_OVER);
            assert world.getPlayer().getLives() == (kill ? 1 : 0);
            assert world.getStats().getEscaped() == (kill ? 0 : 1);
            assert world.getStats().getWavesCleared() == (kill ? 1 : 0);
            if (kill) assert world.getEnemies().isEmpty() && !ordinary.isAlive();
        }
        System.out.println("C65 PASS");
    }
}
