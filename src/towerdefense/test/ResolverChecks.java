/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Exercises sourced tower hits, queued deaths and mastery payouts.
 */
package towerdefense.test;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import towerdefense.climb.ClimbConfig.Form;
import towerdefense.climb.tower.Mastery;
import towerdefense.core.GameConfig;
import towerdefense.core.Modifier;
import towerdefense.core.ModifierSet;
import towerdefense.core.SpawnGroup;
import towerdefense.core.World;
import towerdefense.entity.enemy.DamageKind;
import towerdefense.entity.enemy.Enemy;
import towerdefense.entity.tower.Tower;
import towerdefense.entity.tower.TowerType;
import towerdefense.io.MapLoader;
import towerdefense.map.GameMap;

/** Integration fixtures for the order of damage and kill events. */
final class ResolverChecks {
    private final GameMap map;

    ResolverChecks() throws Exception {
        map = MapLoader.loadClimb(new File("data/maps/climb/mill_stream.txt"));
    }

    void run() throws Exception {
        firstHit();
        chainedDeaths();
        plague();
        poisonTithe();
        napalmTithe();
        timedWraith();
    }

    private World floor(Modifier modifier) {
        List<TowerType> unlocked = List.of(TowerType.BALLISTA, TowerType.VENOM_SPIRE,
                TowerType.WAR_BANNER, TowerType.BOMBARD, TowerType.TESLA_COIL);
        SpawnGroup later = new SpawnGroup(1, Form.GOBLIN, 1, 1, 100, 1, false);
        World world = World.climb(map, List.of(later), new ModifierSet(List.of(modifier)), 1, 20, false, unlocked);
        world.getPlayer().earn(2000);
        return world;
    }

    private Enemy spawn(World world, Form form) {
        Enemy enemy = form.spawn(map.getRoute(), 1, 1, 1, 0);
        world.addEnemy(enemy);
        return enemy;
    }

    private Tower master(World world, TowerType type, int column, Mastery choice) throws Exception {
        Tower tower = world.placeTower(type, column, 2);
        world.upgradeTower(tower);
        world.upgradeTower(tower);
        world.masterTower(tower, choice);
        return tower;
    }

    private void firstHit() throws Exception {
        World world = floor(new Modifier() {
            /** Doubles the first tower hit in the resolver fixture. */
            @Override
            public double firstHitDamage(double amount) {
                return amount * 2;
            }
        });
        Tower tower = world.placeTower(TowerType.BALLISTA, 1, 2);
        Enemy shield = spawn(world, Form.SHIELDBEARER);
        world.strike(shield, 52, DamageKind.HIT, tower);
        near(shield.getShield(), 16);
        world.strike(shield, 52, DamageKind.HIT, tower);
        near(shield.getShield(), 0);
        near(shield.getExactHp(), 224);
        Enemy dosed = spawn(world, Form.RAIDER);
        world.strike(dosed, 0, DamageKind.HIT, tower);
        world.strike(dosed, 10, DamageKind.HIT, tower);
        near(dosed.getExactHp(), dosed.getExactMaxHp() - 7);
        Enemy ghost = spawn(world, Form.WRAITH);
        ghost.update(2, world);
        world.strike(ghost, 10, DamageKind.HIT, tower);
        ghost.update(1.2, world);
        world.strike(ghost, 10, DamageKind.HIT, tower);
        near(ghost.getExactHp(), 120);
        System.out.println("C50 PASS");
    }

    private void chainedDeaths() {
        List<Integer> processed = new ArrayList<>();
        World world = floor(new Modifier() {
            /** Applies the resolver fixture's explosion at the deceased enemy's position. */
            @Override
            public void deathEffect(Enemy dead, World board) {
                processed.add(dead.getSpawnId());
                for (Enemy other : board.getEnemies()) {
                    if (other.isTargetable() && Math.hypot(other.getX() - dead.getX(), other.getY() - dead.getY()) <= 1) {
                        board.damageEnemy(other, dead.getExactMaxHp() * .1, DamageKind.BYPASS_ARMOR, null);
                    }
                }
            }
        });
        Enemy first = Form.GOBLIN.spawn(map.getRoute(), 3, 4, 1, 0);
        world.addEnemy(first);
        Enemy neighbour = spawn(world, Form.GOBLIN);
        Enemy witness = spawn(world, Form.RAIDER);
        world.damageEnemy(neighbour, 50);
        world.damageEnemy(first, 92);
        assert processed.equals(List.of(0, 1));
        near(witness.getExactHp(), witness.getExactMaxHp() - 9.2 - 5.5);
        assert world.getStats().getKills() == 2;
        System.out.println("C51 PASS");
    }

    private void plague() throws Exception {
        World world = floor(Modifier.NONE);
        Tower source = master(world, TowerType.VENOM_SPIRE, 0, Mastery.PLAGUE);
        Enemy host = spawn(world, Form.GOBLIN);
        world.startNextWave();
        world.damageEnemy(host, 54.9, DamageKind.HIT, null);
        Enemy neighbour = spawn(world, Form.GOBLIN);
        Enemy stronger = spawn(world, Form.GOBLIN);
        int plagueRate = Boolean.getBoolean("climb.baseline") ? 17 : 22;
        stronger.getStatus().poison(plagueRate + 1, 2, true, source);
        world.update(GameConfig.STEP);
        assert host.getKiller() == source;
        near(neighbour.getExactHp(), 55 - plagueRate * GameConfig.STEP);
        near(neighbour.getStatus().getPoisonLeft(), 4 - GameConfig.STEP);
        near(stronger.getExactHp(), 55 - (plagueRate + 1) * GameConfig.STEP);
        assert stronger.getStatus().isCorroded();
        System.out.println("C52 PASS");
    }

    private void poisonTithe() throws Exception {
        World world = floor(Modifier.NONE);
        Tower source = world.placeTower(TowerType.VENOM_SPIRE, 1, 2);
        master(world, TowerType.WAR_BANNER, 0, Mastery.TITHE);
        master(world, TowerType.WAR_BANNER, 2, Mastery.TITHE);
        Enemy victim = spawn(world, Form.GOBLIN);
        world.damageEnemy(victim, 54.95, DamageKind.HIT, null);
        world.startNextWave();
        int wallet = world.getPlayer().getGold();
        world.update(GameConfig.STEP);
        assert victim.getKiller() == source;
        assert world.getPlayer().getGold() - wallet == 5;
        System.out.println("C53 PASS");
    }

    private void napalmTithe() throws Exception {
        World world = floor(Modifier.NONE);
        Tower source = master(world, TowerType.BOMBARD, 2, Mastery.NAPALM);
        Tower banner = master(world, TowerType.WAR_BANNER, 1, Mastery.TITHE);
        Enemy first = spawn(world, Form.GOBLIN);
        world.startNextWave();
        int wallet = world.getPlayer().getGold();
        world.update(.8 + GameConfig.STEP);
        assert first.getKiller() == source && world.getPlayer().getGold() == wallet + 5;
        Enemy second = spawn(world, Form.GOBLIN);
        world.damageEnemy(second, 54.91, DamageKind.HIT, null);
        world.update(GameConfig.STEP);
        assert second.getKiller() == source && world.getPlayer().getGold() == wallet + 10;
        banner.freeze(1);
        Enemy third = spawn(world, Form.GOBLIN);
        world.damageEnemy(third, 54.91, DamageKind.HIT, null);
        world.update(GameConfig.STEP);
        assert third.getKiller() == source && world.getPlayer().getGold() == wallet + 14;
        System.out.println("C54 PASS");
    }

    private void timedWraith() throws Exception {
        World world = floor(Modifier.NONE);
        Enemy ghost = spawn(world, Form.WRAITH);
        world.update(1.6);
        world.placeTower(TowerType.BOMBARD, 2, 2);
        world.startNextWave();
        world.update(GameConfig.STEP);
        assert world.getProjectiles().size() == 1;
        world.update(47 * GameConfig.STEP);
        Enemy witness = spawn(world, Form.GOBLIN);
        world.update(GameConfig.STEP);
        near(witness.getExactHp(), 10);
        near(ghost.getExactHp(), 140);
        assert ghost.getStatus().consumeFirstHit();

        world = floor(Modifier.NONE);
        ghost = spawn(world, Form.WRAITH);
        world.update(2.4);
        Tower bolt = world.placeTower(TowerType.BALLISTA, 0, 2);
        Tower coil = world.placeTower(TowerType.TESLA_COIL, 1, 2);
        for (Tower parent : List.of(bolt, coil)) {
            world.upgradeTower(parent);
            world.upgradeTower(parent);
        }
        Tower gun = world.fuseTowers(bolt, coil);
        world.startNextWave();
        world.update(.8);
        near(ghost.getExactHp(), 140);
        world.update(GameConfig.STEP);
        assert ghost.getKiller() == gun;
        System.out.println("C55 PASS");
    }

    private void near(double actual, double expected) {
        assert Math.abs(actual - expected) < 1e-8 : actual + " expected " + expected;
    }
}
