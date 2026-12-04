/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Loads the game's sprite images and draws them at map coordinates.
 */
package towerdefense.entity;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;
import towerdefense.core.GameConfig;

/** The sprite images used by the game. */
public enum Sprite {
    CLIMB_BOLT("climb/bolt.png"), CLIMB_BOMB("climb/bomb.png"),
    VENOM_GLOB("climb/venom_glob.png"), FIRE_PATCH("climb/fire_patch.png"), SHARD("climb/shard.png"),
    BALLISTA_MASTERED("towers/ballista_mastered.png"),
    BALLISTA("towers/ballista.png"),
    TESLA_COIL_MASTERED("towers/tesla_coil_mastered.png"),
    TESLA_COIL("towers/tesla_coil.png"),
    CHILL_BEACON_MASTERED("towers/chill_beacon_mastered.png"),
    CHILL_BEACON("towers/chill_beacon.png"),
    BOMBARD_MASTERED("towers/bombard_mastered.png"),
    BOMBARD("towers/bombard.png"),
    VENOM_SPIRE_MASTERED("towers/venom_spire_mastered.png"),
    VENOM_SPIRE("towers/venom_spire.png"),
    WAR_BANNER_MASTERED("towers/war_banner_mastered.png"),
    WAR_BANNER("towers/war_banner.png"),
    RAILGUN("towers/railgun.png"),
    SIEGE_ENGINE("towers/siege_engine.png"),
    ARC_BLIGHT("towers/arc_blight.png"),
    CRYO_MORTAR("towers/cryo_mortar.png"),
    FROSTBITE_SPIRE("towers/frostbite_spire.png"),
    GOBLIN("enemies/goblin.png"),
    DIRE_WOLF("enemies/dire_wolf.png"),
    SHAMAN("enemies/shaman.png"),
    ELDER_TREANT("enemies/elder_treant.png"),
    RAIDER("enemies/raider.png"),
    SNOW_STALKER("enemies/snow_stalker.png"),
    SHIELDBEARER("enemies/shieldbearer.png"),
    FROST_GIANT("enemies/frost_giant.png"),
    IMP("enemies/imp.png"),
    MAGMA_BLOB("enemies/magma_blob.png"),
    WRAITH("enemies/wraith.png"),
    MAGMA_COLOSSUS("enemies/magma_colossus.png"),
    SPIRE_WARDEN("enemies/spire_warden.png"),
    ENVOY("enemies/envoy.png"), ENVOY_2("enemies/envoy_2.png"), ENVOY_3("enemies/envoy_3.png"),
    ENVOY_4("enemies/envoy_4.png"), ENVOY_5("enemies/envoy_5.png"), ENVOY_6("enemies/envoy_6.png"),
    ENVOY_7("enemies/envoy_7.png"),
    GROUND("ground.png"),
    ROAD_EW("road_ew.png"), ROAD_NS("road_ns.png"),
    ROAD_NE("road_ne.png"), ROAD_NW("road_nw.png"),
    ROAD_ES("road_es.png"), ROAD_SW("road_sw.png"),
    BLOCKED_0("blocked_0.png"), BLOCKED_1("blocked_1.png"), BLOCKED_2("blocked_2.png"),
    SPAWN("spawn.png"), BASE("base.png"),
    CLIMB_TOWER_BASE("climb/tower_base.png"),
    ARROW("arrow.png"), EXPLOSION("explosion.png"),
    ICON_GOLD("ui/icon_gold.png"), ICON_LIVES("ui/icon_lives.png"),
    ICON_MUSIC("ui/icon_music.png"), PANEL("ui/panel.png"), TITLE("ui/title.png"),
    DOOR_FOG("climb/fog.png"),
    DOOR_CHAMPIONS("climb/champions.png"),
    RELIC_WHETSTONE("relics/whetstone.png"),
    RELIC_TIGHT_RANKS("relics/tight_ranks.png"),
    RELIC_FIELD_RATIONS("relics/field_rations.png"),
    RELIC_CONDUCTOR("relics/conductor.png"),
    RELIC_LINGERING_VENOM("relics/lingering_venom.png"),
    RELIC_GILDED_BANNER("relics/gilded_banner.png"),
    RELIC_EXECUTIONER("relics/executioner.png"),
    RELIC_CARTOGRAPHER("relics/cartographer.png"),
    RELIC_GLASS_SPIRE("relics/glass_spire.png"),
    RELIC_ARROWS("relics/arrows.png"),
    RELIC_SHELLS("relics/shells.png"),
    RELIC_EYE("relics/eye.png"),
    RELIC_RAPID("relics/rapid.png"),
    RELIC_FUSE("relics/fuse.png"),
    RELIC_COLD("relics/cold.png"),
    RELIC_FROST("relics/frost.png"),
    RELIC_BLAST("relics/blast.png"),
    RELIC_BARGAIN("relics/bargain.png"),
    RELIC_ENGINEER("relics/engineer.png"),
    RELIC_SALVAGE("relics/salvage.png"),
    RELIC_BOUNTY("relics/bounty.png"),
    RELIC_INTEREST("relics/interest.png"),
    RELIC_CHEST("relics/chest.png"),
    RELIC_HEART("relics/heart.png"),
    DOOR_QUIET("relics/door_quiet.png"),
    DOOR_SWIFT("relics/door_swift.png"),
    DOOR_TOUGH("relics/door_tough.png"),
    DOOR_HORDE("relics/door_horde.png"),
    DOOR_POOR("relics/door_poor.png");

    private final String fileName;
    private BufferedImage image;
    private BufferedImage smallImage;
    private BufferedImage phaseOverlay;
    private BufferedImage[] walkFrames;
    private BufferedImage[] overlayFrames;
    private int firstPaintedRow = -1;
    private record TintKey(int frame, Color tint) { }

    private final Map<TintKey, BufferedImage> silhouettes = new HashMap<>();

    Sprite(String fileName) {
        this.fileName = fileName;
    }

    /** Loads every sprite from the directory before the window opens. */
    public static void loadAll(File directory) throws IOException {
        for (Sprite sprite : values()) {
            sprite.firstPaintedRow = -1;
            File file = new File(directory, sprite.fileName);
            if (sprite.fileName.startsWith("relics/") || sprite == DOOR_FOG || sprite == DOOR_CHAMPIONS) {
                String small = sprite.fileName.substring(0, sprite.fileName.length() - 4) + "_small.png";
                sprite.smallImage = readOptional(new File(directory, small));
            }
            if (sprite.fileName.startsWith("enemies/")) {
                String walk = sprite.fileName.substring(0, sprite.fileName.length() - 4) + "_walk.png";
                sprite.walkFrames = readStrip(new File(directory, walk));
            }
            if (sprite == FIRE_PATCH) {
                sprite.walkFrames = readStrip(new File(directory, "climb/fire_patch_anim.png"));
            }
            if (sprite == WRAITH) {
                sprite.overlayFrames = readStrip(new File(directory, "enemies/wraith_phase_overlay_walk.png"));
                sprite.phaseOverlay = readOptional(new File(directory, "enemies/wraith_phase_overlay.png"));
            }
            if (!file.exists() && (sprite.fileName.startsWith("enemies/")
                    || sprite.fileName.startsWith("relics/")
                    || sprite.fileName.startsWith("towers/") || sprite.fileName.startsWith("climb/"))) {
                sprite.image = standIn(file.getName());
                sprite.silhouettes.clear();
                continue;
            }
            sprite.image = readImage(file);
            sprite.silhouettes.clear();
        }
    }

    private static BufferedImage[] readStrip(File file) throws IOException {
        BufferedImage strip = readOptional(file);
        if (strip == null) return null;
        int size = strip.getHeight();
        if (strip.getWidth() % size != 0) throw new IOException("Invalid walk strip dimensions: " + file);
        BufferedImage[] frames = new BufferedImage[strip.getWidth() / size];
        for (int i = 0; i < frames.length; i++) {
            frames[i] = strip.getSubimage(i * size, 0, size, size);
        }
        return frames;
    }

    /** Returns the number of poses in the walk cycle. */
    public int frameCount() {
        return walkFrames == null ? 1 : walkFrames.length;
    }

    private BufferedImage bodyFrame(int frame) {
        return walkFrames == null ? image : walkFrames[frame];
    }

    private static BufferedImage readOptional(File file) throws IOException {
        return file.exists() ? readImage(file) : null;
    }

    private static BufferedImage readImage(File file) throws IOException {
        try (FileInputStream input = new FileInputStream(file)) {
            BufferedImage result = ImageIO.read(input);
            if (result == null) throw new IOException("Cannot decode sprite " + file);
            return result;
        }
    }

    private static BufferedImage standIn(String name) {
        int size = GameConfig.SPRITE_PIXELS_PER_TILE;
        BufferedImage result = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = result.createGraphics();
        g.setColor(new Color(name.hashCode()));
        g.fillOval(0, 0, size, size);
        g.setColor(Color.WHITE);
        g.setFont(g.getFont().deriveFont((float) size / 2));
        String letter = name.substring(0, 1).toUpperCase(java.util.Locale.ROOT);
        g.drawString(letter, (size - g.getFontMetrics().stringWidth(letter)) / 2,
                (size + g.getFontMetrics().getAscent() - g.getFontMetrics().getDescent()) / 2);
        g.dispose();
        return result;
    }

    /** Returns the top painted edge of an upright sprite in map pixels. */
    public int paintedTop(double y, double scale) {
        if (firstPaintedRow < 0) firstPaintedRow = findPaintedRow();
        double offset = (firstPaintedRow - image.getHeight() / 2.0) * pixelScale(scale);
        return (int) Math.floor(y * GameConfig.TILE_SIZE + offset);
    }

    /** Returns the highest painted row over the still image and every walk pose. */
    private int findPaintedRow() {
        int top = findPaintedRow(image);
        if (walkFrames != null) {
            for (BufferedImage pose : walkFrames) top = Math.min(top, findPaintedRow(pose));
        }
        return top;
    }

    private static int findPaintedRow(BufferedImage picture) {
        for (int y = 0; y < picture.getHeight(); y++) {
            for (int x = 0; x < picture.getWidth(); x++) {
                if ((picture.getRGB(x, y) >>> 24) != 0) return y;
            }
        }
        return picture.getHeight();
    }

    /** Returns the horizontal extent from the centre of the upright image in map pixels. */
    public int halfWidth(double scale) {
        return (int) Math.ceil(image.getWidth() * pixelScale(scale) / 2);
    }

    private static double pixelScale(double scale) {
        return scale * GameConfig.TILE_SIZE / GameConfig.SPRITE_PIXELS_PER_TILE;
    }

    /** Stretches the whole sprite into a rectangle in pixels. */
    public void drawInto(Graphics2D g, int x, int y, int width, int height) {
        BufferedImage picture = smallImage != null && width <= 32 && height <= 32 ? smallImage : image;
        g.drawImage(picture, x, y, width, height, null);
    }

    /** Draws the image centred at (x, y) in tiles, rotated clockwise in radians. */
    public void draw(Graphics2D g, double x, double y, double angle) {
        draw(g, x, y, angle, 1);
    }

    /** Draws the sprite at a multiple of its usual map size. */
    public void draw(Graphics2D g, double x, double y, double angle, double scale) {
        draw(g, x, y, angle, scale, false);
    }

    /** Draws a scaled sprite, optionally mirrored across its local vertical axis. */
    public void draw(Graphics2D g, double x, double y, double angle, double scale, boolean mirrored) {
        draw(g, x, y, angle, scale, mirrored, 0);
    }

    public void draw(Graphics2D g, double x, double y, double angle, double scale, boolean mirrored, int frame) {
        drawImage(g, bodyFrame(frame), x, y, angle, scale, mirrored);
    }

    /** Paints the phase artwork using the wraith body as the transform origin. */
    public void drawPhaseOverlay(Graphics2D g, double x, double y, double angle, double scale, boolean mirrored) {
        drawPhaseOverlay(g, x, y, angle, scale, mirrored, 0);
    }

    public void drawPhaseOverlay(Graphics2D g, double x, double y, double angle, double scale,
                                 boolean mirrored, int frame) {
        BufferedImage overlay = overlayFrames == null ? phaseOverlay : overlayFrames[frame];
        if (overlay != null) drawImage(g, overlay, x, y, angle, scale, mirrored);
    }

    /** Draws the opaque parts of the image in the given colour and opacity. */
    public void drawTinted(Graphics2D g, double x, double y, double angle, double scale, Color tint, double alpha) {
        drawTinted(g, x, y, angle, scale, tint, alpha, false);
    }

    /** Draws the tinted silhouette with the same facing as the sprite. */
    public void drawTinted(Graphics2D g, double x, double y, double angle, double scale,
                           Color tint, double alpha, boolean mirrored) {
        drawTinted(g, x, y, angle, scale, tint, alpha, mirrored, 0);
    }

    public void drawTinted(Graphics2D g, double x, double y, double angle, double scale,
                           Color tint, double alpha, boolean mirrored, int frame) {
        BufferedImage silhouette = silhouettes.computeIfAbsent(new TintKey(frame, tint), this::makeSilhouette);
        Composite original = g.getComposite();
        if (original instanceof AlphaComposite) {
            alpha *= ((AlphaComposite) original).getAlpha();
        }
        g.setComposite(AlphaComposite.SrcOver.derive((float) alpha));
        drawImage(g, silhouette, x, y, angle, scale, mirrored);
        g.setComposite(original);
    }

    private BufferedImage makeSilhouette(TintKey key) {
        BufferedImage pose = bodyFrame(key.frame());
        BufferedImage result = new BufferedImage(pose.getWidth(), pose.getHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = result.createGraphics();
        g.drawImage(pose, 0, 0, null);
        g.setComposite(AlphaComposite.SrcIn);
        g.setColor(key.tint());
        g.fillRect(0, 0, result.getWidth(), result.getHeight());
        g.dispose();
        return result;
    }

    private void drawImage(Graphics2D g, BufferedImage picture, double x, double y, double angle,
                           double scale, boolean mirrored) {
        AffineTransform original = g.getTransform();
        double pixelScale = pixelScale(scale);
        g.translate(x * GameConfig.TILE_SIZE, y * GameConfig.TILE_SIZE);
        g.rotate(angle);
        g.scale(mirrored ? -pixelScale : pixelScale, pixelScale);
        g.translate(-image.getWidth() / 2.0, -image.getHeight() / 2.0);
        g.drawImage(picture, 0, 0, null);
        g.setTransform(original);
    }
}
