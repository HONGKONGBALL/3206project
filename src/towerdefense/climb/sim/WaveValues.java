/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Weights frozen reference columns by the next wave's scheduled counts.
 */
package towerdefense.climb.sim;

import java.util.List;
import java.util.function.ToDoubleFunction;
import towerdefense.climb.ClimbConfig.Form;
import towerdefense.climb.tower.Mastery;
import towerdefense.core.SpawnGroup;
import towerdefense.entity.tower.TowerType;

final class WaveValues {
    private final double[][] supports = new double[5][5];
    private final List<SpawnGroup> groups;
    private final double[] weights;
    private final double[] cache = new double[TowerType.values().length * 3 * 2 * (1 + Mastery.values().length)];

    WaveValues(List<SpawnGroup> groups) {
        this.groups = groups;
        for (double[] row : supports) java.util.Arrays.fill(row, Double.NaN);
        int regulars = 0;
        boolean boss = false;
        for (SpawnGroup group : groups) {
            if (group.getType().isBoss()) boss = true;
            else regulars += group.getCount();
        }
        weights = new double[groups.size()];
        for (int i = 0; i < groups.size(); i++) {
            SpawnGroup group = groups.get(i);
            weights[i] = group.getType().isBoss() ? .5 : (boss ? .5 : 1) * group.getCount() / regulars;
        }
        java.util.Arrays.fill(cache, Double.NaN);
    }

    double value(TowerType type, int level, Mastery mastery, boolean standard) {
        int index = ((1 + (mastery == null ? -1 : mastery.ordinal())) * 2 + (standard ? 1 : 0));
        index = (index * 3 + level - 1) * TYPE_COUNT + type.ordinal();
        if (Double.isNaN(cache[index])) {
            cache[index] = weighted(form -> ReferenceValues.other(type, level, mastery, standard, form));
        }
        return cache[index];
    }

    double support(int slow, int vulnerability) {
        if (Double.isNaN(supports[slow][vulnerability])) {
            supports[slow][vulnerability] = weighted(form ->
                    ReferenceValues.support(SupportField.speed(slow), SupportField.exposure(vulnerability), form));
        }
        return supports[slow][vulnerability];
    }

    double weighted(ToDoubleFunction<Form> column) {
        double sum = 0;
        for (int i = 0; i < groups.size(); i++) {
            sum += weights[i] * column.applyAsDouble((Form) groups.get(i).getType());
        }
        return sum;
    }

    private static final int TYPE_COUNT = TowerType.values().length;
}
