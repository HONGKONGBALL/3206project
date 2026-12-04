/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Publishes both fixed and combat-measured mastery rankings for Spire Gate.
 */
package towerdefense.climb.sim;

import java.io.File;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import towerdefense.climb.ClimbConfig.Form;
import towerdefense.climb.tower.Mastery;
import towerdefense.entity.tower.TowerType;
import towerdefense.io.MapLoader;

final class ReferenceRankings {
    private ReferenceRankings() { }

    /** Writes both groups of measured column contributions and the prescribed fixture checks. */
    public static void main(String[] args) throws Exception {
        RoadFootprints road = new RoadFootprints(MapLoader.loadClimb(new File("data/maps/climb/spire_gate.txt")));
        // The Ballista east of the south stairway reproduces the 17-cell ranking footprint.
        int footprint = road.count(9 * road.cols + 16, -1, 0, TowerType.BALLISTA.stats().range(3));
        if (footprint != 17) throw new AssertionError("Unexpected Spire Gate footprint.");
        try (PrintWriter out = new PrintWriter(new File(args[0]), StandardCharsets.UTF_8)) {
            out.println("fixture\twave\tmastery\troadCount\timpGain\timpWeight\twardenGain\twardenWeight\tweightedGain\tgold\tgainPerGold\torder");
            for (boolean measured : new boolean[]{false,true}) {
                for (double bossWeight : new double[]{0,0.5}) {
                    double[] total = new double[2];
                    String[] rows = new String[2];
                    for (int i = 0; i < 2; i++) {
                        Mastery mastery = i == 0 ? Mastery.SIEGE_BOLT : Mastery.REPEATER;
                        double imp = measured ? delta(mastery, Form.IMP, footprint) : i == 0 ? 8 : 4;
                        double boss = measured ? delta(mastery, Form.SPIRE_WARDEN, footprint) : i == 0 ? 2 : 10;
                        total[i] = (1 - bossWeight) * imp + bossWeight * boss;
                        rows[i] = String.format(Locale.ROOT, "%s\t%s\t%s\t%d\t%s\t%s\t%s\t%s\t%s\t%d\t%s",
                                measured ? "generated" : "fixed", bossWeight == 0 ? "imp-only" : "summit-6",
                                mastery.name(), footprint, imp, 1 - bossWeight, boss, bossWeight, total[i],
                                mastery.getCost(), total[i] / mastery.getCost());
                    }
                    int winner = total[0] >= total[1] ? 0 : 1;
                    if (!measured && winner != (bossWeight == 0 ? 0 : 1)) throw new AssertionError("Fixed ranking.");
                    out.println(rows[winner] + "\t1" + (total[0] == total[1] ? " (mastery A tie-break)" : ""));
                    out.println(rows[1 - winner] + "\t2");
                }
            }
        }
    }

    private static double delta(Mastery mastery, Form form, int footprint) {
        double mastered = ReferenceValues.value(TowerType.BALLISTA, 3, mastery, false, form);
        double base = ReferenceValues.value(TowerType.BALLISTA, 3, null, false, form);
        return (mastered - base) * footprint;
    }
}
