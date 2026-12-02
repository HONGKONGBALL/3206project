/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Provides the target selection rules available to towers.
 */
package towerdefense.entity.tower;

import java.util.Comparator;
import towerdefense.entity.enemy.Enemy;

/** Targeting strategies shared by towers. */
public final class Targeting {
    /** Chooses the enemy farthest along the route. */
    public static final TargetingStrategy FIRST = (inRange, tower) ->
            inRange.stream().max(Comparator.comparingDouble(Enemy::getDistanceTravelled));

    private Targeting() {
    }
}
