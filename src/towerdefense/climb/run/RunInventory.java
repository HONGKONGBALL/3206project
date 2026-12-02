/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Carries life, shard, blueprint and relic ownership across floors.
 */
package towerdefense.climb.run;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import towerdefense.core.Modifier;
import towerdefense.core.ModifierSet;
import towerdefense.entity.tower.TowerType;

/** The resources and acquired rule instances belonging to one run. */
final class RunInventory {
    private final List<Relic> relics = new ArrayList<>();
    private final List<Modifier> powers = new ArrayList<>();
    private final EnumSet<TowerType> unlocked = EnumSet.copyOf(RunConfig.STARTERS);
    private int shards;
    private int lives;
    private int mends;

    RunInventory(Difficulty difficulty) {
        lives = difficulty.getLives();
        powers.add(difficulty.modifier());
    }

    void acquire(Relic relic) {
        Modifier power = relic.newModifier();
        lives += power.acquisitionLives(0);
        relics.add(relic);
        powers.add(power);
    }

    Modifier rules() { return new ModifierSet(powers); }
    List<Relic> relics() { return List.copyOf(relics); }
    List<TowerType> unlocked() { return List.copyOf(unlocked); }
    void unlock(TowerType type) { unlocked.add(type); }
    int shards() { return shards; }
    int lives() { return lives; }
    void setLives(int remaining) { lives = remaining; }
    void credit(int amount) { shards += amount; }
    int mendPrice() { return RunConfig.MEND_BASE + RunConfig.MEND_INCREASE * mends; }

    void mend() {
        credit(-mendPrice());
        mends++;
        lives += RunConfig.MEND_LIVES;
    }
}
