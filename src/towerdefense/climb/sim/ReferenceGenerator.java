/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Exports the full precision reference table and two encounter ledgers.
 */
package towerdefense.climb.sim;

import java.io.File;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import towerdefense.climb.ClimbConfig.Form;
import towerdefense.climb.tower.ClimbTower;

/** Regenerates the frozen numeric evidence from real fixed-tick combat. */
public final class ReferenceGenerator {
    private ReferenceGenerator() { }

    /** Writes the table, scoring ledger and embeddable Java source to the supplied directory. */
    public static void main(String[] args) throws Exception {
        if (!BuildIdentity.LABEL.equals("v2.8 baseline")) throw new IllegalArgumentException("Select the original baseline stat build.");
        File dir = new File(args[0]);
        if (!dir.isDirectory() && !dir.mkdirs()) throw new IllegalArgumentException("Cannot create output directory.");
        List<Form> columns = new ArrayList<>();
        for (boolean boss : new boolean[]{false, true}) {
            for (Form f : Form.values()) if (f != Form.BLOBLING && f != Form.ENVOY && f.isBoss() == boss) columns.add(f);
        }
        try (PrintWriter tsv = writer(dir, "reference.tsv");
             PrintWriter java = writer(dir, "FrozenTable.java");
             PrintWriter ledger = writer(dir, "reference-ledgers.tsv")) {
            writeHeader(java);
            tsv.print("tower\tlevel\tmastery\tstandard");
            for (Form column : columns) tsv.print("\t" + column);
            tsv.println();
            ledger.println("state\tcolumn\ttick\tspawnId\tform\tevent\tmaxHP\tmaxShield\tHP\tshield\tfraction\ttithe\tcredit\tcumulative\tfixtureLabel\tstatManifest");
            double[] baseline = new double[columns.size()];
            for (int i = 0; i < columns.size(); i++) {
                Form form = columns.get(i);
                baseline[i] = new ReferenceEncounter(null, form, observer(form, ledger)).simulate();
            }
            for (ReferenceState state : ReferenceState.all()) {
                for (int i = 0; i < columns.size(); i++) {
                    Form form = columns.get(i);
                    ReferenceEncounter encounter = new ReferenceEncounter(state, form, observer(form, ledger));
                    ClimbTower tower = encounter.candidate();
                    if (i == 0) {
                        String mastery = tower.getMastery() == null ? null : tower.getMastery().name();
                        tsv.print(tower.getType().name() + "\t" + tower.getLevel() + "\t"
                                + (mastery == null ? "-" : mastery) + "\t" + tower.isStandard());
                        java.print("        DATA.put(" + tower.getType().name() + ", " + tower.getLevel()
                                + ", " + mastery + ", " + tower.isStandard());
                    }
                    double value = encounter.simulate() - baseline[i];
                    tsv.print("\t" + value);
                    java.print(", " + value);
                }
                tsv.println();
                java.println(");");
            }
            java.println("    }\n}");
            SupportGenerator.generate(dir, columns, baseline);
            DefaultTargetChecks.write(dir);
            if (tsv.checkError() || java.checkError() || ledger.checkError()) throw new IllegalStateException("Output failed.");
        }
    }

    private static PrintWriter observer(Form form, PrintWriter ledger) {
        return form == Form.SHIELDBEARER || form == Form.SPIRE_WARDEN ? ledger : null;
    }

    private static PrintWriter writer(File dir, String name) throws Exception {
        return new PrintWriter(new File(dir, name), StandardCharsets.UTF_8);
    }

    private static void writeHeader(PrintWriter out) {
        out.println("/*\n * Name:        TODO\n * Student ID:  TODO\n * Section:     TODO\n * Date:        2026-12-03");
        out.println(" * Description: Frozen v2.8 reference rows from ReferenceGenerator.\n */");
        out.println("package towerdefense.climb.sim;\n\nimport static towerdefense.entity.tower.TowerType.*;");
        out.println("import static towerdefense.climb.tower.Mastery.*;\n\nfinal class FrozenTable {");
        out.println("    private static final ReferenceValues.Table DATA = new ReferenceValues.Table();\n\n    static ReferenceValues.Table rows() { return DATA; }\n\n    static {");
    }
}
