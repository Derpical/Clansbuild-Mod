import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;

/**
 * Generates the rune frame and the vis bar. From the repo root:
 * <pre>java tools/Sprites.java src/client/resources/assets/clansbuild/textures/gui/sprites</pre>
 * The rune icons are in {@code tools/runes.px.js}.
 */
public class Sprites {

    public static void main(String[] args) throws Exception {
        File dir = new File(args[0]);
        ImageIO.write(frame(), "png", new File(dir, "rune_frame.png"));
        ImageIO.write(visBackground(), "png", new File(dir, "vis_bar_background.png"));
        ImageIO.write(visFill(), "png", new File(dir, "vis_bar_fill.png"));
    }

    // ---------------------------------------------------------------- frame (24x24, icon at 4,4)

    /**
     * A steel frame with chamfered corners, lit from the top left: outline, outer bevel (lit on top and left),
     * face, and an inner bevel stepping down into the icon window (shadowed on top and left). Cut purple
     * gems sit in the top and bottom beams.
     */
    static BufferedImage frame() {
        int outline = 0x111318, light = 0xd4dae4, face = 0x7e8798, dark = 0x454b5a, mid = 0xa8b0bf;
        int innerDark = 0x262a34, innerLight = 0xb4bcc9, back = 0x0e1016;
        int cut = 3;
        BufferedImage img = new BufferedImage(24, 24, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < 24; y++) {
            for (int x = 0; x < 24; x++) {
                int rx = 23 - x, by = 23 - y;
                // distance in from each edge, the four chamfers included; the nearest edge decides the lighting
                int[] edges = {y, x, rx, by, x + y - cut, rx + y - cut, x + by - cut, rx + by - cut};
                int depth = Integer.MAX_VALUE, edge = 0;
                for (int i = 0; i < edges.length; i++) {
                    if (edges[i] < depth) {
                        depth = edges[i];
                        edge = i;
                    }
                }
                if (depth < 0) {
                    continue;
                }
                // 0 top, 1 left, 4 top-left chamfer: lit; 2 right, 3 bottom, 7 bottom-right: shadowed
                boolean lit = edge == 0 || edge == 1 || edge == 4, shaded = edge == 2 || edge == 3 || edge == 7;
                int color;
                if (x >= 4 && x <= 19 && y >= 4 && y <= 19) {
                    color = back;
                } else if (depth == 0) {
                    color = outline;
                } else if (depth == 1) {
                    color = lit ? light : shaded ? dark : mid;
                } else if (depth == 2) {
                    color = face;
                } else {
                    // the inner wall: the window side decides, the top and left walls face away from the light
                    color = (y < 4 && x <= 19) || (x < 4 && y <= 19) ? innerDark : innerLight;
                }
                img.setRGB(x, y, 0xFF000000 | color);
            }
        }
        gem(img, 10, 0);
        gem(img, 10, 20);
        return img;
    }

    /** A cut purple diamond in a dark 4x4 socket, lit from the top left. */
    static void gem(BufferedImage img, int x0, int y0) {
        int w = 0xfff0ff, l = 0xd9a6ff, m = 0x9b4dca, d = 0x5e2a80, o = 0x2a0e40, s = 0x111318;
        int[][] g = {{s, l, m, s}, {l, w, m, d}, {m, l, d, o}, {s, d, o, s}};
        for (int y = 0; y < 4; y++) {
            for (int x = 0; x < 4; x++) {
                img.setRGB(x0 + x, y0 + y, 0xFF000000 | g[y][x]);
            }
        }
    }

    // ---------------------------------------------------------------- vis bar (aqua, like Runes' action bar)

    /** Columns of the 79-wide trough that carry a notch: every tenth of the bar. */
    static boolean notch(int x) {
        for (int i = 1; i < 10; i++) {
            if (x == Math.round(79 * i / 10.0)) {
                return true;
            }
        }
        return false;
    }

    /** 81x9: a dark outline with cut corners around an empty trough, shadowed along its top, notched every tenth. */
    static BufferedImage visBackground() {
        int outline = 0x111318, shadow = 0x060c0e, trough = 0x0c1a1e, lip = 0x13262b, mark = 0x1c3a40;
        BufferedImage img = new BufferedImage(81, 9, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < 9; y++) {
            for (int x = 0; x < 81; x++) {
                if ((x == 0 || x == 80) && (y == 0 || y == 8)) {
                    continue;
                }
                int color;
                if (x == 0 || x == 80 || y == 0 || y == 8) {
                    color = outline;
                } else if (y == 1) {
                    color = shadow;
                } else if (y == 7) {
                    color = lip;
                } else {
                    color = notch(x - 1) && y >= 3 && y <= 5 ? mark : trough;
                }
                img.setRGB(x, y, 0xFF000000 | color);
            }
        }
        return img;
    }

    /** 79x7: aqua vis, lit along its top, with slanted currents and the same notches as the trough. */
    static BufferedImage visFill() {
        int[] rows = {0x8af5ec, 0x3fd2d2, 0x2ab8c2, 0x2ab8c2, 0x1d97a8, 0x157488, 0x0f5368};
        int current = 0x5ee6e0, notch = 0x13607a;
        BufferedImage img = new BufferedImage(79, 7, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < 7; y++) {
            for (int x = 0; x < 79; x++) {
                int color = rows[y];
                if (y >= 1 && y <= 3 && Math.floorMod(x + y, 8) == 0) {
                    color = current;
                }
                if (notch(x) && y >= 2 && y <= 5) {
                    color = notch;
                }
                img.setRGB(x, y, 0xFF000000 | color);
            }
        }
        return img;
    }
}
