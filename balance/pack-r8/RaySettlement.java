package towerdefense.entity;

import java.io.File;
import java.util.List;
import towerdefense.climb.ClimbConfig.Form;
import towerdefense.climb.run.*;
import towerdefense.climb.tower.ClimbTower;
import towerdefense.climb.tower.ClimbWeapons;
import towerdefense.core.*;
import towerdefense.entity.enemy.Enemy;
import towerdefense.entity.tower.TowerType;
import towerdefense.io.MapLoader;

/** Stages the victim positions before a single production shot on the final wave. */
public final class RaySettlement {
    public static void main(String[] args) throws Exception {
        if (!RaySettlement.class.desiredAssertionStatus()) throw new AssertionError("Use -ea");
        System.out.println("fixture\twardenId\timpId\twardenCol\timpCol\tbossKilled\timpKills\timpPoints\timpVictoryCredit\timpBounty\teligibleGold\tsavingsShards\tfinalShards\timpHpAfterShot\tfixtureLabel\tstatManifest");
        shot("imp-first", 8, 7, false, false);
        shot("warden-first", 7, 8, false, false);
        shot("warden-first-chain", 7, 8, true, false);
        shot("tie-warden-lower-id", 7, 7, false, false);
        shot("tie-imp-lower-id", 7, 7, false, true);
    }

    private static void shot(String name, int bossCol, int impCol, boolean chain, boolean impLower) throws Exception {
        var wardenGroup = new SpawnGroup(6, Form.SPIRE_WARDEN, 1, 0, impLower ? 0.05 : 0, 10, false);
        var impGroup = new SpawnGroup(6, Form.IMP, 1, 0, 0, 10, false);
        var map = MapLoader.loadClimb(new File("data/maps/climb/spire_gate.txt"));
        var run = ClimbRun.standalone(Difficulty.KNIGHT, 0, 10, map,
                impLower ? List.of(impGroup, wardenGroup) : List.of(wardenGroup, impGroup),
                List.of(), chain ? List.of(Relic.CHAIN_REACTION) : List.of());
        World board = run.getWorld();
        for (int wave = 1; wave <= 6; wave++) {
            board.startNextWave();
            board.update(GameConfig.STEP);
        }
        if (impLower) board.update(3 * GameConfig.STEP);
        assert board.getEnemies().size() == 2 && board.isSpawningFinished();
        Enemy warden = board.getEnemies().stream().filter(Enemy::isBoss).findFirst().orElseThrow();
        Enemy imp = board.getEnemies().stream().filter(e -> !e.isBoss()).findFirst().orElseThrow();
        assert (imp.getSpawnId() < warden.getSpawnId()) == impLower;
        assert warden.getExactMaxHp() == 2200 && imp.getExactHp() == 75;
        board.damageEnemy(warden, 2100);
        ((GameObject) warden).setPosition(bossCol + 0.5, 5.5);
        ((GameObject) imp).setPosition(impCol + 0.5, 5.5);
        board.getPlayer().spend(board.getPlayer().getGold() - 198);
        int startScore = board.getPlayer().getScore();
        var gun = new ClimbTower(5, 5, TowerType.RAILGUN, board.getModifier());
        ClimbWeapons.fire(gun, warden, board);
        var stats = board.getStats();
        int impKills = stats.getKills() - 1;
        int impPoints = board.getPlayer().getScore() - startScore - 600; // sixth wave
        int bounty = stats.getEligibleGold() - 198;
        int savings = run.getShards() - (4 + 5 + 3 + 6);
        boolean impFirst = impCol < bossCol || (impCol == bossCol && impLower);
        assert run.isVictory() && stats.wasBossKilled() && stats.getWavesCleared() == 6;
        assert impPoints == 20 && impKills == (impFirst ? 1 : 0);
        assert bounty == 2 * impKills && savings == (impFirst ? 5 : 4);
        assert impFirst || imp.getExactHp() == 75;
        System.out.printf("%s\t%d\t%d\t%d\t%d\t%b\t%d\t%d\t%d\t%d\t%d\t%d\t%d\t%.1f\trelease candidate\t94baf19972675a98221d6588b98610635563b165df10d874643db1823ba6a123%n",
                name, warden.getSpawnId(), imp.getSpawnId(), bossCol, impCol, stats.wasBossKilled(),
                impKills, impPoints, impPoints - 20 * impKills, bounty, stats.getEligibleGold(),
                savings, run.getShards(), imp.getExactHp());
    }
}
