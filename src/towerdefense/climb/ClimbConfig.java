/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Holds the climb roster, wave budgets and combat constants.
 */
package towerdefense.climb;

import java.awt.Color;

import static towerdefense.climb.ClimbConfig.Form.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.function.BiFunction;
import towerdefense.climb.enemy.Blobling;
import towerdefense.climb.enemy.ClimbEnemy;
import towerdefense.climb.enemy.DireWolf;
import towerdefense.climb.enemy.ElderTreant;
import towerdefense.climb.enemy.FrostGiant;
import towerdefense.climb.enemy.Goblin;
import towerdefense.climb.enemy.Imp;
import towerdefense.climb.enemy.Envoy;
import towerdefense.climb.enemy.MagmaBlob;
import towerdefense.climb.enemy.MagmaColossus;
import towerdefense.climb.enemy.Raider;
import towerdefense.climb.enemy.Shaman;
import towerdefense.climb.enemy.Shieldbearer;
import towerdefense.climb.enemy.SnowStalker;
import towerdefense.climb.enemy.SpireWarden;
import towerdefense.climb.enemy.Wraith;
import towerdefense.core.GameConfig;
import towerdefense.entity.Sprite;
import towerdefense.entity.enemy.EnemyKind;
import towerdefense.map.PathRoute;

/** Numerical rules for Tower Climb. */
public final class ClimbConfig {
    private static final BigDecimal TICKS_PER_SECOND = BigDecimal.valueOf(Math.round(1 / GameConfig.STEP));
    public static final int FUSION_FEE = 60;
    public static final int WAVE_BASE = 25;
    public static final int LATER_CALL = 15;
    public static final int BASE_GOLD = 405;
    public static final int FLOOR_GOLD = 65;
    public static final int LEAN_PERCENT = 70;
    public static final int REFUND_PERCENT = 70;
    public static final int FULL_PERCENT = 100;

    public static final double WAVE_HP = 0.10;
    public static final double FLOOR_HP = 0.14;
    public static final int BASE_BUDGET = 40;
    public static final double FLOOR_BUDGET = 0.22;
    public static final double WAVE_BUDGET = 0.30;
    public static final double BOSS_SHARE = 0.60;
    public static final int ACT_LENGTH = 3;
    public static final int FIRST_UNLOCKED = 3;
    public static final double GROUP_DELAY = 4;
    public static final int CHAMPION_HP = 4;
    public static final double CHAMPION_SCALE = 1.3;
    public static final double WALK_CYCLE_TILES = 0.9;
    public static final double WALK_MIN_CYCLES_PER_SECOND = 0.9;
    public static final double WALK_MAX_CYCLES_PER_SECOND = 2.2;
    public static final int RAIDER_ARMOR = 3;
    public static final int BOSS_ARMOR = 8;
    public static final int SHIELD_HP = 120;
    public static final double REFILL_DELAY = 3;
    public static final double HEAL_INTERVAL = 2;
    public static final double HEAL_RADIUS = 1.5;
    public static final double HEAL_SHARE = 0.08;
    public static final double REGEN = 12;
    public static final double GIANT_INTERVAL = 7;
    public static final double FREEZE_RADIUS = 2.5;
    public static final double FREEZE_TIME = 2.5;
    public static final double SOLID_TIME = 2;
    public static final double PHASE_TIME = 1.2;
    public static final float PHASE_ALPHA = 0.35f;
    public static final double SHIMMER_TIME = 0.3;
    public static final int CHILD_COUNT = 2;
    public static final int TRIPLE_HP = 3;
    public static final int BLOBLING_HP_DIVISOR = 3;
    public static final double BLOBLING_SCALE = 0.6;
    public static final double PLAGUE_RADIUS = 1.2;
    public static final int TITHE_GOLD = 1;
    public static final Color POISON_TINT = new Color(111, 215, 69);
    public static final double POISON_TINT_ALPHA = 0.55;
    public static final double SUMMON_INTERVAL = 8;
    public static final double WARDEN_THRESHOLD = 0.5;
    public static final double WARDEN_SPEED = 1.5;

    /** Converts a positive game interval to its first due simulation tick. */
    public static int ticks(double seconds) {
        return BigDecimal.valueOf(seconds).multiply(TICKS_PER_SECOND).setScale(0, RoundingMode.CEILING).intValue();
    }

    private static final double PERCENT = 100;

    /** Wave patterns and boss for each act, in specification order. */
    public enum Act {
        GREENWOOD(ELDER_TREANT,
                pattern(part(GOBLIN, 100)),
                pattern(part(GOBLIN, 60), part(DIRE_WOLF, 40)),
                pattern(part(DIRE_WOLF, 100)),
                pattern(part(GOBLIN, 55), part(SHAMAN, 45)),
                pattern(part(DIRE_WOLF, 50), part(GOBLIN, 30), part(SHAMAN, 20))),
        FROSTPASS(FROST_GIANT,
                pattern(part(RAIDER, 100)),
                pattern(part(RAIDER, 60), part(SNOW_STALKER, 40)),
                pattern(part(SNOW_STALKER, 100)),
                pattern(part(SHIELDBEARER, 60), part(RAIDER, 40)),
                pattern(part(SHIELDBEARER, 40), part(SNOW_STALKER, 60))),
        CINDERLANDS(MAGMA_COLOSSUS,
                pattern(part(IMP, 100)),
                pattern(part(IMP, 50), part(MAGMA_BLOB, 50)),
                pattern(part(WRAITH, 60), part(IMP, 40)),
                pattern(part(MAGMA_BLOB, 60), part(WRAITH, 40)),
                pattern(part(IMP, 40), part(MAGMA_BLOB, 30), part(WRAITH, 30))),
        SUMMIT(SPIRE_WARDEN,
                pattern(part(DIRE_WOLF, 50), part(IMP, 50)),
                pattern(part(RAIDER, 70), part(SHAMAN, 30)),
                pattern(part(SHIELDBEARER, 50), part(SNOW_STALKER, 50)),
                pattern(part(MAGMA_BLOB, 50), part(WRAITH, 50)),
                pattern(part(SHIELDBEARER, 35), part(WRAITH, 35), part(SHAMAN, 30)),
                pattern(part(IMP, 100)));

        private final Form boss;
        private final Share[][] patterns;

        Act(Form boss, Share[]... patterns) {
            this.boss = boss;
            this.patterns = patterns;
        }

        Form boss() {
            return boss;
        }

        int groups(int pattern) {
            return patterns[pattern].length;
        }

        Share share(int pattern, int group) {
            return patterns[pattern][group];
        }
    }

    static final class Share {
        private final Form form;
        private final int percent;

        private Share(Form form, int percent) {
            this.form = form;
            this.percent = percent;
        }

        Form form() {
            return form;
        }

        int count(double budget) {
            return Math.max(1, (int) Math.round(percent * budget / (PERCENT * form.getPrice())));
        }
    }

    private static Share part(Form form, int percent) {
        return new Share(form, percent);
    }

    private static Share[] pattern(Share... groups) {
        return groups;
    }

    private ClimbConfig() {
    }

    /** Base statistics and sprite for each climb form. */
    public enum Form implements EnemyKind {
        GOBLIN(55, 1.6, 4, 1, 4, 0.8, Sprite.GOBLIN,
                Goblin::new),
        DIRE_WOLF(30, 3.2, 3, 1, 3, 0.25, Sprite.DIRE_WOLF,
                DireWolf::new),
        SHAMAN(90, 1.3, 9, 1, 10, 2.5, Sprite.SHAMAN,
                Shaman::new),
        ELDER_TREANT(2400, 0.6, 80, 5, 0, 0, Sprite.ELDER_TREANT,
                ElderTreant::new),
        RAIDER(190, 1.4, 6, 1, 7, 0.9, Sprite.RAIDER,
                Raider::new),
        SNOW_STALKER(70, 2.6, 6, 1, 6, 0.6, Sprite.SNOW_STALKER,
                SnowStalker::new),
        SHIELDBEARER(260, 1, 14, 2, 16, 2.5, Sprite.SHIELDBEARER,
                Shieldbearer::new),
        FROST_GIANT(3600, 0.55, 140, 6, 0, 0, Sprite.FROST_GIANT,
                FrostGiant::new),
        IMP(22, 2.4, 2, 1, 2, 0.2, Sprite.IMP,
                Imp::new),
        MAGMA_BLOB(180, 1.1, 8, 2, 12, 1.8, Sprite.MAGMA_BLOB,
                MagmaBlob::new),
        BLOBLING(0, 1.8, 2, 1, 0, 0, Sprite.MAGMA_BLOB,
                Blobling::new),
        WRAITH(140, 1.7, 10, 1, 10, 1.5, Sprite.WRAITH,
                Wraith::new),
        MAGMA_COLOSSUS(4800, 0.5, 200, 8, 0, 0, Sprite.MAGMA_COLOSSUS,
                MagmaColossus::new),
        SPIRE_WARDEN(2200, 0.45, 0, 0, 0, 0, Sprite.SPIRE_WARDEN,
                SpireWarden::new),
        ENVOY(700, 0.45, 30, 2, 0, 1, Sprite.ENVOY, Envoy::new);

        private final int hp;
        private final double speed;
        private final int gold;
        private final int lives;
        private final int price;
        private final double interval;
        private final Sprite sprite;

        private final BiFunction<PathRoute, WaveStats, ClimbEnemy> constructor;

        Form(int hp, double speed, int gold, int lives, int price, double interval, Sprite sprite,
             BiFunction<PathRoute, WaveStats, ClimbEnemy> constructor) {
            this.constructor = constructor;
            this.hp = hp;
            this.speed = speed;
            this.gold = gold;
            this.lives = lives;
            this.price = price;
            this.interval = interval;
            this.sprite = sprite;
        }

        /** Returns the roster hp. */
        public int getBaseHp() {
            return hp;
        }

        /** Returns the roster speed. */
        public double getSpeed() {
            return speed;
        }

        /** Returns the roster gold. */
        public int getGold() {
            return gold;
        }

        /** Returns the roster lives. */
        public int getLives() {
            return lives;
        }

        /** Returns the roster price. */
        public int getPrice() {
            return price;
        }

        /** Returns the roster interval. */
        public double getInterval() {
            return interval;
        }

        /** Returns the roster sprite. */
        public Sprite getSprite() {
            return sprite;
        }

        /** Identifies the free boss group. */
        @Override
        public boolean isBoss() {
            return price == 0 && this != BLOBLING && this != ENVOY;
        }

        /** Creates this form with the supplied floor and wave multipliers. */
        @Override
        public ClimbEnemy spawn(PathRoute route, int floor, int wave, double hpFactor, double speedFactor) {
            return create(route, new WaveStats(floor, wave, hpFactor, speedFactor));
        }

        /** Creates this form with an existing wave's multipliers. */
        public ClimbEnemy create(PathRoute route, WaveStats stats) {
            return constructor.apply(route, stats);
        }
    }
}
