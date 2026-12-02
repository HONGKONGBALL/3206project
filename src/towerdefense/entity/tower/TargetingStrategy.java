/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Defines how a tower chooses an enemy within its range.
 */
package towerdefense.entity.tower;

import java.util.List;
import java.util.Optional;
import towerdefense.entity.enemy.Enemy;

/** A rule for choosing one target from the enemies in range. */
@FunctionalInterface
public interface TargetingStrategy {
    /** Returns the chosen enemy, or an empty result when there is no target. */
    Optional<Enemy> select(List<Enemy> inRange, Tower tower);
}
