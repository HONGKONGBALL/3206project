/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Checks settlement arithmetic and replays whole climbs through public actions.
 */
package towerdefense.test;

import java.awt.Point;
import java.util.List;
import java.util.Random;
import towerdefense.climb.ClimbConfig.Act;
import towerdefense.climb.ClimbConfig.Form;
import towerdefense.climb.WaveGenerator;
import towerdefense.climb.run.*;
import towerdefense.core.GameConfig;
import towerdefense.core.GameState;
import towerdefense.core.SpawnGroup;
import towerdefense.core.World;
import towerdefense.entity.enemy.Enemy;
import towerdefense.entity.tower.TowerType;
import towerdefense.map.PathRoute;

/** Worked run examples and end-to-end scripted players. */
final class RunChecks {
    private RunChecks() { }

    static void run() throws Exception {
        awards();
        scoreFixture();
        for (Difficulty difficulty : Difficulty.values()) ordinaryRun(difficulty);
        System.out.println("C82 PASS");
        summitSettlement();
        System.out.println("C83 PASS");
    }

    private static void awards() {
        FloorReward leak = new FloorReward(3, false, false, 0, Omen.CALM, 120, false, 1, Difficulty.KNIGHT);
        assert leak.getOrdinary() == 8 && leak.getSkipGain() == 5;
        FloorReward purse = new FloorReward(3, false, false, 0, Omen.CALM, 120, false, 1.3, Difficulty.WARLORD);
        assert purse.getOrdinary() == 13 && purse.getSkipGain() == 8;
        FloorReward summit = new FloorReward(10, true, true, 0, Omen.CALM, 200, true, 1.3, Difficulty.WARLORD);
        assert summit.getOrdinary() == 37 && summit.getSkipGain() == 0;
        FloorReward bonus = new FloorReward(6, true, true, 5, Omen.CHAMPIONS, 900, true, 1, Difficulty.KNIGHT);
        assert bonus.getOrdinary() == 7 + 3 + 6 + 2 + 3 + 5 + 5;
        System.out.println("C80 PASS");
    }

    private static void scoreFixture() {
        int[] gold = {229, 283, 374};
        int[] scores = {3290, 3830, 4740};
        int total = 100;
        for (int floor = 1; floor <= 3; floor++) {
            List<SpawnGroup> groups = WaveGenerator.generate(floor, 4, Act.GREENWOOD, 1, false, wave -> new Random(0) {
                /** Selects patterns 1, 3, 1, 2 after removing the previous pattern. */
                @Override
                public int nextInt(int bound) { return wave == 2 ? 1 : 0; }
            });
            int bounty = groups.stream().mapToInt(g -> ((Form) g.getType()).getGold() * g.getCount()).sum();
            assert bounty == gold[floor - 1];
            int battle = bounty * 10 + 100 * (1 + 2 + 3 + 4);
            assert battle == scores[floor - 1];
            total += battle;
        }
        assert total == 11960 && RunConfig.score(total, 3, 7, 0, Difficulty.KNIGHT) == 13600;
        assert RunConfig.score(0, 0, 0, 40, Difficulty.KNIGHT) == 2000;
        assert RunConfig.score(0, 0, 0, 20, Difficulty.KNIGHT) == 2000;
        System.out.println("C81 PASS");
    }

    private static void ordinaryRun(Difficulty difficulty) throws Exception {
        ClimbRun run = new ClimbRun(difficulty, 1);
        int ticks = 0;
        while (run.getStage() == RunStage.DOORS) {
            World world = run.enterDoor(0);
            while (run.getStage() == RunStage.BATTLE) {
                if (world.getState() == GameState.BUILD) {
                    buildBallistas(world);
                    world.startNextWave();
                }
                world.update(.25);
                assert world.getPlayer().getLives() >= 0 && run.getShards() >= 0;
                assert ++ticks < 150000;
            }
            rewards(run);
        }
        assert run.getStage() == RunStage.RESULT;
        int expected = run.getBattleScore() + 500 * run.getFloorsCleared() + 20 * run.getShards();
        if (run.isVictory()) expected += 100 * Math.min(run.getLives(), difficulty.getLives());
        assert run.getScore() == Math.round(expected * difficulty.getScoreFactor());
    }

    private static void buildBallistas(World world) throws Exception {
        while (world.getBuildCost(TowerType.BALLISTA) <= world.getPlayer().getGold()) {
            Point best = null;
            int coverage = -1;
            for (int row = 0; row < GameConfig.MAP_ROWS; row++) {
                for (int col = 0; col < GameConfig.MAP_COLS; col++) {
                    if (!world.canPlace(col, row)) continue;
                    int hits = 0;
                    for (PathRoute route : world.getMap().getLanes()) {
                        for (int i = 0; i < route.getTileCount(); i++) {
                            if (route.getTile(i).distance(col, row) <= 3.5) hits++;
                        }
                    }
                    if (hits > coverage) { best = new Point(col, row); coverage = hits; }
                }
            }
            if (best == null) return;
            world.placeTower(TowerType.BALLISTA, best.x, best.y);
        }
    }

    private static void rewards(ClimbRun run) {
        if (run.getStage() == RunStage.SPOILS) {
            if (run.getSpoils().isEmpty()) run.skipSpoils();
            else run.takeSpoils(0);
        }
        if (run.getStage() == RunStage.BLUEPRINT) run.takeBlueprint(0);
        if (run.getStage() == RunStage.CAMP) {
            if (run.getCamp().canBuy(0)) run.buy(0);
            run.leaveCamp();
        }
    }

    private static void summitSettlement() throws Exception {
        ClimbRun run = new ClimbRun(Difficulty.KNIGHT, 0);
        int waves = 0;
        while (run.getStage() == RunStage.DOORS) {
            int floor = run.getFloor();
            int wallet = run.getShards();
            World world = run.enterDoor(0);
            assert world.getPlayer().getGold() == towerdefense.climb.ClimbConfig.BASE_GOLD + towerdefense.climb.ClimbConfig.FLOOR_GOLD * (floor - 1);
            while (run.getStage() == RunStage.BATTLE) {
                if (world.getState() == GameState.BUILD) world.startNextWave();
                world.update(.1);
                for (Enemy enemy : List.copyOf(world.getEnemies())) {
                    if (enemy.isTargetable()) world.damageEnemy(enemy, 20000);
                }
            }
            assert run.getFloorsCleared() == floor && run.getShards() > wallet;
            waves += world.getStats().getWavesCleared();
            if (floor < 10) {
                int ordinary = run.getShards();
                int extra = run.getSkipGain();
                run.skipSpoils();
                assert run.getShards() == ordinary + extra;
                if (run.getStage() == RunStage.BLUEPRINT) run.takeBlueprint(0);
                run.leaveCamp();
            } else {
                assert world.getEnemies().isEmpty();
                int shards = run.getShards();
                world.update(1);
                assert run.getShards() == shards;
            }
        }
        assert run.isVictory() && run.getFloor() == 10 && run.getUnlocked().size() == 6;
        assert waves == 45 && run.getStage() == RunStage.RESULT;
    }
}
