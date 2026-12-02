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
import towerdefense.entity.GameObjectManager;
import towerdefense.entity.enemy.Enemy;
import towerdefense.entity.enemy.EnemyFactory;
import towerdefense.entity.fx.Burst;
import towerdefense.entity.fx.FloatingText;
import towerdefense.entity.fx.Particles;
import towerdefense.entity.fx.SpriteEffect;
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
import towerdefense.map.TileType;

/** The simulation shared by the game thread and the display. */
public final class World {
    // Neighbours in fusion priority order: north, east, south, west.
    private static final int[][] FUSION_OFFSETS = {{0, -1}, {1, 0}, {0, 1}, {-1, 0}};
    private final GameMap map;
    private final Modifier modifier;
    private final int startingGold;
    private final int startingLives;
    private int lastWaveBonus;
    private Player player;
    private final WaveManager waves;
    private final GameStats stats = new GameStats();
    private final List<GameListener> listeners = new ArrayList<>();
    private GameState beforePause = GameState.BUILD;
    private int hitVariant;
    private boolean autoStart;
    private double secondsToNextWave = GameConfig.FIRST_WAVE_DELAY;
    private final GameObjectManager<Enemy> enemies = new GameObjectManager<>();
    private final GameObjectManager<Tower> towers = new GameObjectManager<>();
    private final GameObjectManager<Projectile> projectiles = new GameObjectManager<>();
    private final GameObjectManager<VisualEffect> effects = new GameObjectManager<>();
    private GameState state = GameState.BUILD;

    /** Creates an empty world on the supplied map. */
    public World(GameMap map, List<SpawnGroup> groups) {
        this(map, groups, Modifier.NONE, GameConfig.STARTING_GOLD, GameConfig.STARTING_LIVES, 0);
    }

    /** Creates a world with the supplied rules, initial resources and enemy level offset. */
    public World(GameMap map, List<SpawnGroup> groups, Modifier modifier, int startingGold,
                 int startingLives, int enemyLevelOffset) {
        this.map = map;
        this.modifier = modifier;
        this.startingGold = startingGold;
        this.startingLives = startingLives;
        player = new Player(startingGold, startingLives, 0);
        waves = new WaveManager(groups, new EnemyFactory(map.getRoute(), modifier, enemyLevelOffset));
        addListener(stats);
    }

    /** Registers a listener after all previously registered listeners. */
    public void addListener(GameListener listener) {
        listeners.add(listener);
    }

    /** Returns the game's event counters. */
    public GameStats getStats() {
        return stats;
    }

    /** Returns the most recently started wave number. */
    public int getCurrentWave() {
        return waves.getCurrentWave();
    }

    /** Returns the scheduled spawn groups for a wave in file order. */
    public List<SpawnGroup> getWaveGroups(int wave) {
        return waves.getGroups(wave);
    }

    /** Returns the number of waves in the level. */
    public int getTotalWaves() {
        return waves.getTotalWaves();
    }

    /** Enables automatic wave starts after the build countdown. */
    public void enableAutoStart() {
        autoStart = true;
    }

    /** Returns the countdown in simulation seconds, or zero when automatic starts are off. */
    public double getSecondsToNextWave() {
        return autoStart ? secondsToNextWave : 0;
    }

    /** Starts the next wave during the build phase. */
    public void startNextWave() {
        if (state == GameState.BUILD) {
            // Start each wave with the same projectile state as a restored build phase.
            projectiles.clear();
            waves.startNextWave();
            secondsToNextWave = 0;
            state = GameState.WAVE;
            addEffect(FloatingText.banner(GameConfig.MAP_COLS / 2.0, GameConfig.MAP_ROWS / 2.0,
                    "Wave " + getCurrentWave()));
        }
    }

    /** Pauses active play or resumes the phase that was paused. */
    public void togglePause() {
        if (state == GameState.PAUSED) {
            state = beforePause;
        } else if (state == GameState.BUILD || state == GameState.WAVE) {
            beforePause = state;
            state = GameState.PAUSED;
        }
    }

    /** Starts a fresh game on the same level after victory or defeat. */
    public void restart() {
        if (state != GameState.VICTORY && state != GameState.GAME_OVER) {
            return;
        }
        player = new Player(startingGold, startingLives, 0);
        lastWaveBonus = 0;
        clearObjects();
        waves.reset();
        secondsToNextWave = GameConfig.FIRST_WAVE_DELAY;
        stats.reset();
        hitVariant = 0;
        beforePause = GameState.BUILD;
        state = GameState.BUILD;
    }

    private void clearObjects() {
        enemies.clear();
        towers.clear();
        projectiles.clear();
        effects.clear();
    }

    private void requireBuildPhase() throws InvalidActionException {
        if (state != GameState.BUILD) {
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
        clearObjects();
        for (Tower tower : rebuilt) {
            towers.add(tower);
        }
        towers.commit();
        player = new Player(data.getGold(), data.getLives(), data.getScore());
        stats.restore(data.getKills(), data.getEscaped(), data.getWavesCleared());
        waves.restore(data.getWave());
        hitVariant = 0;
        secondsToNextWave = data.getWave() == 0 ? GameConfig.FIRST_WAVE_DELAY : GameConfig.NEXT_WAVE_DELAY;
    }

    /** Returns the rules active in this world. */
    public Modifier getModifier() {
        return modifier;
    }

    /** Returns the price of placing a tower. */
    public int getBuildCost(TowerType type) {
        return modifier.buildCost(type, type.getCost());
    }

    /** Returns the range of a newly built tower. */
    public double getBuildRange(TowerType type) {
        return modifier.towerRange(type, type.getRange());
    }

    /** Returns the gold bonus paid for the most recently cleared wave. */
    public int getLastWaveBonus() {
        return lastWaveBonus;
    }

    /** Returns the loaded map. */
    public GameMap getMap() {
        return map;
    }

    /** Returns the player who owns this game's resources. */
    public Player getPlayer() {
        return player;
    }

    /** Returns the current game phase. */
    public GameState getState() {
        return state;
    }

    /** Returns a read-only view of the enemies in insertion order. */
    public List<Enemy> getEnemies() {
        return enemies.getObjects();
    }

    /** Adds an enemy between frames or during the spawn step. */
    public void addEnemy(Enemy enemy) {
        enemies.add(enemy);
        enemies.commit();
    }

    /** Returns a read-only view of towers in placement order. */
    public List<Tower> getTowers() {
        return towers.getObjects();
    }

    /** Returns a read-only view of projectiles in launch order. */
    public List<Projectile> getProjectiles() {
        return projectiles.getObjects();
    }

    /** Queues a projectile to join at the end of this frame. */
    public void addProjectile(Projectile projectile) {
        projectiles.add(projectile);
    }

    /** Queues an effect for the end of the simulation step. */
    public void addEffect(VisualEffect effect) {
        effects.add(effect);
    }

    /** Returns a read-only view of active effects in drawing order. */
    public List<VisualEffect> getEffects() {
        return effects.getObjects();
    }

    /** Returns whether the tile is buildable and unoccupied. */
    public boolean canPlace(int col, int row) {
        return placementProblem(col, row) == null;
    }

    /** Reports the reason a tile cannot be used for building. */
    public void checkPlacement(int col, int row) throws InvalidPlacementException {
        String problem = placementProblem(col, row);
        if (problem != null) {
            throw new InvalidPlacementException(problem);
        }
    }

    /** Builds a tower after its tile and payment have been accepted. */
    public Tower placeTower(TowerType type, int col, int row)
            throws InvalidPlacementException, InsufficientGoldException {
        checkPlacement(col, row);
        player.spend(getBuildCost(type));
        Tower tower = type.create(col, row, modifier);
        towers.add(tower);
        towers.commit();
        addEffect(Burst.dust(tower.getX(), tower.getY()));
        return tower;
    }

    /** Pays for the next level and upgrades the selected tower. */
    public void upgradeTower(Tower tower) throws InvalidActionException, InsufficientGoldException {
        checkTowerAction(tower);
        if (tower.isMaxLevel()) {
            throw new InvalidActionException("This tower is already at its maximum level.");
        }
        player.spend(tower.getUpgradeCost());
        tower.upgrade();
    }

    /** Finds the first matching level-three neighbour in fusion priority order. */
    public Optional<Tower> findFusionPartner(Tower tower) {
        if (tower.getLevel() == GameConfig.MAX_TOWER_LEVEL) {
            for (int[] offset : FUSION_OFFSETS) {
                Tower partner = getTowerAt(tower.getCol() + offset[0], tower.getRow() + offset[1]);
                if (partner != null && partner.getType() == tower.getType()
                        && partner.getLevel() == GameConfig.MAX_TOWER_LEVEL) {
                    return Optional.of(partner);
                }
            }
        }
        return Optional.empty();
    }

    /** Merges the selected tower and its first eligible neighbour into one Elite tower. */
    public void fuseTower(Tower tower) throws InvalidActionException {
        checkTowerAction(tower);
        if (tower.isElite()) {
            throw new InvalidActionException("This tower is already Elite.");
        }
        if (tower.getLevel() < GameConfig.MAX_TOWER_LEVEL) {
            throw new InvalidActionException("Upgrade this tower to level 3 before fusing.");
        }
        Tower partner = findFusionPartner(tower).orElseThrow(() ->
                new InvalidActionException("Fusion needs an adjacent level 3 tower of the same type."));
        tower.fuseWith(partner);
        partner.markDead();
        towers.commit();
        showFusion(tower);
        showFusion(partner);
    }

    private void showFusion(Tower tower) {
        addEffect(Burst.dust(tower.getX(), tower.getY()));
        addEffect(Particles.hit(tower.getX(), tower.getY(), hitVariant));
    }

    /** Removes the selected tower and returns the gold credited to the player. */
    public int sellTower(Tower tower) throws InvalidActionException {
        checkTowerAction(tower);
        int refund = tower.getSellValue();
        tower.markDead();
        towers.commit();
        player.earn(refund);
        return refund;
    }

    private void checkTowerAction(Tower tower) throws InvalidActionException {
        if (state != GameState.BUILD && state != GameState.WAVE) {
            throw new InvalidActionException("Tower actions require the build phase or an active wave.");
        }
        if (!getTowers().contains(tower)) {
            throw new InvalidActionException("Select a tower on the map.");
        }
    }

    private String placementProblem(int col, int row) {
        if (state == GameState.PAUSED) {
            return "Resume the game to build.";
        }
        if (state == GameState.VICTORY || state == GameState.GAME_OVER) {
            return "Restart the game to build.";
        }
        if (col < 0 || row < 0 || col >= GameConfig.MAP_COLS || row >= GameConfig.MAP_ROWS) {
            return "Choose a tile inside the map.";
        }
        TileType tile = map.getTile(col, row);
        if (tile.isWalkable()) {
            return "Keep the path clear for enemies.";
        }
        if (!tile.isBuildable()) {
            return "This tile is blocked.";
        }
        return getTowerAt(col, row) == null ? null : "A tower already occupies this tile.";
    }

    /** Returns the tower on the given tile, or null for an empty tile. */
    public Tower getTowerAt(int col, int row) {
        for (Tower tower : getTowers()) {
            if (tower.getCol() == col && tower.getRow() == row) {
                return tower;
            }
        }
        return null;
    }

    /** Applies damage and credits the player once when a living enemy is defeated. */
    public void damageEnemy(Enemy enemy, int amount) {
        int lost = enemy.takeDamage(amount);
        hitVariant++;
        addEffect(Burst.hit(enemy.getX(), enemy.getY()));
        if (enemy.getHp() == 0 && enemy.isAlive()) {
            enemy.markDead();
            int gold = modifier.killReward(enemy.getReward());
            player.earn(gold);
            player.addScore(enemy.getReward() * GameConfig.SCORE_PER_REWARD_GOLD);
            addEffect(SpriteEffect.death(enemy.getX(), enemy.getY(), enemy.getSprite(),
                    enemy.getHeading(), enemy.isMirrored()));
            addEffect(Particles.death(enemy.getX(), enemy.getY(), hitVariant));
            addEffect(Burst.death(enemy.getX(), enemy.getY()));
            addEffect(FloatingText.gold(enemy.getX(), enemy.getY(), gold));
            for (GameListener listener : listeners) {
                listener.onEnemyKilled(enemy);
            }
        }
        addEffect(FloatingText.damage(enemy.getX(), enemy.getY(), lost, hitVariant));
    }

    /** Returns the current hit number for visual patterns. */
    public int getHitVariant() {
        return hitVariant;
    }

    /** Queues the shell impact effects and announces the blast to listeners. */
    public void blast(double x, double y) {
        addEffect(SpriteEffect.explosion(x, y));
        addEffect(Burst.blast(x, y, modifier.blastRadius(GameConfig.BLAST_RADIUS)));
        addEffect(Particles.debris(x, y, hitVariant));
        for (GameListener listener : listeners) {
            listener.onBlast(x, y);
        }
    }

    /** Charges the escape cost and marks the enemy for removal. */
    public void enemyEscaped(Enemy enemy) {
        player.loseLives(enemy.getLivesCost());
        enemy.markDead();
        addEffect(Burst.baseHit(enemy.getX(), enemy.getY()));
        addEffect(FloatingText.livesLost(enemy.getX(), enemy.getY(), enemy.getLivesCost()));
        for (GameListener listener : listeners) {
            listener.onEnemyEscaped(enemy);
        }
    }

    /** Advances the active simulation by dt seconds and resolves the end of the frame. */
    public void update(double dt) {
        if (state != GameState.BUILD && state != GameState.WAVE) {
            return;
        }
        if (state == GameState.BUILD && autoStart) {
            secondsToNextWave -= dt;
            if (secondsToNextWave <= GameConfig.TIME_EPSILON) {
                startNextWave();
            }
        }
        if (state == GameState.WAVE) {
            waves.update(dt, this);
        }
        enemies.updateAll(dt, this);
        towers.updateAll(dt, this);
        projectiles.updateAll(dt, this);
        effects.updateAll(dt, this);
        enemies.commit();
        towers.commit();
        projectiles.commit();
        effects.commit();
        if (state == GameState.WAVE && player.getLives() > 0
                && waves.isSpawningFinished() && getEnemies().isEmpty()) {
            clearWave();
        }
        if (player.getLives() == 0) {
            endGame(false);
        }
    }

    private void clearWave() {
        int wave = waves.getCurrentWave();
        int bonus = GameConfig.WAVE_GOLD_BASE + GameConfig.WAVE_GOLD_PER_WAVE * wave;
        lastWaveBonus = modifier.waveBonus(bonus, player.getGold());
        player.earn(lastWaveBonus);
        player.addScore(GameConfig.SCORE_PER_WAVE * wave);
        for (GameListener listener : listeners) {
            listener.onWaveCleared(wave);
        }
        if (wave == waves.getTotalWaves()) {
            player.addScore(player.getLives() * GameConfig.VICTORY_SCORE_PER_LIFE);
            endGame(true);
        } else {
            state = GameState.BUILD;
            secondsToNextWave = GameConfig.NEXT_WAVE_DELAY;
        }
    }

    private void endGame(boolean victory) {
        state = victory ? GameState.VICTORY : GameState.GAME_OVER;
        for (GameListener listener : listeners) {
            listener.onGameEnded(victory);
        }
    }
}
