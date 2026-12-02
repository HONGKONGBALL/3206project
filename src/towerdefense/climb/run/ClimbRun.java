/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Controls a seeded climb from the first door to the settled result.
 */
package towerdefense.climb.run;

import java.io.File;
import java.io.IOException;
import java.util.List;
import towerdefense.climb.ClimbConfig.Act;
import towerdefense.climb.WaveGenerator;
import towerdefense.core.GameListener;
import towerdefense.core.GameStats;
import towerdefense.core.Modifier;
import towerdefense.core.SpawnGroup;
import towerdefense.core.World;
import towerdefense.entity.enemy.Enemy;
import towerdefense.entity.tower.TowerType;
import towerdefense.exception.ConfigFormatException;
import towerdefense.io.MapLoader;
import towerdefense.map.GameMap;

/** The progression and transactions of one seeded climb. */
public final class ClimbRun {
    private final RunCommands commands = new RunCommands(this);
    private World world;
    private final long seed;
    private final File root;
    private final boolean painted;
    private final Difficulty difficulty;
    private final RunInventory inventory;
    private RunStage stage;
    private int floor = 1;
    private int cleared;
    private int battleScore;
    private boolean victory;
    private List<Door> doors;
    private List<Relic> spoils = List.of();
    private List<TowerType> blueprints = List.of();
    private FloorReward reward;
    private Camp camp;

    /** Starts a climb in the current game directory. */
    public ClimbRun(Difficulty difficulty, long seed) { this(difficulty, seed, new File("."), true); }

    /** Starts a climb with maps and paintings relative to the supplied game directory. */
    public ClimbRun(Difficulty difficulty, long seed, File root) {
        this(difficulty, ClimbLaunch.interactiveSeed(seed), root, true);
    }

    /** Starts a balance run with the same simulation and the grid terrain. */
    public static ClimbRun simulation(Difficulty difficulty, long seed) {
        return new ClimbRun(difficulty, seed, new File("."), false);
    }

    ClimbRun(Difficulty difficulty, long seed, File root, boolean painted) {
        this.painted = painted;
        this.difficulty = difficulty;
        this.seed = seed;
        this.root = root;
        inventory = new RunInventory(difficulty);
        commands.chooseDifficulty(difficulty);
        dealDoors();
    }

    private void dealDoors() {
        doors = Door.deal(floor, inventory.rules(), RunConfig.Stream.DOORS.draw(seed, floor, 0));
        stage = RunStage.DOORS;
    }

    /** Loads the chosen door's battle and attaches its single settlement listener. */
    public World enterDoor(int slot) throws IOException, ConfigFormatException {
        require(RunStage.DOORS);
        Door door = doors.get(slot);
        File level = new File(new File(root, "data/maps/climb"), door.fileName());
        GameMap map = MapLoader.loadClimb(level);
        if (painted) MapLoader.loadPaintings(new File(root, "assets/backgrounds"), level, map);
        Omen omen = door.getOmen();
        List<SpawnGroup> waves = WaveGenerator.generate(floor, RunConfig.waves(floor), getAct(),
                omen.getBudgetFactor(), omen == Omen.CHAMPIONS, wave -> RunConfig.Stream.PATTERNS.draw(seed, floor, wave));
        return beginBattle(slot, map, waves);
    }

    /** Starts a fixed Calm floor for deterministic standalone simulation and settlement. */
    public static ClimbRun standalone(Difficulty difficulty, long seed, int floor, GameMap map,
            List<SpawnGroup> waves, List<TowerType> blueprints) {
        return standalone(difficulty, seed, floor, map, waves, blueprints, List.of());
    }

    /** Starts a fixed floor with the carried relics specified by a fixture. */
    public static ClimbRun standalone(Difficulty difficulty, long seed, int floor, GameMap map,
            List<SpawnGroup> waves, List<TowerType> blueprints, List<Relic> relics) {
        ClimbRun run = new ClimbRun(difficulty, seed);
        run.floor = floor;
        for (TowerType type : blueprints) run.inventory.unlock(type);
        for (Relic relic : relics) run.inventory.acquire(relic);
        run.dealDoors();
        run.beginBattle(0, map, waves);
        return run;
    }

    private World beginBattle(int slot, GameMap map, List<SpawnGroup> waves) {
        Door door = doors.get(slot);
        Omen omen = door.getOmen();
        World board = World.climb(map, waves, door.rules(), floor, inventory.lives(),
                omen == Omen.LEAN_COFFERS, inventory.unlocked());
        if (!painted) board.useOffscreenPlayback();
        board.addListener(new BattleEnd(board, door));
        commands.recordChoice(CommandAction.DOOR, Integer.toString(slot));
        world = board;
        stage = RunStage.BATTLE;
        return board;
    }

    private void finish(World board, Door door, boolean won) {
        inventory.setLives(board.getPlayer().getLives());
        battleScore += board.getPlayer().getScore();
        if (!won) {
            stage = RunStage.RESULT;
            return;
        }
        cleared++;
        Modifier rules = door.rules();
        GameStats stats = board.getStats();
        reward = new FloorReward(floor, stats.getEscaped() == 0, stats.wasBossKilled(), stats.getChampionKills(),
                door.getOmen(), stats.getEligibleGold(), OfferDeck.missing(getUnlocked()).isEmpty(),
                rules.shardFactor(1), difficulty);
        inventory.credit(reward.getOrdinary());
        inventory.setLives(inventory.lives() + rules.floorLives(0));
        victory = floor == RunConfig.floors();
        if (victory) {
            stage = RunStage.RESULT;
        } else {
            spoils = OfferDeck.spoils(getRelics(), getUnlocked(), stats.wasBossKilled(),
                    RunConfig.Stream.SPOILS.draw(seed, floor, 0));
            stage = RunStage.SPOILS;
        }
    }

    /** Takes a zero-based spoils card and advances the reward screen. */
    public void takeSpoils(int slot) {
        require(RunStage.SPOILS);
        Relic relic = spoils.get(slot);
        commands.recordChoice(CommandAction.SPOILS, Integer.toString(slot));
        inventory.acquire(relic);
        afterSpoils();
    }

    /** Posts the recorded skip difference and advances the reward screen. */
    public void skipSpoils() {
        require(RunStage.SPOILS);
        commands.recordChoice(CommandAction.SKIP);
        inventory.credit(reward.getSkipGain());
        afterSpoils();
    }

    private void afterSpoils() {
        if (RunConfig.awardsBlueprint(floor)) {
            boolean grant = floor == RunConfig.LAST_BLUEPRINT_FLOOR;
            blueprints = OfferDeck.blueprints(getUnlocked(), grant ? 1 : RunConfig.BLUEPRINT_CHOICES,
                    RunConfig.Stream.BLUEPRINT.draw(seed, floor, 0));
            if (!blueprints.isEmpty()) {
                if (grant) inventory.unlock(blueprints.get(0));
                else {
                    stage = RunStage.BLUEPRINT;
                    return;
                }
            }
        }
        openCamp();
    }

    /** Unlocks the chosen free blueprint and enters camp. */
    public void takeBlueprint(int slot) {
        require(RunStage.BLUEPRINT);
        TowerType blueprint = blueprints.get(slot);
        commands.recordChoice(CommandAction.BLUEPRINT, Integer.toString(slot));
        inventory.unlock(blueprint);
        openCamp();
    }

    private void openCamp() {
        camp = new Camp(inventory, RunConfig.Stream.CAMP.draw(seed, floor, 0));
        stage = RunStage.CAMP;
    }

    /** Buys one numbered camp card when affordable. */
    public void buy(int slot) {
        require(RunStage.CAMP);
        if (camp.canBuy(slot)) {
            commands.recordChoice(CommandAction.BUY, Integer.toString(slot));
            camp.buy(slot);
        }
    }

    /** Buys four lives at the current Mend price when affordable. */
    public void mend() {
        require(RunStage.CAMP);
        if (camp.canMend()) {
            commands.recordChoice(CommandAction.MEND);
            camp.mend();
        }
    }

    /** Redraws the available camp cards when enabled. */
    public void reroll() {
        require(RunStage.CAMP);
        if (camp.canReroll()) {
            commands.recordChoice(CommandAction.REROLL);
            camp.reroll();
        }
    }

    /** Leaves this camp and deals the next floor's doors. */
    public void leaveCamp() {
        require(RunStage.CAMP);
        commands.recordChoice(CommandAction.CONTINUE);
        floor++;
        dealDoors();
    }

    private void require(RunStage expected) {
        if (stage != expected) throw new IllegalStateException("This action requires " + expected + ".");
    }

    /** Returns the run input queue and accepted command history. */
    public RunCommands getCommands() { return commands; }
    /** Returns the most recently entered battlefield. */
    public World getWorld() { return world; }

    /** Returns the active run screen. */
    public RunStage getStage() { return stage; }
    /** Returns the one-based floor number. */
    public int getFloor() { return floor; }
    /** Returns the current biome or summit. */
    public Act getAct() { return RunConfig.act(floor); }
    /** Returns the seed used by the recorded run and its replay. */
    public long getSeed() { return seed; }
    /** Returns the starting difficulty. */
    public Difficulty getDifficulty() { return difficulty; }
    /** Returns current battle lives or the lives carried into the next floor. */
    public int getLives() {
        if (stage == RunStage.BATTLE) {
            synchronized (world) { return world.getPlayer().getLives(); }
        }
        return inventory.lives();
    }
    /** Returns the run wallet. */
    public int getShards() { return inventory.shards(); }
    /** Returns the number of completed floors. */
    public int getFloorsCleared() { return cleared; }
    /** Returns the sum of settled battle scores, including a lost battle. */
    public int getBattleScore() { return battleScore; }
    /** Returns the result score with the difficulty multiplier. */
    public int getScore() { return RunConfig.score(battleScore, cleared, getShards(), victory ? getLives() : 0, difficulty); }
    /** Reports whether the Warden was defeated. */
    public boolean isVictory() { return victory; }
    /** Returns acquired relics in purchase order. */
    public List<Relic> getRelics() { return inventory.relics(); }
    /** Returns unlocked towers in roster order. */
    public List<TowerType> getUnlocked() { return inventory.unlocked(); }
    /** Returns the current door cards. */
    public List<Door> getDoors() { return doors; }
    /** Returns the current spoils choices. */
    public List<Relic> getSpoils() { return spoils; }
    /** Returns the free blueprint choices. */
    public List<TowerType> getBlueprints() { return blueprints; }
    /** Returns the recorded additional reward for skipping spoils. */
    public int getSkipGain() { return reward.getSkipGain(); }
    /** Returns the shop for this visit. */
    public Camp getCamp() { return camp; }

    private final class BattleEnd implements GameListener {
        private final World world;
        private final Door door;

        BattleEnd(World world, Door door) { this.world = world; this.door = door; }

        /** Drains the inputs accepted before this step begins. */
        @Override
        public void beforeStep() { commands.drain(); }
        /** Advances the held command stamp after a simulation step. */
        @Override
        public void afterStep() { commands.elapsed(); }

        /** Settles the terminal tick before observers see the next screen. */
        @Override
        public void onGameEnded(boolean won) { finish(world, door, won); }

        /** Receives a projectile impact. */
        @Override
        public void onBlast(double x, double y) { }
        /** Receives a rewarded kill. */
        @Override
        public void onEnemyKilled(Enemy enemy) { }
        /** Receives a resolved escape. */
        @Override
        public void onEnemyEscaped(Enemy enemy) { }
        /** Receives a paid wave bonus. */
        @Override
        public void onWaveCleared(int wave) { }
    }
}
