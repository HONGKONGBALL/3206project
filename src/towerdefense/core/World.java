/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Owns the level, player and game objects and resolves placement and combat.
 */
package towerdefense.core;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import towerdefense.climb.ClimbConfig.Form;
import towerdefense.climb.tower.ClimbTower;
import towerdefense.climb.tower.FireField;
import towerdefense.climb.tower.Mastery;
import towerdefense.entity.GameObjectManager;
import towerdefense.entity.enemy.Enemy;
import towerdefense.entity.enemy.DamageKind;
import towerdefense.entity.enemy.EnemyFactory;
import towerdefense.entity.fx.VisualEffect;
import towerdefense.entity.projectile.Projectile;
import towerdefense.entity.tower.Tower;
import towerdefense.entity.tower.TowerType;
import towerdefense.exception.InsufficientGoldException;
import towerdefense.exception.InvalidActionException;
import towerdefense.exception.InvalidPlacementException;
import towerdefense.io.SaveData;
import towerdefense.io.SavedTower;
import towerdefense.map.GameMap;

/** The simulation shared by the game thread and the display. */
public final class World {
    private final GameMap map;
    private final List<TowerType> buildTypes;
    private final boolean climbBattle;
    private boolean offscreen;
    private final Modifier modifier;
    private final int startingGold;
    private final int startingLives;
    private Player player;
    private final WaveManager waves;
    private final GameStats stats = new GameStats();
    private final List<GameListener> listeners = new ArrayList<>();
    private final GameObjectManager<Tower> towers = new GameObjectManager<>();
    private final TowerActions building = new TowerActions(this, towers);
    private final WorldCombat combat;
    private final WaveSession session;

    /** Creates an empty world on the supplied map. */
    public World(GameMap map, List<SpawnGroup> groups) {
        this(map, groups, Modifier.NONE, GameConfig.STARTING_GOLD, GameConfig.STARTING_LIVES, 0);
    }

    /** Creates a world with the supplied rules, initial resources and enemy level offset. */
    public World(GameMap map, List<SpawnGroup> groups, Modifier modifier, int startingGold,
                 int startingLives, int enemyLevelOffset) {
        this(map, groups, modifier, startingGold, startingLives, enemyLevelOffset,
                List.of(TowerType.campaignTypes()), false);
    }

    /** Creates a climb floor with its supplied blueprints, resources and active countdown. */
    public static World climb(GameMap map, List<SpawnGroup> groups, Modifier modifier, int floor,
                              int lives, boolean leanCoffers, List<TowerType> unlocked) {
        return new World(map, groups, modifier, ClimbEconomy.startingGold(floor, leanCoffers), lives,
                0, unlocked, true);
    }

    private World(GameMap map, List<SpawnGroup> groups, Modifier modifier, int startingGold,
                  int startingLives, int enemyLevelOffset, List<TowerType> buildTypes, boolean climbBattle) {
        this.buildTypes = List.copyOf(buildTypes);
        this.climbBattle = climbBattle;
        boolean climbCombat = climbBattle || map.hasDeclaredLanes() || groups.stream().anyMatch(g -> g.getType() instanceof Form);
        combat = new WorldCombat(this, towers, listeners, climbCombat);
        this.map = map;
        this.modifier = modifier;
        this.startingGold = startingGold;
        this.startingLives = startingLives;
        player = new Player(startingGold, startingLives, 0);
        waves = new WaveManager(groups, new EnemyFactory(map.getLanes(), modifier, enemyLevelOffset));
        session = new WaveSession(this, combat, waves, listeners);
        if (climbBattle) {
            session.enableAutoStart();
        }
        addListener(stats);
    }

    /** Returns the buildable types in menu and keyboard order. */
    public List<TowerType> getBuildTypes() { return buildTypes; }

    /** Selects headless playback, omitting visual effects and cosmetic aiming between shots. */
    public void useOffscreenPlayback() { offscreen = true; }

    /** Returns whether this World is used for headless playback. */
    public boolean isOffscreenPlayback() { return offscreen; }

    boolean isClimbBattle() { return climbBattle; }

    void finishSummit() { session.finishSummit(); }

    boolean usesClimbOrder() { return combat.usesClimbOrder(); }

    /** Registers a listener after all previously registered listeners. */
    public void addListener(GameListener listener) { listeners.add(listener); }

    /** Announces a climb weapon's launch to battle observers. */
    public void towerFired(Tower source, Enemy target) {
        for (GameListener listener : listeners) listener.onTowerFired(source, target);
    }

    /** Returns the game's event counters. */
    public GameStats getStats() { return stats; }

    /** Returns the most recently started wave number. */
    public int getCurrentWave() { return waves.getCurrentWave(); }

    /** Returns the scheduled spawn groups for a wave in file order. */
    public List<SpawnGroup> getWaveGroups(int wave) { return waves.getGroups(wave); }

    void creditSummitImps() { player.addScore(waves.impVictoryScore()); }

    /** Returns whether every scheduled member of the current wave has spawned. */
    public boolean isSpawningFinished() { return waves.isSpawningFinished(); }

    /** Returns the number of waves in the level. */
    public int getTotalWaves() { return waves.getTotalWaves(); }

    /** Enables automatic wave starts after the build countdown. */
    public void enableAutoStart() { session.enableAutoStart(); }

    /** Returns the countdown in simulation seconds, or zero when automatic starts are off. */
    public double getSecondsToNextWave() { return session.getSecondsToNextWave(); }

    /** Returns the current gold premium quoted for a manual wave call. */
    public int getCallBonus() { return session.callBonus(); }

    /** Starts the next wave during the build phase. */
    public void startNextWave() { session.startNextWave(); }

    /** Pauses active play or resumes the phase that was paused. */
    public void togglePause() { session.togglePause(); }

    /** Starts a fresh game on the same level after victory or defeat. */
    public void restart() {
        if (getState() != GameState.VICTORY && getState() != GameState.GAME_OVER) {
            return;
        }
        player = new Player(startingGold, startingLives, 0);
        combat.clear();
        building.reset();
        stats.reset();
        session.restart();
    }

    private void requireBuildPhase() throws InvalidActionException {
        if (climbBattle) {
            throw new InvalidActionException("Game saves are available in the campaign.");
        }
        if (getState() != GameState.BUILD) {
            throw new InvalidActionException("Saving and loading require the build phase.");
        }
    }

    /** Captures the build phase in tower placement order. */
    public SaveData createSaveData() throws InvalidActionException {
        requireBuildPhase();
        List<SavedTower> saved = new ArrayList<>();
        for (Tower tower : getTowers()) {
            saved.add(tower.snapshot());
        }
        return new SaveData(getCurrentWave(), player.getGold(), player.getLives(), player.getScore(),
                stats.getKills(), stats.getEscaped(), stats.getWavesCleared(), saved);
    }

    /** Restores a build phase and gives the player a fresh preparation countdown. */
    public void restore(SaveData data) throws InvalidActionException {
        requireBuildPhase();
        List<Tower> rebuilt = new ArrayList<>();
        for (SavedTower saved : data.getTowers()) {
            rebuilt.add(Tower.fromSave(saved, modifier));
        }
        combat.clear();
        for (Tower tower : rebuilt) {
            towers.add(tower);
        }
        towers.commit();
        player = new Player(data.getGold(), data.getLives(), data.getScore());
        stats.restore(data.getKills(), data.getEscaped(), data.getWavesCleared());
        session.restore(data.getWave());
    }

    /** Returns the rules active in this world. */
    public Modifier getModifier() { return modifier; }

    /** Returns the price of placing a tower. */
    public int getBuildCost(TowerType type) { return building.buildCost(type); }

    /** Returns the intrinsic range of a newly built tower. */
    public double getBuildRange(TowerType type) {
        return type.isClimb() ? type.create(0, 0, modifier).getRange() : modifier.towerRange(type, type.getRange());
    }

    /** Returns the placement preview range, including neighbouring banner bonuses. */
    public double getBuildRange(TowerType type, int col, int row) {
        if (!type.isClimb()) { return getBuildRange(type); }
        ClimbTower preview = (ClimbTower) type.create(col, row, modifier);
        preview.resetClock(this, false);
        return preview.getRange();
    }

    /** Returns the gold bonus paid for the most recently cleared wave. */
    public int getLastWaveBonus() { return session.getLastWaveBonus(); }

    /** Returns the loaded map. */
    public GameMap getMap() { return map; }

    /** Returns the player who owns this game's resources. */
    public Player getPlayer() { return player; }

    /** Returns the current game phase. */
    public GameState getState() { return session.getState(); }

    /** Returns a read-only view of the enemies in insertion order. */
    public List<Enemy> getEnemies() { return combat.getEnemies(); }

    /** Adds an enemy between frames or during the spawn step. */
    public void addEnemy(Enemy enemy) { combat.addEnemy(enemy); }

    /** Queues a split or summon for the frame boundary before wave clearance. */
    public void queueEnemy(Enemy enemy) { combat.queueEnemy(enemy); }

    /** Returns a read-only view of towers in placement order. */
    public List<Tower> getTowers() { return combat.getTowers(); }

    /** Returns a read-only view of projectiles in launch order. */
    public List<Projectile> getProjectiles() { return combat.getProjectiles(); }

    /** Queues a projectile to join at the end of this frame. */
    public void addProjectile(Projectile projectile) { combat.addProjectile(projectile); }

    /** Queues an effect for the end of the simulation step. */
    public void addEffect(VisualEffect effect) { combat.addEffect(effect); }

    /** Returns a read-only view of active effects in drawing order. */
    public List<VisualEffect> getEffects() { return combat.getEffects(); }

    /** Returns whether the tile is buildable and unoccupied. */
    public boolean canPlace(int col, int row) { return building.canPlace(col, row); }

    /** Reports the reason a tile cannot be used for building. */
    public void checkPlacement(int col, int row) throws InvalidPlacementException {
        building.checkPlacement(col, row);
    }

    /** Builds a tower after its tile and payment have been accepted. */
    public Tower placeTower(TowerType type, int col, int row)
            throws InvalidPlacementException, InsufficientGoldException {
        return building.placeTower(type, col, row);
    }

    /** Pays for the next level and upgrades the selected tower. */
    public void upgradeTower(Tower tower) throws InvalidActionException, InsufficientGoldException {
        building.upgradeTower(tower);
    }

    /** Returns the climb transactions and their live previews. */
    public TowerActions getTowerActions() { return building; }

    /** Buys a permanent mastery on a level-three climb tower. */
    public void masterTower(Tower tower, Mastery mastery) throws InvalidActionException, InsufficientGoldException {
        building.masterTower(tower, mastery);
    }

    /** Fuses a chosen pair and returns the result on the selected tile. */
    public Tower fuseTowers(Tower selected, Tower partner) throws InvalidActionException, InsufficientGoldException {
        return building.fuseTowers(selected, partner);
    }

    /** Finds the first matching level-three neighbour in fusion priority order. */
    public Optional<Tower> findFusionPartner(Tower tower) { return building.findFusionPartner(tower); }

    /** Merges the selected tower and its first eligible neighbour into one Elite tower. */
    public void fuseTower(Tower tower) throws InvalidActionException {
        building.fuseTower(tower);
    }

    /** Removes the selected tower and returns the gold credited to the player. */
    public int sellTower(Tower tower) throws InvalidActionException {
        return building.sellTower(tower);
    }

    /** Returns the tower on the given tile, or null for an empty tile. */
    public Tower getTowerAt(int col, int row) { return building.getTowerAt(col, row); }

    /** Applies damage and credits the player once when a living enemy is defeated. */
    public void damageEnemy(Enemy enemy, int amount) { combat.damageEnemy(enemy, amount); }

    /** Resolves a sourced hit using the floor's execution threshold. */
    public void damageEnemy(Enemy enemy, double amount, DamageKind kind, Tower source) { combat.damageEnemy(enemy, amount, kind, source); }

    /** Returns the floor's active ground fires. */
    public FireField getFireField() { return combat.getFireField(); }

    /** Resolves a tower strike, including a direct poison dose with zero impact damage. */
    public void strike(Enemy enemy, double amount, DamageKind kind, Tower source) { combat.strike(enemy, amount, kind, source); }

    /** Returns the current hit number for visual patterns. */
    public int getHitVariant() { return combat.getHitVariant(); }

    /** Queues the shell impact effects and announces the blast to listeners. */
    public void blast(double x, double y) { combat.blast(x, y); }

    /** Shows an impact with the specified blast radius in tiles. */
    public void blast(double x, double y, double radius) { combat.blast(x, y, radius); }

    /** Charges the escape cost and marks the enemy for removal. */
    public void enemyEscaped(Enemy enemy) { combat.enemyEscaped(enemy); }

    /** Advances the active simulation by dt seconds and resolves the end of the frame. */
    public void update(double dt) { session.update(dt); }
}
