/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Exercises queued pointer events and frame repaints across climb screen changes.
 */
package towerdefense.ui;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.EventQueue;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRootPane;
import javax.swing.SwingUtilities;
import javax.swing.text.JTextComponent;
import towerdefense.audio.MusicPlayer;
import towerdefense.climb.run.ClimbRun;
import towerdefense.climb.run.Difficulty;
import towerdefense.climb.run.RunStage;
import towerdefense.core.GameConfig;
import towerdefense.core.World;
import towerdefense.io.MapLoader;
import towerdefense.test.ClimbShotWorld;
import towerdefense.map.GameMap;

/** Dispatches pointer events on the real EDT, including exits delivered after a card disappears. */
final class ClimbPointerChecks {
    private Thread.UncaughtExceptionHandler previous;
    private Throwable failure;
    private PaintRoot root;
    private GameContent game;
    private Component hovered;
    private JTextComponent removedEditor;
    private int[] emptyRow;

    static void run() throws Exception {
        ClimbPointerChecks check = new ClimbPointerChecks();
        EventQueue.invokeAndWait(() -> {
            Thread edt = Thread.currentThread();
            check.previous = edt.getUncaughtExceptionHandler();
            edt.setUncaughtExceptionHandler((thread, error) -> check.failure = error);
        });
        try {
            check.screens();
            check.record();
        } finally {
            EventQueue.invokeAndWait(() -> {
                if (check.game != null) check.game.close();
                Thread.currentThread().setUncaughtExceptionHandler(check.previous);
            });
        }
    }

    private void dispatch(Runnable action) throws Exception {
        EventQueue.invokeLater(action);
        // Cross the queue twice for callbacks posted by the click, then paints posted by those callbacks.
        EventQueue.invokeAndWait(() -> {});
        EventQueue.invokeAndWait(() -> {});
        EventQueue.invokeAndWait(() -> {
            if (failure != null) throw new AssertionError("Uncaught event-thread failure", failure);
        });
    }

    private void screens() throws Exception {
        openTitle(new File("."));
        transition(() -> JourneyInputs.shortcut(game.screen(), "C"));
        choice("1");
        for (int floor = 1; floor <= 4; floor++) {
            choice("1");
            boolean clear = floor < 4;
            transition(() -> {
                World world = game.currentRun().getWorld();
                synchronized (world) { ClimbShotWorld.finish(world, clear); }
            });
            if (!clear) break;
            stage(RunStage.SPOILS);
            choice("1");
            if (floor == 3) {
                stage(RunStage.BLUEPRINT);
                choice("1");
            }
            stage(RunStage.CAMP);
            choice("ENTER");
        }
        transition(game::showTitle);
        dispatch(() -> { assert game.screen() instanceof TitlePanel; });
        choice("released ENTER");
        dispatch(() -> { assert pointerTarget(game.screen()).getAccessibleContext().getAccessibleName().equals("Music"); });
    }

    private void openTitle(File resources) throws Exception {
        GameMap map = MapLoader.load(new File(GameConfig.LEVEL_FILE));
        dispatch(() -> {
            game = new GameContent(map, List.of(), resources, new MusicPlayer(new File(GameConfig.MUSIC_DIR)), 0L, false);
            root = new PaintRoot(game);
            game.showTitle();
        });
    }

    private void stage(RunStage expected) throws Exception {
        dispatch(() -> { assert game.currentRun().getStage() == expected; });
    }

    private void choice(String key) throws Exception {
        transition(() -> JourneyInputs.shortcut(game.screen(), key));
    }

    private void transition(Runnable change) throws Exception {
        dispatch(() -> {
            JourneyInputs.layout(root);
            checkTextComponents(root);
            JPanel old = game.screen();
            hovered = pointerTarget(old);
            point(hovered, MouseEvent.MOUSE_ENTERED);
            point(hovered, MouseEvent.MOUSE_MOVED);
            root.arm();
            change.run();
        });
        dispatch(() -> {
            checkTextComponents(root);
            assert !SwingUtilities.isDescendingFrom(hovered, game.screen());
            point(hovered, MouseEvent.MOUSE_EXITED);
            assert root.image != null : "Screen switch failed to repaint its host";
        });
    }

    private static Component pointerTarget(JPanel screen) {
        if (screen.getLayout() instanceof BorderLayout && !(screen instanceof TitlePanel)) {
            Component east = ((BorderLayout) screen.getLayout()).getLayoutComponent(BorderLayout.EAST);
            if (east instanceof SidePanel) {
                for (Component child : ((SidePanel) east).getComponents()) {
                    if (child instanceof JButton && "Music".equals(child.getAccessibleContext().getAccessibleName())) {
                        return child;
                    }
                }
            }
        }
        for (Component child : screen.getComponents()) {
            if (child instanceof JButton && child.isVisible()) return child;
        }
        return screen;
    }

    private void record() throws Exception {
        ClimbRun run = new ClimbRun(Difficulty.WARLORD, 0);
        World world = run.enterDoor(0);
        synchronized (world) { ClimbShotWorld.finish(world, false); }
        Path dir = Files.createTempDirectory("climb-pointer-");
        Path scores = dir.resolve("scores.txt");
        try {
            // Keep one prior row, matching the browser report.
            Files.writeString(scores, "130, 0, Warlord, Player, 1\n");
            dispatch(() -> {
                RunResultPanel panel = new RunResultPanel(run, scores.toFile(), () -> {});
                root = new PaintRoot(panel);
                removedEditor = (JTextComponent) panel.entryFocus();
                checkTextComponents(root);
                point(removedEditor, MouseEvent.MOUSE_ENTERED);
                point(removedEditor, MouseEvent.MOUSE_MOVED);
                hovered = Arrays.stream(panel.getComponents()).filter(c -> c instanceof JButton
                        && ((JButton) c).getText().equals("Record score")).findFirst().orElseThrow();
                point(hovered, MouseEvent.MOUSE_ENTERED);
                point(hovered, MouseEvent.MOUSE_MOVED);
                root.arm();
                root.repaint();
            });
            dispatch(() -> {
                emptyRow = secondRowPixels();
                root.arm();
                JPanel panel = (JPanel) root.getContentPane();
                JourneyInputs.clickButton(panel, "Record score");
            });
            dispatch(this::checkConfirmation);
            dispatch(this::crossFormerEditor);
        } finally {
            Files.deleteIfExists(scores);
            Files.delete(dir);
        }
    }

    private void checkConfirmation() {
        RunResultPanel panel = (RunResultPanel) root.getContentPane();
        assert !hovered.isVisible() && panel.displayedScores().size() == 2;
        JLabel label = (JLabel) Arrays.stream(panel.getComponents()).filter(c -> c instanceof JLabel)
                .findFirst().orElseThrow();
        assert label.isVisible() && label.getText().equals("Score recorded.");
        Rectangle area = SwingUtilities.convertRectangle(panel, label.getBounds(), root);
        assert root.image != null : "Recording failed to repaint its host";
        assert !Arrays.equals(emptyRow, secondRowPixels()) : "Second score row did not reach the painted host";
        int[] pixels = root.image.getRGB(area.x, area.y, area.width, area.height, null, 0, area.width);
        assert Arrays.stream(pixels).anyMatch(pixel -> pixel == label.getForeground().getRGB())
                : "Confirmation text did not reach the painted host";
    }

    private int[] secondRowPixels() {
        return root.image.getRGB(490, 165, 460, 24, null, 0, 460);
    }

    private void crossFormerEditor() {
        Container panel = root.getContentPane();
        assert removedEditor.getParent() == null;
        checkTextComponents(removedEditor);
        checkTextComponents(root);
        Rectangle bounds = removedEditor.getBounds();
        Component target = SwingUtilities.getDeepestComponentAt(panel,
                bounds.x + bounds.width / 2, bounds.y + bounds.height / 2);
        assert target instanceof JLabel && ((JLabel) target).getText().equals("Score recorded.");
        point(hovered, MouseEvent.MOUSE_EXITED);
        for (int event : new int[]{MouseEvent.MOUSE_ENTERED, MouseEvent.MOUSE_MOVED, MouseEvent.MOUSE_EXITED}) {
            point(removedEditor, event);
            point(target, event);
        }
    }

    private static void checkTextComponents(Component component) {
        if (component instanceof JTextComponent text && !text.isShowing()) {
            assert text.getInputMethodRequests() == null : text.getClass().getName();
        }
        if (component instanceof Container container) {
            for (Component child : container.getComponents()) checkTextComponents(child);
        }
    }

    private static void point(Component part, int id) {
        int x = part.getWidth() / 2, y = part.getHeight() / 2;
        part.dispatchEvent(new MouseEvent(part, id, 0, 0, x, y, x, y, 0, false, MouseEvent.NOBUTTON));
    }

    /** Supplies the native window's repaint destination in a headless JVM. */
    private static final class PaintRoot extends JRootPane {
        private static final long serialVersionUID = 1L;
        private BufferedImage image;
        private boolean armed;

        PaintRoot(JPanel panel) {
            setContentPane(panel);
            setSize(1000, 480);
            JourneyInputs.layout(this);
        }

        void arm() { image = null; armed = true; }

        @Override
        public void repaint() {
            super.repaint();
            if (!armed) return;
            armed = false;
            EventQueue.invokeLater(() -> {
                JourneyInputs.layout(this);
                image = new BufferedImage(getWidth(), getHeight(), BufferedImage.TYPE_INT_RGB);
                Graphics2D graphics = image.createGraphics();
                paint(graphics);
                graphics.dispose();
            });
        }
    }
}
