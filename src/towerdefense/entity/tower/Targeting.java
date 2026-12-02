/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Provides the target selection rules available to towers.
 */
package towerdefense.entity.tower;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import towerdefense.entity.GameObjectManager;
import towerdefense.entity.enemy.Enemy;

/** Targeting strategies shared by towers. */
public enum Targeting implements TargetingStrategy {
    FIRST("First", (enemies, tower) ->
            enemies.stream().min(Comparator.comparingDouble(enemy ->
                    enemy.getRoute().getLength() - enemy.getDistanceTravelled()))),
    NEAREST("Nearest", (enemies, tower) ->
            GameObjectManager.nearest(enemies, tower.getX(), tower.getY())),
    STRONGEST("Strongest", (enemies, tower) ->
            enemies.stream().max(Comparator.comparingDouble(enemy -> enemy.getExactHp() + enemy.getShield()))),
    LAST("Last", (enemies, tower) -> enemies.stream().max(Comparator.comparingDouble(enemy ->
            enemy.getRoute().getLength() - enemy.getDistanceTravelled())));

    private final String displayLabel;
    private final TargetingStrategy strategy;

    Targeting(String displayLabel, TargetingStrategy strategy) {
        this.displayLabel = displayLabel;
        this.strategy = strategy;
    }

    /** Returns the label of this targeting mode. */
    public String getDisplayLabel() {
        return displayLabel;
    }

    /** Selects from the ordered enemies in range. */
    @Override
    public Optional<Enemy> select(List<Enemy> inRange, Tower tower) {
        return strategy.select(inRange, tower);
    }

    /** Advances through the climb order First, Last, Strongest and Nearest. */
    public Targeting nextClimb() {
        if (this == FIRST) return LAST;
        if (this == LAST) return STRONGEST;
        if (this == STRONGEST) return NEAREST;
        return FIRST;
    }

    /** Returns the next targeting mode in menu order. */
    public Targeting next() {
        return switch (this) {
            case FIRST -> NEAREST;
            case NEAREST -> STRONGEST;
            default -> FIRST;
        };
    }
}
