/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Calibrates continuous support and measures the remaining effects of each aura carrier.
 */
package towerdefense.climb.sim;

import java.io.File;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;
import towerdefense.climb.ClimbConfig.Form;
import towerdefense.climb.tower.ClimbTower;
import towerdefense.core.Modifier;
import towerdefense.entity.tower.TowerType;

final class SupportGenerator {
    private SupportGenerator() { }

    private static Modifier pair(double speed, double exposure) {
        return new Modifier() {
            /** Substitutes the calibration aura's speed factor. */
            @Override public double slowFactor(double factor) { return speed; }
            /** Substitutes the calibration aura's vulnerability. */
            @Override public double vulnerability(double fraction) { return exposure; }
        };
    }

    static void generate(File dir, List<Form> columns, double[] baseline) throws Exception {
        try (PrintWriter tsv = new PrintWriter(new File(dir, "support.tsv"), StandardCharsets.UTF_8);
             PrintWriter out = new PrintWriter(new File(dir, "FrozenSupport.java"), StandardCharsets.UTF_8)) {
            tsv.print("kind\tstate");
            for (Form form : columns) tsv.print("\t" + form);
            tsv.println();
            out.println("/*\n * Name:        TODO\n * Student ID:  TODO\n * Section:     TODO\n * Date:        2026-12-03");
            out.println(" * Description: Frozen support calibrations and residual values from ReferenceGenerator.\n */");
            out.println("package towerdefense.climb.sim;\n\nimport static towerdefense.entity.tower.TowerType.*;");
            out.println("import static towerdefense.climb.tower.Mastery.*;\n\nfinal class FrozenSupport {");
            out.println("    static void load(ReferenceValues.Support pairs, ReferenceValues.Table others) {");
            double[][] pairs = {{1,0},{.75,.10},{.68,.15},{.60,.20},{.60,.40},{.55,.20},{.55,.40}};
            ReferenceState calibration = new ReferenceState(TowerType.CHILL_BEACON, 1, null, null);
            for (double[] levels : pairs) {
                tsv.print("pair\t" + levels[0] + "/" + levels[1]);
                out.print("        pairs.put(" + levels[0] + ", " + levels[1]);
                row(calibration, pair(levels[0],levels[1]), baseline, columns, out, tsv);
            }
            for (ReferenceState state : ReferenceState.all()) {
                ClimbTower t = new ReferenceEncounter(state, Form.GOBLIN, null).candidate();
                if (t.getType() != TowerType.CHILL_BEACON && t.getType() != TowerType.FROSTBITE_SPIRE) continue;
                String key = t.getType().name() + ", " + t.getLevel() + ", "
                        + (t.getMastery() == null ? null : t.getMastery().name()) + ", " + t.isStandard();
                tsv.print("other\t" + key);
                out.print("        others.put(" + key);
                row(state, pair(1,0), baseline, columns, out, tsv);
            }
            out.println("    }\n}");
            if (out.checkError() || tsv.checkError()) throw new IllegalStateException("Output failed.");
        }
    }

    private static void row(ReferenceState state, Modifier modifier, double[] baseline, List<Form> columns,
                            PrintWriter out, PrintWriter tsv) throws Exception {
        for (int i = 0; i < columns.size(); i++) {
            double value = new ReferenceEncounter(state, columns.get(i), null, modifier).simulate() - baseline[i];
            out.print(", " + value);
            tsv.print("\t" + value);
        }
        out.println(");");
        tsv.println();
    }
}
