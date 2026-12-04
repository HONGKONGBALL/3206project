/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-04
 * Description: Verifies the outer wall, refund, escort seal and execution clock.
 */
package towerdefense.test;

import java.io.File;
import java.util.List;
import towerdefense.climb.ClimbConfig.Form;
import towerdefense.climb.enemy.Envoy;
import towerdefense.climb.enemy.SpireWarden;
import towerdefense.climb.tower.ClimbTower;
import towerdefense.climb.tower.ClimbWeapons;
import towerdefense.core.GameConfig;
import towerdefense.core.GameState;
import towerdefense.core.Modifier;
import towerdefense.core.SpawnGroup;
import towerdefense.core.World;
import towerdefense.entity.enemy.DamageKind;
import towerdefense.entity.enemy.Enemy;
import towerdefense.entity.tower.Tower;
import towerdefense.io.MapLoader;
import static towerdefense.entity.tower.TowerType.*;

/** Drives the special summit events through the battle's fixed steps. */
final class SummitEncounterChecks {
    private SummitEncounterChecks() { }

    static void run() throws Exception {
        var map = MapLoader.loadClimb(new File("data/maps/climb/spire_gate.txt"));
        var schedule = List.of(new SpawnGroup(3, Form.SPIRE_WARDEN, 1, 0, 0, 10, false),
                new SpawnGroup(6, Form.SPIRE_WARDEN, 1, 0, 0, 10, false),
                new SpawnGroup(6, Form.ENVOY, 7, 1, .5, 10, false));
        World world = World.climb(map, schedule, Modifier.NONE, 10, 20, false, List.of(BALLISTA, TESLA_COIL));
        world.useOffscreenPlayback();
        wall(world);
        escort(world);
    }

    private static void call(World world) {
        world.startNextWave();
        world.update(GameConfig.STEP);
    }

    private static void wall(World world) throws Exception {
        call(world);
        call(world);
        int before = world.getPlayer().getGold();
        // Adjacent plateau plots beside the west approach hold the rail and refund witness.
        Tower bow = BattleRevisionChecks.max(world, BALLISTA, 10, 9);
        Tower coil = BattleRevisionChecks.max(world, TESLA_COIL, 11, 9);
        ClimbTower rail = (ClimbTower) world.fuseTowers(bow, coil);
        world.placeTower(BALLISTA, 13, 9);
        int paid = before - world.getPlayer().getGold();
        assert paid == world.getTowerActions().getPaid(rail) + BALLISTA.getCost();
        call(world);
        var boss = (SpireWarden) world.getEnemies().getFirst();
        assert boss.sealed() && boss.getRoute() == world.getMap().getRoute();
        ClimbWeapons.fire(rail, boss, world);
        boss.getStatus().poison(10000, 3, false, rail);
        boss.freeze(1);
        double position = boss.getDistanceTravelled();
        world.update(.5);
        assert boss.getDistanceTravelled() == position;
        world.update(12);
        assert boss.getExactHp() == boss.getExactMaxHp() && world.getEnemies().size() == 1;
        int wallet = world.getPlayer().getGold();
        while (world.getState() == GameState.WAVE) world.update(GameConfig.STEP);
        assert world.getPlayer().getLives() == 20 && world.getStats().getWavesCleared() == 3;
        assert world.getEnemies().isEmpty() && world.getTowers().isEmpty();
        assert world.getPlayer().getGold() == wallet + paid + world.getLastWaveBonus();
    }

    private static void escort(World world) {
        call(world);
        call(world);
        call(world);
        var boss = (SpireWarden) world.getEnemies().getFirst();
        for (int member = 0; member < 7; member++) {
            for (int tick = 1; tick < (member == 0 ? 30 : 60); tick++) world.update(GameConfig.STEP);
            assert world.getEnemies().stream().noneMatch(e -> e instanceof Envoy && e.isAlive());
            assert boss.sealed() && boss.takeDamage(100000) == 0;
            world.update(GameConfig.STEP);
            var envoy = (Envoy) world.getEnemies().stream().filter(e -> e instanceof Envoy && e.isAlive()).findFirst().orElseThrow();
            assert envoy.getRoute() == boss.getRoute() && envoy.getHp() == 700;
            assert envoy.getSpeed() == .45 && envoy.getReward() == 30 && envoy.getLivesCost() == 2;
            if (member == 0) portcullis(world, envoy);
            world.damageEnemy(envoy, 10000);
            assert boss.sealed() == (member < 6);
        }
        world.damageEnemy(boss, boss.getExactMaxHp() * .9, DamageKind.BYPASS_ARMOR, null);
        assert boss.executing() && boss.getHp() == 220;
        double position = boss.getDistanceTravelled();
        for (int tick = 0; tick < 59; tick++) world.update(GameConfig.STEP);
        assert boss.isAlive() && boss.getDistanceTravelled() == position;
        world.update(GameConfig.STEP);
        assert world.getState() == GameState.VICTORY && world.getStats().wasBossKilled();
    }

    private static void portcullis(World world, Envoy envoy) {
        var route = world.getMap().getRoute();
        Enemy regular = Form.SHIELDBEARER.spawn(route, 10, 6, 1, 1);
        world.addEnemy(regular);
        // Seven tiles from the west breach puts both targets under the middle grate at (3,10).
        regular.finishStep(7 / regular.getSpeed(), world);
        envoy.finishStep(7 / envoy.getSpeed(), world);
        var trap = world.getMap().traps().getFirst();
        assert trap.cooldown() == 0;
        int gold = world.getPlayer().getGold(), score = world.getPlayer().getScore();
        trap.fire(world);
        assert !regular.isAlive() && regular.getKiller() == null && envoy.getHp() == 490;
        assert trap.cooldown() == 25 && world.getPlayer().getGold() == gold + regular.getReward();
        assert world.getPlayer().getScore() == score + regular.getScoreGold() * GameConfig.SCORE_PER_REWARD_GOLD;
    }
}
