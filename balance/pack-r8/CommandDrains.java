package towerdefense.climb.sim;

import java.io.File;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import towerdefense.climb.ClimbConfig.Act;
import towerdefense.climb.WaveGenerator;
import towerdefense.climb.run.*;
import towerdefense.core.*;
import towerdefense.io.MapLoader;

/** Stages the specified countdowns and observes the unmodified Trial battle loop. */
public final class CommandDrains {
    private static Field field(Class<?> owner, String name) throws Exception {
        Field f = owner.getDeclaredField(name);
        f.setAccessible(true);
        return f;
    }

    public static void main(String[] args) throws Exception {
        if (!CommandDrains.class.desiredAssertionStatus()) throw new AssertionError("Use -ea");
        System.out.println("fixture\taction\targs\tcountdownElapsedTicks\trunTick\tsequence\tbeforeGold\tafterGold\tfixtureLabel\tstatManifest");
        check(false, false);
        check(true, true);
        check(true, false);
    }

    private static void check(boolean reserved, boolean ownBird) throws Exception {
        var map = MapLoader.loadClimb(new File("data/maps/climb/mill_stream.txt"));
        int floor = reserved ? 2 : 1;
        // With pattern 1 removed, index 1 selects pattern 3 for wave 2.
        var waves = WaveGenerator.generate(floor, 2, Act.GREENWOOD, 1, false, wave -> new Random(0) {
            @Override public int nextInt(int bound) { return 1; }
        });
        var run = ClimbRun.standalone(Difficulty.KNIGHT, 0, floor, map, waves, List.of(),
                ownBird ? List.of(Relic.EARLY_BIRD) : List.of());
        World world = run.getWorld();
        var trial = new Trial(true, Difficulty.KNIGHT, 0, reserved ? "EARLY_BIRD" : "", ownBird);
        field(Trial.class, "run").set(trial, run);
        if (reserved) {
            var probe = (TransactionProbe) field(Trial.class, "probe").get(trial);
            probe.enter(run, true);
        } else {
            world.startNextWave();
            while (world.getState() == GameState.WAVE) {
                world.update(GameConfig.STEP);
                for (var e : List.copyOf(world.getEnemies())) world.damageEnemy(e, 100000);
            }
            assert world.getStats().getEscaped() == 0 && world.getTowers().isEmpty();
            var shop = (ShopPolicy) field(Trial.class, "shop").get(trial);
            field(ShopPolicy.class, "currentFloor").setInt(shop, floor);
            field(ShopPolicy.class, "roads").set(shop, new RoadFootprints(map));
            field(ShopPolicy.class, "opening").setInt(shop, 1);
        }
        world.getPlayer().spend(world.getPlayer().getGold() - 60);
        long start = run.getCommands().getTick();
        List<CommandRecord> events = new ArrayList<>();
        List<Integer> wallets = new ArrayList<>();
        run.getCommands().observeReceipts((record, charge) -> {
            if (events.size() >= 2) return;
            events.add(record);
            int after = world.getPlayer().getGold();
            wallets.add(after);
            String name = reserved ? ownBird ? "early-bird-take" : "early-bird-hold" : "ordinary-wave-2";
            System.out.printf("%s\t%s\t%s\t%d\t%d\t%d\t%d\t%d\trelease candidate\t94baf19972675a98221d6588b98610635563b165df10d874643db1823ba6a123%n",
                    name, record.getAction(), String.join(" ",record.getArguments()), record.getTick()-start,
                    record.getTick(), record.getSequence(), after+charge, after);
        });
        var battle = Trial.class.getDeclaredMethod("battle", World.class);
        battle.setAccessible(true);
        battle.invoke(trial, world);
        assert events.size() == 2 && events.get(0).getAction() == CommandAction.BUILD;
        assert events.get(0).getArguments().equals(List.of("BALLISTA","14","3"));
        assert events.get(0).getTick() == start && wallets.get(0) == 0;
        assert events.get(1).getAction() == CommandAction.CALL;
        assert events.get(1).getTick()-start == (reserved ? 600 : 0);
        assert wallets.get(1) == (reserved ? ownBird ? 60 : 30 : 15);
    }
}
