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

    private SummitBattleChecks(boolean citadel) {
        if (citadel) {
            // The fusion covers the west and south approaches while both rails fire down the east breach.
            max(TESLA_COIL, 11, 10);
            max(VENOM_SPIRE, 11, 11);
            fuse(11, 10, 11, 11);
            max(CHILL_BEACON, 11, 11);
            mastery(11, 11, Mastery.BRITTLE);
            rail(20, 9, 21, 9);
            rail(20, 8, 20, 7);
            max(TESLA_COIL, 11, 9);
            mastery(11, 9, Mastery.OVERLOAD);
            strongest(11, 9);
            return;
        }
        // The opening fusion and rails cover the bends on either side of the plateau merge.
        max(TESLA_COIL, 14, 9);
        max(VENOM_SPIRE, 13, 9);
        fuse(14, 9, 13, 9);
        max(CHILL_BEACON, 13, 9);
        mastery(13, 9, Mastery.BRITTLE);
        rail(16, 9, 17, 9);
        rail(16, 11, 17, 11);
        max(TESLA_COIL, 16, 10);
        mastery(16, 10, Mastery.OVERLOAD);
        strongest(16, 10);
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
        SummitBattleChecks player = new SummitBattleChecks(false);
        for (int wave = 1; wave <= 6; wave++) {
            if (wave == 4) player = new SummitBattleChecks(true);
            player.shop(world);
            world.startNextWave();
            boolean shattered = false;
            while (world.getState() == GameState.WAVE) {
                // Once the Warden shatters the outer towers the player saves its refund for the citadel.
                if (!shattered) player.shop(world);
                int standing = world.getTowers().size();
                world.update(GameConfig.STEP);
                shattered |= wave == 3 && standing > 0 && world.getTowers().isEmpty();
            }
            assert world.getStats().getWavesCleared() == wave : "wave=" + wave + " lives=" + world.getPlayer().getLives()
                    + " kills=" + world.getStats().getKills() + " escapes=" + world.getStats().getEscaped();
        }
        assert world.getState() == GameState.VICTORY && world.getStats().wasBossKilled();
        return List.of(world.getPlayer().getLives(),world.getPlayer().getGold(),world.getStats().getKills(),
                world.getStats().getEscaped(),world.getPlayer().getScore());
    }
}
