/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Tracks one seeded Tower Climb run across floor battles.
 */
package towerdefense.rogue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import towerdefense.core.GameConfig;
import towerdefense.core.Modifier;
import towerdefense.core.ModifierSet;
import towerdefense.core.SpawnGroup;
import towerdefense.core.World;
import towerdefense.map.GameMap;

/** Owns the choices, resources and progression of a Tower Climb run. */
public final class RunState {
    private final Random random;
    private final List<String> mapNames;
    private final List<Relic> available = RelicCatalog.all();
    private final List<Relic> relics = new ArrayList<>();
    private int floor = GameConfig.ROGUE_FIRST_FLOOR;
    private int floorsCleared;
    private int lives = GameConfig.ROGUE_START_LIVES;
    private int score;
    private boolean over;
    private boolean won;

    /** Starts a run on the first floor using the supplied seed and maps. */
    public RunState(long seed, List<String> mapNames) {
        random = new Random(seed);
        this.mapNames = new ArrayList<>(mapNames);
    }

    /** Returns the current floor number. */
    public int getFloor() {
        return floor;
    }

    /** Returns the number of completed floors. */
    public int getFloorsCleared() {
        return floorsCleared;
    }

    /** Returns the lives carried into the next battle. */
    public int getLives() {
        return lives;
    }

    /** Returns the accumulated run score. */
    public int getScore() {
        return score;
    }

    /** Returns a read-only view of relics in acquisition order. */
    public List<Relic> getRelics() {
        return Collections.unmodifiableList(relics);
    }

    /** Returns whether the run has ended. */
    public boolean isOver() {
        return over;
    }

    /** Returns whether the final floor was cleared. */
    public boolean isWon() {
        return won;
    }

    /** Returns whether the current floor includes a boss wave. */
    public boolean isBossFloor() {
        return floor % GameConfig.ROGUE_BOSS_EVERY == 0;
    }

    /** Adds lives to the run. */
    public void gainLives(int amount) {
        lives += amount;
    }

    /** Draws one quiet door followed by two distinct hard doors. */
    public List<FloorOption> nextDoors() {
        List<String> maps = new ArrayList<>(mapNames);
        Collections.shuffle(maps, random);
        List<Curse> hard = Curse.hard();
        Collections.shuffle(hard, random);
        List<FloorOption> doors = new ArrayList<>();
        doors.add(new FloorOption(maps.get(0), Curse.NONE, 0));
        for (int i = 1; i < GameConfig.ROGUE_CHOICES; i++) {
            doors.add(new FloorOption(maps.get(i % maps.size()), hard.get(i - 1), GameConfig.ROGUE_HARD_DOOR_LIVES));
        }
        return doors;
    }

    /** Calculates floor gold with owned relics applied before the door curse. */
    public int startingGold(FloorOption door) {
        int gold = GameConfig.ROGUE_START_GOLD + GameConfig.ROGUE_GOLD_PER_FLOOR * (floor - 1);
        for (Relic relic : relics) {
            gold = relic.startingGold(gold);
        }
        return door.getCurse().startingGold(gold);
    }

    /** Creates a floor battle with its waves, rules and starting resources. */
    public World createWorld(FloorOption door, GameMap map) {
        List<SpawnGroup> groups = WaveGenerator.generate(floor, door.getCurse(), random);
        List<Modifier> parts = new ArrayList<>(relics);
        parts.add(door.getCurse());
        return new World(map, groups, new ModifierSet(parts), startingGold(door), lives,
                (floor - 1) * GameConfig.ROGUE_LEVELS_PER_FLOOR);
    }

    /** Collects the floor rewards and advances or completes the run. */
    public void floorCleared(World world, FloorOption door) {
        lives = world.getPlayer().getLives() + door.getBonusLives();
        score += world.getPlayer().getScore() + GameConfig.ROGUE_FLOOR_SCORE * floor;
        floorsCleared++;
        if (floor == GameConfig.ROGUE_FLOORS) {
            over = true;
            won = true;
        } else {
            floor++;
        }
    }

    /** Records the battle score and ends the run in defeat. */
    public void floorLost(World world) {
        score += world.getPlayer().getScore();
        lives = 0;
        over = true;
        won = false;
    }

    /** Draws up to three relics from the remaining catalogue. */
    public List<Relic> relicChoices() {
        Collections.shuffle(available, random);
        int count = Math.min(GameConfig.ROGUE_CHOICES, available.size());
        return new ArrayList<>(available.subList(0, count));
    }

    /** Adds the chosen relic and applies its immediate effect. */
    public void addRelic(Relic relic) {
        available.remove(relic);
        relics.add(relic);
        relic.onAcquire(this);
    }
}
