/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Exercises the twenty-four relics and seven floor omens in isolation.
 */
package towerdefense.test;

import static towerdefense.climb.run.Relic.*;
import static towerdefense.entity.tower.TowerType.*;
import static towerdefense.test.WeaponFixture.*;
import java.util.ArrayList;
import java.util.List;
import towerdefense.climb.ClimbConfig.Form;
import towerdefense.climb.run.Difficulty;
import towerdefense.climb.run.Omen;
import towerdefense.climb.run.Relic;
import towerdefense.climb.tower.ClimbAuras;
import towerdefense.climb.tower.ClimbTower;
import towerdefense.climb.tower.ClimbTowerConfig;
import towerdefense.climb.tower.ClimbWeapons;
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

/** Checks battle payloads and run-wide modifiers through the climb catalog. */
final class RelicChecks {
    private RelicChecks() { }

    static void run() throws Exception {
        firstHits();
        adjacency();
        commerce();
        support();
        shots();
        blasts();
        deathChain();
        lives();
        rime();
        Version24RelicChecks.run();
        omens();
    }

    private static World board(Modifier modifier) {
        SpawnGroup group = new SpawnGroup(1, Form.GOBLIN, 1, 1, 1, 1, false);
        World world = World.climb(field().getMap(), List.of(group), modifier, 1, 20, false,
                List.of(BALLISTA, TESLA_COIL, BOMBARD, CHILL_BEACON, VENOM_SPIRE, WAR_BANNER));
        world.getPlayer().earn(5000);
        return world;
    }

    private static void firstHits() {
        World world = board(WHETSTONE.newModifier());
        Enemy shield = Form.SHIELDBEARER.spawn(world.getMap().getRoute(), 1, 1, 1, 0);
        world.addEnemy(shield);
        ClimbTower source = tower(world, BALLISTA, null);
        source.upgrade();
        source.upgrade();
        world.startNextWave();
        ClimbWeapons.fire(source, shield, world);
        world.update(2 * GameConfig.STEP);
        int damage = ClimbTowerConfig.bolt(3);
        near(shield.getShield(), Math.max(0, 120 - 2 * damage));
        near(lost(shield), Math.max(0, 2 * damage - 120));
        ClimbWeapons.fire(source, shield, world);
        world.update(2 * GameConfig.STEP);
        near(lost(shield), Math.max(0, 3 * damage - 120));
        Enemy dose = target(world, 2);
        ClimbWeapons.fire(tower(world, VENOM_SPIRE, null), dose, world);
        world.strike(dose, 26, DamageKind.HIT, source);
        near(lost(dose), 26);
        System.out.println("C66 PASS");
    }

    private static void adjacency() throws Exception {
        World world = board(LONE_WATCH.newModifier());
        Tower tower = world.placeTower(TESLA_COIL, 4, 4);
        Enemy victim = target(world, 4);
        ClimbWeapons.fire((ClimbTower) tower, victim, world);
        near(lost(victim), 16.8);
        world.placeTower(BALLISTA, 3, 3);
        ClimbWeapons.fire((ClimbTower) tower, victim, world);
        near(lost(victim), 30.8);

        world = board(TIGHT_RANKS.newModifier());
        tower = world.placeTower(TESLA_COIL, 4, 4);
        world.placeTower(BALLISTA, 3, 3);
        ClimbAuras.evaluate(world);
        near(tower.getInterval(), TESLA_COIL.stats().interval());
        world.placeTower(BALLISTA, 5, 3);
        ClimbAuras.evaluate(world);
        near(tower.getInterval(), TESLA_COIL.stats().interval() / 1.15);
        System.out.println("C67 PASS");
    }

    private static void commerce() throws Exception {
        World world = board(QUARTERMASTER.newModifier());
        int wallet = world.getPlayer().getGold();
        world.placeTower(WAR_BANNER, 2, 3);
        assert world.getPlayer().getGold() == wallet;
        world.placeTower(BALLISTA, 4, 3);
        assert world.getPlayer().getGold() == wallet - 60;
        world = board(SCRAP_DEALER.newModifier());
        Tower gun = world.placeTower(BALLISTA, 1, 3);
        world.startNextWave();
        assert world.sellTower(gun) == 42;
        world = board(EARLY_BIRD.newModifier());
        wallet = world.getPlayer().getGold();
        world.startNextWave();
        assert world.getPlayer().getGold() == wallet + 60;
        assert APPRENTICE.newModifier().masteryCost(85) == 42;
        near(EMBER_PURSE.newModifier().shardFactor(1), 1.3);
        assert CARTOGRAPHER.newModifier().doorCount(3) == 4;
        System.out.println("C68 PASS");
    }

    private static ClimbTower max(World world, TowerType type, int col) throws Exception {
        ClimbTower tower = (ClimbTower) world.placeTower(type, col, 4);
        world.upgradeTower(tower);
        world.upgradeTower(tower);
        return tower;
    }

    private static void support() throws Exception {
        World world = board(GILDED_BANNER.newModifier());
        ClimbTower tower = max(world, BALLISTA, 3);
        Tower banner = max(world, WAR_BANNER, 4);
        Tower receiver = world.placeTower(TESLA_COIL, 2, 4);
        ClimbTower standard = (ClimbTower) world.fuseTowers(tower, banner);
        ClimbAuras.evaluate(world);
        near(standard.getInterval(), 1.1 / 1.30);
        near(receiver.getInterval(), TESLA_COIL.stats().interval() / 1.40);
        world = board(WIDE_BEACON.newModifier());
        near(tower(world, CHILL_BEACON, null).getRange(), CHILL_BEACON.stats().range(1) + .75);
        near(tower(world, FROSTBITE_SPIRE, null).getRange(), 3.50);
        near(tower(world, WAR_BANNER, null).getRange(), Math.sqrt(2));
        world = board(MASTER_SMITH.newModifier());
        tower = max(world, BALLISTA, 3);
        Tower tesla = max(world, TESLA_COIL, 4);
        int wallet = world.getPlayer().getGold();
        Tower rail = world.fuseTowers(tower, tesla);
        near(rail.getInterval(), 2.2 / 1.15);
        assert world.getPlayer().getGold() == wallet;
        System.out.println("C69 PASS");
    }

    private static void shots() {
        World world = board(BARBED_BOLTS.newModifier());
        Enemy a = target(world, 1), b = target(world, 2), c = target(world, 3);
        ClimbWeapons.fire(tower(world, BALLISTA, Mastery.REPEATER), a, world);
        world.update(.5);
        near(lost(a), ClimbTowerConfig.bolt(3) * .60);
        near(lost(b), ClimbTowerConfig.bolt(3) * .60);
        near(lost(c), 0);
        world = board(CONDUCTOR.newModifier());
        List<Enemy> line = new ArrayList<>();
        for (int i = 0; i < 8; i++) line.add(target(world, i + 1));
        ClimbWeapons.fire(tower(world, ARC_BLIGHT, null), line.get(0), world);
        near(lost(line.get(6)), 30 * Math.pow(.85, 6));
        near(lost(line.get(7)), 0);
        ClimbWeapons.fire(tower(world, TESLA_COIL, Mastery.OVERLOAD), line.get(6), world);
        near(lost(line.get(7)), 0);
        world = board(LINGERING_VENOM.newModifier());
        Enemy host = target(world, 2);
        ClimbWeapons.fire(tower(world, ARC_BLIGHT, null), host, world);
        near(host.getStatus().getPoisonLeft(), 6);
        ClimbWeapons.fire(tower(world, VENOM_SPIRE, Mastery.CORROSION), host, world);
        near(host.getStatus().getPoisonLeft(), 6);
        System.out.println("C70 PASS");
    }

    private static void blasts() {
        for (TowerType type : List.of(SIEGE_ENGINE, CRYO_MORTAR, BOMBARD)) {
            World world = board(HEAVY_POWDER.newModifier());
            Enemy centre = target(world, 2);
            double edge = type == BOMBARD ? 1.5 : 1.8;
            double impact = type == SIEGE_ENGINE ? 2 - .35 : 2;
            Enemy inside = target(world, impact + edge - .001);
            Enemy outside = target(world, impact + edge + .001);
            ClimbWeapons.fire(tower(world, type, null), centre, world);
            world.update(1);
            assert lost(inside) > 0 && lost(outside) == 0;
        }
        World world = board(OVERTIME.newModifier());
        ClimbTower gun = tower(world, BALLISTA, null);
        assert world.getModifier().attackSpeedBonus(gun, world, 0) == 0;
        world.startNextWave();
        world.update(GameConfig.STEP);
        assert world.getModifier().attackSpeedBonus(gun, world, 0) == 0;
        world.update(1);
        near(world.getModifier().attackSpeedBonus(gun, world, 0), .25);
        System.out.println("C71 PASS");
    }

    private static void deathChain() {
        World world = board(CHAIN_REACTION.newModifier());
        ClimbTower source = tower(world, BALLISTA, null);
        Enemy first = target(world, 2), second = target(world, 2.75), third = target(world, 3.5);
        world.damageEnemy(second, 950);
        world.damageEnemy(third, 950);
        world.strike(first, 1000, DamageKind.HIT, source);
        assert first.getKiller() == source && second.getKiller() == source && third.getKiller() == source;
        world = board(EXECUTIONER.newModifier());
        Enemy regular = target(world, 1);
        world.damageEnemy(regular, 850);
        assert regular.isAlive();
        world.damageEnemy(regular, 1);
        assert !regular.isAlive();
        Enemy boss = Form.ELDER_TREANT.spawn(world.getMap().getRoute(), 1, 1, 1, 0);
        world.addEnemy(boss);
        world.damageEnemy(boss, 2280);
        assert boss.isAlive();
        world.damageEnemy(boss, 1);
        assert !boss.isAlive();
        System.out.println("C72 PASS");
    }

    private static void lives() {
        Modifier wind = SECOND_WIND.newModifier();
        assert wind.rescueLives(3) == 3 && wind.rescueLives(0) == 5 && wind.rescueLives(0) == 0;
        assert SECOND_WIND.newModifier().rescueLives(0) == 5;
        assert FIELD_RATIONS.newModifier().floorLives(0) == 1;
        Modifier heart = TREANT_HEART.newModifier();
        assert heart.acquisitionLives(0) == 8 && heart.bossKillHealing(0) == 2;
        World world = board(GLASS_SPIRE.newModifier());
        Enemy victim = target(world, 2);
        ClimbWeapons.fire(tower(world, TESLA_COIL, null), victim, world);
        near(lost(victim), 19.6);
        assert world.getModifier().escapeCost(2) == 3;
        System.out.println("C73 PASS");
    }

    private static void rime() throws Exception {
        World world = board(GIANTS_RIME.newModifier());
        Tower beacon = world.placeTower(CHILL_BEACON, 2, 4);
        Enemy runner = Form.GOBLIN.spawn(world.getMap().getRoute(), 1, 1, 1, 1);
        world.addEnemy(runner);
        runner.finishStep(2 / runner.getSpeed(), world);
        world.update(GameConfig.STEP);
        world.sellTower(beacon);
        near(runner.getCurrentSpeed(), runner.getSpeed() * .75);
        world.update(29 * GameConfig.STEP);
        near(runner.getCurrentSpeed(), runner.getSpeed() * .75);
        world.update(GameConfig.STEP);
        near(runner.getCurrentSpeed(), runner.getSpeed());
        near(world.getModifier().controlDuration(.4), .52);
        near(world.getModifier().enemyHp(1), 1.10);
        System.out.println("C74 PASS");
    }

    private static void omens() {
        assert Relic.values().length == 24 && Omen.values().length == 7;
        near(Omen.SWIFT.modifier().enemySpeed(1), 1.25);
        near(Omen.THICK_HIDES.modifier().enemyHp(1), 1.35);
        near(Omen.HORDE.getBudgetFactor(), 1.4);
        assert Omen.LEAN_COFFERS.getBonus() == 3 && Omen.CHAMPIONS.getBonus() == 2;
        Modifier fog = new ModifierSet(List.of(WIDE_BEACON.newModifier(), Omen.FOG.modifier()));
        World world = board(fog);
        near(tower(world, FROSTBITE_SPIRE, null).getRange(), 3.5 * .85);
        near(tower(world, BOMBARD, null).getRange(), 5 * .85);
        near(tower(world, BOMBARD, null).getType().stats().minimum(), 1.5);
        near(tower(world, WAR_BANNER, null).getRange(), Math.sqrt(2) * .85);
        near(Difficulty.SQUIRE.modifier().enemyHp(1), Boolean.getBoolean("climb.baseline") ? .85 : .88);
        near(Difficulty.WARLORD.modifier().enemyHp(1), Boolean.getBoolean("climb.baseline") ? 1.20 : 1.25);
        System.out.println("C75 PASS");
    }
}
