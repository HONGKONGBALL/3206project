/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Links the enemy names in wave files to their constructors.
 */
package towerdefense.entity.enemy;

import java.util.function.BiFunction;
import towerdefense.entity.Sprite;
import towerdefense.map.PathRoute;

/** Enemy types accepted in a wave file. */
public enum EnemyType implements EnemyKind {
    GRUNT("Grunt", Sprite.ENEMY_GRUNT, Grunt::new),
    RUNNER("Runner", Sprite.ENEMY_RUNNER, Runner::new),
    TANK("Tank", Sprite.ENEMY_TANK, Tank::new),
    BOSS("Boss", Sprite.ENEMY_BOSS, Boss::new);

    private final String displayName;
    private final Sprite sprite;
    private final BiFunction<PathRoute, Integer, Enemy> constructor;

    EnemyType(String displayName, Sprite sprite, BiFunction<PathRoute, Integer, Enemy> constructor) {
        this.displayName = displayName;
        this.sprite = sprite;
        this.constructor = constructor;
    }

    /** Returns the enemy name shown to the player. */
    public String getDisplayName() {
        return displayName;
    }

    /** Returns the sprite for this enemy type. */
    public Sprite getSprite() {
        return sprite;
    }

    /** Returns whether this entry uses the boss lane. */
    public boolean isBoss() {
        return this == BOSS;
    }

    /** Creates a campaign enemy with its level and modifier scaling. */
    public Enemy spawn(PathRoute route, int floor, int wave, double hpFactor, double speedFactor) {
        Enemy enemy = create(route, wave);
        enemy.scale(hpFactor, speedFactor);
        return enemy;
    }

    Enemy create(PathRoute route, int wave) {
        return constructor.apply(route, wave);
    }
}
