/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Checks enemy abilities and frame-boundary combat in the climb simulation.
 */
package towerdefense.test;

import java.util.List;
import towerdefense.climb.ClimbConfig.Form;
import towerdefense.core.GameConfig;
import towerdefense.core.GameState;
import towerdefense.core.Modifier;
import towerdefense.core.ModifierSet;
import towerdefense.core.SpawnGroup;
import towerdefense.core.World;
import towerdefense.effect.SlowEffect;
import towerdefense.entity.Sprite;
import towerdefense.entity.enemy.DamageKind;
import towerdefense.entity.enemy.Enemy;
import towerdefense.entity.projectile.Arrow;
import towerdefense.entity.tower.ArrowTower;
import towerdefense.entity.tower.Tower;
import towerdefense.entity.tower.TowerType;
import towerdefense.map.GameMap;
import towerdefense.map.PathRoute;

/** Enemy-side combat scenarios run by ClimbSimulation. */
final class ClimbCombatChecks {
    private final GameMap map;
    private final PathRoute lane;

    ClimbCombatChecks(GameMap map) {
        this.map = map;
        lane = map.getRoute();
    }

    void run() throws Exception {
        damage();
        poison();
        control();
        phasing();
        healing();
        splits();
        warden();
        giant();
        inheritedStats();
        summonOnLethalTick();
        execution();
    }

    private Enemy add(World world, Form form) {
        Enemy enemy = form.spawn(lane, 1, 1, 1, 1);
        world.addEnemy(enemy);
        return enemy;
    }

    private void near(double actual, double expected) {
        assert Math.abs(actual - expected) < 1e-8 : actual + " expected " + expected;
    }

    private void damage() {
        World world = new World(map, List.of());
        Enemy shield = add(world, Form.SHIELDBEARER);
        Enemy raider = add(world, Form.RAIDER);
        for (Enemy enemy : world.getEnemies()) {
            enemy.getStatus().expose(.10, 2);
            enemy.getStatus().expose(.05, 4);
            world.damageEnemy(enemy, 52);
        }
        near(shield.getShield(), 62.8);
        near(shield.getExactHp(), 260);
        near(raider.getExactHp(), raider.getExactMaxHp() - 53.9);
        world.update(2.99);
        near(shield.getShield(), 62.8);
        world.update(.01 + GameConfig.STEP);
        near(shield.getShield(), 120);
        world.damageEnemy(shield, 200);
        near(shield.getShield(), 0);
        near(shield.getExactHp(), 170);
        shield.getStatus().poison(2, 4, true, null);
        world.update(3);
        near(shield.getShield(), 0);
        world.update(1 + GameConfig.STEP);
        near(shield.getShield(), 120);
        System.out.println("C6 PASS");
    }

    private void poison() {
        World world = new World(map, List.of());
        Enemy shield = add(world, Form.SHIELDBEARER);
        Tower source = new ArrowTower(0, 0, world.getModifier());
        world.damageEnemy(shield, 25);
        shield.getStatus().poison(10, 2, false, null);
        world.update(1);
        shield.getStatus().poison(10, 3, false, source);
        world.update(2);
        near(shield.getExactHp(), 230);
        near(shield.getShield(), 95);
        near(shield.getStatus().getPoisonLeft(), 1);
        shield.getStatus().poison(500, 1, true, source);
        world.update(1);
        world.damageEnemy(shield, 1000);
        assert shield.getKiller() == source && world.getStats().getKills() == 1;
        System.out.println("C7 PASS");
    }

    private void control() {
        World world = new World(map, List.of());
        Enemy goblin = add(world, Form.GOBLIN);
        Enemy stalker = add(world, Form.SNOW_STALKER);
        for (Enemy enemy : world.getEnemies()) {
            enemy.applyEffect(new SlowEffect(.5, 1));
            enemy.applyEffect(new SlowEffect(.7, 3));
        }
        near(goblin.getCurrentSpeed(), .8);
        world.update(1);
        near(goblin.getCurrentSpeed(), 1.6 * .7);
        for (Enemy enemy : world.getEnemies()) {
            enemy.freeze(2);
            enemy.stun(.5);
        }
        world.update(1);
        near(goblin.getCurrentSpeed(), 0);
        near(stalker.getCurrentSpeed(), 2.6);
        stalker.getStatus().expose(.2, 1);
        world.damageEnemy(stalker, 10);
        near(stalker.getExactHp(), 58);
        System.out.println("C8 PASS");
    }

    private void phasing() {
        World world = new World(map, List.of());
        Enemy wraith = add(world, Form.WRAITH);
        wraith.applyEffect(new SlowEffect(.5, 3));
        wraith.getStatus().poison(5, 4, false, null);
        world.update(2);
        assert !wraith.isTargetable();
        for (DamageKind kind : DamageKind.values()) {
            world.damageEnemy(wraith, 100, kind, null);
        }
        world.update(1.2);
        assert wraith.isTargetable();
        near(wraith.getExactHp(), 130);
        near(wraith.getStatus().getPoisonLeft(), .8);
        near(wraith.getCurrentSpeed(), 1.7);
        world.update(.2);
        near(wraith.getExactHp(), 129);
        System.out.println("C9 PASS");
    }

    private void healing() {
        World world = new World(map, List.of());
        Enemy near = add(world, Form.GOBLIN);
        Enemy far = add(world, Form.GOBLIN);
        far.update(3, world);
        Enemy shaman = add(world, Form.SHAMAN);
        for (Enemy enemy : world.getEnemies()) {
            world.damageEnemy(enemy, 20);
        }
        world.update(2 + GameConfig.STEP);
        near(near.getExactHp(), 35 + 55 * .08);
        near(far.getExactHp(), 35);
        near(shaman.getExactHp(), 70);
        Enemy treant = add(world, Form.ELDER_TREANT);
        world.damageEnemy(treant, 50);
        treant.freeze(4);
        treant.applyEffect(new SlowEffect(.5, 4));
        near(treant.getCurrentSpeed(), .3);
        world.update(.5);
        near(treant.getExactHp(), 2355.8);
        System.out.println("C10 PASS");
    }

    private void splits() {
        World world = new World(map, List.of(new SpawnGroup(1, Form.MAGMA_COLOSSUS, 1, 0, 0, 1, false)));
        world.startNextWave();
        world.update(.5);
        Enemy parent = world.getEnemies().get(0);
        double position = parent.getDistanceTravelled();
        world.damageEnemy(parent, 10000);
        world.damageEnemy(parent, 10000);
        world.update(GameConfig.STEP);
        assert world.getState() == GameState.WAVE && world.getEnemies().size() == 2;
        for (Enemy blob : world.getEnemies()) {
            assert blob.getSprite() == Sprite.MAGMA_BLOB && blob.getMaxHp() == 540;
            near(blob.getDistanceTravelled(), position + blob.getSpeed() * GameConfig.STEP);
            world.damageEnemy(blob, 1000);
        }
        world.update(GameConfig.STEP);
        assert world.getState() == GameState.WAVE && world.getEnemies().size() == 4;
        for (Enemy child : world.getEnemies()) {
            near(child.getExactHp(), 180);
            assert child.getRoute() == lane && child.getReward() == 2;
            world.damageEnemy(child, 1000);
        }
        world.update(GameConfig.STEP);
        assert world.getState() == GameState.VICTORY && world.getStats().getKills() == 7;
        System.out.println("C11 PASS");
    }

    private void warden() {
        World world = new World(map, List.of(new SpawnGroup(1, Form.SPIRE_WARDEN, 1, 0, 0, 1, false)));
        world.startNextWave();
        world.update(8 + 2 * GameConfig.STEP);
        Enemy warden = world.getEnemies().get(0);
        assert warden.endsRunAtGate() && world.getEnemies().size() == 3;
        for (Enemy ghost : world.getEnemies().subList(1, 3)) {
            assert ghost.getReward() == 0 && ghost.getScoreGold() == 0 && ghost.getRoute() == warden.getRoute();
            near(ghost.getExactHp(), 140);
            near(ghost.getDistanceTravelled(), 8 * .45 + ghost.getSpeed() * GameConfig.STEP);
        }
        warden.freeze(5);
        double half = warden.getExactMaxHp() / 2;
        world.damageEnemy(warden, half + 8, DamageKind.HIT, null);
        near(warden.getExactHp(), half);
        near(warden.getCurrentSpeed(), .45 * 1.5);
        warden.stun(5);
        warden.applyEffect(new SlowEffect(.2, 5));
        near(warden.getCurrentSpeed(), .45 * 1.5);
        world.damageEnemy(warden, 10);
        near(warden.getExactHp(), half - 10);
        world.damageEnemy(warden, 10000);
        world.update(GameConfig.STEP);
        assert world.getState() == GameState.WAVE;
        System.out.println("C12 PASS");
    }

    private void inheritedStats() {
        World world = new World(map, List.of());
        PathRoute second = map.getLanes().get(1);
        Enemy blob = Form.MAGMA_BLOB.spawn(second, 2, 2, 1.35, 1.25);
        world.addEnemy(blob);
        assert blob.getMaxHp() == 305;
        world.update(1);
        double position = blob.getDistanceTravelled();
        blob.getStatus().poison(20000, 1, false, null);
        world.update(2 * GameConfig.STEP);
        assert world.getEnemies().size() == 2;
        for (Enemy child : world.getEnemies()) {
            near(child.getExactMaxHp(), 305.0 / 3);
            near(child.getDistanceTravelled(), position + child.getSpeed() * GameConfig.STEP);
            near(child.getSpeed(), 1.8 * 1.25);
            assert child.getMaxHp() == 102 && child.getRoute() == second;
        }
        Enemy shield = Form.SHIELDBEARER.spawn(second, 2, 2, 1.35, 1.25);
        assert shield.getShieldCapacity() == Math.round(120 * 1.1 * 1.14 * 1.35);
        Enemy boss = Form.ELDER_TREANT.spawn(second, 3, 4, 1.35, 1);
        assert boss.getHp() == 3240;
        System.out.println("C14 PASS");
    }

    private void summonOnLethalTick() {
        SpawnGroup group = new SpawnGroup(1, Form.SPIRE_WARDEN, 1, 0, 0, 10, false);
        World world = new World(map, List.of(group));
        world.startNextWave();
        world.update(8 - GameConfig.STEP);
        Enemy boss = world.getEnemies().get(0);
        Tower source = new ArrowTower(0, 0, world.getModifier());
        world.addProjectile(new Arrow(boss.getX(), boss.getY(), boss, 10000, source));
        world.update(GameConfig.STEP);
        world.update(GameConfig.STEP);
        assert !boss.isAlive() && boss.getKiller() == source;
        assert world.getState() == GameState.WAVE && world.getEnemies().isEmpty();
        world.update(GameConfig.STEP);
        assert world.getEnemies().size() == 2;
        for (Enemy ghost : world.getEnemies()) {
            assert ghost.getSprite() == Sprite.WRAITH && ghost.getReward() == 0 && ghost.getScoreGold() == 0;
            assert ghost.getHp() == Math.round(140 * (1 + .14 * 9));
            near(ghost.getDistanceTravelled(), boss.getDistanceTravelled() + ghost.getSpeed() * GameConfig.STEP);
        }
        System.out.println("C15 PASS");
    }

    private void execution() {
        Modifier threshold = new Modifier() {
            /** Sets the regular and boss execution fractions for this test. */
            @Override
            public double executionThreshold(Enemy enemy) {
                return enemy.isBoss() ? .05 : .15;
            }
        };
        World world = new World(map, List.of(), new ModifierSet(List.of(threshold)), 0, 1, 0);
        Enemy enemy = add(world, Form.GOBLIN);
        world.damageEnemy(enemy, 46);
        assert enemy.isAlive() && enemy.getHp() == 9;
        Tower source = new ArrowTower(0, 0, world.getModifier());
        world.damageEnemy(enemy, 1, DamageKind.HIT, source);
        assert !enemy.isAlive() && enemy.getKiller() == source;
        System.out.println("C16 PASS");
    }

    private void giant() throws Exception {
        World world = new World(map, List.of());
        Enemy giant = add(world, Form.FROST_GIANT);
        world.update(7);
        Tower close = world.placeTower(TowerType.ARROW, 4, 2);
        Tower far = world.placeTower(TowerType.ARROW, 12, 2);
        world.update(GameConfig.STEP);
        assert close.isFrozen() && !close.canProjectAura() && !far.isFrozen();
        giant.freeze(2);
        near(giant.getCurrentSpeed(), .55);
        for (int i = 0; i < 148; i++) {
            world.update(GameConfig.STEP);
        }
        assert close.isFrozen() && world.getProjectiles().isEmpty();
        world.update(GameConfig.STEP);
        assert !close.isFrozen() && close.canProjectAura();
        System.out.println("C13 PASS");
    }
}
