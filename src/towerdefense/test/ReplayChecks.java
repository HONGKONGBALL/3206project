/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Replays fixed-step battle inputs across purchases, pauses and floor transitions.
 */
package towerdefense.test;

import static towerdefense.climb.run.CommandAction.*;
import java.awt.Point;
import java.io.File;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import towerdefense.climb.run.ClimbRun;
import towerdefense.climb.run.CommandAction;
import towerdefense.climb.run.CommandRecord;
import towerdefense.climb.run.Difficulty;
import towerdefense.climb.run.Omen;
import towerdefense.climb.run.RunCommands;
import towerdefense.climb.run.RunStage;
import towerdefense.climb.tower.ClimbTower;
import towerdefense.core.GameConfig;
import towerdefense.core.GameLoop;
import towerdefense.core.GameState;
import towerdefense.core.World;
import towerdefense.entity.enemy.Enemy;
import towerdefense.entity.tower.TowerType;
import towerdefense.map.PathRoute;

/** Compares the production battle clock with keyboard-order headless replay. */
final class ReplayChecks {
    private ReplayChecks() { }

    /** Publishes each loop's verified 2× input and combat ledger for the checkpoint. */
    public static void main(String[] args) throws Exception {
        Path directory = Path.of(args[0]);
        Files.createDirectories(directory);
        long seed = millSeed();
        for (int col : List.of(0, 8)) for (boolean buildFirst : List.of(false, true)) {
            List<String> baseline = playOrder(seed, buildFirst, false, col);
            List<String> loop = playOrder(seed, buildFirst, true, col);
            if (!baseline.equals(loop)) throw new AssertionError("Replay ledgers differ.");
            String order = (col == 8 ? "delayed-" : "") + (buildFirst ? "build-then-call" : "call-then-build");
            Files.write(directory.resolve(order + "-headless.tsv"), baseline);
            Files.write(directory.resolve(order + "-game-loop.tsv"), loop);
        }
    }

    static void run() throws Exception {
        long seed = millSeed();
        for (int col : List.of(0, 8)) for (boolean countdownBuild : List.of(false, true)) {
            List<String> headless = playOrder(seed, countdownBuild, false, col);
            List<String> loop = playOrder(seed, countdownBuild, true, col);
            assert headless.equals(loop);
        }
        signedSeed();
        heldClock(seed);
        floorTransition(seed);
        System.out.println("C93 PASS");
    }

    private static void signedSeed() throws Exception {
        towerdefense.climb.run.ClimbLaunch launch = new towerdefense.climb.run.ClimbLaunch(new String[]{"--climb-seed", "-1"});
        ClimbRun ui = towerdefense.ui.JourneyScreens.seededLaunch(launch, Difficulty.KNIGHT);
        ClimbRun batch = ClimbRun.simulation(Difficulty.KNIGHT, launch.seed().orElseThrow());
        List<String> transcripts = new ArrayList<>();
        for (ClimbRun run : List.of(ui, batch)) {
            World board = run.enterDoor(0);
            StringWriter text = new StringWriter();
            BattleLedger ledger = new BattleLedger(board, new PrintWriter(text));
            ledger.input("seed=" + run.getSeed());
            queue(run, CALL);
            GameLoop loop = new GameLoop(board, () -> { }, run.getCommands());
            for (int tick = 0; tick < 60; tick++) {
                if (run == ui) loop.stepWorld(); else board.update(GameConfig.STEP);
            }
            transcripts.add(text.toString());
            assert run.getSeed() == -1;
            assert run.getCommands().getHistory().getFirst().getArguments().equals(List.of("KNIGHT", "-1"));
            assert RunCommands.replay(new File("."), 222, run.getCommands().getHistory(), 60).getSeed() == -1;
        }
        assert transcripts.getFirst().equals(transcripts.getLast());
        assert ui.getWorld().getPlayer().getGold() == batch.getWorld().getPlayer().getGold();
        assert ui.getWorld().getEnemies().getFirst().getDistanceTravelled()
                == batch.getWorld().getEnemies().getFirst().getDistanceTravelled();
        for (ClimbRun run : List.of(ui, batch)) {
            World board = run.getWorld();
            synchronized (board) {
                while (run.getStage() == RunStage.BATTLE) board.update(GameConfig.STEP);
            }
            assert run.getStage() == RunStage.RESULT && run.getSeed() == -1;
        }
    }

    private static long millSeed() throws Exception {
        long seed = 0;
        while (true) {
            ClimbRun run = new ClimbRun(Difficulty.KNIGHT, seed);
            if (run.getDoors().getFirst().getMapName().equals("Mill Stream") && run.getDoors().getFirst().getOmen() == Omen.CALM
                    && run.enterDoor(0).getWaveGroups(1).getFirst().getType() == towerdefense.climb.ClimbConfig.Form.GOBLIN) break;
            seed++;
        }
        return seed;
    }

    private static List<String> playOrder(long seed, boolean countdown, boolean loopPath, int col) throws Exception {
        ClimbRun run = new ClimbRun(Difficulty.KNIGHT, seed);
        assert run.getDoors().get(0).getOmen() == Omen.CALM;
        World world = run.enterDoor(0);
        RunCommands commands = run.getCommands();
        GameLoop loop = new GameLoop(world, () -> { }, commands);
        List<String> events = new ArrayList<>();
        events.add("kind\ttick\tdetail" + SummitEvidence.ID_HEADER);
        commands.observeReceipts((item, charge) -> events.add("transaction\t" + item.getTick() + "\t"
                + item.getAction() + " walletDelta=" + (-charge) + " gold=" + world.getPlayer().getGold() + SummitEvidence.ID));
        StringWriter combat = new StringWriter();
        new BattleLedger(world,new PrintWriter(combat));
        queue(run, SPEED);
        if (countdown) queue(run, BUILD, "BALLISTA", Integer.toString(col), "2");
        queue(run, CALL);
        if (!countdown) queue(run, BUILD, "BALLISTA", Integer.toString(col), "2");
        int firstShot = col == 0 ? (countdown ? 0 : 66) : (int) Math.ceil(60 * (8 - Math.sqrt(3.5 * 3.5 - 1)) / 1.6);
        for (int tick = 0; tick <= Math.max(firstShot, 66); tick++) {
            if (loopPath) loop.stepWorld();
            else world.update(GameConfig.STEP);
            ClimbTower gun = (ClimbTower) world.getTowerAt(col, 2);
            assert world.getPlayer().getGold() == towerdefense.climb.ClimbConfig.BASE_GOLD + 30 - 60;
            assert loop.getSpeedMultiplier() == 2 && commands.getTick() == tick + 1;
            if (tick == 0) assert gun.getCooldownTicks() == (col == 8 && countdown ? 0 : 65);
            if (tick < firstShot) assert world.getProjectiles().isEmpty();
            if (tick == firstShot) assert world.getProjectiles().size() == 1 : "First shot " + tick;
            events.add("step\t" + tick + "\t" + snapshot(world, col) + SummitEvidence.ID);
        }
        for (String row : combat.toString().split("\\R")) {
            String[] cells = row.split("\t");
            if (cells[2].equals("shot")) events.add("shot\t" + cells[0] + "\t" + cells[3] + SummitEvidence.ID);
        }
        List<CommandRecord> history = commands.getHistory();
        for (CommandRecord item : history) {
            events.add("input\t" + item.getTick() + "\tsequence=" + item.getSequence() + " floor=" + item.getFloor()
                    + " wave=" + item.getWave() + " phase=" + item.getPhase() + " " + item.getAction()
                    + " " + item.getArguments() + SummitEvidence.ID);
        }
        assert history.size() == 5;
        CommandRecord build = history.get(countdown ? 3 : 4);
        CommandRecord call = history.get(countdown ? 4 : 3);
        check(build, BUILD, 0, countdown ? 3 : 4, 1, countdown ? 0 : 1, countdown ? "COUNTDOWN" : "COMBAT");
        check(call, CALL, 0, countdown ? 4 : 3, 1, 0, "COUNTDOWN");
        assert build.getArguments().equals(List.of("BALLISTA", Integer.toString(col), "2"));
        ClimbRun copy = RunCommands.replay(new File("."), seed, history, commands.getTick());
        assert snapshot(copy.getWorld(), col).equals(snapshot(world, col));
        return events;
    }

    private static String snapshot(World world, int col) {
        StringBuilder state = new StringBuilder();
        state.append(world.getState()).append(' ').append(world.getPlayer().getGold()).append(' ')
                .append(((ClimbTower) world.getTowerAt(col, 2)).getCooldownTicks()).append(' ')
                .append(world.getProjectiles().size());
        for (Enemy enemy : world.getEnemies()) {
            state.append(' ').append(enemy.getSpawnId()).append('/').append(enemy.getExactHp())
                    .append('/').append(enemy.getDistanceTravelled());
        }
        return state.toString();
    }

    private static void heldClock(long seed) throws Exception {
        ClimbRun run = new ClimbRun(Difficulty.KNIGHT, seed);
        World world = run.enterDoor(0);
        RunCommands commands = run.getCommands();
        queue(run, SPEED);
        commands.enqueue(CALL, message -> {
            assert message.isEmpty();
            queue(run, PAUSE);
        });
        world.update(2 * GameConfig.STEP);
        assert commands.getTick() == 1 && world.getState() == GameState.PAUSED;
        world.update(1);
        assert commands.getTick() == 1;
        queue(run, MUSIC);
        queue(run, PAUSE);
        world.update(GameConfig.STEP);
        assert commands.getTick() == 2 && world.getState() == GameState.WAVE;
        List<CommandRecord> log = commands.getHistory();
        check(log.get(4), PAUSE, 1, 0, 1, 1, "COMBAT");
        check(log.get(5), MUSIC, 1, 1, 1, 1, "PAUSED");
        check(log.get(6), PAUSE, 1, 2, 1, 1, "PAUSED");
        ClimbRun replay = RunCommands.replay(new File("."), seed, log, commands.getTick());
        assert replay.getCommands().isMusicToggled() && replay.getCommands().getSpeedMultiplier() == 2;
        assert replay.getWorld().getEnemies().get(0).getDistanceTravelled()
                == world.getEnemies().get(0).getDistanceTravelled();
    }

    private static void floorTransition(long seed) throws Exception {
        ClimbRun run = new ClimbRun(Difficulty.KNIGHT, seed);
        while (run.getStage() == RunStage.DOORS) {
            World world = run.enterDoor(0);
            while (run.getStage() == RunStage.BATTLE) {
                if (world.getState() == GameState.BUILD) {
                    if (run.getFloor() == 1) buyOpening(run, world);
                    queue(run, CALL);
                }
                world.update(GameConfig.STEP);
            }
            if (run.getStage() == RunStage.SPOILS) {
                run.skipSpoils();
                run.mend();
                run.leaveCamp();
            }
        }
        assert run.getStage() == RunStage.RESULT && run.getFloorsCleared() == 1;
        ClimbRun copy = RunCommands.replay(new File("."), seed, run.getCommands().getHistory(), run.getCommands().getTick());
        assert copy.getStage() == RunStage.RESULT && copy.getFloor() == run.getFloor();
        assert copy.getLives() == run.getLives() && copy.getBattleScore() == run.getBattleScore();
        assert copy.getShards() == run.getShards() && copy.getScore() == run.getScore();
    }

    private static void buyOpening(ClimbRun run, World world) {
        List<Point> sites = new ArrayList<>();
        PathRoute lane = world.getMap().getRoute();
        for (int row = 0; row < GameConfig.MAP_ROWS; row++)
            for (int col = 0; col < GameConfig.MAP_COLS; col++)
                if (world.canPlace(col, row)) sites.add(new Point(col, row));
        sites.sort((a, b) -> Integer.compare(coverage(lane, b), coverage(lane, a)));
        int count = Math.min(sites.size(), world.getPlayer().getGold() / TowerType.BALLISTA.getCost());
        for (Point point : sites.subList(0, count)) {
            queue(run, BUILD, "BALLISTA", Integer.toString(point.x), Integer.toString(point.y));
        }
    }

    private static int coverage(PathRoute path, Point site) {
        int covered = 0;
        for (int i = 0; i < path.getTileCount(); i++) {
            if (site.distance(path.getTile(i)) <= TowerType.BALLISTA.getRange()) covered++;
        }
        return covered;
    }

    private static void queue(ClimbRun run, CommandAction action, String... args) {
        run.getCommands().enqueue(action, problem -> { assert problem.isEmpty() : problem; }, args);
    }

    private static void check(CommandRecord event, CommandAction action, int tick, int sequence,
                              int floor, int wave, String phase) {
        assert event.getAction() == action && event.getTick() == tick && event.getSequence() == sequence;
        assert event.getFloor() == floor && event.getWave() == wave && event.getPhase().equals(phase);
    }
}
