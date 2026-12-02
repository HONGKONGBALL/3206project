/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Implements rare and boss relic rules.
 */
package towerdefense.climb.run;

import static towerdefense.climb.run.RelicConfig.*;
import towerdefense.core.Modifier;
import towerdefense.core.World;
import towerdefense.entity.tower.Tower;
import towerdefense.core.GameState;
import towerdefense.entity.enemy.DamageKind;
import towerdefense.entity.enemy.Enemy;

/** Rule implementations for rare and boss relic cards. */
final class RareRelics {
    private RareRelics() { }

    static final class Executioner extends Modifier {
        /** Returns the execution threshold for this victim. */
        @Override
        public double executionThreshold(Enemy enemy) {
            return enemy.isBoss() ? BOSS_EXECUTE : EXECUTE;
        }
    }

    static final class ChainReaction extends Modifier {
        /** Resolves a death explosion with the triggering kill credit. */
        @Override
        public void deathEffect(Enemy dead, World world) {
            double amount = dead.getExactMaxHp() * CHAIN_DAMAGE;
            for (Enemy enemy : world.getEnemies()) {
                if (enemy.isTargetable() && Math.hypot(enemy.getX() - dead.getX(), enemy.getY() - dead.getY()) <= 1) {
                    world.damageEnemy(enemy, amount, DamageKind.BYPASS_ARMOR, dead.getKiller());
                }
            }
        }
    }

    static final class Overtime extends Modifier {
        /** Adds speed after the active wave releases its last spawn. */
        @Override
        public double attackSpeedBonus(Tower source, World world, double bonus) {
            return world.getState() == GameState.WAVE && world.isSpawningFinished() ? add(bonus, OVERTIME_SPEED) : bonus;
        }
    }

    static final class SecondWind extends Modifier {
        private boolean spent;

        /** Restores life on the first fatal ordinary escape of the run. */
        @Override
        public int rescueLives(int lives) {
            if (lives == 0 && !spent) {
                spent = true;
                return WIND_LIVES;
            }
            return lives;
        }
    }

    static final class Cartographer extends Modifier {
        /** Choose among four doors. */
        @Override
        public int doorCount(int amount) {
            return amount + 1;
        }
    }

    static final class GlassSpire extends Modifier {
        /** Increases outgoing tower damage. */
        @Override
        public double outgoingDamage(Tower source, World world, double amount) {
            return amount * GLASS_DAMAGE;
        }

        /** Charges an extra life when an enemy escapes. */
        @Override
        public int escapeCost(int cost) {
            return cost + 1;
        }
    }

    static final class TreantHeart extends Modifier {
        /** Grants life immediately when picked. */
        @Override
        public int acquisitionLives(int lives) {
            return lives + HEART_LIVES;
        }

        /** Restores life at each later boss kill. */
        @Override
        public int bossKillHealing(int heal) {
            return heal + HEART_BOSS;
        }
    }

    static final class GiantsRime extends Modifier {
        /** Scales the health of subsequent spawns. */
        @Override
        public double enemyHp(double factor) {
            return factor * RIME_HP;
        }

        /** Extends the most recently projected slow beyond its last active tick. */
        @Override
        public int auraSlowTicks(int ticks) {
            return ticks + RIME_LINGER_TICKS;
        }

        /** Lengthens tower-applied freeze and stun. */
        @Override
        public double controlDuration(double seconds) {
            return seconds * RIME_TIME;
        }
    }
}
