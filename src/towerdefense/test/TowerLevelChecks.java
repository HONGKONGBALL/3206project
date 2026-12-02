/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Measures the level-one, two and three tower payloads and support effects.
 */
package towerdefense.test;

import static towerdefense.entity.tower.TowerType.*;
import static towerdefense.test.WeaponFixture.*;
import java.util.ArrayList;
import java.util.List;
import towerdefense.climb.tower.ClimbAuras;
import towerdefense.climb.tower.ClimbTower;
import towerdefense.climb.tower.ClimbWeapons;
import towerdefense.core.GameConfig;
import towerdefense.core.Modifier;
import towerdefense.core.World;
import towerdefense.entity.enemy.Enemy;
import towerdefense.entity.tower.TowerType;

/** Measures each combat payload against the published level tables. */
final class TowerLevelChecks {
    private TowerLevelChecks() { }

    static void run() throws Exception {
        int[] teslaDamage = {14, 20, 28};
        int[] jumps = {2, 3, 3};
        int[] mortarDamage = {45, 65, 90};
        double[] blast = {1.1, 1.2, 1.3};
        int[] poison = Boolean.getBoolean("climb.baseline") ? new int[]{8, 12, 17} : new int[]{12, 16, 22};
        double[] slow = {.75, .68, .60};
        double[] vulnerability = {.10, .15, .20};
        double[] speed = {.15, .22, .30};
        for (int i = 0; i < 3; i++) {
            tesla(i + 1, teslaDamage[i], jumps[i]);
            bombard(i + 1, mortarDamage[i], blast[i]);
            venom(i + 1, poison[i]);
            beacon(i + 1, slow[i], vulnerability[i]);
            banner(i + 1, speed[i]);
        }
    }

    private static ClimbTower level(ClimbTower tower, int level) {
        while (tower.getLevel() < level) tower.upgrade();
        return tower;
    }

    private static void tesla(int level, double damage, int jumps) {
        World world = field();
        ClimbTower coil = level(tower(world, TESLA_COIL, null), level);
        List<Enemy> line = new ArrayList<>();
        for (int i = 0; i <= jumps + 1; i++) line.add(target(world, 1 + i));
        ClimbWeapons.fire(coil, line.get(0), world);
        for (int i = 0; i <= jumps; i++) near(lost(line.get(i)), damage * Math.pow(.70, i));
        near(lost(line.get(jumps + 1)), 0);
    }

    private static void bombard(int level, int damage, double radius) {
        World world = field();
        ClimbTower mortar = level(tower(world, BOMBARD, null), level);
        Enemy centre = target(world, 3);
        Enemy inside = target(world, 3 + radius - .000001);
        Enemy outside = target(world, 3 + radius + .000001);
        ClimbWeapons.fire(mortar, centre, world);
        world.update(49 * GameConfig.STEP);
        near(lost(centre), damage);
        near(lost(inside), damage);
        near(lost(outside), 0);
    }

    private static void venom(int level, int rate) {
        World world = field();
        ClimbTower venom = level(tower(world, VENOM_SPIRE, null), level);
        Enemy victim = target(world, 2);
        ClimbWeapons.fire(venom, victim, world);
        near(lost(victim), 0);
        near(victim.getStatus().getPoisonLeft(), 4);
        world.update(1);
        near(lost(victim), rate);
        world.update(3);
        near(lost(victim), rate * 4);
        near(victim.getStatus().getPoisonLeft(), 0);
        world.update(GameConfig.STEP);
        near(lost(victim), rate * 4);
    }

    private static World supportBoard(TowerType support) {
        return World.climb(field().getMap(), List.of(), Modifier.NONE, 1, 20, false, List.of(support, TESLA_COIL));
    }

    private static void beacon(int level, double slow, double vulnerability) throws Exception {
        World world = supportBoard(CHILL_BEACON);
        level((ClimbTower) world.placeTower(CHILL_BEACON, 2, 4), level);
        Enemy victim = target(world, world.getMap().getRoute(), 2, 2);
        ClimbAuras.evaluate(world);
        near(victim.getCurrentSpeed(), 2 * slow);
        world.damageEnemy(victim, 50);
        near(lost(victim), 50 * (1 + vulnerability));
    }

    private static void banner(int level, double speed) throws Exception {
        World world = supportBoard(WAR_BANNER);
        level((ClimbTower) world.placeTower(WAR_BANNER, 1, 4), level);
        ClimbTower receiver = (ClimbTower) world.placeTower(TESLA_COIL, 2, 4);
        Enemy victim = target(world, 2);
        world.update(GameConfig.STEP);
        near(receiver.getInterval(), TESLA_COIL.stats().interval() / (1 + speed));
        near(lost(victim), 14);
        int ticks = (int) Math.ceil(60 * TESLA_COIL.stats().interval() / (1 + speed));
        world.update((ticks - 1) * GameConfig.STEP);
        near(lost(victim), 14);
        world.update(GameConfig.STEP);
        near(lost(victim), 28);
    }
}
