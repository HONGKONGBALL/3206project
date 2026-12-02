/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Replays a Knight summit battle with carried relics and affordable tower purchases.
 */
package towerdefense.test;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import towerdefense.climb.ClimbConfig.Act;
import towerdefense.climb.WaveGenerator;
import towerdefense.climb.run.Relic;
import towerdefense.climb.tower.Mastery;
import towerdefense.core.GameConfig;
import towerdefense.core.GameState;
import towerdefense.core.ModifierSet;
import towerdefense.core.World;
import towerdefense.entity.tower.Tower;
import towerdefense.entity.tower.TowerType;
import towerdefense.exception.GameException;
import towerdefense.exception.InsufficientGoldException;
import towerdefense.io.MapLoader;
import towerdefense.map.GameMap;
import static towerdefense.climb.run.Relic.*;
import static towerdefense.entity.tower.TowerType.*;

/** A Knight summit script whose attacks, bounty payments and gate crossings use the battle engine. */
final class SummitBattleChecks {
    private interface Purchase {
        void apply(World world) throws GameException;
    }

    private final List<Purchase> orders = new ArrayList<>();
    private int next;

    private SummitBattleChecks() {
        max(TESLA_COIL, 7, 4);
        max(VENOM_SPIRE, 8, 4);
        fuse(7, 4, 8, 4);
        max(CHILL_BEACON, 8, 4);
        mastery(8, 4, Mastery.BRITTLE);
        rail(10, 7, 9, 7);
        rail(11, 4, 10, 4);
        max(TESLA_COIL, 5, 5);
        mastery(5, 5, Mastery.OVERLOAD);
        strongest(5, 5);
    }

    private void max(TowerType type, int x, int y) {
        orders.add(w -> w.placeTower(type, x, y));
        orders.add(w -> w.upgradeTower(w.getTowerAt(x, y)));
        orders.add(w -> w.upgradeTower(w.getTowerAt(x, y)));
    }

    private void mastery(int x, int y, Mastery choice) {
        orders.add(w -> w.masterTower(w.getTowerAt(x, y), choice));
    }

    private void fuse(int x, int y, int otherX, int otherY) {
        orders.add(w -> w.fuseTowers(w.getTowerAt(x, y), w.getTowerAt(otherX, otherY)));
    }

    private void rail(int x, int y, int otherX, int otherY) {
        max(BALLISTA, x, y);
        max(TESLA_COIL, otherX, otherY);
        fuse(x, y, otherX, otherY);
        strongest(x, y);
    }

    private void strongest(int x, int y) {
        orders.add(w -> {
            Tower gun = w.getTowerAt(x, y);
            gun.cycleTargeting();
            gun.cycleTargeting();
        });
    }

    private void shop(World world) throws GameException {
        while (next < orders.size()) {
            try {
                orders.get(next).apply(world);
                next++;
            } catch (InsufficientGoldException waitForBounty) {
                return;
            }
        }
    }

    static void run() throws Exception {
        GameMap map = MapLoader.loadClimb(new File("data/maps/climb/spire_gate.txt"));
        List<Integer> first = play(map);
        assert first.equals(play(map));
    }

    private static List<Integer> play(GameMap map) throws Exception {
        List<Relic> relics = List.of(QUARTERMASTER, EARLY_BIRD, MASTER_SMITH, WHETSTONE,
                OVERTIME, CHAIN_REACTION, GLASS_SPIRE);
        ModifierSet rules = new ModifierSet(relics.stream().map(Relic::newModifier).toList());
        World world = World.climb(map, WaveGenerator.generate(10, 6, Act.SUMMIT, 1, false, new Random(0)),
                rules, 10, 20, false, List.of(BALLISTA, TESLA_COIL, CHILL_BEACON, BOMBARD, VENOM_SPIRE, WAR_BANNER));
        SummitBattleChecks player = new SummitBattleChecks();
        for (int wave = 1; wave <= 6; wave++) {
            player.shop(world);
            world.startNextWave();
            while (world.getState() == GameState.WAVE) {
                player.shop(world);
                world.update(GameConfig.STEP);
            }
            assert world.getStats().getWavesCleared() == wave;
        }
        assert world.getState() == GameState.VICTORY && world.getStats().wasBossKilled();
        return List.of(world.getPlayer().getLives(),world.getPlayer().getGold(),world.getStats().getKills(),
                world.getStats().getEscaped(),world.getPlayer().getScore());
    }
}
