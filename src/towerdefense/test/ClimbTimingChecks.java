/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Checks simultaneous combat events at exact ticks.
 */
package towerdefense.test;

import java.util.List;
import towerdefense.climb.ClimbConfig.Form;
import towerdefense.core.GameConfig;
import towerdefense.core.World;
import towerdefense.entity.enemy.DamageKind;
import towerdefense.entity.enemy.Enemy;
import towerdefense.entity.projectile.Arrow;
import towerdefense.entity.tower.TowerType;
import towerdefense.entity.tower.Targeting;
import towerdefense.entity.tower.Tower;
import towerdefense.map.GameMap;

/** Timing and attribution fixtures for the fixed-step climb resolver. */
final class ClimbTimingChecks {
    private final GameMap map;

    ClimbTimingChecks(GameMap map) {
        this.map = map;
    }

    void run() {
        shieldDeadline();
        poisonTransfer();
        shieldTarget();
        poisonAtGate();
    }

    private Enemy spawn(World world, Form form) {
        Enemy enemy = form.spawn(map.getRoute(), 1, 1, 1, 1);
        world.addEnemy(enemy);
        return enemy;
    }

    private void shieldDeadline() {
        World world = new World(map, List.of());
        Enemy bearer = spawn(world, Form.SHIELDBEARER);
        world.damageEnemy(bearer, 120);
        world.update(2);
        world.damageEnemy(bearer, 10);
        bearer.getStatus().poison(1, 8, false, null);
        world.update(3 - GameConfig.STEP);
        assert bearer.getShield() == 0;
        world.addProjectile(new Arrow(bearer.getX(), bearer.getY(), bearer, 10));
        world.update(GameConfig.STEP);
        double before = bearer.getExactHp();
        world.update(GameConfig.STEP);
        assert bearer.getShield() == 0;
        near(bearer.getExactHp(), before - 10 - GameConfig.STEP);
        world.update(3);
        near(bearer.getShield(), 120);
        System.out.println("C17 PASS");
    }

    private void poisonTransfer() {
        World world = new World(map, List.of());
        Enemy bearer = spawn(world, Form.SHIELDBEARER);
        Tower first = TowerType.BALLISTA.create(0, 0, world.getModifier());
        Tower second = TowerType.BALLISTA.create(1, 0, world.getModifier());
        bearer.getStatus().poison(8, 4, false, first);
        world.update(1);
        bearer.getStatus().poison(12, 4, true, second);
        world.update(1);
        bearer.getStatus().poison(8, 4, false, first);
        near(bearer.getStatus().getPoisonLeft(), 3);
        assert bearer.getStatus().isCorroded();
        world.update(1);
        near(bearer.getExactHp(), 260 - 8 - 24);
        bearer.getStatus().poison(12, 4, false, first);
        near(bearer.getStatus().getPoisonLeft(), 4);
        assert !bearer.getStatus().isCorroded();
        world.damageEnemy(bearer, 227.5, DamageKind.POISON, second);
        world.update(3 * GameConfig.STEP);
        assert !bearer.isAlive() && bearer.getKiller() == first;
        assert world.getStats().getKills() == 1;
        System.out.println("C18 PASS");
    }

    private void shieldTarget() {
        World world = new World(map, List.of());
        Enemy shaman = spawn(world, Form.SHAMAN);
        Enemy bearer = spawn(world, Form.SHIELDBEARER);
        Tower tower = TowerType.BALLISTA.create(0, 0, world.getModifier());
        world.damageEnemy(bearer, 230, DamageKind.POISON, tower);
        assert Targeting.STRONGEST.select(world.getEnemies(), tower).orElseThrow() == bearer;
        world.damageEnemy(bearer, 60);
        assert shaman.getSpawnId() < bearer.getSpawnId();
        assert Targeting.STRONGEST.select(world.getEnemies(), tower).orElseThrow() == shaman;
        System.out.println("C19 PASS");
    }

    private void poisonAtGate() {
        World world = new World(map, List.of());
        Enemy goblin = spawn(world, Form.GOBLIN);
        while (map.getRoute().getLength() - goblin.getDistanceTravelled() > goblin.getSpeed() * GameConfig.STEP) {
            world.update(GameConfig.STEP);
        }
        goblin.getStatus().poison(6000, 1, false, null);
        world.update(GameConfig.STEP);
        assert world.getStats().getKills() == 1 && world.getStats().getEscaped() == 0;
        System.out.println("C20 PASS");
    }

    private void near(double actual, double expected) {
        assert Math.abs(actual - expected) < 1e-8 : actual + " expected " + expected;
    }
}
