/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Measures the first Venom dose on the two-target straight reference lane.
 */
package towerdefense.climb.sim;

import java.io.File;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;
import towerdefense.climb.ClimbConfig.Form;
import towerdefense.climb.tower.ClimbTower;
import towerdefense.core.GameConfig;
import towerdefense.core.Modifier;
import towerdefense.core.World;
import towerdefense.entity.enemy.Enemy;
import towerdefense.entity.tower.TowerType;
import towerdefense.map.GameMap;

/** First-target regression fixtures for plain Venom Spires and their Standard carriers. */
final class DefaultTargetChecks {
    private DefaultTargetChecks() { }

    static void write(File dir) throws Exception {
        try (PrintWriter out = new PrintWriter(new File(dir, "default-targets.tsv"), StandardCharsets.UTF_8)) {
            out.println("state\tdefaultRule\tnearX\tnearY\tfarX\tfarY\tselectedId\tselectedX\tselectedY\tnearDoseLeft\tfarDoseLeft\tfixtureLabel\tstatManifest");
            for (boolean standard : new boolean[]{false,true}) {
                GameMap lane = ReferenceEncounter.lane();
                World world = World.climb(lane, List.of(), Modifier.NONE, 1, 20, false,
                        List.of(TowerType.BALLISTA, TowerType.VENOM_SPIRE, TowerType.WAR_BANNER));
                world.getPlayer().earn(2000);
                ReferenceState.place(world,TowerType.BALLISTA,10,3);
                ReferenceState state = new ReferenceState(TowerType.VENOM_SPIRE,3,null,standard ? TowerType.WAR_BANNER : null);
                ClimbTower candidate = (ClimbTower)state.install(world);
                Enemy near = at(world,9);
                Enemy far = at(world,11);
                Enemy target = candidate.selectTarget(world.getEnemies()).orElseThrow();
                if (target != (standard ? far : near)) throw new AssertionError("Unexpected Venom default.");
                candidate.update(GameConfig.STEP, world);
                double nearDose = near.getStatus().getPoisonLeft();
                double farDose = far.getStatus().getPoisonLeft();
                if (standard ? nearDose != 0 || farDose <= 0 : nearDose <= 0 || farDose != 0)
                    throw new AssertionError("First dose owner differs from the chosen target.");
                out.println((standard ? "Venom Standard\tFirst" : "Venom Spire\tNearest")
                        + "\t9\t5\t11\t5\t" + target.getSpawnId() + "\t" + (target.getX() - .5) + "\t"
                        + (target.getY() - .5) + "\t" + nearDose + "\t" + farDose
                        + "\t" + BuildIdentity.LABEL + "\t" + BuildIdentity.MANIFEST);
            }
        }
    }

    private static Enemy at(World world, int progress) {
        Enemy enemy = Form.GOBLIN.spawn(world.getMap().getRoute(), 1, 1, 1, 1);
        enemy.finishStep(progress / enemy.getSpeed(), world);
        world.addEnemy(enemy);
        return enemy;
    }
}
