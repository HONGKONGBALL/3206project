/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Forks the seed-zero first-floor offer and verifies its two shard sources.
 */
package towerdefense.climb.sim;

import java.io.File;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import towerdefense.climb.run.*;
import towerdefense.core.World;
import towerdefense.core.GameStats;

/** Branches the first seed-zero offer using independent copies of the same seeded run. */
public final class ChampionDoorCheck {
    private ChampionDoorCheck() { }

    /** Writes full battle and settlement records for both choices and checks the four-kill cap. */
    public static void main(String[] args) throws Exception {
        verify(new File(args[0]), false);
    }

    static void verify(File dir, boolean requireClear) throws Exception {
        if (!dir.isDirectory() && !dir.mkdirs()) throw new IllegalStateException("Cannot create output directory.");
        try (PrintWriter out = writer(new File(dir, "champions-summary.tsv"))) {
            out.println("seed\tslot\tmap\tomen\twavesCleared\tchampionKills\tlives\toutcome\tbase\tclean\teligibleGold\tsavings\tomenBonus\tchampionBonus\tshardsPosted\treplay");
            for (Omen omen : new Omen[]{Omen.CHAMPIONS, Omen.CALM}) branch(dir, omen, out, requireClear);
            FloorReward four = new FloorReward(1, false, false, 4, Omen.CHAMPIONS, 0, false, 1, Difficulty.KNIGHT);
            FloorReward zero = new FloorReward(1, false, false, 0, Omen.CHAMPIONS, 0, false, 1, Difficulty.KNIGHT);
            if (four.getOrdinary() - zero.getOrdinary() != 3) throw new AssertionError("Champion cap.");
            out.println("0\tfixture\tsettlement\tCHAMPIONS\t4\t4\t-\tCLEAR\t4\t0\t0\t0\t2\t3\t" + four.getOrdinary() + "\tCAP_CHECK");
        }
    }

    private static void branch(File dir, Omen omen, PrintWriter out, boolean requireClear) throws Exception {
        ClimbRun first = ClimbRun.simulation(Difficulty.KNIGHT, 0);
        int slot = 0;
        while (first.getDoors().get(slot).getOmen() != omen) slot++;
        Door door = first.getDoors().get(slot);
        String map = door.getMapName();
        World world = first.enterDoor(slot);
        File original = new File(dir, omen.name() + ".tsv");
        File copy = new File(dir, omen.name() + "-replay.tsv");
        try (PrintWriter log = writer(original)) {
            new FixedMapChecks(first, log).play();
        }
        ClimbRun replay = ClimbRun.simulation(Difficulty.KNIGHT, 0);
        replay.enterDoor(slot);
        try (PrintWriter log = writer(copy)) {
            new FixedMapChecks(replay, log).replay(first.getCommands().getHistory());
        }
        if (Files.mismatch(original.toPath(), copy.toPath()) != -1) throw new AssertionError("Door replay differs.");
        GameStats stats = world.getStats();
        boolean clear = first.getFloorsCleared() == 1;
        if (requireClear && (!clear || !map.equals("Mill Stream"))) throw new AssertionError("Seed-zero doors must clear Mill Stream.");
        int base = clear ? 4 : 0;
        int clean = clear && stats.getEscaped() == 0 ? 3 : 0;
        int savings = clear ? Math.min(5, stats.getEligibleGold() / 40) : 0;
        int doorGold = clear ? omen.getBonus() : 0;
        int bounty = clear && omen == Omen.CHAMPIONS ? Math.min(3, stats.getChampionKills()) : 0;
        if (base + clean + savings + doorGold + bounty != first.getShards()) throw new AssertionError("Shard reconciliation.");
        out.println("0\t" + (slot + 1) + "\t" + map + "\t" + omen.name() + "\t" + stats.getWavesCleared()
                + "\t" + stats.getChampionKills() + "\t" + first.getLives() + "\t" + (clear ? "CLEAR" : "LOSS")
                + "\t" + base + "\t" + clean + "\t" + stats.getEligibleGold() + "\t" + savings + "\t" + doorGold
                + "\t" + bounty + "\t" + first.getShards() + "\tIDENTICAL");
    }

    private static PrintWriter writer(File file) throws Exception {
        return new PrintWriter(file, StandardCharsets.UTF_8);
    }
}
