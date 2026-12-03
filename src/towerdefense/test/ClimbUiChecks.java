/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Starts the standalone climb interface regression checks.
 */
package towerdefense.test;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;
import javax.imageio.ImageIO;
import towerdefense.climb.ClimbConfig;
import towerdefense.climb.ClimbConfig.Form;
import towerdefense.core.GameConfig;
import towerdefense.entity.Sprite;
import towerdefense.entity.enemy.Enemy;
import towerdefense.map.PathRoute;

/** Command-line entry point for the off-screen Swing fixtures. */
public final class ClimbUiChecks {
    private ClimbUiChecks() { }

    /** Loads the game art and runs the interface checks with assertions enabled. */
    public static void main(String[] args) throws Exception {
        System.setProperty("java.awt.headless", "true");
        if (!ClimbUiChecks.class.desiredAssertionStatus()) throw new AssertionError("Run ClimbUiChecks with -ea.");
        optionalArtwork();
        Sprite.loadAll(new File(GameConfig.SPRITE_DIR));
        ClimbEnemyPaintChecks.run();
        towerdefense.ui.ClimbUiChecks.run();
    }

    private static void optionalArtwork() throws Exception {
        Path root = Files.createTempDirectory("climb-icons-");
        try {
            Path assets = Path.of(GameConfig.SPRITE_DIR);
            for (String folder : List.of("", "ui")) {
                Files.createDirectories(root.resolve(folder));
                try (Stream<Path> files = Files.list(assets.resolve(folder))) {
                    for (Path file : files.filter(p -> p.toString().endsWith(".png")).toList()) {
                        Files.copy(file, root.resolve(folder).resolve(file.getFileName()));
                    }
                }
            }
            BufferedImage marker = new BufferedImage(128, 128, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = marker.createGraphics();
            g.setColor(Color.MAGENTA);
            g.fillRect(0, 0, 64, 128);
            g.dispose();
            for (String name : List.of("relics/whetstone_small.png", "climb/fog_small.png",
                    "enemies/wraith_phase_overlay.png")) {
                Path file = root.resolve(name);
                Files.createDirectories(file.getParent());
                ImageIO.write(marker, "png", file.toFile());
            }
            Sprite.loadAll(root.toFile());
            for (Sprite icon : List.of(Sprite.RELIC_WHETSTONE, Sprite.DOOR_FOG)) {
                for (int size : List.of(16, 32, 33)) {
                    BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
                    g = image.createGraphics();
                    icon.drawInto(g, 0, 0, size, size);
                    g.dispose();
                    assert (image.getRGB(1, 1) == Color.MAGENTA.getRGB()) == (size <= 32);
                }
            }
            List<Point> lane = new ArrayList<>();
            for (int x = 8; x >= 0; x--) lane.add(new Point(x, 2));
            Enemy wraith = Form.WRAITH.spawn(new PathRoute(lane), 1, 1, 1, 1);
            checkOverlay(wraith, false);
            wraith.update(ClimbConfig.SOLID_TIME, null);
            checkOverlay(wraith, true);
            wraith.update(ClimbConfig.PHASE_TIME, null);
            checkOverlay(wraith, false);
        } finally {
            try (Stream<Path> tree = Files.walk(root)) {
                for (Path file : tree.sorted(Comparator.reverseOrder()).toList()) Files.delete(file);
            }
        }
    }

    private static void checkOverlay(Enemy wraith, boolean phased) {
        BufferedImage image = new BufferedImage(400, 160, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        wraith.render(g);
        g.dispose();
        int x = (int) Math.round(wraith.getX() * GameConfig.TILE_SIZE);
        int y = (int) Math.round(wraith.getY() * GameConfig.TILE_SIZE);
        assert (image.getRGB(x + 8, y) == Color.MAGENTA.getRGB()) == phased;
        assert image.getRGB(x - 8, y) != Color.MAGENTA.getRGB();
    }
}
