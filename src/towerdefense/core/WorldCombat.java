/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Updates combat objects and resolves hits, escapes and queued births.
 */
package towerdefense.core;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import towerdefense.climb.ClimbConfig;
import towerdefense.climb.enemy.ClimbEnemy;
import towerdefense.climb.tower.ClimbAuras;
import towerdefense.climb.tower.ClimbTower;
import towerdefense.climb.tower.FireField;
import towerdefense.entity.GameObjectManager;
import towerdefense.entity.enemy.Enemy;
import towerdefense.entity.enemy.DamageKind;
import towerdefense.entity.fx.Burst;
import towerdefense.entity.fx.FloatingText;
import towerdefense.entity.fx.Particles;
import towerdefense.entity.fx.SpriteEffect;
import towerdefense.entity.fx.VisualEffect;
import towerdefense.entity.projectile.Projectile;
import towerdefense.entity.tower.Tower;

/** Updates combat objects and resolves hits, escapes and queued births. */
final class WorldCombat {
    private final World world;
    private final List<GameListener> listeners;
    private final List<Enemy> births = new ArrayList<>();
    private final FireField fire = new FireField();
    private final ArrayDeque<Enemy> deaths = new ArrayDeque<>();
    private final GateCrossings gates;
    private boolean wardenKilled;
    private boolean resolvingDeaths;
    private boolean updating;
    private boolean climbCombat;
    private int nextSpawnId;
    private int hitVariant;
    private final GameObjectManager<Tower> towers;
    private final GameObjectManager<Enemy> enemies = new GameObjectManager<>();
    private final GameObjectManager<Projectile> projectiles = new GameObjectManager<>();
    private final GameObjectManager<VisualEffect> effects = new GameObjectManager<>();

    WorldCombat(World world, GameObjectManager<Tower> towers, List<GameListener> listeners,
                boolean climbCombat) {
        this.world = world;
        this.towers = towers;
        this.listeners = listeners;
        this.climbCombat = climbCombat;
        gates = new GateCrossings(world, listeners);
    }

    boolean usesClimbOrder() {
        return climbCombat;
    }

    boolean isClear() {
        return births.isEmpty() && enemies.getObjects().isEmpty();
    }

    FireField getFireField() {
        return fire;
    }

    void clearProjectiles() {
        projectiles.clear();
    }

    boolean wardenKilled() {
        return wardenKilled;
    }

    boolean wardenEscaped() {
        return gates.wardenEscaped();
    }

    void waveCleared() {
        projectiles.clear();
        fire.clear();
        for (Tower tower : getTowers()) {
            ((ClimbTower) tower).resetClock(world, false);
        }
        effects.commit();
        for (VisualEffect effect : effects.getObjects()) effect.waveCleared();
        effects.commit();
    }

    void clear() {
        gates.reset();
        wardenKilled = false;
        enemies.clear();
        births.clear();
        deaths.clear();
        fire.clear();
        nextSpawnId = 0;
        hitVariant = 0;
        towers.clear();
        projectiles.clear();
        effects.clear();
    }

    /** Returns a read-only view of the enemies in insertion order. */
    List<Enemy> getEnemies() {
        return enemies.getObjects();
    }

    /** Adds an enemy between frames or during the spawn step. */
    void addEnemy(Enemy enemy) {
        climbCombat |= enemy instanceof ClimbEnemy;
        enemy.admit(nextSpawnId++, this::enemyKilled);
        enemies.add(enemy);
        enemies.commit();
        for (GameListener listener : listeners) listener.onEnemySpawned(enemy);
    }

    /** Queues a split or summon for the frame boundary before wave clearance. */
    void queueEnemy(Enemy enemy) {
        if (!wardenKilled) births.add(enemy);
    }

    /** Returns a read-only view of towers in placement order. */
    List<Tower> getTowers() {
        return towers.getObjects();
    }

    /** Returns a read-only view of projectiles in launch order. */
    List<Projectile> getProjectiles() {
        return projectiles.getObjects();
    }

    /** Queues a projectile to join at the end of this frame. */
    void addProjectile(Projectile projectile) {
        projectiles.add(projectile);
    }

    /** Queues an effect for the end of the simulation step. */
    void addEffect(VisualEffect effect) {
        if (!world.isOffscreenPlayback()) effects.add(effect);
    }

    /** Returns a read-only view of active effects in drawing order. */
    List<VisualEffect> getEffects() {
        return effects.getObjects();
    }

    /** Applies damage and credits the player once when a living enemy is defeated. */
    void damageEnemy(Enemy enemy, int amount) {
        damageEnemy(enemy, amount, DamageKind.HIT, null);
    }

    /** Applies first-hit rules to a direct strike at the moment of contact. */
    void strike(Enemy enemy, double amount, DamageKind kind, Tower source) {
        if (enemy.isTargetable()) {
            if (enemy.getStatus().consumeFirstHit()) {
                amount = world.getModifier().firstHitDamage(amount);
            }
            if (amount > 0) {
                damageEnemy(enemy, amount, kind, source);
            }
        }
    }

    /** Resolves a sourced hit using the floor's execution threshold. */
    void damageEnemy(Enemy enemy, double amount, DamageKind kind, Tower source) {
        if (!enemy.isTargetable()) {
            return;
        }
        if (kind == DamageKind.HIT) {
            hitVariant++;
            addEffect(Burst.hit(enemy.getX(), enemy.getY()));
        }
        double lost = enemy.takeDamage(amount, kind, source, world.getModifier().executionThreshold(enemy));
        if (kind == DamageKind.HIT) {
            addEffect(FloatingText.damage(enemy.getX(), enemy.getY(), (int) Math.ceil(lost), hitVariant));
        }
        for (GameListener listener : listeners) {
            listener.onEnemyDamaged(enemy, source, lost);
        }
    }

    private void enemyKilled(Enemy enemy) {
        if (world.isClimbBattle() && enemy.endsRunAtGate()) {
            wardenKilled = true;
            world.creditSummitImps();
            for (Enemy other : getEnemies()) other.markDead();
            births.clear();
        }
        deaths.addLast(enemy);
        if (!resolvingDeaths) {
            resolvingDeaths = true;
            while (!deaths.isEmpty()) {
                settleKill(deaths.removeFirst());
            }
            resolvingDeaths = false;
            if (wardenKilled && !updating) {
                enemies.commit();
                world.finishSummit();
            }
        }
    }

    private int bounty(Enemy enemy) {
        if (enemy.isSummoned()) {
            return 0;
        }
        int gold = world.getModifier().killReward(enemy.getReward());
        Tower killer = enemy.getKiller();
        if (climbCombat && killer != null && killer.isAlive()) {
            ClimbTower banner = ClimbAuras.titheOwner(world, killer);
            if (banner != null) {
                banner.creditTitheKill();
                gold += ClimbConfig.TITHE_GOLD;
            }
        }
        return gold;
    }

    private void settleKill(Enemy enemy) {
        int gold = bounty(enemy);
        world.getPlayer().earn(gold);
        if (world.isClimbBattle() && enemy.isBoss()) {
            world.getPlayer().heal(world.getModifier().bossKillHealing(0));
        }
        world.getPlayer().addScore(enemy.getScoreGold() * GameConfig.SCORE_PER_REWARD_GOLD);
        addEffect(SpriteEffect.death(enemy.getX(), enemy.getY(), enemy.getSprite(),
                enemy.getHeading(), enemy.isMirrored()));
        addEffect(Particles.death(enemy.getX(), enemy.getY(), hitVariant));
        addEffect(Burst.death(enemy.getX(), enemy.getY()));
        addEffect(FloatingText.gold(enemy.getX(), enemy.getY(), gold));
        enemy.getStatus().spreadPoison(world);
        world.getModifier().deathEffect(enemy, world);
        enemy.onDeath(world);
        for (GameListener listener : listeners) {
            listener.onEnemyKilled(enemy);
        }
    }

    /** Returns the current hit number for visual patterns. */
    int getHitVariant() {
        return hitVariant;
    }

    /** Queues the shell impact effects and announces the blast to listeners. */
    void blast(double x, double y) {
        blast(x, y, world.getModifier().blastRadius(GameConfig.BLAST_RADIUS));
    }

    void blast(double x, double y, double radius) {
        addEffect(SpriteEffect.explosion(x, y));
        addEffect(Burst.blast(x, y, radius));
        addEffect(Particles.debris(x, y, hitVariant));
        for (GameListener listener : listeners) {
            listener.onBlast(x, y);
        }
    }

    /** Charges the escape cost and marks the enemy for removal. */
    void enemyEscaped(Enemy enemy) {
        gates.cross(enemy);
    }

    void update(double dt) {
        updating = true;
        for (Enemy child : births) {
            addEnemy(child);
        }
        births.clear();
        if (climbCombat) {
            climbStep(dt);
        } else {
            for (Tower tower : getTowers()) {
                tower.advanceFreeze();
            }
            enemies.updateAll(dt, world);
            towers.updateAll(dt, world);
            projectiles.updateAll(dt, world);
        }
        effects.updateAll(dt, world);
        enemies.commit();
        towers.commit();
        projectiles.commit();
        effects.commit();
        updating = false;
    }

    private void climbStep(double dt) {
        for (Enemy enemy : getEnemies()) {
            if (enemy.isAlive()) {
                enemy.resolveAbility(world);
            }
        }
        ClimbAuras.evaluate(world);
        projectiles.updateAll(dt, world);
        towers.updateAll(dt, world);
        for (Enemy enemy : getEnemies()) {
            enemy.applyPoison(world);
        }
        fire.update(world);
        for (Enemy enemy : getEnemies()) {
            if (enemy.isTargetable()) {
                ClimbAuras.damage(world, enemy);
            }
        }
        gates.beginMovement();
        for (Enemy enemy : getEnemies()) {
            if (enemy.isAlive()) {
                enemy.finishStep(dt, world);
            }
        }
        gates.finishMovement();
        for (Tower tower : getTowers()) {
            tower.advanceFreeze();
        }
    }
}
