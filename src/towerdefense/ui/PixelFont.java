/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-04
 * Description: Draws upper-case text and digits from a 5 x 7 bitmap font as crisp pixel art.
 */
package towerdefense.ui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;

/** A 5 x 7 bitmap font for the title screen, rendered with an outline and a drop shadow. */
final class PixelFont {
    static final int GLYPH_HEIGHT = 7;
    private static final int GLYPH_WIDTH = 5;
    private static final int SPACE_WIDTH = 3;
    /** One cell of outline on every side; the shadow takes one more row below. */
    private static final int PAD = 1;
    private static final Map<Character, String[]> GLYPHS = new HashMap<>();
    /** Hand-drawn heavy glyphs with two-cell stems; other letters are widened by one cell. */
    private static final Map<Character, String[]> BOLD = new HashMap<>();

    static {
        String[] table = {
            "A.###./#...#/#...#/#####/#...#/#...#/#...#", "B####./#...#/#...#/####./#...#/#...#/####.",
            "C.###./#...#/#..../#..../#..../#...#/.###.", "D####./#...#/#...#/#...#/#...#/#...#/####.",
            "E#####/#..../#..../####./#..../#..../#####", "F#####/#..../#..../####./#..../#..../#....",
            "G.###./#...#/#..../#.###/#...#/#...#/.####", "H#...#/#...#/#...#/#####/#...#/#...#/#...#",
            "I.###./..#../..#../..#../..#../..#../.###.", "J..###/...#./...#./...#./#..#./#..#./.##..",
            "K#...#/#..#./#.#../##.../#.#../#..#./#...#", "L#..../#..../#..../#..../#..../#..../#####",
            "M#...#/##.##/#.#.#/#.#.#/#...#/#...#/#...#", "N#...#/#...#/##..#/#.#.#/#..##/#...#/#...#",
            "O.###./#...#/#...#/#...#/#...#/#...#/.###.", "P####./#...#/#...#/####./#..../#..../#....",
            "Q.###./#...#/#...#/#...#/#.#.#/#..#./.##.#", "R####./#...#/#...#/####./#.#../#..#./#...#",
            "S.####/#..../#..../.###./....#/....#/####.", "T#####/..#../..#../..#../..#../..#../..#..",
            "U#...#/#...#/#...#/#...#/#...#/#...#/.###.", "V#...#/#...#/#...#/#...#/#...#/.#.#./..#..",
            "W#...#/#...#/#...#/#.#.#/#.#.#/#.#.#/.#.#.", "X#...#/#...#/.#.#./..#../.#.#./#...#/#...#",
            "Y#...#/#...#/.#.#./..#../..#../..#../..#..", "Z#####/....#/...#./..#../.#.../#..../#####",
            "\u00b7...../...../...../..#../...../...../.....", "-...../...../...../.###./...../...../.....",
            "0.###./#...#/#..##/#.#.#/##..#/#...#/.###.", "1..#../.##../..#../..#../..#../..#../.###.",
            "2.###./#...#/....#/...#./..#../.#.../#####", "3####./....#/....#/.###./....#/....#/####.",
            "4...#./..##./.#.#./#..#./#####/...#./...#.", "5#####/#..../####./....#/....#/#...#/.###.",
            "6.###./#..../#..../####./#...#/#...#/.###.", "7#####/....#/...#./..#../.#.../.#.../.#...",
            "8.###./#...#/#...#/.###./#...#/#...#/.###.", "9.###./#...#/#...#/.####/....#/....#/.###.",
            ":./#/#/./#/#/.",
            "(..#/.#./#../#../#../.#./..#", ")#../.#./..#/..#/..#/.#./#..",
        };
        for (String entry : table) {
            GLYPHS.put(entry.charAt(0), entry.substring(1).split("/"));
        }
        String[] heavy = {
            "A.####./##..##/##..##/######/##..##/##..##/##..##", "D#####./##..##/##..##/##..##/##..##/##..##/#####.",
            "E######/##..../##..../#####./##..../##..../######", "F######/##..../##..../#####./##..../##..../##....",
            "G.####./##..##/##..../##.###/##..##/##..##/.#####", "M##...##/###.###/#######/##.#.##/##...##/##...##/##...##",
            "N##...##/###..##/####.##/##.####/##..###/##...##/##...##", "O.####./##..##/##..##/##..##/##..##/##..##/.####.",
            "R#####./##..##/##..##/#####./##.##./##..##/##..##", "S.#####/##..../##..../.####./....##/....##/#####.",
            "T######/######/..##../..##../..##../..##../..##..", "W##...##/##...##/##...##/##.#.##/#######/###.###/##...##",
            "0.###./##.##/##.##/##.##/##.##/##.##/.###.", "2.####./##..##/....##/...##./..##../.##.../######",
            "3#####./....##/....##/.####./....##/....##/#####.", "6.####./##..../##..../#####./##..##/##..##/.####.",
            ":../##/##/../##/##/..",
            "(.##/##./##./##./##./##./.##", ")##./.##/.##/.##/.##/.##/##.",
        };
        for (String entry : heavy) {
            BOLD.put(entry.charAt(0), entry.substring(1).split("/"));
        }
    }

    /** Colours for one rendering: a fill per glyph row, a top-edge highlight, the outline and the shadow. */
    record Style(Color[] rows, Color highlight, Color outline, Color shadow, boolean bold) { }

    private PixelFont() { }

    /** Returns the text at one pixel per font cell; scale it up with nearest-neighbour drawing. */
    static BufferedImage render(String text, Style style) {
        String upper = text.toUpperCase();
        int textWidth = 0;
        for (int i = 0; i < upper.length(); i++) {
            textWidth += glyph(upper.charAt(i), style.bold())[0].length() + (i > 0 ? 1 : 0);
        }
        int width = textWidth + 2 * PAD;
        int height = GLYPH_HEIGHT + 2 * PAD + 1;
        boolean[][] ink = new boolean[height][width];
        int cursor = PAD;
        for (int i = 0; i < upper.length(); i++) {
            if (i > 0) cursor++;
            String[] rows = glyph(upper.charAt(i), style.bold());
            for (int row = 0; row < GLYPH_HEIGHT; row++) {
                for (int col = 0; col < rows[row].length(); col++) {
                    if (rows[row].charAt(col) == '#') ink[PAD + row][cursor + col] = true;
                }
            }
            cursor += rows[0].length();
        }
        boolean[][] body = dilate(ink);
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                Color color = null;
                if (ink[y][x]) {
                    boolean topEdge = y == PAD;
                    color = topEdge && style.highlight() != null ? style.highlight() : rowColor(style.rows(), y - PAD);
                } else if (body[y][x]) {
                    color = style.outline();
                } else if (y > 0 && body[y - 1][x] && style.shadow() != null) {
                    color = style.shadow();
                }
                if (color != null) image.setRGB(x, y, color.getRGB());
            }
        }
        return image;
    }

    /** Draws a rendered image scaled up by a whole number with sharp pixel edges. */
    static void draw(Graphics2D g, BufferedImage image, int x, int y, int scale) {
        Object old = g.getRenderingHint(RenderingHints.KEY_INTERPOLATION);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g.drawImage(image, x, y, image.getWidth() * scale, image.getHeight() * scale, null);
        if (old != null) g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, old);
    }

    private static String[] glyph(char c, boolean bold) {
        if (c == ' ') return blank(SPACE_WIDTH);
        if (bold && BOLD.containsKey(c)) return BOLD.get(c);
        String[] rows = GLYPHS.get(c);
        if (rows == null) return blank(GLYPH_WIDTH);
        if (!bold) return rows;
        String[] wide = new String[GLYPH_HEIGHT];
        for (int row = 0; row < GLYPH_HEIGHT; row++) {
            StringBuilder line = new StringBuilder();
            for (int col = 0; col <= GLYPH_WIDTH; col++) {
                boolean here = col < GLYPH_WIDTH && rows[row].charAt(col) == '#';
                boolean left = col > 0 && rows[row].charAt(col - 1) == '#';
                line.append(here || left ? '#' : '.');
            }
            wide[row] = line.toString();
        }
        return wide;
    }

    private static String[] blank(int width) {
        String[] rows = new String[GLYPH_HEIGHT];
        java.util.Arrays.fill(rows, ".".repeat(width));
        return rows;
    }

    private static Color rowColor(Color[] rows, int row) {
        return rows[Math.max(0, Math.min(rows.length - 1, row * rows.length / GLYPH_HEIGHT))];
    }

    private static boolean[][] dilate(boolean[][] ink) {
        int height = ink.length;
        int width = ink[0].length;
        boolean[][] out = new boolean[height][width];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                if (!ink[y][x]) continue;
                for (int dy = -1; dy <= 1; dy++) {
                    for (int dx = -1; dx <= 1; dx++) {
                        int ny = y + dy;
                        int nx = x + dx;
                        if (ny >= 0 && ny < height && nx >= 0 && nx < width) out[ny][nx] = true;
                    }
                }
            }
        }
        return out;
    }
}
