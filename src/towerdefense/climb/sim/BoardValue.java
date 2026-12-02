/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Prices hypothetical board states with the frozen reference values and banner rules.
 */
package towerdefense.climb.sim;

import static towerdefense.entity.tower.TowerType.*;
import towerdefense.climb.tower.ClimbTower;
import towerdefense.climb.tower.ClimbTowerConfig;
import towerdefense.climb.tower.Mastery;
import towerdefense.core.Modifier;
import towerdefense.core.World;
import towerdefense.entity.tower.Tower;
import towerdefense.entity.tower.TowerType;

final class BoardValue {
    static final class Piece {
        private final TowerType type;
        private final int level;
        private final Mastery mastery;
        private final boolean standard;
        private final int id;
        private final boolean active;

        Piece(TowerType type, int level, Mastery mastery, boolean standard, int id, boolean active) {
            this.type = type;
            this.level = level;
            this.mastery = mastery;
            this.standard = standard;
            this.id = id;
            this.active = active;
        }

        Piece(ClimbTower t) {
            this(t.getType(), t.getLevel(), t.getMastery(), t.isStandard(), t.getCreationId(), t.canProjectAura());
        }

        static Piece build(TowerType type) {
            return new Piece(type, 1, null, false, Integer.MAX_VALUE, true);
        }

        Piece upgrade() { return new Piece(type, level + 1, null, false, id, active); }
        Piece master(Mastery m) { return new Piece(type, level, m, false, id, active); }
        boolean continuous() { return active && (type == CHILL_BEACON || type == FROSTBITE_SPIRE); }
        int slowRank() { return type == FROSTBITE_SPIRE ? 4 : level; }
        int exposureRank() { return mastery == Mastery.BRITTLE ? 4 : type == FROSTBITE_SPIRE ? 3 : level; }
        boolean drums() { return projects() && mastery == Mastery.WAR_DRUMS; }
        boolean projects() { return (standard || type == WAR_BANNER) && active; }
    }

    private final SupportField support;
    private final RoadFootprints roads;
    private final WaveValues values;
    private final Modifier rules;
    private final double bannerRadius;
    private final Piece[] board = new Piece[RoadFootprints.COLS * RoadFootprints.ROWS];
    private final double[] current = new double[board.length];

    BoardValue(World world, RoadFootprints roads, WaveValues values) {
        this.roads = roads;
        this.values = values;
        rules = world.getModifier();
        bannerRadius = rules.auraRadius(WAR_BANNER, WAR_BANNER.stats().range(1));
        for (Tower tower : world.getTowers()) {
            board[site(tower)] = new Piece((ClimbTower) tower);
        }
        for (int i = 0; i < board.length; i++) current[i] = credit(i);
        support = field();
    }

    static int site(Tower t) { return t.getRow() * RoadFootprints.COLS + t.getCol(); }
    Piece at(int site) { return board[site]; }

    private boolean covers(int source, int target) {
        boolean diagonal = source % RoadFootprints.COLS != target % RoadFootprints.COLS
                && source / RoadFootprints.COLS != target / RoadFootprints.COLS;
        return bannerRadius >= (diagonal ? Math.sqrt(2) : 1);
    }

    private int count(Piece p, int site, int lane, boolean drums) {
        double range = p.type.stats().range(p.level) + (drums ? ClimbTowerConfig.DRUMS_RANGE : 0);
        double outer = p.type == CHILL_BEACON || p.type == FROSTBITE_SPIRE
                ? rules.auraRadius(p.type, range) : rules.towerRange(p.type, range);
        return roads.count(site, lane, p.type.stats().minimum(), outer);
    }

    private boolean drumsAt(int site) {
        for (int i : roads.neighbours(site)) {
            Piece b = board[i];
            if (b != null && b.drums() && covers(i, site)) return true;
        }
        return false;
    }

    int buildCount(TowerType type, int site, int lane) {
        return count(Piece.build(type), site, lane, drumsAt(site));
    }

    private SupportField field() {
        SupportField field = new SupportField();
        for (int i = 0; i < board.length; i++) {
            Piece p = board[i];
            if (p == null || !p.continuous()) continue;
            field.cover(roads.roadOrder(i), count(p, i, -1, drumsAt(i)), p.slowRank(), p.exposureRank());
        }
        return field;
    }

    private double credit(int site) {
        Piece p = board[site];
        if (p == null || p.type == WAR_BANNER) return 0;
        boolean drums = false;
        boolean tithe = false;
        Piece winner = null;
        double speed = 0;
        for (int i : roads.neighbours(site)) {
            Piece source = board[i];
            if (source == null || !source.projects() || !covers(i, site)) continue;
            drums |= source.mastery == Mastery.WAR_DRUMS;
            tithe |= source.mastery == Mastery.TITHE;
            double effective = rules.bannerBonus(ClimbTowerConfig.banner(source.level));
            if (effective > speed || effective == speed && winner != null && source.id < winner.id) {
                speed = effective;
                winner = source;
            }
        }
        double own = values.value(p.type, p.level, p.mastery, p.standard);
        double banner3 = p.standard || tithe ? values.value(WAR_BANNER, 3, null, false) : 0;
        if (p.standard) own -= banner3;
        if (winner != null && p.type.stats().interval() > 0) {
            double external = p.standard ? Math.max(0, speed - ClimbTowerConfig.banner(3)) : speed;
            own += values.value(WAR_BANNER, winner.level, null, false) * external / ClimbTowerConfig.banner(winner.level);
        }
        if (tithe && (p.type.stats().interval() > 0 || p.type == FROSTBITE_SPIRE)) {
            own += values.value(WAR_BANNER, 3, Mastery.TITHE, false) - banner3;
        }
        int acquired = count(p, site, -1, drums);
        return own * (p.type == RAILGUN ? roads.railgunCount(site, acquired) : acquired);
    }

    double gain(int site, Piece result, int partner) {
        Piece old = board[site];
        Piece removed = partner >= 0 ? board[partner] : null;
        board[site] = result;
        if (partner >= 0) board[partner] = null;
        double gain = credit(site) - current[site];
        if (partner >= 0) gain -= current[partner];
        boolean local = result.projects() || old != null && old.projects();
        if (local) {
            for (int i : roads.neighbours(site)) {
                if (i != partner && board[i] != null) gain += credit(i) - current[i];
            }
        }
        if (removed != null && removed.projects()) {
            for (int i : roads.neighbours(partner)) {
                if (i != site && board[i] != null && !(local && adjacent(i, site))) gain += credit(i) - current[i];
            }
        }
        if (old == null && result.continuous() && partner < 0) {
            gain += support.added(roads.roadOrder(site), count(result, site, -1, drumsAt(site)),
                    result.slowRank(), result.exposureRank(), values);
        } else if (changesSupport(old) || changesSupport(result) || changesSupport(removed)) {
            gain += field().gainOver(support, values);
        }
        board[site] = old;
        if (partner >= 0) board[partner] = removed;
        return gain;
    }

    private boolean changesSupport(Piece p) {
        return p != null && (p.continuous() || p.drums());
    }

    private boolean adjacent(int a, int b) {
        return Math.abs(a % RoadFootprints.COLS - b % RoadFootprints.COLS) <= 1
                && Math.abs(a / RoadFootprints.COLS - b / RoadFootprints.COLS) <= 1;
    }
}
