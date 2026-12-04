/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Records terminal priority and settlement evidence from real run and world state.
 */
package towerdefense.test;

import java.io.File;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;
import towerdefense.climb.ClimbConfig.Form;
import towerdefense.climb.run.*;
import towerdefense.core.*;
import towerdefense.entity.enemy.DamageKind;
import towerdefense.entity.enemy.Enemy;
import towerdefense.entity.tower.Tower;
import towerdefense.io.MapLoader;
import towerdefense.map.GameMap;
import static towerdefense.entity.tower.TowerType.*;

/** Produces fixed-step evidence for empty intervals, pending births, terminal priority and settlement. */
public final class BoundaryEvidence {
    private final GameMap gate;
    private final PrintWriter output;

    private BoundaryEvidence(PrintWriter output) throws Exception {
        this.output = output;
        gate = MapLoader.loadClimb(new File("data/maps/climb/spire_gate.txt"));
        output.println("fixture\ttick\taction\tphase\tscreen\twave\tactiveIDs\tscheduledComplete\tkills\tescapes"
                + "\twavesCleared\tfloorsCleared\tbossKilled\tlives\twallet\tsnapshotEligible\tlastWaveBonus\tshards\tbattleScore\tscore" + SummitEvidence.ID_HEADER);
    }

    private void observe(String fixture, ClimbRun run, String action) {
        World world = run.getWorld();
        GameStats stats = world.getStats();
        String active = world.getEnemies().stream().filter(Enemy::isAlive)
                .map(e -> Integer.toString(e.getSpawnId())).collect(Collectors.joining(","));
        output.printf("%s\t%d\t%s\t%s\t%s\t%d\t%s\t%b\t%d\t%d\t%d\t%d\t%b\t%d\t%d\t%d\t%d\t%d\t%d\t%d%s%n",
                fixture,run.getCommands().getTick(),action,world.getState(),run.getStage(),world.getCurrentWave(),active,
                world.isSpawningFinished(),stats.getKills(),stats.getEscaped(),stats.getWavesCleared(),run.getFloorsCleared(),
                stats.wasBossKilled(),world.getPlayer().getLives(),world.getPlayer().getGold(),stats.getEligibleGold(),
                world.getLastWaveBonus(),run.getShards(),run.getBattleScore(),run.getScore(),SummitEvidence.ID);
    }

    private void delay(boolean split) {
        String name = split ? "pending-birth" : "spawn-gap";
        Form form = split ? Form.MAGMA_BLOB : Form.GOBLIN;
        ClimbRun run = ClimbRun.standalone(Difficulty.KNIGHT,0,1,gate,
                List.of(new SpawnGroup(1,form,split ? 1 : 2,1,0,1,false)),List.of());
        World board = run.getWorld();
        board.startNextWave();
        board.update(GameConfig.STEP);
        observe(name,run,"first admission");
        board.getEnemies().getFirst().getStatus().poison(1000000,1,false,null);
        board.update(GameConfig.STEP);
        assert board.getState() == GameState.WAVE && board.getEnemies().isEmpty();
        observe(name,run,"first death; active list empty");
        while (board.getEnemies().isEmpty()) board.update(GameConfig.STEP);
        assert board.getEnemies().size() == (split ? 2 : 1);
        observe(name,run,"next admission");
        for (Enemy e : board.getEnemies()) e.getStatus().poison(1000000,1,false,null);
        board.update(GameConfig.STEP);
        assert board.getStats().getWavesCleared() == 1 && run.getFloorsCleared() == 1;
        observe(name,run,"clear");
    }

    private void warden(boolean kill, boolean purse) throws Exception {
        String name = purse ? "warlord-purse" : kill ? "warden-kill-and-lethal-crossing" : "living-warden-crossing";
        Difficulty diff = purse ? Difficulty.WARLORD : Difficulty.KNIGHT;
        ClimbRun run = ClimbRun.standalone(diff,0,10,gate,List.of(new SpawnGroup(6,Form.IMP,2,1,200,10,false)),
                List.of(),purse ? List.of(Relic.EMBER_PURSE) : List.of(Relic.SECOND_WIND));
        World board = run.getWorld();
        for (int wave=1;wave<6;wave++) {
            board.startNextWave();
            board.update(GameConfig.STEP);
        }
        board.startNextWave();
        if (purse) board.getPlayer().spend(board.getPlayer().getGold()-200);
        else board.getPlayer().loseLives(board.getPlayer().getLives()-1);
        if (!purse) WeaponFixture.target(board,board.getMap().getRoute(),board.getMap().getRoute().getLength()-.001,1);
        Enemy warden = Form.SPIRE_WARDEN.spawn(board.getMap().getRoute(),10,6,diff.modifier().enemyHp(1),1);
        board.addEnemy(warden);
        warden.finishStep((board.getMap().getRoute().getLength()-.001)/warden.getSpeed(),board);
        if (kill) {
            board.queueEnemy(Form.WRAITH.spawn(board.getMap().getRoute(),10,6,1,1));
            warden.getStatus().poison(1000000,1,false,null);
        }
        observe(name,run,"before crossing step; Warden HP=" + warden.getExactHp());
        board.update(GameConfig.STEP);
        observe(name,run,"terminal step; Warden HP=" + warden.getExactHp());
        int cash = board.getPlayer().getGold(), shards = run.getShards(), score = run.getScore();
        assert run.isVictory()==kill && run.getFloorsCleared()==(kill?1:0);
        assert board.getStats().getEscaped()==(kill?0:1);
        assert board.getStats().getWavesCleared()==(kill?6:5);
        if (purse) assert shards==37 && board.getStats().getEligibleGold()==200;
        board.update(30);
        assert cash==board.getPlayer().getGold() && shards==run.getShards() && score==run.getScore();
        observe(name,run,"advance another 30 seconds");
    }

    private void finalLeak() throws Exception {
        String name = "shieldbearer-final-leak";
        ClimbRun run = ClimbRun.standalone(Difficulty.KNIGHT,0,3,gate,
                List.of(new SpawnGroup(4,Form.SHIELDBEARER,1,0,0,3,false)),List.of(WAR_BANNER),List.of(Relic.SCRAP_DEALER));
        World board = run.getWorld();
        for (int i=0;i<3;i++) { board.startNextWave(); board.update(GameConfig.STEP); }
        // Sell the inner courtyard Banner and redeploy on the east side, clear of the west leak.
        Tower banner = board.placeTower(WAR_BANNER,11,14);
        board.update(6);
        board.startNextWave();
        board.getPlayer().spend(board.getPlayer().getGold()-120);
        observe(name,run,"prepared eligible wallet");
        int refund = board.sellTower(banner);
        observe(name,run,"sell earlier Banner; refund=" + refund);
        Tower gun = board.placeTower(BALLISTA,24,9);
        observe(name,run,"redeploy Ballista; paid=" + board.getTowerActions().getPaid(gun));
        while (board.getState()==GameState.WAVE) board.update(GameConfig.STEP);
        observe(name,run,"last escape and floor settlement; skip increment=" + run.getSkipGain());
        assert run.getShards()==8 && run.getSkipGain()==5 && board.getStats().getEligibleGold()==120;
        assert board.getPlayer().getGold()==168 && run.getFloorsCleared()==1;
        run.skipSpoils();
        observe(name,run,"skip reward posted");
        board.update(30);
        assert run.getShards()==13 && board.getPlayer().getGold()==168;
        observe(name,run,"advance another 30 seconds");
    }

    static void summitScoreChecks(PrintWriter out) throws Exception {
        BoundaryEvidence checks = new BoundaryEvidence(out);
        List<SpawnGroup> groups = List.of(new SpawnGroup(6,Form.SPIRE_WARDEN,1,0,0,10,false),
                new SpawnGroup(6,Form.IMP,50,0,0,10,false), new SpawnGroup(6,Form.IMP,40,0,200,10,false));
        ClimbRun run = ClimbRun.standalone(Difficulty.KNIGHT,0,10,checks.gate,groups,List.of());
        World board = run.getWorld();
        for (int wave = 1; wave <= 6; wave++) { board.startNextWave(); board.update(GameConfig.STEP); }
        List<Enemy> alive = List.copyOf(board.getEnemies());
        int start = board.getPlayer().getScore();
        for (int i = 1; i <= 40; i++) board.damageEnemy(alive.get(i),10000);
        board.enemyEscaped(alive.get(41));
        board.enemyEscaped(alive.get(42));
        int kills = board.getPlayer().getScore() - start;
        assert kills == 800 && board.getStats().getKills()==40 && board.getStats().getEscaped()==2;
        checks.observe("summit-imp-score",run,"40 killed, 2 escaped, 8 alive, 40 queued; kill points=" + kills);
        int wardenScore = alive.getFirst().getScoreGold() * GameConfig.SCORE_PER_REWARD_GOLD;
        int wallet = board.getPlayer().getGold();
        board.damageEnemy(alive.getFirst(),100000);
        board.update(1);
        int credit = board.getPlayer().getScore() - start - kills - wardenScore - 600;
        assert credit == 960 && kills + credit == 1760;
        assert board.getStats().getEligibleGold()==wallet && board.getStats().getKills()==41;
        checks.observe("summit-imp-score",run,"Warden victory; Imp victory points=" + credit + "; total Imp points=" + (kills + credit));

        run = ClimbRun.standalone(Difficulty.KNIGHT,0,10,checks.gate,List.of(groups.getFirst()),List.of(WAR_BANNER));
        board = run.getWorld();
        for (int wave = 1; wave <= 5; wave++) { board.startNextWave(); board.update(GameConfig.STEP); }
        // The Ballista stands beside its Tithe Banner in the inner courtyard.
        Tower banner = BattleRevisionChecks.max(board, WAR_BANNER,10,14);
        board.masterTower(banner,towerdefense.climb.tower.Mastery.TITHE);
        Tower gun = board.placeTower(BALLISTA,11,14);
        board.startNextWave();
        board.update(GameConfig.STEP);
        Enemy warden = board.getEnemies().getFirst();
        while (board.getEnemies().stream().noneMatch(Enemy::isSummoned)) board.update(GameConfig.STEP);
        Enemy summon = board.getEnemies().stream().filter(Enemy::isSummoned).findFirst().orElseThrow();
        board.getPlayer().spend(board.getPlayer().getGold()-190);
        start = board.getPlayer().getScore();
        assert towerdefense.climb.tower.ClimbAuras.titheOwner(board,gun)==banner;
        int titheBefore = ((towerdefense.climb.tower.ClimbTower) banner).getTitheKills();
        checks.observe("summoned-wraith-tithe",run,"summoned Wraith admitted; eligible wallet=190");
        board.damageEnemy(summon,10000,DamageKind.HIT,gun);
        assert board.getPlayer().getScore()==start && board.getPlayer().getGold()==190;
        int tithe = ((towerdefense.climb.tower.ClimbTower) banner).getTitheKills()-titheBefore;
        assert tithe==0;
        checks.observe("summoned-wraith-tithe",run,"covered kill; Tithe=" + tithe + "; gold and score change=0");
        board.damageEnemy(warden,100000,DamageKind.HIT,null);
        board.update(1);
        assert board.getStats().getEligibleGold()==190 && run.getShards()==4+5+3+6+4;
        checks.observe("summoned-wraith-tithe",run,"victory; savings shards=4");
    }

    /** Writes both checkpoint ledgers to the given evidence directory. */
    public static void main(String[] args) throws Exception {
        Path directory = Path.of(args[0]);
        Files.createDirectories(directory);
        try (PrintWriter out = new PrintWriter(Files.newBufferedWriter(directory.resolve("firing-plague.tsv")))) {
            FiringSnapshotChecks.run(out);
        }
        try (PrintWriter out = new PrintWriter(Files.newBufferedWriter(directory.resolve("call-thresholds.tsv")))) {
            CommerceChecks.callThresholds(out);
        }
        try (PrintWriter out = new PrintWriter(Files.newBufferedWriter(directory.resolve("summit-scoring.tsv")))) {
            summitScoreChecks(out);
        }
        try (PrintWriter out = new PrintWriter(Files.newBufferedWriter(directory.resolve("terminal.tsv")))) {
            BoundaryEvidence checks = new BoundaryEvidence(out);
            checks.delay(false);
            checks.delay(true);
            checks.warden(true,false);
            checks.warden(false,false);
        }
        try (PrintWriter out = new PrintWriter(Files.newBufferedWriter(directory.resolve("settlement.tsv")))) {
            BoundaryEvidence checks = new BoundaryEvidence(out);
            checks.finalLeak();
            checks.warden(true,true);
        }
    }
}
