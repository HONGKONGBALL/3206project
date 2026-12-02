/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Resolves overlapping Napalm patches by strength and creation order.
 */
package towerdefense.climb.tower;

import java.util.ArrayList;
import java.util.List;
import towerdefense.climb.ClimbConfig;
import towerdefense.core.GameConfig;
import towerdefense.core.World;
import towerdefense.entity.enemy.DamageKind;
import towerdefense.entity.enemy.Enemy;
import towerdefense.entity.tower.Tower;

/** The active burning areas on one battlefield. */
public final class FireField {
    private final List<Patch> patches = new ArrayList<>();

    /** Creates a patch carrying its modified outgoing rate and source at launch. */
    public void add(double x, double y, double radius, double seconds, double rate, Tower source) {
        patches.add(new Patch(x, y, radius, ClimbConfig.ticks(seconds), rate, source));
    }

    /** Applies the strongest active patch once to each solid enemy in admission order. */
    public void update(World world) {
        if (patches.isEmpty()) {
            return;
        }
        for (Enemy enemy : world.getEnemies()) {
            if (enemy.isTargetable()) {
                Patch best = null;
                for (Patch patch : patches) {
                    if ((best == null || patch.rate > best.rate) && patch.covers(enemy)) {
                        best = patch;
                    }
                }
                if (best != null) {
                    world.damageEnemy(enemy, best.rate * GameConfig.STEP, DamageKind.BYPASS_ARMOR, best.source);
                }
            }
        }
        patches.removeIf(patch -> --patch.ticks == 0);
    }

    /** Clears the floor's remaining patches. */
    public void clear() {
        patches.clear();
    }

    private static final class Patch {
        private final double x;
        private final double y;
        private final double radius;
        private final double rate;
        private final Tower source;
        private int ticks;

        private Patch(double x, double y, double radius, int ticks, double rate, Tower source) {
            this.x = x;
            this.y = y;
            this.radius = radius;
            this.ticks = ticks;
            this.rate = rate;
            this.source = source;
        }

        private boolean covers(Enemy enemy) {
            return Math.hypot(enemy.getX() - x, enemy.getY() - y) <= radius;
        }
    }
}
