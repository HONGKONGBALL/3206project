/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Plays and replays the four published Knight combat fixtures.
 */
package towerdefense.climb.sim;

import java.io.File;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;
import java.util.Random;
import towerdefense.climb.ClimbConfig.Act;
import towerdefense.climb.ClimbConfig.Form;
import towerdefense.climb.WaveGenerator;
import towerdefense.climb.enemy.ClimbEnemy;
import towerdefense.climb.run.*;
import towerdefense.core.*;
import towerdefense.entity.enemy.Enemy;
import towerdefense.io.MapLoader;
import towerdefense.map.GameMap;
import towerdefense.test.BattleLedger;

/** Four standalone policy traces with independent replay of the recorded inputs. */
public final class FixedMapChecks implements GameListener {
    private final ClimbRun run;
    private final World world;
    private final BattleLedger ledger;
    private int waveOneLeaks;
    private int shieldbearerKills;

    private static ClimbRun fixedRun(String mapName, int floor, long seed) throws Exception {
        GameMap map = MapLoader.loadClimb(new File("data/maps/climb/" + mapName + ".txt"));
        int[] patterns = floor == 1 ? new int[]{1,3,1,2} : new int[]{1,2,1,2,4};
        List<SpawnGroup> waves = WaveGenerator.generate(floor, patterns.length,
                floor == 1 ? Act.GREENWOOD : Act.FROSTPASS, 1, false, wave -> new Random(seed) {
                    private static final long serialVersionUID = 1L;

                    /** Supplies the prescribed pattern's rank in the eligible pattern pool. */
                    @Override public int nextInt(int bound) {
                        int next = patterns[wave - 1];
                        int previous = patterns[wave - 2];
                        int rank = next < previous ? next - 1 : next - 2;
                        if (rank < 0 || rank >= bound || next == previous) throw new AssertionError("Pattern rank.");
                        return rank;
                    }
                });
        return ClimbRun.standalone(Difficulty.KNIGHT, seed, floor, map, waves, List.of());
    }

    FixedMapChecks(ClimbRun run, PrintWriter out) {
        this.run = run;
        world = run.getWorld();
        ledger = new BattleLedger(world, out);
        world.addListener(this);
    }

    private void command(CommandAction action, String... args) {
        run.getCommands().enqueue(action, reason -> {
            if (!reason.isEmpty()) throw new IllegalStateException(reason);
            ledger.input(action.name() + " " + String.join(" ", args));
        }, args);
        run.getCommands().drain();
    }

    void play() {
        ShopPolicy policy = new ShopPolicy(true);
        int countdown = -1;
        int lastEscapes = 0;
        while (run.getStage() == RunStage.BATTLE) {
            if (world.getState() == GameState.BUILD && countdown != world.getCurrentWave()) {
                countdown = world.getCurrentWave();
                policy.countdown(world, run.getFloor(), this::command);
                int escapes = world.getStats().getEscaped();
                if (countdown == 0 || lastEscapes == escapes) command(CommandAction.CALL);
                lastEscapes = escapes;
            }
            world.update(GameConfig.STEP);
        }
    }

    void replay(List<CommandRecord> history) {
        int cursor = run.getCommands().getHistory().size();
        while (run.getStage() == RunStage.BATTLE) {
            while (cursor < history.size() && history.get(cursor).getTick() == run.getCommands().getTick()) {
                CommandRecord expected = history.get(cursor++);
                command(expected.getAction(), expected.getArguments().toArray(new String[0]));
                CommandRecord actual = run.getCommands().getHistory().get(cursor - 1);
                if (expected.getSequence() != actual.getSequence() || expected.getFloor() != actual.getFloor()
                        || expected.getWave() != actual.getWave() || !expected.getPhase().equals(actual.getPhase())) {
                    throw new AssertionError("Replay phase mismatch.");
                }
            }
            world.update(GameConfig.STEP);
        }
        if (cursor != history.size()) throw new AssertionError("Replay ended before final input.");
    }

    /** Counts defeated shield-bearing units in the specified wave. */
    @Override public void onEnemyKilled(Enemy e) {
        if (world.getCurrentWave() == 5 && ((ClimbEnemy)e).getForm() == Form.SHIELDBEARER) shieldbearerKills++;
    }
    /** Counts wave one escapes. */
    @Override public void onEnemyEscaped(Enemy e) { if (world.getCurrentWave() == 1) waveOneLeaks++; }
    /** Observes blasts through the battle ledger. */
    @Override public void onBlast(double x, double y) { }
    /** Observes clearance through the battle ledger. */
    @Override public void onWaveCleared(int wave) { }
    /** Observes the terminal event through the battle ledger. */
    @Override public void onGameEnded(boolean won) { }

    /** Publishes every ledger, replay outcome and map-specific acceptance measurement. */
    public static void main(String[] args) throws Exception {
        verify(new File(args[0]), false);
    }

    static void verify(File dir, boolean requirePass) throws Exception {
        if (!dir.isDirectory() && !dir.mkdirs()) throw new IllegalStateException("Cannot create output directory.");
        try (PrintWriter summary = writer(new File(dir, "fixed-maps.tsv"))) {
            summary.println("map\tseed\tfloor\tresult\twavesCleared\twave1Leaks\twave5ShieldbearerKills\tlives\tgold\tshards\tticks\treplay\tgate");
            int index = 0;
            for (String map : List.of("mill_stream", "old_crossroads", "frozen_lake", "twin_passes")) {
                int floor = index < 2 ? 1 : 5;
                long seed = index++ % 2;
                File original = new File(dir, map + ".tsv");
                File replay = new File(dir, map + "-replay.tsv");
                FixedMapChecks first;
                try (PrintWriter log = writer(original)) {
                    first = new FixedMapChecks(fixedRun(map, floor, seed), log);
                    first.play();
                }
                try (PrintWriter log = writer(replay)) {
                    FixedMapChecks second = new FixedMapChecks(fixedRun(map, floor, seed), log);
                    second.replay(first.run.getCommands().getHistory());
                }
                if (Files.mismatch(original.toPath(), replay.toPath()) != -1) throw new AssertionError(map + " replay differs");
                World world = first.world;
                boolean passed = world.getState() == GameState.VICTORY
                        && (floor == 1 ? first.waveOneLeaks == 0 : first.shieldbearerKills > 0);
                if (requirePass && !passed) throw new AssertionError("Fixed-map acceptance: " + map);
                summary.println(map + "\t" + seed + "\t" + floor + "\t" + world.getState()
                        + "\t" + world.getStats().getWavesCleared() + "\t" + first.waveOneLeaks + "\t" + first.shieldbearerKills
                        + "\t" + first.run.getLives() + "\t" + world.getPlayer().getGold() + "\t" + first.run.getShards()
                        + "\t" + first.run.getCommands().getTick() + "\tIDENTICAL\t" + (passed ? "PASS" : "FAIL"));
            }
        }
    }

    private static PrintWriter writer(File path) throws Exception {
        return new PrintWriter(path, StandardCharsets.UTF_8);
    }
}
