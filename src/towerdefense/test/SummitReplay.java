/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Records and verifies a relic-free Knight summit through the shared command layer.
 */
package towerdefense.test;

import java.io.File;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import towerdefense.climb.ClimbConfig.Act;
import towerdefense.climb.WaveGenerator;
import towerdefense.climb.run.*;
import towerdefense.core.GameConfig;
import towerdefense.core.GameStats;
import towerdefense.core.World;
import towerdefense.core.GameState;
import towerdefense.entity.tower.TowerType;
import towerdefense.io.MapLoader;
import towerdefense.map.GameMap;
import static towerdefense.climb.run.CommandAction.*;

/** An input-by-input reproduction of the six-wave Spire Gate fixture. */
public final class SummitReplay {
    private final ClimbRun run;
    private final StringWriter transcript = new StringWriter();
    private final BattleLedger ledger;
    private final List<Order> plan = new ArrayList<>();
    private int spend, calls;
    private final int startGold;

    private static final class Order {
        private final CommandAction action;
        private final String[] args;

        private Order(CommandAction action, String... args) {
            this.action = action;
            this.args = args;
        }
    }

    private SummitReplay(GameMap map) {
        run = ClimbRun.standalone(Difficulty.KNIGHT,0,10,map,
                WaveGenerator.generate(10,6,Act.SUMMIT,1,false,new Random(0)),
                List.of(TowerType.BOMBARD,TowerType.VENOM_SPIRE,TowerType.WAR_BANNER));
        ledger = new BattleLedger(run.getWorld(),new PrintWriter(transcript));
        startGold = run.getWorld().getPlayer().getGold();
        ledger.input("Knight Calm seed=0 floor=10 blueprints=3 relics=0");
        mastered("BOMBARD","CLUSTER",8,4);
        for (int[] site : List.of(new int[]{14,4},new int[]{12,7})) {
            mastered("TESLA_COIL","OVERLOAD",site[0],site[1]);
            targetStrongest(site[0],site[1]);
        }
        mastered("BOMBARD","CLUSTER",14,7);
        mastered("TESLA_COIL","OVERLOAD",10,4);
        targetStrongest(10,4);
        fusion("TESLA_COIL",7,4,"VENOM_SPIRE",7,3);
    }

    private void level3(String type,int x,int y) {
        String col = String.valueOf(x), row = String.valueOf(y);
        plan.add(new Order(BUILD,type,col,row));
        plan.add(new Order(UPGRADE,col,row));
        plan.add(new Order(UPGRADE,col,row));
    }

    private void mastered(String type,String mastery,int x,int y) {
        level3(type,x,y);
        plan.add(new Order(MASTER,String.valueOf(x),String.valueOf(y),mastery));
    }

    private void fusion(String a,int ax,int ay,String b,int bx,int by) {
        level3(a,ax,ay);
        level3(b,bx,by);
        plan.add(new Order(FUSE,String.valueOf(ax),String.valueOf(ay),String.valueOf(bx),String.valueOf(by)));
    }

    private void targetStrongest(int x,int y) {
        Order cycle = new Order(TARGET,String.valueOf(x),String.valueOf(y));
        plan.add(cycle);
        plan.add(cycle);
    }

    private boolean input(Order order) {
        RunCommands commands = run.getCommands();
        int before = run.getWorld().getPlayer().getGold();
        boolean[] accepted = {false};
        commands.enqueue(order.action, message -> accepted[0] = message.isEmpty(), order.args);
        commands.drain();
        if (accepted[0]) {
            int change = run.getWorld().getPlayer().getGold() - before;
            if (order.action == CALL) calls += change;
            else spend -= change;
            List<CommandRecord> history = commands.getHistory();
            CommandRecord record = history.get(history.size()-1);
            ledger.input(stamp(record) + " walletDelta=" + change);
        }
        return accepted[0];
    }

    private static String stamp(CommandRecord record) {
        return record.getTick() + ":" + record.getSequence() + " floor=" + record.getFloor()
                + " wave=" + record.getWave() + " phase=" + record.getPhase() + " "
                + record.getAction() + " " + String.join(" ",record.getArguments());
    }

    private void play() {
        int next = 0, lastWallet = -1;
        while (run.getStage() == RunStage.BATTLE) {
            World board = run.getWorld();
            if (board.getState() == GameState.BUILD || board.getPlayer().getGold() != lastWallet) {
                while (next < plan.size() && input(plan.get(next))) next++;
                lastWallet = board.getPlayer().getGold();
            }
            if (board.getState() == GameState.BUILD && !input(new Order(CALL))) throw new AssertionError("Call");
            board.update(GameConfig.STEP);
        }
        settlement();
    }

    private void replay(List<CommandRecord> inputs, long lastTick) {
        int i = run.getCommands().getHistory().size();
        while (run.getCommands().getTick() < lastTick) {
            while (i < inputs.size() && inputs.get(i).getTick() == run.getCommands().getTick()) {
                CommandRecord expected = inputs.get(i++);
                if (!input(new Order(expected.getAction(),expected.getArguments().toArray(String[]::new))))
                    throw new AssertionError("Replay rejected " + stamp(expected));
                List<CommandRecord> actual = run.getCommands().getHistory();
                if (!stamp(actual.get(actual.size()-1)).equals(stamp(expected))) throw new AssertionError(stamp(expected));
            }
            if (run.getStage() != RunStage.BATTLE) throw new AssertionError("Early result");
            run.getWorld().update(GameConfig.STEP);
        }
        if (i != inputs.size()) throw new AssertionError("Unconsumed commands");
        settlement();
    }

    private void settlement() {
        World world = run.getWorld();
        GameStats stats = world.getStats();
        ledger.input("settlement waves=" + stats.getWavesCleared() + " floors=" + run.getFloorsCleared()
                + " kills=" + stats.getKills() + " escapes=" + stats.getEscaped()
                + " start=" + startGold + " calls=" + calls + " spend=" + spend
                + " killGold=" + ledger.killIncome() + " waveGold=" + ledger.waveIncome()
                + " eligible=" + stats.getEligibleGold() + " shards=" + run.getShards() + " score=" + run.getScore());
        // Every positive gold change in this fixture is a call, a paid kill, or a wave award.
        int cash = startGold + calls - spend + ledger.killIncome() + ledger.waveIncome();
        if (cash != world.getPlayer().getGold()) throw new AssertionError("Unbalanced cash " + cash);
    }

    /** Runs the winning script and checks the accepted input replay and complete event stream. */
    public static void verify(Path directory) throws Exception {
        GameMap map = MapLoader.loadClimb(new File("data/maps/climb/spire_gate.txt"));
        SummitReplay first = new SummitReplay(map), copy = new SummitReplay(map);
        first.play();
        copy.replay(first.run.getCommands().getHistory(),first.run.getCommands().getTick());
        String log = first.transcript.toString();
        if (!log.equals(copy.transcript.toString())) throw new AssertionError("Summit replay differs");
        if (!first.run.isVictory() || first.run.getFloorsCleared()!=1 || first.run.getWorld().getStats().getWavesCleared()!=6
                || !first.run.getWorld().getStats().wasBossKilled() || !first.ledger.wardenDiedOnMainRoute())
            throw new AssertionError("Summit " + first.run.getWorld().getState() + ", waves="
                    + first.run.getWorld().getStats().getWavesCleared());
        if (directory != null) {
            Files.createDirectories(directory);
            try (SummitEvidence evidence = new SummitEvidence(directory)) {
                evidence.save("summit-standalone",log);
                WardenPlacementChecks.publish(map,evidence);
            }
        }
        System.out.println("C103 PASS");
    }

    /** Writes the standalone and isolated route ledgers to the supplied output directory. */
    public static void main(String[] args) throws Exception { verify(Path.of(args[0])); }
}
