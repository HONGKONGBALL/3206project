/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Defines the layout and painting of climb choice cards.
 */
package towerdefense.ui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JPanel;
import towerdefense.core.GameConfig;

final class ChoiceLayout {
    private static final int CARD_HEIGHT = 278;
    private static final int HEADER_BASELINE = 58;
    private static final int STATUS_MARGIN = 20;
    private static final int PICTURE_HEIGHT = 100;
    private static final int CARD_RAISE = 4;
    private static final int ACTION_WIDTH = 200;
    private static final int ACTION_HEIGHT = 30;
    private static final int ACTION_GAP = 5;
    private static final int ACTION_ROW_HEIGHT = 46;
    private static final int INSET = 8;
    private static final int PICTURE_TITLE_BASELINE = 134;
    private static final int ICON_TOP = 40;
    private static final int ICON_TITLE_BASELINE = 146;
    private static final int TITLE_TEXT_GAP = 24;
    private static final float TEXT_SIZE = 14f;
    private static final int MIN_TEXT_SIZE = 11;
    private static final int SUBTITLE_ICON = 20;
    private static final int SUBTITLE_GAP = 5;
    private static final int ICON_BASELINE = 16;
    private static final int SUBTITLE_LINE = 22;
    private static final int CORNER = 6;
    private static final int KEY_SIZE = 24;
    private static final int KEY_BASELINE = 25;
    private static final int TEXT_BOTTOM = 6;
    private static final int TEXT_SIDE_PADDING = 12;
    private static final Color DISABLED_VEIL = new Color(0, 0, 0, 90);

    private ChoiceLayout() { }

    static Dimension actionSize() { return new Dimension(ACTION_WIDTH, ACTION_HEIGHT); }

    static void arrange(JPanel panel, int cardCount, JPanel actions) {
        int width = Math.min(GameConfig.CLIMB_CARD_WIDTH,
                (panel.getWidth() - (cardCount + 1) * GameConfig.CLIMB_CARD_GAP) / Math.max(1, cardCount));
        int height = CARD_HEIGHT;
        int stride = width + GameConfig.CLIMB_CARD_GAP;
        int x = (panel.getWidth() - cardCount * stride + GameConfig.CLIMB_CARD_GAP) / 2;
        for (int i = 0; i < cardCount; i++) {
            panel.getComponent(i).setBounds(x + i * stride, (panel.getHeight() - height) / 2 - CARD_RAISE, width, height);
        }
        actions.setBounds(0, (panel.getHeight() + height) / 2 + ACTION_GAP, panel.getWidth(), ACTION_ROW_HEIGHT);
    }

    static void header(Graphics2D g, int width, int height, String header, String status) {
        HudStyle.climbBackground(g, width, height);
        g.setColor(HudStyle.light());
        g.setFont(HudStyle.labelFont().deriveFont(GameConfig.CLIMB_HEADER_SIZE));
        HudStyle.centered(g, header, width, HEADER_BASELINE);
        HudStyle.value(g);
        HudStyle.centered(g, status, width, height - STATUS_MARGIN);
    }

    static void card(Graphics2D g, JButton card, RunCard choice, String key) {
        int width = card.getWidth();
        int height = card.getHeight();
        HudStyle.box(g, 0, 0, width, height);
        BufferedImage thumbnail = choice.getThumbnail();
        int titleY;
        if (thumbnail != null) {
            int pictureWidth = PICTURE_HEIGHT * thumbnail.getWidth() / thumbnail.getHeight();
            g.drawImage(thumbnail, (width - pictureWidth) / 2, INSET, pictureWidth, PICTURE_HEIGHT, null);
            titleY = PICTURE_TITLE_BASELINE;
        } else {
            int size = GameConfig.CLIMB_CARD_ICON;
            choice.getIcon().drawInto(g, (width - size) / 2, ICON_TOP, size, size);
            titleY = ICON_TITLE_BASELINE;
        }
        g.setColor(HudStyle.light());
        g.setFont(HudStyle.labelFont().deriveFont(GameConfig.CLIMB_CARD_TITLE_SIZE));
        HudStyle.centered(g, choice.getTitle(), width, titleY);
        int textY = titleY + TITLE_TEXT_GAP;
        if (!choice.getSubtitle().isEmpty()) {
            g.setFont(HudStyle.labelFont().deriveFont(TEXT_SIZE));
            int icon = SUBTITLE_ICON;
            int x = (width - icon - SUBTITLE_GAP - g.getFontMetrics().stringWidth(choice.getSubtitle())) / 2;
            choice.getIcon().drawInto(g, x, textY - ICON_BASELINE, icon, icon);
            g.drawString(choice.getSubtitle(), x + icon + SUBTITLE_GAP, textY);
            textY += SUBTITLE_LINE;
        }
        g.setColor(HudStyle.light());
        g.setFont(HudStyle.labelFont().deriveFont(Font.PLAIN, TEXT_SIZE));
        drawDescription(g, textY, width, height, choice.getDescription());
        if (!card.isEnabled()) {
            g.setColor(DISABLED_VEIL);
            g.fillRoundRect(0, 0, width, height, CORNER, CORNER);
        } else if (card.getModel().isRollover()) {
            g.setColor(HudStyle.light());
            g.drawRoundRect(0, 0, width - 1, height - 1, CORNER, CORNER);
        }
        g.setColor(HudStyle.outline());
        g.fillRoundRect(INSET, INSET, KEY_SIZE, KEY_SIZE, CORNER, CORNER);
        HudStyle.value(g);
        g.drawString(key, (INSET + KEY_SIZE / 2) - g.getFontMetrics().stringWidth(key) / 2, KEY_BASELINE);
    }

    private static void drawDescription(Graphics g, int y, int width, int height, String description) {
        List<String> lines = wrap(g.getFontMetrics(), width, description);
        int available = height - y - TEXT_BOTTOM;
        while ((lines.size() - 1) * g.getFontMetrics().getHeight() > available
                && g.getFont().getSize() > MIN_TEXT_SIZE) {
            g.setFont(g.getFont().deriveFont(g.getFont().getSize2D() - 1));
            lines = wrap(g.getFontMetrics(), width, description);
        }
        for (String line : lines) {
            HudStyle.centered(g, line, width, y);
            y += g.getFontMetrics().getHeight();
        }
    }

    private static List<String> wrap(FontMetrics metrics, int cardWidth, String description) {
        List<String> lines = new ArrayList<>();
        int width = cardWidth - TEXT_SIDE_PADDING * 2;
        for (String paragraph : description.split("\n")) {
            String line = "";
            for (String word : paragraph.split(" ")) {
                String next = line.isEmpty() ? word : line + " " + word;
                if (metrics.stringWidth(next) > width && !line.isEmpty()) {
                    lines.add(line);
                    line = word;
                } else {
                    line = next;
                }
            }
            lines.add(line);
        }
        return lines;
    }
}
