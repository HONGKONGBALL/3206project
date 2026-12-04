/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Collects each combat tick's gate crossings and resolves climb defeat priority.
 */
package towerdefense.core;

import towerdefense.climb.enemy.SpireWarden;
import java.util.ArrayList;
import java.util.List;
import towerdefense.entity.enemy.Enemy;
import towerdefense.entity.fx.Burst;
import towerdefense.entity.fx.FloatingText;

/** Resolves boss and ordinary escapes in their specified order. */
final class GateCrossings {
    private final World world;
    private final List<GameListener> listeners;
    private final List<Enemy> crossing = new ArrayList<>();
    private boolean collecting;
    private boolean bossEscaped;
    private boolean wallFallen;

    GateCrossings(World world, List<GameListener> listeners) {
        this.world = world;
        this.listeners = listeners;
    }

    void beginMovement() {
        collecting = world.isClimbBattle();
    }

    void cross(Enemy enemy) {
        if (collecting) crossing.add(enemy);
        else settle(enemy);
    }

    void finishMovement() {
        collecting = false;
        for (Enemy enemy : crossing) {
            if (endsRun(enemy)) {
                settle(enemy);
                crossing.clear();
                return;
            }
        }
        for (Enemy enemy : crossing) {
            settle(enemy);
            if (world.getPlayer().getLives() == 0) break;
        }
        crossing.clear();
    }

    private void settle(Enemy enemy) {
        Player player = world.getPlayer();
        enemy.markDead();
        world.addEffect(Burst.baseHit(enemy.getX(), enemy.getY()));
        if (enemy instanceof SpireWarden warden && warden.breaksWall()) {
            world.addEffect(FloatingText.banner(world.getMap().cols() / 2.0, 5, "The Warden smashes the wall!"));
            wallFallen = true;
            for (GameListener listener : listeners) listener.onWallBroken(enemy);
            return;
        }
        if (endsRun(enemy)) {
            int remaining = player.getLives();
            player.loseLives(remaining);
            bossEscaped = true;
            world.addEffect(FloatingText.livesLost(enemy.getX(), enemy.getY(), remaining));
        } else {
            int cost = world.getModifier().escapeCost(enemy.getLivesCost());
            player.loseLives(cost);
            if (world.isClimbBattle() && player.getLives() == 0) {
                player.heal(world.getModifier().rescueLives(0));
            }
            world.addEffect(FloatingText.livesLost(enemy.getX(), enemy.getY(), cost));
        }
        for (GameListener listener : listeners) listener.onEnemyEscaped(enemy);
    }

    /** A boss at the gate ends the climb outright: all lives go and Second Wind cannot save the run. */
    private boolean endsRun(Enemy enemy) {
        return !(enemy instanceof SpireWarden warden && warden.breaksWall())
                && world.isClimbBattle() && (enemy.isBoss() || enemy.endsRunAtGate());
    }

    /** Reports, once, that the sealed Warden broke the outer wall during the last step. */
    boolean takeWallFall() {
        boolean fallen = wallFallen;
        wallFallen = false;
        return fallen;
    }

    boolean wardenEscaped() {
        return bossEscaped;
    }

}
