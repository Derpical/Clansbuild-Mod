import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Generates the mod's GUI sprites. From the repo root:
 * <pre>java tools/Sprites.java src/client/resources/assets/clansbuild/textures/gui/sprites</pre>
 *
 * <p>Ability icons are hand-placed pixel art on a dark tile: each is a 16x16 grid of palette keys (helpers draw the
 * arcs and spirals a grid can't), lit from the top left, 3-5 shades per material. Keys marked as glowing throw a
 * short halo onto the tile, the "lit shapes on dark" look of Monumenta's ability icons (no art copied). A new rune:
 * add a case to {@link #icon} and its id to {@link #RUNES}.</p>
 */
public class Sprites {

    static final String[] RUNES = {"spartacus", "gale", "dismantle", "photosynthesis", "ferric", "capacita", "inferno",
            "neptune", "mastery", "unknown"};
    static final int N = 16;

    public static void main(String[] args) throws Exception {
        File dir = new File(args[0]);
        new File(dir, "rune").mkdirs();
        for (String id : RUNES) {
            ImageIO.write(icon(id).render(), "png", new File(dir, "rune/" + id + ".png"));
        }
        ImageIO.write(frame(), "png", new File(dir, "rune_frame.png"));
        ImageIO.write(visBackground(), "png", new File(dir, "vis_bar_background.png"));
        ImageIO.write(visFill(), "png", new File(dir, "vis_bar_fill.png"));
    }

    // ---------------------------------------------------------------- ability icons (16x16)

    static Art icon(String id) {
        return switch (id) {
            // Blitz: a spear launched forward, speed lines and a dust cloud behind it
            case "spartacus" -> new Art(0x1a1008)
                    .pal("Y fff6c8, y ffc845, o d08a1c, O 7a3e0c, W c08a44, v 5a3416, e d8d0c4, d 9a8f84, D 5e544c")
                    .glow("Yyo", 0x6a3a0c)
                    .grid("...............Y",
                          ".............yY.",
                          "...........oyYoO",
                          "...........oYoO.",
                          "......e...OOO...",
                          ".....d....Wv....",
                          "....d....Wv.....",
                          "...D....Wv......",
                          ".......Wv.......",
                          "......Wv...e....",
                          ".....Wv...d.....",
                          "....Wv...d......",
                          "...Wv...D.......",
                          ".ed.............",
                          "edDD.ed.........",
                          ".DD..DD.........");
            // Thrusting Winds: a spiked mace head caught in a Wind Burst vortex
            case "gale" -> new Art(0x0c1420)
                    .pal("H f0f0f6, a b0b0bc, m 6e6e7c, d 3a3a46, W ffffff, w bfe2f2, b 6a9cbc, B 2c5470")
                    .glow("Wwb", 0x1c3c54)
                    .arc(8.5, 6.5, 6.4, 6.4, -70, 75, "BBbbwwW")
                    .arc(8.5, 6.5, 6.4, 6.4, 155, 250, "BBbwwW")
                    .grid("................",
                          "................",
                          "........a.......",
                          "........a.......",
                          ".......aHm......",
                          "......aHamd.....",
                          "....aaaammdmd...",
                          "......mmmdd.....",
                          "......mddd......",
                          ".....md.m.......",
                          "....md..d.......",
                          "...md...........",
                          "..md............",
                          ".am.............",
                          ".md.............",
                          "................");
            // Dripstone Encroachment: dripstone spikes bursting out of cracked ground
            case "dismantle" -> new Art(0x140c08)
                    .pal("L fff0dc, l d4b696, m 9c7a5e, M 5c3e2a, e a98262, E 7a5236, k 4a2e1a, K 24140c")
                    .grid("..............e.",
                          "..........E.....",
                          ".e.....L........",
                          "..E....l........",
                          "......Llm....L..",
                          "......llm....l..",
                          "......mmM...lml.",
                          "..l..LllmM..llM.",
                          "..l..llmmM..mmM.",
                          ".lml.mmMMM.LllmM",
                          ".llmLlllmmMllmmM",
                          ".mmMmmmMMMMmmMMM",
                          "eEeEeEEeKeEEeEEe",
                          "EEkEEKkEEKEEkEEE",
                          "kkKkkkKkkkKkkkKk",
                          "KKKKKKKKKKKKKKKK");
            // Solar Ray: sunlight beamed onto a leaf, with healing sparkles
            case "photosynthesis" -> new Art(0x0e1408)
                    .pal("S ffffff, s ffe27a, u e0a820, G eaffd8, g 9bea6b, l 3f9a34, L 1e5a20")
                    .glow("Ssu", 0x4a3a08)
                    .glow("Gg", 0x1a3a10)
                    .grid("....u...........",
                          ".u.....u........",
                          "...sss..........",
                          "..sSSsu.........",
                          "u.sSssu.u.......",
                          "..sssuu.........",
                          "...uuu..........",
                          ".u.....s........",
                          "........su....g.",
                          "........usu..ggl",
                          ".........uSugGgl",
                          "..G.......uSGgll",
                          ".GSG......gGgllL",
                          "..G......gGgllL.",
                          ".........Gll....",
                          "........lL......");
            // Resonant Fortitude: a shield ringing with resonance around its core
            case "ferric" -> new Art(0x0e1016)
                    .pal("W ffffff, s c4ced8, m 6e7c8e, d 384252, R f0ffff, r a8d8e6, q 4f8aa0, Q 24465a")
                    .glow("Rrq", 0x1c3440)
                    .grid("................",
                          "................",
                          "....WWWWWWWd....",
                          "....Wsssmmmd....",
                          "..q.Wsssmmmd.q..",
                          "Q.r.Wssrqmmd.r.Q",
                          "q.r.WsrRrqmd.r.q",
                          "q.r.WsqrqQmd.r.q",
                          "Q.r.WssqQmmd.r.Q",
                          "..q..Wssmmd..q..",
                          ".....Wssmmd.....",
                          "......Wsmd......",
                          ".......Wd.......",
                          "................",
                          "................",
                          "................");
            // Discharge: a bolt at the centre of pulsing spark rings
            case "capacita" -> new Art(0x081420)
                    .pal("W ffffff, v b4f8ff, V 55ffff, c 2a8cb4, C 14506e")
                    .glow("WvV", 0x103c54)
                    .arc(7.5, 7.5, 7.0, 7.0, 15, 65, "CcC")
                    .arc(7.5, 7.5, 7.0, 7.0, 105, 155, "CcC")
                    .arc(7.5, 7.5, 7.0, 7.0, 195, 245, "CcC")
                    .arc(7.5, 7.5, 7.0, 7.0, 285, 335, "CcC")
                    .grid("................",
                          ".........WVc....",
                          "........WVc.....",
                          ".......WVc......",
                          "......WVc.......",
                          ".....WWWWVc.....",
                          "........WVc.....",
                          ".......WVc......",
                          "......WVc.......",
                          ".....WVc........",
                          "....WVc.........",
                          "....vc..........",
                          "...v............",
                          "................",
                          "................",
                          "................");
            // Starfire Convergence: a twisting flame vortex drilling forward, with stars
            case "inferno" -> new Art(0x160604)
                    .pal("W ffffff, Y fff4c0, y ffa040, o e0401e, r 7a1a0e, S fff0a0")
                    .glow("WYyo", 0x4a1006)
                    .field((x, y) -> {
                        double dx = x + 0.5 - 8, dy = y + 0.5 - 8, r = Math.hypot(dx, dy);
                        if (r < 1.3) return 'W';
                        if (r > 7.6) return '.';
                        double turn = Math.atan2(dy, dx) / (2 * Math.PI) - r / 8.5;
                        double u = frac(2 * turn);
                        if (u > 0.5) return '.';
                        if (r < 2.8) return 'Y';
                        if (r < 4.6) return u < 0.25 ? 'Y' : 'y';
                        if (r < 6.2) return u < 0.25 ? 'y' : 'o';
                        return u < 0.25 ? 'o' : 'r';
                    })
                    .grid("..S.............",
                          ".SWS........S...",
                          "..S.............",
                          "................",
                          "................",
                          "................",
                          "................",
                          "................",
                          "................",
                          "................",
                          "................",
                          "................",
                          "................",
                          ".............S..",
                          "............SWS.",
                          ".............S..");
            // Riptide: a trident inside a spinning water vortex
            case "neptune" -> new Art(0x060c1c)
                    .pal("P eafff8, p 6ccbb8, t 2a8a86, T 145056, w eaf6ff, b 6cb4ff, B 2f5fd0, n 163a86")
                    .glow("wbP", 0x0c2450)
                    .arc(7.5, 10, 6.5, 1.8, 180, 360, "nBn")
                    .arc(7.5, 13.5, 4.6, 1.3, 180, 360, "nBn")
                    .grid(".......Pt.......",
                          "...Pt..pt..Pt...",
                          "...pt..pt..pt...",
                          "...pt..pt..pt...",
                          "...pppppttttt...",
                          "....tttttTTT....",
                          ".......pt.......",
                          ".......pt.......",
                          ".......pt.......",
                          ".......pt.......",
                          ".......pt.......",
                          ".......pt.......",
                          ".......pt.......",
                          ".......pt.......",
                          ".......pt.......",
                          ".......pt.......")
                    .arc(7.5, 10, 6.5, 1.8, 0, 180, "bwwb")
                    .arc(7.5, 13.5, 4.6, 1.3, 0, 180, "Bbwb");
            // Sharpness: a sword in a red aura, throwing critical-hit stars
            case "mastery" -> new Art(0x140606)
                    .pal("W ffffff, s c4ced8, m 6e7c8e, g ffc845, G 8a5a10, h 8a5a2c, H 4a2a14, P ffe0dc, r ff6a5e")
                    .glow("Wsm", 0x5a0e0c)
                    .grid("...............W",
                          "..............Ws",
                          ".............Wsm",
                          "...r........Wsm.",
                          "..rPr......Wsm..",
                          "...r......Wsm...",
                          ".........Wsm....",
                          ".....g..Wsm.....",
                          ".....GgWsm......",
                          "......Gg........",
                          ".....hHGg...r...",
                          "....hH..Gg.rPr..",
                          "...hH.......r...",
                          "..gG............",
                          "..G.............",
                          "................");
            // A rune this mod has no icon for yet: a plain echo shard, which every rune is
            default -> new Art(0x081214)
                    .pal("W ffffff, E d0fff4, e 3fb5a8, c 1a6e70, C 0b3d45")
                    .glow("WEe", 0x0b3d45)
                    .grid("................",
                          ".......Ec.....E.",
                          "......EecC...EWE",
                          "......EeecC...E.",
                          ".....EeeecC.....",
                          ".....EeeEccC....",
                          "....EeeEecC.....",
                          "....EeeEecC.....",
                          "....eeEeccC.....",
                          "....eeEeccC.....",
                          ".....eEecC......",
                          ".....eEecC......",
                          "......EeC.......",
                          ".......c........",
                          "................",
                          "................");
        };
    }

    interface CharField {
        /** The key at pixel (x, y), or '.' for none. */
        char at(int x, int y);
    }

    /** A 16x16 grid of palette keys, built by ops that run in order; '.' is the dark tile. */
    static final class Art {
        final int background;
        final Map<Character, Integer> palette = new HashMap<>();
        final Map<Character, Integer> glow = new HashMap<>();
        final char[][] keys = new char[N][N];

        Art(int background) {
            this.background = background;
            for (char[] row : keys) {
                java.util.Arrays.fill(row, '.');
            }
        }

        /** "k rrggbb, k rrggbb, ...". */
        Art pal(String entries) {
            for (String entry : entries.split(",")) {
                String[] kv = entry.trim().split(" ");
                palette.put(kv[0].charAt(0), Integer.parseInt(kv[1], 16));
            }
            return this;
        }

        /** These keys light the tile around them in {@code color}. */
        Art glow(String glowing, int color) {
            for (char c : glowing.toCharArray()) {
                glow.put(c, color);
            }
            return this;
        }

        Art grid(String... rows) {
            if (rows.length != N) {
                throw new IllegalArgumentException("grid has " + rows.length + " rows");
            }
            return field((x, y) -> {
                if (rows[y].length() != N) {
                    throw new IllegalArgumentException("row " + y + " is " + rows[y].length() + " wide: " + rows[y]);
                }
                return rows[y].charAt(x);
            });
        }

        Art field(CharField field) {
            for (int y = 0; y < N; y++) {
                for (int x = 0; x < N; x++) {
                    char c = field.at(x, y);
                    if (c != '.') {
                        keys[y][x] = c;
                    }
                }
            }
            return this;
        }

        /** Part of an ellipse, one pixel wide; angles in degrees clockwise from +x; {@code ramp} runs from start to end. */
        Art arc(double cx, double cy, double rx, double ry, double from, double to, String ramp) {
            int steps = 400;
            for (int i = 0; i <= steps; i++) {
                double t = (double) i / steps, a = Math.toRadians(from + (to - from) * t);
                int x = (int) Math.floor(cx + rx * Math.cos(a)), y = (int) Math.floor(cy + ry * Math.sin(a));
                if (x >= 0 && y >= 0 && x < N && y < N) {
                    keys[y][x] = ramp.charAt(Math.min(ramp.length() - 1, (int) (t * ramp.length())));
                }
            }
            return this;
        }

        BufferedImage render() {
            BufferedImage img = new BufferedImage(N, N, BufferedImage.TYPE_INT_ARGB);
            for (int y = 0; y < N; y++) {
                for (int x = 0; x < N; x++) {
                    char c = keys[y][x];
                    Integer color = palette.get(c);
                    if (c != '.' && color == null) {
                        throw new IllegalArgumentException("no colour for key '" + c + "'");
                    }
                    img.setRGB(x, y, 0xFF000000 | (c == '.' ? tile(x, y) : color));
                }
            }
            return img;
        }

        /** The tile: a stepped vignette, shadowed along the top and left by the frame, plus the halo of glowing keys. */
        int tile(int x, int y) {
            double d = Math.hypot(x - 7.5, y - 7.5);
            int color = shade(background, d < 4.5 ? 1.25 : d < 7.5 ? 1.0 : 0.75);
            if (x == 0 || y == 0) {
                color = shade(color, 0.7);
            }
            double nearest = Double.MAX_VALUE;
            int halo = 0;
            for (int gy = Math.max(0, y - 2); gy <= Math.min(N - 1, y + 2); gy++) {
                for (int gx = Math.max(0, x - 2); gx <= Math.min(N - 1, x + 2); gx++) {
                    Integer g = glow.get(keys[gy][gx]);
                    double dist = Math.hypot(gx - x, gy - y);
                    if (g != null && dist < nearest) {
                        nearest = dist;
                        halo = g;
                    }
                }
            }
            return nearest <= 1.0 ? mix(color, halo, 0.6) : nearest <= 2.0 ? mix(color, halo, 0.3) : color;
        }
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

    // ---------------------------------------------------------------- colour helpers

    static double frac(double v) {
        return v - Math.floor(v);
    }

    /** Deterministic noise in [0, 1). */
    static double hash(int x, int y) {
        int h = x * 374761393 + y * 668265263;
        h = (h ^ (h >>> 13)) * 1274126177;
        return ((h ^ (h >>> 16)) & 0xFFFFFF) / (double) 0x1000000;
    }

    static int mix(int a, int b, double t) {
        int r = (int) Math.round(((a >> 16) & 0xFF) + (((b >> 16) & 0xFF) - ((a >> 16) & 0xFF)) * t);
        int g = (int) Math.round(((a >> 8) & 0xFF) + (((b >> 8) & 0xFF) - ((a >> 8) & 0xFF)) * t);
        int bl = (int) Math.round((a & 0xFF) + ((b & 0xFF) - (a & 0xFF)) * t);
        return (r << 16) | (g << 8) | bl;
    }

    static int shade(int rgb, double f) {
        int r = Math.min(255, (int) (((rgb >> 16) & 0xFF) * f));
        int g = Math.min(255, (int) (((rgb >> 8) & 0xFF) * f));
        int b = Math.min(255, (int) ((rgb & 0xFF) * f));
        return (r << 16) | (g << 8) | b;
    }
}
