/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Interpolates an enemy along its assigned lane.
 */
package towerdefense.entity.enemy;

import java.awt.geom.Point2D;
import towerdefense.core.GameConfig;
import towerdefense.entity.GameObject;
import towerdefense.map.PathRoute;

/** Lane progress, facing and knockback for one enemy. */
abstract class WalkingEnemy extends GameObject {
    private final PathRoute route;
    private double distance;
    private double slideLeft;
    private double heading;
    private boolean mirrored;

    WalkingEnemy(PathRoute route) {
        super(route.positionAt(0).x, route.positionAt(0).y);
        this.route = route;
        if (turnsWithPath()) {
            heading = route.headingAt(0);
        } else {
            mirrored = route.positionAt(1).x < route.positionAt(0).x;
        }
    }

    /** Returns the part of this step available for forward movement. */
    double advance(double dt, double speed) {
        double walkingTime = move(dt, speed);
        Point2D.Double position = route.positionAt(distance);
        if (turnsWithPath()) {
            turnTowards(route.headingAt(distance), dt);
        } else if (position.x != getX()) {
            mirrored = position.x < getX();
        }
        setPosition(position.x, position.y);
        return walkingTime;
    }

    protected void startAt(double progress) {
        distance = progress;
        Point2D.Double point = route.positionAt(progress);
        setPosition(point.x, point.y);
        if (turnsWithPath()) heading = route.headingAt(distance);
    }

    /** Places a split or summoned creature at its parent's position and facing. */
    protected void startBeside(WalkingEnemy parent) {
        startAt(parent.distance);
        mirrored = parent.mirrored;
    }

    void push(double tiles) {
        slideLeft = Math.min(distance, Math.max(slideLeft, tiles));
    }

    void cancelPush() {
        slideLeft = 0;
    }

    /** Returns the assigned walking lane. */
    public PathRoute getRoute() {
        return route;
    }

    /** Returns progress from the entrance in tiles. */
    public double getDistanceTravelled() {
        return distance;
    }

    /** Returns the sprite heading in radians. */
    public double getHeading() {
        return heading;
    }

    /** Reports whether the upright sprite faces left. */
    public boolean isMirrored() {
        return mirrored;
    }

    protected boolean turnsWithPath() {
        return true;
    }

    private double move(double dt, double speed) {
        if (slideLeft > 0) {
            double step = Math.min(slideLeft, GameConfig.KNOCKBACK_SPEED * dt);
            slideLeft -= step;
            distance -= step;
            if (slideLeft > 0) {
                return 0;
            }
            dt -= step / GameConfig.KNOCKBACK_SPEED;
        }
        distance += speed * dt;
        return dt;
    }

    private void turnTowards(double targetHeading, double dt) {
        double difference = targetHeading - heading;
        if (difference == 0) return;
        double shortestArc = Math.atan2(Math.sin(difference), Math.cos(difference));
        double maxTurn = GameConfig.ENEMY_TURN_RATE * dt;
        heading += Math.copySign(Math.min(Math.abs(shortestArc), maxTurn), shortestArc);
    }
}
