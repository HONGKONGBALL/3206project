/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Defines the information shared by scheduled enemy types.
 */
package towerdefense.entity.enemy;

import towerdefense.entity.Sprite;
import towerdefense.map.PathRoute;

/** A roster entry that can create a scheduled enemy. */
public interface EnemyKind {
    /** Returns the preview sprite. */
    Sprite getSprite();

    /** Returns whether this form uses the boss lane. */
    boolean isBoss();

    /** Spawns this form with the floor's health and speed multipliers. */
    Enemy spawn(PathRoute route, int floor, int wave, double hpFactor, double speedFactor);
}
