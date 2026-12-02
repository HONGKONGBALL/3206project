/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Reads wave groups and reports invalid schedules with source line numbers.
 */
package towerdefense.io;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import towerdefense.core.SpawnGroup;
import towerdefense.entity.enemy.EnemyType;
import towerdefense.exception.ConfigFormatException;

/** Parses the five fields of each wave group and checks wave numbering. */
public final class WaveLoader {
    private WaveLoader() {
    }

    /** Reads groups in file order. Missing waves are reported on the final line. */
    public static List<SpawnGroup> load(File file) throws IOException, ConfigFormatException {
        List<SpawnGroup> groups = new ArrayList<>();
        Set<Integer> waves = new HashSet<>();
        int lastWave = 0;
        int line = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String text;
            while ((text = reader.readLine()) != null) {
                line++;
                if (text.startsWith("#") || text.trim().isEmpty()) {
                    continue;
                }
                SpawnGroup group = parse(text, file, line);
                groups.add(group);
                waves.add(group.getWave());
                lastWave = Math.max(lastWave, group.getWave());
            }
        }
        if (waves.isEmpty() || waves.size() != lastWave) {
            throw new ConfigFormatException(file.getName(), Math.max(1, line),
                    "Wave numbers must start at 1 and have no gaps.");
        }
        return groups;
    }

    private static SpawnGroup parse(String text, File file, int line) throws ConfigFormatException {
        String[] fields = text.split(",", -1);
        if (fields.length != 5) {
            throw new ConfigFormatException(file.getName(), line, "Expected five comma-separated fields.");
        }
        EnemyType type;
        try {
            type = EnemyType.valueOf(fields[1].trim());
        } catch (IllegalArgumentException e) {
            throw new ConfigFormatException(file.getName(), line, "Unknown enemy type: " + fields[1].trim());
        }
        try {
            int wave = Integer.parseInt(fields[0].trim());
            int count = Integer.parseInt(fields[2].trim());
            double interval = Double.parseDouble(fields[3].trim());
            double delay = Double.parseDouble(fields[4].trim());
            if (wave < 1 || count < 1) {
                throw new ConfigFormatException(file.getName(), line, "Wave and count must be positive.");
            }
            if (!Double.isFinite(interval) || !Double.isFinite(delay) || interval < 0 || delay < 0) {
                throw new ConfigFormatException(file.getName(), line, "Times must be finite and nonnegative.");
            }
            return new SpawnGroup(wave, type, count, interval, delay);
        } catch (NumberFormatException e) {
            throw new ConfigFormatException(file.getName(), line, "Invalid wave number, count or time.");
        }
    }
}
