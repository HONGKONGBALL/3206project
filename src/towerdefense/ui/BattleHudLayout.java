/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Positions the battle controls inside the fixed game sidebar.
 */
package towerdefense.ui;

import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import javax.swing.JLabel;
import javax.swing.JTextArea;
import towerdefense.entity.Sprite;
import javax.swing.JComponent;
import javax.swing.JPanel;
import towerdefense.core.GameConfig;

final class BattleHudLayout {
    private static final int MARGIN = 8;
    private static final int GAP = 4;
    private static final int WIDTH = GameConfig.SIDE_PANEL_WIDTH - 2 * MARGIN;
    private static final int HALF = (WIDTH - GAP) / 2;
    private static final int THIRD = (WIDTH - 2 * GAP) / 3;
    private static final int ROW = 26;
    private static final int FILE = 75;
    private static final int STATE_HEIGHT = 34;
    private static final int PREVIEW_HEIGHT = 52;
    private static final int FIRST_STATS = 8;
    private static final int SECOND_STATS = 38;
    private static final int STATE = 70;
    private static final int PREVIEW = 108;
    private static final int START = 166;
    private static final int PLAY = 196;
    private static final int FILES = 226;
    private static final int CONTEXT = 260;
    private static final int CONTEXT_END = 386;
    private static final int CLIMB_PREVIEW = 60;
    private static final int CLIMB_STATE = 116;
    private static final int CLIMB_START = 154;
    private static final int CLIMB_PLAY = 184;
    private static final int CLIMB_FILES = 214;
    private static final int CLIMB_CONTEXT = 244;
    private static final int MESSAGE = 392;
    private static final int MESSAGE_HEIGHT = 80;
    private static final int PADDING = 6;
    private final JPanel panel;
    private final boolean climb;

    BattleHudLayout(JPanel panel, boolean climb) {
        this.panel = panel;
        this.climb = climb;
        panel.setLayout(null);
    }

    void stats(JComponent gold, JComponent lives, JComponent shards, JComponent progress,
            JComponent wave, JComponent score) {
        int width = climb ? THIRD : HALF;
        put(gold, MARGIN, FIRST_STATS, width, ROW);
        put(lives, MARGIN + width + GAP, FIRST_STATS, width, ROW);
        if (climb) {
            put(shards, MARGIN + 2 * (width + GAP), FIRST_STATS, WIDTH - 2 * (width + GAP), ROW);
            put(progress, MARGIN, SECOND_STATS, WIDTH, CLIMB_PREVIEW - SECOND_STATS);
        } else {
            put(wave, MARGIN, SECOND_STATS, HALF, ROW);
            put(score, MARGIN + HALF + GAP, SECOND_STATS, HALF, ROW);
        }
    }

    void progress(JLabel label, String text) {
        Font font = HudStyle.labelFont();
        int available = WIDTH - 2 * GAP;
        while (label.getFontMetrics(font).stringWidth(text) > available) {
            font = font.deriveFont(font.getSize2D() - 0.5f);
        }
        label.setFont(font);
        label.setText(text);
    }

    void wave(JComponent state, JComponent preview, JComponent start, JComponent pause, JComponent speed) {
        put(state, MARGIN, climb ? CLIMB_STATE : STATE, WIDTH, STATE_HEIGHT);
        put(preview, MARGIN, climb ? CLIMB_PREVIEW : PREVIEW, WIDTH, PREVIEW_HEIGHT);
        put(start, MARGIN, climb ? CLIMB_START : START, WIDTH, ROW);
        int y = climb ? CLIMB_PLAY : PLAY;
        put(pause, MARGIN, y, HALF, ROW);
        put(speed, MARGIN + HALF + GAP, y, HALF, ROW);
    }

    void tools(JComponent inventory, JComponent save, JComponent load, JComponent music) {
        int musicX = MARGIN + 2 * (FILE + GAP);
        if (climb) {
            put(inventory, MARGIN, CLIMB_FILES, musicX - MARGIN - GAP, ROW);
        } else {
            put(save, MARGIN, FILES, FILE, ROW);
            put(load, MARGIN + FILE + GAP, FILES, FILE, ROW);
        }
        put(music, musicX, climb ? CLIMB_FILES : FILES, ROW, ROW);
    }

    void context(JComponent component) {
        int y = climb ? CLIMB_CONTEXT : CONTEXT;
        put(component, MARGIN, y, WIDTH, CONTEXT_END - y);
    }

    private Rectangle messageBox() { return new Rectangle(MARGIN, MESSAGE, WIDTH, MESSAGE_HEIGHT); }

    void background(Graphics g) {
        Sprite.PANEL.drawInto((Graphics2D) g, 0, 0, panel.getWidth(), panel.getHeight());
        g.setColor(HudStyle.outline());
        g.fillRect(0, 0, 2, panel.getHeight());
        Rectangle box = messageBox();
        HudStyle.box(g, box.x, box.y, box.width, box.height);
    }

    void message(JTextArea message) {
        message.setLineWrap(true);
        message.setWrapStyleWord(true);
        message.setEditable(false);
        message.enableInputMethods(false);
        message.setFocusable(false);
        message.setOpaque(false);
        message.setFont(HudStyle.labelFont());
        message.setForeground(HudStyle.light());
        Rectangle box = messageBox();
        box.grow(-PADDING, -PADDING);
        put(message, box.x, box.y, box.width, box.height);
    }

    private void put(JComponent component, int x, int y, int width, int height) {
        component.setBounds(x, y, width, height);
        panel.add(component);
    }
}
