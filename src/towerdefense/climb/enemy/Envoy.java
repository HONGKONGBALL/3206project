/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-04
 * Description: Implements the armored citadel escort and its seven looks.
 */
package towerdefense.climb.enemy;

import towerdefense.climb.ClimbConfig.Form;
import towerdefense.climb.WaveStats;
import towerdefense.entity.Sprite;
import towerdefense.map.PathRoute;

/** A gold-armored member of the Warden's escort; each of the seven has its own look. */
public final class Envoy extends ClimbEnemy {
    private static final Sprite[] LOOKS = {Sprite.ENVOY, Sprite.ENVOY_2, Sprite.ENVOY_3,
            Sprite.ENVOY_4, Sprite.ENVOY_5, Sprite.ENVOY_6, Sprite.ENVOY_7};
    private Sprite look = Sprite.ENVOY;

    /** Picks the look of the escort member that spawns in this place of the procession. */
    public void assignLook(int place) { look = LOOKS[Math.floorMod(place, LOOKS.length)]; }

    /** Returns this member's own sprite instead of the form's shared one. */
    @Override
    public Sprite getSprite() { return look; }

    /** Spawns the escort on the Warden's lane. */
    public Envoy(PathRoute route, WaveStats stats) { super(Form.ENVOY, route, stats); }

    @Override
    protected double armor() { return 4; }
}
