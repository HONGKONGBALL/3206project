/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Looks up the frozen marginal value of a tower in each reference encounter.
 */
package towerdefense.climb.sim;

import towerdefense.climb.ClimbConfig.Form;
import towerdefense.climb.tower.Mastery;
import towerdefense.entity.tower.TowerType;

/** Full-precision reference values for the repeatable players. */
public final class ReferenceValues {
    private ReferenceValues() { }

    static final class Table {
        private final double[][][][][] rows = new double[TowerType.values().length][4][2][Mastery.values().length + 1][];

        void put(TowerType type, int level, Mastery mastery, boolean standard, double... columns) {
            double[] indexed = new double[Form.values().length];
            int i = 0;
            for (boolean boss : new boolean[]{false, true}) {
                for (Form form : Form.values()) {
                    if (form != Form.BLOBLING && form != Form.ENVOY && form.isBoss() == boss) indexed[form.ordinal()] = columns[i++];
                }
            }
            if (i != columns.length) throw new IllegalArgumentException("Invalid reference row.");
            rows[type.ordinal()][level][standard ? 1 : 0][mastery == null ? 0 : mastery.ordinal() + 1] = indexed;
        }
    }

    private static final Table OTHERS = new Table();
    private static final Support PAIRS = new Support();
    static { FrozenSupport.load(PAIRS, OTHERS); }

    static final class Support {
        private final double[][][] rows = new double[101][41][];

        void put(double speed, double exposure, double... columns) {
            Table data = new Table();
            data.put(TowerType.CHILL_BEACON, 1, null, false, columns);
            rows[percent(speed)][percent(exposure)] = data.rows[TowerType.CHILL_BEACON.ordinal()][1][0][0];
        }
    }

    private static int percent(double amount) { return (int)Math.round(amount * 100); }

    /** Returns the value of a continuous slow-vulnerability pair at one covered road centre. */
    public static double support(double speed, double vulnerability, Form enemy) {
        return PAIRS.rows[percent(speed)][percent(vulnerability)][enemy.ordinal()];
    }

    /** Returns the tower's marginal value with its continuous slow and vulnerability disabled. */
    public static double other(TowerType type, int level, Mastery mastery, boolean standard, Form enemy) {
        if (type != TowerType.CHILL_BEACON && type != TowerType.FROSTBITE_SPIRE)
            return value(type, level, mastery, standard, enemy);
        return OTHERS.rows[type.ordinal()][type.isHybrid() ? 1 : level][standard ? 1 : 0]
                [mastery == null ? 0 : mastery.ordinal() + 1][enemy.ordinal()];
    }

    /** Returns a marginal regular gold score or named boss health percentage-point score. */
    public static double value(TowerType type, int level, Mastery mastery, boolean standard, Form enemy) {
        if (enemy == Form.BLOBLING) throw new IllegalArgumentException("Bloblings score with their parent column.");
        return FrozenTable.rows().rows[type.ordinal()][type.isHybrid() ? 1 : level][standard ? 1 : 0]
                [mastery == null ? 0 : mastery.ordinal() + 1][enemy.ordinal()];
    }
}
