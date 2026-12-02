package towerdefense.climb.sim;

import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import towerdefense.climb.ClimbConfig.Form;
import towerdefense.climb.tower.Mastery;
import towerdefense.entity.tower.TowerType;

/** Reuses the published reference lane with the numerical build actually on the classpath. */
public final class MasteryEncounters {
    public static void main(String[] args) throws Exception {
        Path out = Path.of(args[0]);
        Files.createDirectories(out);
        try (PrintWriter events = new PrintWriter(Files.newBufferedWriter(out.resolve("role-events.tsv")));
             PrintWriter scores = new PrintWriter(Files.newBufferedWriter(out.resolve("role-scores.tsv")))) {
            events.println("state\tcolumn\ttick\tspawnId\tform\tevent\tmaxHP\tmaxShield\tHP\tshield\tfraction\ttithe\tcredit\tcumulative\tfixtureLabel\tstatManifest");
            scores.println("form\tmastery\tcompanionScore\tboardScore\tmarginalScore\tstatManifest");
            for (Form form : List.of(Form.DIRE_WOLF, Form.IMP, Form.RAIDER, Form.SHIELDBEARER,
                    Form.SNOW_STALKER, Form.ELDER_TREANT, Form.SPIRE_WARDEN)) {
                double companion = new ReferenceEncounter(null, form, events).simulate();
                for (Mastery m : List.of(Mastery.SIEGE_BOLT, Mastery.REPEATER, Mastery.NAPALM, Mastery.CLUSTER,
                        Mastery.DEEP_FREEZE, Mastery.BRITTLE)) {
                    TowerType tower = m.getType();
                    double score = new ReferenceEncounter(new ReferenceState(tower, 3, m, null), form, events).simulate();
                    scores.println(form + "\t" + m + "\t" + companion + "\t" + score + "\t" + (score-companion)
                            + "\t" + BuildIdentity.MANIFEST);
                }
            }
        }
    }
}
