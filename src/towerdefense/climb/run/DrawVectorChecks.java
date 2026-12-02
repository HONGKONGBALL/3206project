/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Verifies the frozen SplitMix64 seeds and actual slot draws.
 */
package towerdefense.climb.run;

import java.awt.Point;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import towerdefense.climb.ClimbConfig.Act;
import towerdefense.climb.ClimbConfig.Form;
import towerdefense.climb.WaveGenerator;
import towerdefense.core.SpawnGroup;
import towerdefense.entity.tower.TowerType;
import towerdefense.entity.enemy.Enemy;
import towerdefense.map.PathRoute;

/** The on-disk seed vectors for each run stream and all eight opening sequences. */
public final class DrawVectorChecks {
    private DrawVectorChecks() { }

    /** Runs the seed, opening sequence and shield-preview examples. */
    public static void run() throws Exception {
        vector(RunConfig.Stream.PATTERNS, 1, 2, 0x44D2C0FDE808A02DL, 2, 0);
        vector(RunConfig.Stream.PATTERNS, 1, 3, 0x160C503823F39CE0L, 2, 1);
        vector(RunConfig.Stream.PATTERNS, 1, 4, 0x94358CDB8B1213EBL, 2, 1);
        vector(RunConfig.Stream.DOORS, 1, 0, 0xF82A6F1D1144170DL, 6, 5);
        vector(RunConfig.Stream.SPOILS, 1, 0, 0x12CD58060F6FAF0DL, 100, 53);
        vector(RunConfig.Stream.BLUEPRINT, 3, 0, 0x972C377D09AD0F88L, 3, 2);
        vector(RunConfig.Stream.CAMP, 1, 0, 0x8D8A7784D088EFC5L, 2, 0);
        RunInventory pack = new RunInventory(Difficulty.KNIGHT);
        assert Door.deal(1, pack.rules(), RunConfig.Stream.DOORS.draw(0, 1, 0)).get(1).getOmen() == Omen.CHAMPIONS;
        assert OfferDeck.spoils(List.of(), pack.unlocked(), false, RunConfig.Stream.SPOILS.draw(0, 1, 0))
                .get(0).getRarity() == Rarity.COMMON;
        assert OfferDeck.blueprints(pack.unlocked(), 2, RunConfig.Stream.BLUEPRINT.draw(0, 3, 0)).get(0) == TowerType.WAR_BANNER;
        assert new Camp(pack, RunConfig.Stream.CAMP.draw(0, 1, 0)).getOffer(0).orElseThrow().getBlueprint() != null;
        long high = 1L << 56;
        assert RunConfig.Stream.DOORS.mixedSeed(high, 1, 0) == 0x1F0AB903BADE96C0L;
        java.util.Random highDoors = RunConfig.Stream.DOORS.draw(high, 1, 0);
        java.util.Random zeroDoors = RunConfig.Stream.DOORS.draw(0, 1, 0);
        assert highDoors.nextInt(6) == 4 && highDoors.nextInt(5) == 1;
        assert zeroDoors.nextInt(6) == 5 && zeroDoors.nextInt(5) == 0;
        patterns();
        thickHides(pack);
        System.out.println("C92 PASS");
    }

    private static void vector(RunConfig.Stream stream, int floor, int set, long expected, int bound, int first) {
        assert stream.mixedSeed(0, floor, set) == expected;
        assert stream.draw(0, floor, set).nextInt(bound) == first;
    }

    private static void patterns() {
        Set<String> sequences = new HashSet<>();
        for (int i = 0; i < 200; i++) {
            final int seed = i;
            List<SpawnGroup> schedule = WaveGenerator.generate(1, 4, Act.GREENWOOD, 1, false,
                    wave -> RunConfig.Stream.PATTERNS.draw(seed, 1, wave));
            StringBuilder sequence = new StringBuilder();
            for (int wave = 1; wave <= 4; wave++) {
                final int current = wave;
                List<SpawnGroup> groups = schedule.stream().filter(g -> g.getWave() == current).toList();
                sequence.append(groups.size() == 2 ? 2 : groups.get(0).getType() == Form.GOBLIN ? 1 : 3);
            }
            sequences.add(sequence.toString());
            if (seed == 0) assert sequence.toString().equals("1232");
        }
        assert sequences.size() == 8;
    }

    private static void thickHides(RunInventory pack) {
        Door thick = null;
        for (int seed = 0; thick == null; seed++) {
            for (Door card : Door.deal(5, pack.rules(), new Random(seed))) {
                if (card.getOmen() == Omen.THICK_HIDES) thick = card;
            }
        }
        assert thick.getDescription().contains("HP 135%") && thick.getDescription().contains("Shield 135%");
        PathRoute lane = new PathRoute(List.of(new Point(0, 0), new Point(1, 0)));
        Enemy shield = Form.SHIELDBEARER.spawn(lane, 5, 5, thick.rules().enemyHp(1), 1);
        assert shield.getMaxHp() == 767 && shield.getShield() == 354;
    }
}
