/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Supplies the Goblin roster statistics.
 */
package towerdefense.climb.enemy;

import towerdefense.climb.ClimbConfig.Form;
import towerdefense.climb.WaveStats;
import towerdefense.map.PathRoute;

/** The Goblin form of the climb roster. */
public final class Goblin extends ClimbEnemy {
    /** Spawns this form with its wave statistics. */
    public Goblin(PathRoute route, WaveStats stats) {
        super(Form.GOBLIN, route, stats);
    }
}
