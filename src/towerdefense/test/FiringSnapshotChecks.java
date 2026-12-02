/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Checks firing snapshots and Plague transfers across phase boundaries.
 */
package towerdefense.test;

import java.util.List;
import java.io.PrintWriter;
import towerdefense.climb.ClimbConfig.Form;
import towerdefense.climb.run.Relic;
import towerdefense.climb.tower.ClimbTower;
import towerdefense.climb.tower.Mastery;
import towerdefense.core.GameConfig;
import towerdefense.core.World;
import towerdefense.entity.enemy.DamageKind;
import towerdefense.entity.enemy.Enemy;
import towerdefense.entity.tower.Tower;
import towerdefense.entity.tower.TowerType;
import static towerdefense.entity.tower.TowerType.*;
import static towerdefense.test.WeaponFixture.*;

/** Exercises the launch instant and the Wraith's first two phase boundaries. */
final class FiringSnapshotChecks {
    private FiringSnapshotChecks() { }

    static void run(PrintWriter out) throws Exception {
        out.println("fixture\tsetup\tobserved\tunit" + SummitEvidence.ID_HEADER);
        for (boolean sell : List.of(false,true)) {
            snapshot(BALLISTA,sell,out);
            snapshot(BOMBARD,sell,out);
        }
        for (int tick : List.of(120,191,192)) plague(tick,out);
    }

    private static void snapshot(TowerType type, boolean sell, PrintWriter out) throws Exception {
        World world = World.climb(field().getMap(),List.of(),Relic.LONE_WATCH.newModifier(),1,20,false,
                List.of(type,WAR_BANNER));
        world.getPlayer().earn(1000);
        Tower source = world.placeTower(type,0,5);
        if (type == BOMBARD) {
            world.upgradeTower(source);
            world.upgradeTower(source);
            world.masterTower(source, Mastery.NAPALM);
        }
        Enemy victim = target(world,3);
        world.update(GameConfig.STEP);
        assert world.getProjectiles().size() == 1;
        world.placeTower(WAR_BANNER,1,5);
        if (sell) world.sellTower(source);
        for (int i=0; i<60 && lost(victim)==0; i++) world.update(GameConfig.STEP);
        String change = sell ? "adjacent build and source sale" : "adjacent build";
        if (type == BALLISTA) {
            near(lost(victim),31.2);
            out.println("Ballista impact\t" + change + "\t" + lost(victim) + "\tHP" + SummitEvidence.ID);
        }
        else {
            double fireRate = Boolean.getBoolean("climb.baseline") ? 14.4 : 28.8;
            near(lost(victim),108 + fireRate / 60);
            double first = lost(victim);
            world.update(GameConfig.STEP);
            near(lost(victim),108 + 2 * fireRate / 60);
            double fire = (lost(victim)-first) * 60;
            out.println("Napalm shell\t" + change + "\t" + (first-fire/60) + "\tHP" + SummitEvidence.ID);
            out.println("Napalm patch\t" + change + "\t" + fire + "\tHP/s" + SummitEvidence.ID);
        }
    }

    private static void plague(int tick, PrintWriter out) {
        World world = field();
        ClimbTower source = tower(world, VENOM_SPIRE, Mastery.PLAGUE);
        Enemy wraith = Form.WRAITH.spawn(world.getMap().getRoute(),1,1,1,0);
        world.addEnemy(wraith);
        world.update(tick * GameConfig.STEP);
        Enemy carrier = target(world,0);
        int plagueRate = Boolean.getBoolean("climb.baseline") ? 17 : 22;
        carrier.getStatus().poison(plagueRate,4,false,source,true);
        world.damageEnemy(carrier,10000);
        if (tick < 192) world.update((192 - tick) * GameConfig.STEP);
        assert wraith.isTargetable();
        near(wraith.getStatus().getPoisonLeft(),tick == 192 ? 4 : 0);
        near(wraith.getStatus().getPoisonRate(),tick == 192 ? plagueRate : 0);
        out.println("Plague transfer duration\tWraith tick " + tick + "\t" + wraith.getStatus().getPoisonLeft() + "\tseconds" + SummitEvidence.ID);
        if (tick == 192) {
            world.damageEnemy(wraith,wraith.getExactHp() - .1,DamageKind.POISON,null);
            world.update(GameConfig.STEP);
            assert !wraith.isAlive() && wraith.getKiller() == source;
        }
    }
}
