/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Checks wave generation, relic effects and seeded run progression.
 */
package towerdefense.test;

import java.io.File;
import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import towerdefense.core.GameConfig;
import towerdefense.core.GameState;
import towerdefense.core.SpawnGroup;
import towerdefense.core.World;
import towerdefense.entity.enemy.EnemyType;
import towerdefense.entity.tower.TowerType;
import towerdefense.exception.GameException;
import towerdefense.io.MapLoader;
import towerdefense.map.GameMap;
import towerdefense.rogue.Curse;
import towerdefense.rogue.FloorOption;
import towerdefense.rogue.Relic;
import towerdefense.rogue.RelicCatalog;
import towerdefense.rogue.RunState;
import towerdefense.rogue.WaveGenerator;

/** Exercises the rules of Tower Climb with repeatable headless battles. */
public final class RogueSimulation {
    private static final List<String> MAPS = List.of("level1");
    private static final int STEP_LIMIT = (int) (30 * 60 / GameConfig.STEP);

    private RogueSimulation() {
    }

    /** Runs the six Tower Climb tests with Java assertions enabled. */
    public static void main(String[] args) throws IOException, GameException {
        boolean assertionsEnabled = false;
        assert assertionsEnabled = true;
        if (!assertionsEnabled) {
            System.err.println("Enable assertions with -ea to run RogueSimulation.");
            System.exit(1);
        }
        GameMap map = MapLoader.load(new File(GameConfig.LEVEL_FILE));
        testWaves();
        testRelics();
        testChoices();
        testClear(map);
        testLoss(map);
        testFinalFloor(map);
        System.out.println("ALL ROGUE TESTS PASSED");
    }

    private static void testWaves() {
        List<SpawnGroup> groups = WaveGenerator.generate(1, Curse.NONE, new Random(7));
        SpawnGroup first = groups.get(0);
        assert first.getWave() == 1 && groups.get(1).getWave() == 2;
        assert groups.get(groups.size() - 1).getWave() == 3;
        assert first.getType() == EnemyType.GRUNT && first.getCount() == 8;
        assert first.getInterval() == 0.6 && first.getStartDelay() == 0;
        List<SpawnGroup> repeat = WaveGenerator.generate(1, Curse.NONE, new Random(7));
        assert groups.size() == repeat.size();
        for (int i = 0; i < groups.size(); i++) {
            SpawnGroup a = groups.get(i);
            SpawnGroup b = repeat.get(i);
            assert a.getWave() == b.getWave() && a.getType() == b.getType() && a.getCount() == b.getCount();
            assert a.getInterval() == b.getInterval() && a.getStartDelay() == b.getStartDelay();
        }
        checkBoss(5, 4, 1);
        checkBoss(10, 5, 2);
        SpawnGroup horde = WaveGenerator.generate(1, Curse.HORDE, new Random(7)).get(0);
        assert horde.getType() == EnemyType.GRUNT && horde.getCount() == 11;
        System.out.println("R1 PASS");
    }

    private static void checkBoss(int floor, int waves, int count) {
        List<SpawnGroup> groups = WaveGenerator.generate(floor, Curse.NONE, new Random(7));
        assert groups.get(groups.size() - 1).getWave() == waves;
        SpawnGroup boss = groups.stream().filter(group -> group.getWave() == waves).findFirst().get();
        assert boss.getType() == EnemyType.BOSS && boss.getCount() == count;
        assert boss.getStartDelay() == 0 && boss.getInterval() == 6.0;
    }

    private static void testRelics() {
        List<Relic> relics = RelicCatalog.all();
        TowerType arrow = TowerType.ARROW;
        TowerType cannon = TowerType.CANNON;
        assert relics.get(0).towerDamage(arrow, 10) == 13;
        assert relics.get(0).towerDamage(cannon, 40) == 40;
        assert relics.get(2).towerRange(arrow, 3.0) == 3.5;
        assert Math.abs(relics.get(3).towerInterval(arrow, 0.4) - 0.32) < 1e-9;
        assert relics.get(3).towerInterval(cannon, 1.5) == 1.5;
        assert Math.abs(relics.get(6).slowFactor(0.7) - 0.56) < 1e-9;
        assert relics.get(7).blastRadius(1.25) == 1.75;
        assert relics.get(8).buildCost(arrow, 50) == 42;
        assert relics.get(9).upgradeCost(arrow, 40) == 30;
        assert relics.get(10).sellPercent(60) == 100;
        assert relics.get(11).killReward(5) == 6 && relics.get(11).killReward(15) == 19;
        assert relics.get(12).waveBonus(25, 150) == 40 && relics.get(12).waveBonus(25, 900) == 65;
        assert relics.get(13).startingGold(200) == 280;
        RunState run = new RunState(42, MAPS);
        relics.get(14).onAcquire(run);
        assert run.getLives() == 26;
        System.out.println("R2 PASS");
    }

    private static void testChoices() {
        RunState run = new RunState(42, MAPS);
        RunState repeat = new RunState(42, MAPS);
        assert run.getFloor() == 1 && run.getLives() == 20 && !run.isOver();
        List<FloorOption> doors = run.nextDoors();
        List<FloorOption> repeatDoors = repeat.nextDoors();
        assert doors.size() == 3 && repeatDoors.size() == 3;
        assert doors.get(0).getCurse() == Curse.NONE && doors.get(0).getBonusLives() == 0;
        assert run.startingGold(doors.get(0)) == 200;
        assert doors.get(1).getCurse() != doors.get(2).getCurse();
        for (int i = 0; i < doors.size(); i++) {
            FloorOption door = doors.get(i);
            assert door.getTitle().equals(repeatDoors.get(i).getTitle());
            assert door.getMapName().equals("level1");
            if (i > 0) {
                assert Curse.hard().contains(door.getCurse()) && door.getBonusLives() == 2;
            }
        }
        List<Relic> choices = run.relicChoices();
        List<Relic> repeatChoices = repeat.relicChoices();
        assert choices.size() == 3 && new HashSet<>(choices).size() == 3;
        checkTitles(choices, repeatChoices);
        Relic first = choices.get(0);
        run.addRelic(first);
        repeat.addRelic(repeatChoices.get(0));
        assert run.getRelics().contains(first);
        List<Relic> next = run.relicChoices();
        assert !next.contains(first);
        checkTitles(next, repeat.relicChoices());
        System.out.println("R3 PASS");
    }

    private static void checkTitles(List<Relic> first, List<Relic> second) {
        assert first.size() == second.size();
        for (int i = 0; i < first.size(); i++) {
            assert first.get(i).getTitle().equals(second.get(i).getTitle());
        }
    }

    private static void playFloor(World world) {
        for (int i = 0; i < STEP_LIMIT; i++) {
            if (world.getState() == GameState.VICTORY || world.getState() == GameState.GAME_OVER) {
                return;
            }
            if (world.getState() == GameState.BUILD) {
                world.startNextWave();
            }
            world.update(GameConfig.STEP);
        }
    }

    private static void testClear(GameMap map) throws GameException {
        RunState run = new RunState(42, MAPS);
        FloorOption door = run.nextDoors().get(0);
        World world = run.createWorld(door, map);
        world.placeTower(TowerType.ARROW, 6, 4);
        world.placeTower(TowerType.ARROW, 2, 3);
        world.placeTower(TowerType.ARROW, 5, 4);
        world.placeTower(TowerType.ARROW, 3, 3);
        assert world.getPlayer().getGold() == 0;
        playFloor(world);
        assert world.getState() == GameState.VICTORY;
        run.floorCleared(world, door);
        assert run.getFloor() == 2 && run.getFloorsCleared() == 1;
        assert run.getLives() == world.getPlayer().getLives();
        assert run.getScore() == world.getPlayer().getScore() + 500;
        System.out.println("R4 PASS (lives " + run.getLives() + ", score " + run.getScore() + ")");
    }

    private static void testLoss(GameMap map) {
        RunState run = new RunState(42, MAPS);
        World world = run.createWorld(run.nextDoors().get(0), map);
        playFloor(world);
        assert world.getState() == GameState.GAME_OVER;
        run.floorLost(world);
        assert run.isOver() && !run.isWon() && run.getLives() == 0;
        assert run.getScore() == world.getPlayer().getScore();
        System.out.println("R5 PASS");
    }

    private static void testFinalFloor(GameMap map) {
        RunState run = new RunState(42, MAPS);
        for (int floor = 1; floor <= GameConfig.ROGUE_FLOORS; floor++) {
            assert run.getFloor() == floor && !run.isOver();
            FloorOption door = run.nextDoors().get(0);
            run.floorCleared(run.createWorld(door, map), door);
        }
        assert run.isOver() && run.isWon() && run.getFloorsCleared() == 10;
        System.out.println("R6 PASS");
    }
}
