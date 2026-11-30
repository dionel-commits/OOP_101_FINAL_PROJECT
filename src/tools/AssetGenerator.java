package tools;

import model.*;
import exceptions.*;
import ui.*;
import data.*;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Random;

/**
 * Draws every picture the game needs and saves it into the assets folder:
 * 8 pets, 8 eggs and the 4 UI pictures (bg, map, tasks, shop).
 *
 * Run it ONCE from the NestAndQuest folder, before starting the game:
 *     javac -d out src/*.java
 *     java -cp out AssetGenerator
 *
 * The pixel art is drawn in code: each sprite is painted on a small 64x64 grid and then
 * enlarged with no smoothing, so it keeps the chunky pixel look. Files that already exist
 * are replaced, so the art in the folder always matches this program.
 */
public class AssetGenerator {

    static final int GRID = 64;      // sprite grid size (pixels)
    static final int SCALE = 6;      // 64 * 6 = 384 px final picture

    // ---------------------------------------------------------------- tiny pixel canvas

    /** A small drawing surface. Every shape is plain pixels, no anti-aliasing. */
    static class Pix {
        final int w, h;
        final int[] p;   // ARGB, 0 = transparent

        Pix(int w, int h) { this.w = w; this.h = h; p = new int[w * h]; }

        void px(int x, int y, int c) { if (x >= 0 && y >= 0 && x < w && y < h) p[y * w + x] = c; }
        int get(int x, int y) { return (x < 0 || y < 0 || x >= w || y >= h) ? 0 : p[y * w + x]; }

        void rect(int x, int y, int rw, int rh, int c) {
            for (int j = y; j < y + rh; j++) for (int i = x; i < x + rw; i++) px(i, j, c);
        }

        void oval(double cx, double cy, double rx, double ry, int c) {
            for (int j = (int) Math.floor(cy - ry); j <= Math.ceil(cy + ry); j++)
                for (int i = (int) Math.floor(cx - rx); i <= Math.ceil(cx + rx); i++) {
                    double dx = (i + 0.5 - cx) / rx, dy = (j + 0.5 - cy) / ry;
                    if (dx * dx + dy * dy <= 1.0) px(i, j, c);
                }
        }

        /** Like oval but only touches pixels that are already drawn (for shading). */
        void ovalOn(double cx, double cy, double rx, double ry, int c) {
            for (int j = (int) Math.floor(cy - ry); j <= Math.ceil(cy + ry); j++)
                for (int i = (int) Math.floor(cx - rx); i <= Math.ceil(cx + rx); i++) {
                    double dx = (i + 0.5 - cx) / rx, dy = (j + 0.5 - cy) / ry;
                    if (dx * dx + dy * dy <= 1.0 && get(i, j) != 0) px(i, j, c);
                }
        }

        void line(int x0, int y0, int x1, int y1, int c) {
            int dx = Math.abs(x1 - x0), dy = Math.abs(y1 - y0);
            int sx = x0 < x1 ? 1 : -1, sy = y0 < y1 ? 1 : -1, err = dx - dy;
            while (true) {
                px(x0, y0, c);
                if (x0 == x1 && y0 == y1) break;
                int e2 = 2 * err;
                if (e2 > -dy) { err -= dy; x0 += sx; }
                if (e2 < dx) { err += dx; y0 += sy; }
            }
        }

        void tri(double x0, double y0, double x1, double y1, double x2, double y2, int c) {
            int minX = (int) Math.floor(Math.min(x0, Math.min(x1, x2))), maxX = (int) Math.ceil(Math.max(x0, Math.max(x1, x2)));
            int minY = (int) Math.floor(Math.min(y0, Math.min(y1, y2))), maxY = (int) Math.ceil(Math.max(y0, Math.max(y1, y2)));
            for (int j = minY; j <= maxY; j++)
                for (int i = minX; i <= maxX; i++) {
                    double px = i + 0.5, py = j + 0.5;
                    double d1 = (px - x1) * (y0 - y1) - (x0 - x1) * (py - y1);
                    double d2 = (px - x2) * (y1 - y2) - (x1 - x2) * (py - y2);
                    double d3 = (px - x0) * (y2 - y0) - (x2 - x0) * (py - y0);
                    boolean neg = d1 < 0 || d2 < 0 || d3 < 0, pos = d1 > 0 || d2 > 0 || d3 > 0;
                    if (!(neg && pos)) px(i, j, c);
                }
        }

        /** Dark outline around everything drawn so far: the classic pixel-art look. */
        void outline(int c) {
            int[] copy = p.clone();
            for (int j = 0; j < h; j++)
                for (int i = 0; i < w; i++) {
                    if (copy[j * w + i] != 0) continue;
                    if (opaque(copy, i - 1, j) || opaque(copy, i + 1, j) || opaque(copy, i, j - 1) || opaque(copy, i, j + 1))
                        p[j * w + i] = c;
                }
        }

        private boolean opaque(int[] a, int x, int y) {
            return x >= 0 && y >= 0 && x < w && y < h && a[y * w + x] != 0;
        }

        /** Shaded ellipse: lit from the upper left and split into pixel-art tones. */
        void ball(double cx, double cy, double rx, double ry, int base) {
            for (int j = (int) Math.floor(cy - ry); j <= Math.ceil(cy + ry); j++)
                for (int i = (int) Math.floor(cx - rx); i <= Math.ceil(cx + rx); i++) {
                    double dx = (i + 0.5 - cx) / rx, dy = (j + 0.5 - cy) / ry, d2 = dx * dx + dy * dy;
                    if (d2 > 1.0) continue;
                    double z = Math.sqrt(1 - d2);
                    px(i, j, tone(base, 0.35 * z + 0.8 * (-0.5 * dx - 0.6 * dy)));
                }
        }

        /** A line drawn with a round brush. */
        void stroke(double x0, double y0, double x1, double y1, double r, int col) {
            double d = Math.hypot(x1 - x0, y1 - y0);
            int n = (int) Math.ceil(d * 2) + 1;
            for (int k = 0; k <= n; k++) {
                double t = k / (double) n;
                oval(x0 + (x1 - x0) * t, y0 + (y1 - y0) * t, r, r, col);
            }
        }

        /** A thick shaded line (tails, legs, mane strands). */
        void strokeS(double x0, double y0, double x1, double y1, double r, int base) {
            stroke(x0, y0, x1, y1, r, tone(base, 0.0));
            stroke(x0 - 0.5, y0 - 0.5, x1 - 0.5, y1 - 0.5, r * 0.72, base);
            stroke(x0 - 0.9, y0 - 0.9, x1 - 0.9, y1 - 0.9, Math.max(0.5, r * 0.3), tone(base, 0.7));
        }

        /** Outline in a dark version of the colour it surrounds (softer than plain black). */
        void outlineSel(double dk) {
            int[] copy = p.clone();
            for (int j = 0; j < h; j++)
                for (int i = 0; i < w; i++) {
                    if (copy[j * w + i] != 0) continue;
                    int nc = 0;
                    if (i > 0 && copy[j * w + i - 1] != 0) nc = copy[j * w + i - 1];
                    else if (i < w - 1 && copy[j * w + i + 1] != 0) nc = copy[j * w + i + 1];
                    else if (j > 0 && copy[(j - 1) * w + i] != 0) nc = copy[(j - 1) * w + i];
                    else if (j < h - 1 && copy[(j + 1) * w + i] != 0) nc = copy[(j + 1) * w + i];
                    if (nc != 0) p[j * w + i] = mix(nc, 0x140a24, dk);
                }
        }

        /** Soft ground shadow, only on empty pixels. */
        void shadow(double cx, double cy, double rx, double ry) {
            for (int j = (int) Math.floor(cy - ry); j <= Math.ceil(cy + ry); j++)
                for (int i = (int) Math.floor(cx - rx); i <= Math.ceil(cx + rx); i++) {
                    double dx = (i + 0.5 - cx) / rx, dy = (j + 0.5 - cy) / ry;
                    if (dx * dx + dy * dy <= 1.0 && get(i, j) == 0) px(i, j, 0x66140a24);
                }
        }

        /** Warm glow around the sprite, in three steps of see-through colour. */
        void glow(double cx, double cy, double rx, double ry, int rgb, int maxAlpha) {
            for (int j = 0; j < h; j++)
                for (int i = 0; i < w; i++) {
                    if (get(i, j) != 0) continue;
                    double dx = (i + 0.5 - cx) / rx, dy = (j + 0.5 - cy) / ry, d = Math.sqrt(dx * dx + dy * dy);
                    if (d >= 1) continue;
                    int level = d < 0.55 ? 3 : d < 0.78 ? 2 : 1;
                    px(i, j, ((maxAlpha * level / 3) << 24) | (rgb & 0xFFFFFF));
                }
        }

        BufferedImage scaled(int k) {
            BufferedImage out = new BufferedImage(w * k, h * k, BufferedImage.TYPE_INT_ARGB);
            for (int j = 0; j < h * k; j++) for (int i = 0; i < w * k; i++) out.setRGB(i, j, p[(j / k) * w + (i / k)]);
            return out;
        }
    }

    // ---------------------------------------------------------------- colours

    static int c(int rgb) { return 0xFF000000 | rgb; }
    static int mix(int a, int b, double t) {
        int r = (int) (((a >> 16) & 255) * (1 - t) + ((b >> 16) & 255) * t);
        int g = (int) (((a >> 8) & 255) * (1 - t) + ((b >> 8) & 255) * t);
        int bl = (int) ((a & 255) * (1 - t) + (b & 255) * t);
        return 0xFF000000 | (r << 16) | (g << 8) | bl;
    }
    static int light(int a) { return mix(a, 0xFFFFFF, 0.35); }
    static int dark(int a) { return mix(a, 0x000000, 0.35); }

    static final int INK = c(0x1b1320);
    static final int WHITE = c(0xffffff);

    // ---------------------------------------------------------------- SHADING HELPERS

    static final int SHADOW_TINT = 0x241448;

    /** Turns a flat colour into one of five pixel-art tones. l = how much light the spot gets. */
    static int tone(int base, double l) {
        if (l > 0.62) return mix(base, 0xFFFFFF, 0.42);
        if (l > 0.42) return mix(base, 0xFFFFFF, 0.16);
        if (l > 0.18) return base;
        if (l > -0.05) return mix(base, SHADOW_TINT, 0.24);
        return mix(base, SHADOW_TINT, 0.46);
    }

    static void leg(Pix g, int x, int top, int bot, int w, int col, int paw) {
        for (int y = top; y < bot; y++)
            for (int i = 0; i < w; i++) {
                int base = y >= bot - 3 ? paw : col;
                g.px(x + i, y, i == 0 ? tone(base, 0.5) : i == w - 1 ? tone(base, 0.0) : base);
            }
        g.px(x, bot - 1, tone(paw, 0.1)); g.px(x + w - 1, bot - 1, tone(paw, -0.1));
    }

    /** A leaf-shaped feather from (x0,y0) to (x1,y1); colour fades from c0 to c1, with a dark edge. */
    static void feather(Pix g, double x0, double y0, double x1, double y1, double w, int c0, int c1) {
        double d = Math.hypot(x1 - x0, y1 - y0);
        int n = (int) (d * 2) + 1;
        for (int pass = 0; pass < 2; pass++)
            for (int k = 0; k <= n; k++) {
                double t = k / (double) n;
                double rad = w * Math.pow(Math.sin(Math.PI * Math.min(1, 0.12 + 0.88 * t)), 0.6);
                int col = mix(c0, c1, t);
                if (pass == 0) g.oval(x0 + (x1 - x0) * t, y0 + (y1 - y0) * t, rad + 0.9, rad + 0.9, dark(col));
                else g.oval(x0 + (x1 - x0) * t, y0 + (y1 - y0) * t, Math.max(rad, 0.6), Math.max(rad, 0.6), tone(col, 0.3 + 0.4 * (1 - t)));
            }
    }

    static void sparkle(Pix g, int x, int y, int col) {
        g.px(x, y, col);
        g.px(x - 1, y, col); g.px(x + 1, y, col); g.px(x, y - 1, col); g.px(x, y + 1, col);
        g.px(x, y - 2, col); g.px(x, y + 2, col); g.px(x - 2, y, col); g.px(x + 2, y, col);
    }

    static final int[] RAINBOW = {c(0xff4f6f), c(0xff9a3c), c(0xffe14d), c(0x57d86a), c(0x4aa8ff), c(0x9b6cff)};

    /** Eye with a highlight: dark oval, white glint top-left, tiny glint bottom-right. */
    static void bigEye(Pix g, double cx, double cy, double rx, double ry, int iris) {
        g.oval(cx, cy, rx, ry, INK);
        g.ovalOn(cx, cy + ry * 0.25, rx * 0.72, ry * 0.7, iris);
        g.oval(cx - rx * 0.35, cy - ry * 0.4, Math.max(1, rx * 0.4), Math.max(1, rx * 0.4), WHITE);
        g.px((int) (cx + rx * 0.3), (int) (cy + ry * 0.45), c(0xdfe8ff));
    }

    // ---------------------------------------------------------------- PETS (64 x 64 grid)

    static Pix slime() {
        Pix g = new Pix(GRID, GRID);
        int gel = c(0x5fd23c);
        g.ball(32, 53, 28, 5, c(0x3aa332));                       // puddle it sits in
        g.ball(32, 40, 25, 19, gel);                              // body
        g.ball(7, 55, 3, 3, c(0x4fc03a)); g.ball(57, 55, 3, 3, c(0x4fc03a));
        for (int j = 54; j < GRID; j++) for (int i = 0; i < GRID; i++) g.p[j * GRID + i] = 0;
        g.ovalOn(32, 52, 22, 3, c(0x3aa332));
        g.ball(22, 28, 7, 4.5, c(0xc8ffa8));                      // glossy shine
        g.rect(17, 25, 3, 3, WHITE); g.px(25, 23, WHITE); g.px(26, 23, WHITE);
        for (int[] b : new int[][]{{44, 31, 3}, {40, 46, 2}, {17, 44, 2}}) {   // bubbles inside the gel
            g.oval(b[0], b[1], b[2], b[2], c(0x88ec6a)); g.oval(b[0], b[1], b[2] - 1, b[2] - 1, c(0x4cc236));
            g.px(b[0] - 1, b[1] - 1, WHITE);
        }
        bigEye(g, 23, 40, 3.2, 4.8, c(0x2a2a40)); bigEye(g, 41, 40, 3.2, 4.8, c(0x2a2a40));
        g.ball(15, 46, 3.2, 2, c(0xff9ab0)); g.ball(49, 46, 3.2, 2, c(0xff9ab0));   // blush
        for (int i = 0; i < 6; i++) g.px(28 + i, 47 + (i == 0 || i == 5 ? -1 : 0) + (i > 0 && i < 5 ? 0 : 0), INK);
        g.px(29, 48, INK); g.px(34, 48, INK); g.px(30, 49, c(0xff6f8a)); g.px(31, 49, c(0xff6f8a)); g.px(32, 49, c(0xff6f8a)); g.px(33, 49, c(0xff6f8a));
        g.outlineSel(0.72);
        g.shadow(32, 58.5, 26, 2.5);
        return g;
    }

    static Pix dog() {
        Pix g = new Pix(GRID, GRID);
        int fur = c(0xdc9c4c), pale = c(0xf6dcaa), deep = c(0xa8692a);
        leg(g, 17, 48, 59, 6, deep, pale); leg(g, 39, 48, 59, 6, deep, pale);       // far legs
        g.strokeS(11, 42, 6, 28, 3.4, fur); g.ball(5.5, 27, 3.2, 3.2, pale);          // tail
        g.ball(27, 45, 19, 11, fur);                                                  // body
        g.ball(30, 53, 14, 5, pale);
        leg(g, 12, 49, 60, 6, fur, pale); leg(g, 34, 49, 60, 6, fur, pale);          // near legs
        g.ball(44, 27, 13.5, 12.5, fur);                                              // head
        g.ball(45, 17, 3, 5, c(0xe9b06a));                                            // forehead fluff
        g.ball(34, 23, 5, 8, deep); g.ball(33, 30, 4, 6, deep);                       // floppy ear
        g.ball(54, 33, 8, 6.5, pale);                                                 // muzzle
        g.ball(60, 30, 3.4, 2.8, c(0x2a1a1a)); g.px(59, 29, c(0xaab4c8));
        g.line(57, 36, 51, 37, c(0x5a2e12)); g.px(51, 36, c(0x5a2e12));
        g.ball(54, 40, 2.8, 3.4, c(0xff7f9a)); g.px(54, 38, c(0xffb0c0));             // tongue
        bigEye(g, 49, 24, 2.8, 3.6, c(0x3a2410));
        g.line(46, 19, 51, 19, deep);                                                 // brow
        g.ball(45, 32, 3, 2, c(0xf2a070));                                            // blush
        g.rect(34, 38, 6, 6, c(0xd8403a)); g.rect(34, 38, 1, 6, c(0xff7a6a)); g.ball(38, 46, 2.4, 2.4, c(0xffd23f)); // collar + tag
        g.outlineSel(0.72);
        g.shadow(31, 60.5, 25, 2.5);
        return g;
    }

    static Pix wolf() {
        Pix g = new Pix(GRID, GRID);
        int fur = c(0x8f96a8), pale = c(0xe3e6ef), deep = c(0x555b6e);
        leg(g, 18, 48, 59, 6, deep, c(0x3e4352)); leg(g, 40, 48, 59, 6, deep, c(0x3e4352));
        g.ball(8, 46, 6.5, 9, fur); g.ball(6.5, 53, 4.2, 5, deep); g.ball(9, 40, 3, 4, pale);   // bushy tail
        g.ball(27, 45, 19, 10.5, fur);
        g.ball(31, 52, 13, 5, pale);
        for (int i = 0; i < 6; i++) g.tri(11 + i * 5, 36 + (i % 2), 13 + i * 5, 31 + (i % 2), 15 + i * 5, 36, fur);   // back fur spikes
        leg(g, 12, 49, 60, 6, fur, c(0x4a4f60)); leg(g, 34, 49, 60, 6, fur, c(0x4a4f60));
        g.ball(40, 39, 9, 9, pale);                                                   // chest ruff
        for (int i = 0; i < 4; i++) g.tri(32 + i * 4, 44, 34 + i * 4, 49, 36 + i * 4, 44, pale);
        g.ball(44, 27, 13, 11, fur);                                                  // head
        g.tri(33, 22, 36, 5, 43, 18, fur); g.tri(36, 20, 37, 9, 41, 18, c(0xe8a2b2)); // ears
        g.tri(44, 16, 51, 4, 54, 21, fur); g.tri(47, 17, 51, 8, 52, 19, c(0xe8a2b2));
        g.ball(34, 31, 5, 4, pale); g.tri(31, 30, 36, 32, 32, 37, pale);              // cheek fur
        g.ball(54, 33, 9, 5.5, pale);                                                 // snout
        g.ball(60, 31, 3.2, 2.6, INK); g.px(59, 30, c(0xaab4c8));
        g.line(58, 36, 51, 37, deep);
        bigEye(g, 49, 25, 2.6, 2.6, c(0x4fc8ff));
        g.line(45, 21, 52, 23, deep); g.line(45, 20, 52, 22, deep);                   // fierce brow
        g.outlineSel(0.72);
        g.shadow(31, 60.5, 25, 2.5);
        return g;
    }

    static Pix spider() {
        Pix g = new Pix(GRID, GRID);
        int leg = c(0x3a3a48);
        double[][] start = {{7, 33}, {9, 37}, {9, 41}, {8, 45}};
        double[][] knee = {{18, 17}, {24, 26}, {25, 37}, {22, 47}};
        double[][] foot = {{27, 31}, {31, 41}, {31, 52}, {26, 58}};
        for (int s = -1; s <= 1; s += 2)
            for (int i = 0; i < 4; i++) {
                double sx = 32 + s * start[i][0], sy = start[i][1], kx = 32 + s * knee[i][0], ky = knee[i][1];
                double fx = 32 + s * foot[i][0], fy = foot[i][1];
                g.strokeS(sx, sy, kx, ky, 1.7, leg);
                g.strokeS(kx, ky, fx, fy, 1.4, leg);
                g.ball(kx, ky, 1.9, 1.9, c(0x50505e));
            }
        g.ball(32, 45, 13.5, 12, c(0x2e2e3a));                                         // abdomen
        g.ball(27, 39, 4, 3, c(0x5a5a6c)); g.px(25, 37, c(0xaaaabb));                  // shine
        g.tri(28, 41, 36, 41, 32, 47, c(0xd01c30)); g.tri(28, 53, 36, 53, 32, 47, c(0xd01c30));   // hourglass
        g.ball(32, 29, 10, 9, c(0x40404e));                                            // head
        g.ball(29, 40, 2.3, 2.3, c(0x2a2a33));
        g.tri(29, 34, 31, 34, 30, 40, c(0xf0eef5)); g.tri(33, 34, 35, 34, 34, 40, c(0xf0eef5));   // fangs
        g.ball(30, 35, 2.6, 2.4, c(0x2a2a33)); g.ball(34, 35, 2.6, 2.4, c(0x2a2a33));
        g.tri(29, 34, 31, 34, 30, 41, c(0xf0eef5)); g.tri(33, 34, 35, 34, 34, 41, c(0xf0eef5));
        bigEye(g, 28, 28, 3, 3.4, c(0xff2a3a)); bigEye(g, 36, 28, 3, 3.4, c(0xff2a3a));  // big eyes
        for (int[] e : new int[][]{{25, 23}, {29, 21}, {35, 21}, {39, 23}}) { g.rect(e[0], e[1], 2, 2, c(0xff5a6a)); }
        g.outlineSel(0.72);
        g.shadow(32, 59.5, 22, 2.2);
        return g;
    }

    static Pix unicorn() {
        Pix g = new Pix(GRID, GRID);
        int coat = c(0xfdfdff), shade = c(0xd9d6f2), gold = c(0xf3b81c);
        for (int k = 0; k < 6; k++) g.strokeS(12 + k * 0.4, 38 + k * 0.6, 4 + k * 1.4, 49 + k * 0.8, 1.9, RAINBOW[k]);  // tail
        for (int k = 0; k < 6; k++) g.strokeS(6 + k * 1.4, 49 + k * 0.8, 5 + k * 1.6, 56, 1.7, RAINBOW[k]);
        leg(g, 17, 49, 59, 6, shade, gold); leg(g, 39, 49, 59, 6, shade, gold);
        g.ball(27, 45, 19, 11, coat);
        g.ball(30, 53, 14, 4.5, shade);
        leg(g, 12, 50, 60, 6, coat, gold); leg(g, 34, 50, 60, 6, coat, gold);
        g.tri(23, 41, 25, 36, 27, 41, gold); g.tri(21, 39, 29, 39, 25, 45, gold);       // star on the flank
        for (int k = 0; k < 6; k++) g.strokeS(37 + (k - 2.5) * 2.4, 11 + (k - 2.5) * 1.15, 25 + (k - 2.5) * 2.4, 36 + (k - 2.5) * 1.15, 1.5, RAINBOW[k]);   // mane ribbon, behind the head
        g.ball(44, 27, 13.5, 12.5, coat);                                               // head
        for (int k = 0; k < 4; k++) g.strokeS(47 - k * 1.2, 13, 44 - k * 1.5, 20 + k * 0.6, 1.8, RAINBOW[k]);              // forelock
        g.tri(41, 17, 52, 15, 49, 0, gold);                                              // horn
        g.line(43, 13, 50, 11, c(0xc98d10)); g.line(44, 9, 50, 7, c(0xc98d10)); g.line(46, 5, 50, 4, c(0xc98d10));
        g.tri(33, 18, 36, 7, 41, 17, coat); g.tri(35, 16, 36, 10, 39, 16, c(0xffb8d0));   // ear
        g.ball(55, 32, 7, 5.8, c(0xffeef4));                                             // muzzle
        g.px(58, 31, c(0xd48aa4)); g.px(59, 31, c(0xd48aa4));
        g.line(57, 35, 52, 35, c(0xc77b92));
        g.ball(47, 26, 4, 5.4, c(0x2c1a5a));                                             // big sparkly eye
        g.ovalOn(47, 27, 2.9, 4, c(0x8a5cf0));
        g.ovalOn(47, 29, 2.2, 2, c(0xc9a8ff));
        g.rect(44, 22, 2, 2, WHITE); g.px(49, 30, WHITE); g.px(48, 30, WHITE);
        g.line(43, 23, 45, 21, INK); g.line(42, 24, 43, 22, INK);                         // lash
        g.ball(45, 34, 3.4, 2.2, c(0xffa8c4));
        g.outlineSel(0.72);
        sparkle(g, 8, 20, c(0xffe14d)); sparkle(g, 58, 12, c(0xffffff)); sparkle(g, 56, 52, c(0xffe14d));
        g.shadow(31, 60.5, 25, 2.5);
        return g;
    }

    static Pix cerberus() {
        Pix g = new Pix(GRID, GRID);
        int fur = c(0x3a3a4a), lava = c(0xff7a1a), hot = c(0xffd23f), red = c(0xff2a2a);
        g.tri(50, 50, 61, 32, 57, 52, c(0xe8431a)); g.tri(52, 50, 60, 36, 57, 52, lava); g.tri(54, 50, 59, 41, 57, 52, hot);   // flame tail
        leg(g, 15, 52, 61, 7, c(0x2a2a36), c(0x15151c)); leg(g, 42, 52, 61, 7, c(0x2a2a36), c(0x15151c));
        g.ball(32, 49, 22, 11, fur);
        leg(g, 8, 52, 61, 7, fur, c(0x1c1c24)); leg(g, 49, 52, 61, 7, fur, c(0x1c1c24)); leg(g, 22, 53, 61, 7, fur, c(0x1c1c24)); leg(g, 35, 53, 61, 7, fur, c(0x1c1c24));
        for (int[][] cr : new int[][][]{{{14, 46}, {18, 50}, {16, 55}}, {{36, 44}, {40, 49}, {37, 54}}, {{48, 47}, {45, 52}}, {{27, 47}, {29, 52}}})
            for (int i = 0; i + 1 < cr.length; i++) { g.line(cr[i][0], cr[i][1], cr[i + 1][0], cr[i + 1][1], lava); g.px(cr[i][0] + 1, cr[i][1], hot); }
        int[][] heads = {{13, 32, 8}, {51, 32, 8}, {32, 24, 11}};                         // left, right, centre (front)
        for (int[] h : heads) {
            int cx = h[0], cy = h[1], r = h[2];
            g.ball(cx, cy + r * 0.9, r * 0.7, r * 0.6, c(0x2e2e3a));                         // neck
            g.ball(cx, cy, r, r * 0.88, fur);                                                 // head
            g.tri(cx - r, cy - r * 0.1, cx - r * 0.75, cy - r * 1.4, cx - r * 0.1, cy - r * 0.7, fur);   // ears
            g.tri(cx + r, cy - r * 0.1, cx + r * 0.75, cy - r * 1.4, cx + r * 0.1, cy - r * 0.7, fur);
            g.tri(cx - r * 0.8, cy - r * 0.5, cx - r * 0.7, cy - r * 1.1, cx - r * 0.3, cy - r * 0.6, lava);
            g.tri(cx + r * 0.8, cy - r * 0.5, cx + r * 0.7, cy - r * 1.1, cx + r * 0.3, cy - r * 0.6, lava);
            g.ball(cx, cy + r * 0.38, r * 0.52, r * 0.4, c(0x55556a));                       // snout
            g.ball(cx, cy + r * 0.2, Math.max(1.5, r * 0.17), Math.max(1.2, r * 0.12), c(0x1a1a20));
            double ex = r * 0.45, ey = cy - r * 0.15;
            g.oval(cx - ex, ey, r * 0.22 + 0.8, r * 0.22 + 0.8, c(0xa01010)); g.oval(cx + ex, ey, r * 0.22 + 0.8, r * 0.22 + 0.8, c(0xa01010));
            g.oval(cx - ex, ey, r * 0.22, r * 0.22, red); g.oval(cx + ex, ey, r * 0.22, r * 0.22, red);
            g.px((int) (cx - ex), (int) ey, hot); g.px((int) (cx + ex), (int) ey, hot);
            g.tri(cx - r * 0.38, cy + r * 0.62, cx - r * 0.2, cy + r * 0.62, cx - r * 0.3, cy + r * 1.0, c(0xfff0d8));   // fangs
            g.tri(cx + r * 0.38, cy + r * 0.62, cx + r * 0.2, cy + r * 0.62, cx + r * 0.3, cy + r * 1.0, c(0xfff0d8));
        }
        g.outlineSel(0.8);
        g.shadow(32, 61.5, 27, 2.2);
        return g;
    }

    static Pix phoenix() {
        Pix g = new Pix(GRID, GRID);
        int dr = c(0xa81812), red = c(0xe0301a), org = c(0xff8a1f), gold = c(0xffc83a), pale = c(0xfff2a8);
        double[] ang = {-148, -166, 180, 164, 148, 132};
        for (int s = -1; s <= 1; s += 2) {                                               // wings, three layers
            for (int layer = 0; layer < 3; layer++)
                for (int k = 0; k < 6; k++) {
                    double a = Math.toRadians(s < 0 ? ang[k] : 180 - ang[k]);
                    double len = (31 - layer * 6) - Math.abs(k - 1.6) * 1.5;
                    int c0 = layer == 0 ? dr : layer == 1 ? red : org, c1 = layer == 0 ? red : layer == 1 ? org : gold;
                    feather(g, 32 + s * 5, 27 + layer * 1.2, 32 + s * 5 + Math.cos(a) * len, 27 + layer * 1.2 + Math.sin(a) * len * 0.95, 3.4 - layer * 0.4, c0, c1);
                }
        }
        double[] ta = {100, 90, 80, 112, 68};                                              // long tail feathers
        for (int k = 0; k < 5; k++) {
            double a = Math.toRadians(ta[k]);
            feather(g, 32, 42, 32 + Math.cos(a) * (24 - Math.abs(k - 1) * 3), 42 + Math.sin(a) * (21 - Math.abs(k - 1) * 3), 3.2, red, k % 2 == 0 ? gold : org);
        }
        g.ball(32, 33, 9, 13, red);                                                      // body
        g.ball(32, 37, 6, 9.5, gold); g.ball(31, 34, 3, 5, pale);
        g.ball(32, 19, 7.5, 7.5, org);                                                    // head
        feather(g, 30, 13, 25, 1, 2.4, org, gold); feather(g, 32, 12, 32, 0, 2.6, red, pale); feather(g, 34, 13, 39, 2, 2.4, org, gold);   // crest
        g.tri(29, 20, 35, 20, 32, 28, gold); g.tri(29, 20, 35, 20, 32, 23, c(0xffe58a));   // beak
        bigEye(g, 28, 17, 2.4, 2.8, c(0xffd23f)); bigEye(g, 36, 17, 2.4, 2.8, c(0xffd23f));
        g.rect(29, 46, 2, 5, gold); g.rect(33, 46, 2, 5, gold);                           // feet
        g.outlineSel(0.8);
        g.glow(32, 30, 31, 28, 0xff8a1f, 70);
        g.shadow(32, 61, 18, 2);
        return g;
    }

    static Pix pegasus() {
        Pix g = new Pix(GRID, GRID);
        int coat = c(0xfafcff), shade = c(0xcfdaf2), mane = c(0x2f86e8), manel = c(0x7fd0ff), gold = c(0xf3b81c);
        for (int k = 0; k < 6; k++) {                                                    // far wing
            double a = Math.toRadians(-160 + k * 13);
            feather(g, 30, 36, 30 + Math.cos(a) * (27 - k * 0.5), 36 + Math.sin(a) * 25, 3.2, shade, c(0x9ec4f2));
        }
        for (int k = 0; k < 4; k++) g.strokeS(12 + k * 0.5, 40 + k, 4 + k * 1.6, 52 + k, 2.2, k % 2 == 0 ? mane : manel);  // tail
        leg(g, 17, 49, 59, 6, shade, gold); leg(g, 39, 49, 59, 6, shade, gold);
        g.ball(27, 45, 19, 11, coat);
        g.ball(30, 53, 14, 4.5, shade);
        leg(g, 12, 50, 60, 6, coat, gold); leg(g, 34, 50, 60, 6, coat, gold);
        for (int k = 0; k < 6; k++) g.strokeS(37 + (k - 2.5) * 2.4, 11 + (k - 2.5) * 1.15, 25 + (k - 2.5) * 2.4, 36 + (k - 2.5) * 1.15, 1.5, k % 2 == 0 ? mane : manel);   // mane ribbon
        for (int k = 0; k < 7; k++) {                                                    // near wing
            double a = Math.toRadians(-135 + k * 11);
            feather(g, 31, 38, 31 + Math.cos(a) * (28 - Math.abs(k - 3) * 0.8), 38 + Math.sin(a) * 27, 3.5, coat, k % 2 == 0 ? c(0xaed0ff) : c(0xc4dcff));
        }
        g.ball(44, 27, 13.5, 12.5, coat);
        for (int k = 0; k < 3; k++) g.strokeS(46 - k * 1.3, 13, 44 - k * 1.6, 20, 1.9, k % 2 == 0 ? mane : manel);
        g.tri(33, 18, 36, 7, 41, 17, coat); g.tri(35, 16, 36, 10, 39, 16, c(0xb0d0ff));
        g.ball(55, 32, 7, 5.8, c(0xeef5ff));
        g.px(58, 31, c(0x7a96c8)); g.px(59, 31, c(0x7a96c8));
        g.line(57, 35, 52, 35, c(0x7a96c8));
        bigEye(g, 48, 26, 3.2, 4.4, c(0x2a7ae8));
        g.line(44, 22, 46, 21, INK);
        g.ball(45, 34, 3.2, 2, c(0xffb0c8));
        g.rect(34, 38, 6, 3, gold); g.ball(37, 42, 2.2, 2.2, c(0x4fc8ff));                  // golden collar + gem
        g.outlineSel(0.72);
        sparkle(g, 56, 10, c(0xffffff)); sparkle(g, 6, 14, c(0xbfe4ff));
        g.shadow(31, 60.5, 25, 2.5);
        return g;
    }

    // ---------------------------------------------------------------- EGGS (64 x 64 grid)

    static final double ECX = 32, ECY = 33.5, ERX = 21, ERY = 27;

    static boolean inEgg(int i, int j) {
        double t = (j + 0.5 - ECY) / ERY;
        if (t < -1 || t > 1) return false;
        return Math.abs(i + 0.5 - ECX) <= ERX * Math.sqrt(1 - t * t) * (1 + 0.14 * t);
    }

    /** A flat-colour egg shape to paint patterns on. */
    static Pix eggBase(int col) {
        Pix a = new Pix(GRID, GRID);
        for (int j = 0; j < GRID; j++) for (int i = 0; i < GRID; i++) if (inEgg(i, j)) a.px(i, j, col);
        return a;
    }

    /** Clips the patterns to the egg, lights it from the upper left, adds shine, outline and shadow. */
    static Pix eggFinish(Pix a, int sparkleCol) {
        Pix g = new Pix(GRID, GRID);
        for (int j = 0; j < GRID; j++)
            for (int i = 0; i < GRID; i++) {
                int col = a.get(i, j);
                if (col == 0 || !inEgg(i, j)) continue;
                double t = (j + 0.5 - ECY) / ERY, dx = (i + 0.5 - ECX) / (ERX * (1 + 0.14 * t));
                double z = Math.sqrt(Math.max(0, 1 - dx * dx - t * t));
                double l = 0.35 * z + 0.8 * (-0.5 * dx - 0.6 * t);
                int out = tone(col, l);
                if (z < 0.42 && dx > 0.1 && t > -0.1) out = mix(out, 0xa8d8ff, 0.22);   // bounce light
                g.px(i, j, out);
            }
        g.ovalOn(22, 19, 3, 6, 0xffffff);                                                 // shine
        for (int j = 0; j < GRID; j++) for (int i = 0; i < GRID; i++) {
            int col = g.get(i, j);
            double dx = (i + 0.5 - 22) / 3.0, dy = (j + 0.5 - 19) / 6.0;
            if (col != 0 && dx * dx + dy * dy <= 1) g.px(i, j, mix(col, 0xffffff, 0.7));
        }
        g.px(18, 28, mix(g.get(18, 28), 0xffffff, 0.8)); g.px(18, 29, mix(g.get(18, 29), 0xffffff, 0.8));
        g.outlineSel(0.78);
        g.shadow(32, 62, 18, 2.2);
        if (sparkleCol != 0) { sparkle(g, 8, 14, sparkleCol); sparkle(g, 56, 22, sparkleCol); }
        return g;
    }

    static int bandMix(int a, int b, double t, int bands) {
        return mix(a, b, Math.floor(Math.max(0, Math.min(0.999, t)) * bands) / (bands - 1.0));
    }

    static Pix slimeEgg() {
        Pix a = eggBase(c(0x4fc13a));
        for (int j = 0; j < GRID; j++) for (int i = 0; i < GRID; i++) if (inEgg(i, j))
            a.px(i, j, bandMix(c(0x2f9c2d), c(0x8ff06a), (j - 6) / 56.0, 6));
        int[][] bub = {{24, 22, 5}, {41, 20, 3}, {39, 36, 6}, {22, 40, 3}, {43, 50, 3}, {27, 50, 4}};
        for (int[] b : bub) {
            a.oval(b[0], b[1], b[2] + 1, b[2] + 1, c(0x1f7d26));
            a.oval(b[0], b[1], b[2], b[2], c(0x4fc03a));
            a.oval(b[0] - b[2] * 0.25, b[1] - b[2] * 0.25, b[2] * 0.55, b[2] * 0.55, c(0xb4ff98));
        }
        return eggFinish(a, c(0xe6ffd8));
    }

    static void paw(Pix a, double cx, double cy, double s, int col) {
        a.oval(cx, cy + 2.2 * s, 4.6 * s, 3.8 * s, col);
        a.oval(cx - 5 * s, cy - 1.2 * s, 1.9 * s, 2.5 * s, col); a.oval(cx - 1.8 * s, cy - 4.6 * s, 1.9 * s, 2.7 * s, col);
        a.oval(cx + 1.8 * s, cy - 4.6 * s, 1.9 * s, 2.7 * s, col); a.oval(cx + 5 * s, cy - 1.2 * s, 1.9 * s, 2.5 * s, col);
    }

    static Pix dogEgg() {
        Pix a = eggBase(c(0xf6e0b8));
        int brown = c(0xc98c52);
        a.oval(18, 22, 8, 7, brown); a.oval(47, 40, 8, 10, brown); a.oval(14, 50, 7, 5, brown); a.oval(44, 14, 5, 4, brown);
        a.oval(18, 22, 5, 4, c(0xd9a16a)); a.oval(47, 40, 5, 6, c(0xd9a16a));
        paw(a, 32, 36, 1.35, c(0x7a4420));
        for (int[] b : new int[][]{{43, 22}, {20, 44}}) {                                // little bones
            for (int pass = 0; pass < 2; pass++) {
                int col = pass == 0 ? c(0x7a4420) : c(0xfff6e0);
                double grow = pass == 0 ? 1.0 : 0.0;
                a.rect(b[0] - 5, b[1] - 1 - (int) grow, 11, 3 + 2 * (int) grow, col);
                for (int sx = -1; sx <= 1; sx += 2) for (int sy = -1; sy <= 1; sy += 2) a.oval(b[0] + sx * 6, b[1] + sy * 1.6, 2.2 + grow * 0.8, 2.2 + grow * 0.8, col);
            }
        }
        return eggFinish(a, c(0xfff3dc));
    }

    static Pix spiderEgg() {
        Pix a = eggBase(c(0x544c68));
        for (int j = 0; j < GRID; j++) for (int i = 0; i < GRID; i++) if (inEgg(i, j))
            a.px(i, j, bandMix(c(0x3e3850), c(0x6c6484), (j - 6) / 56.0, 5));
        int web = c(0xe2dff0);
        for (int k = 0; k < 8; k++) { double an = k * Math.PI / 4 + 0.2; a.line(32, 36, 32 + (int) (34 * Math.cos(an)), 36 + (int) (34 * Math.sin(an)), web); }
        for (int r = 7; r <= 28; r += 7) for (int k = 0; k < 8; k++) {
            double a1 = k * Math.PI / 4 + 0.2, a2 = (k + 1) * Math.PI / 4 + 0.2;
            a.line(32 + (int) (r * Math.cos(a1)), 36 + (int) (r * Math.sin(a1)), 32 + (int) (r * Math.cos(a2)), 36 + (int) (r * Math.sin(a2)), web);
        }
        a.oval(32, 41, 6.5, 6, c(0x16131e)); a.oval(32, 34, 4, 3.6, c(0x16131e));
        for (int s = -1; s <= 1; s += 2) for (int k = 0; k < 4; k++) { a.line(32 + s * 3, 36 + k * 2, 32 + s * 9, 30 + k * 5, c(0x16131e)); a.line(32 + s * 9, 30 + k * 5, 32 + s * 11, 35 + k * 5, c(0x16131e)); }
        a.tri(30, 39, 34, 39, 32, 44, c(0xe0243a)); a.px(30, 33, c(0xff4a5a)); a.px(34, 33, c(0xff4a5a));
        return eggFinish(a, c(0xe8e4ff));
    }

    static Pix wolfEgg() {
        Pix a = eggBase(c(0xb4bacb));
        for (int j = 0; j < GRID; j++) for (int i = 0; i < GRID; i++) if (inEgg(i, j))
            a.px(i, j, bandMix(c(0x9aa1b6), c(0xd0d5e2), (j - 6) / 56.0, 5));
        Random r = new Random(4);
        for (int k = 0; k < 40; k++) {                                                      // fur streaks
            int x = 12 + r.nextInt(40), y = 8 + r.nextInt(52);
            a.line(x, y, x + 2, y + 4, r.nextBoolean() ? c(0xe4e8f2) : c(0x7d8499));
        }
        for (int j = 0; j < GRID; j++) for (int i = 0; i < GRID; i++) {                    // crescent moon
            double d1 = Math.hypot(i + 0.5 - 30, j + 0.5 - 24), d2 = Math.hypot(i + 0.5 - 36, j + 0.5 - 21);
            if (d1 <= 10 && d2 > 8.6 && inEgg(i, j)) a.px(i, j, c(0xf6f8ff));
        }
        paw(a, 33, 47, 1.15, c(0x3e4458));
        for (int[] s : new int[][]{{18, 20}, {47, 16}, {20, 38}, {46, 36}}) { a.px(s[0], s[1], WHITE); a.px(s[0] + 1, s[1], WHITE); a.px(s[0], s[1] + 1, WHITE); }
        return eggFinish(a, c(0xe8f0ff));
    }

    static Pix unicornEgg() {
        Pix a = eggBase(c(0xeedcff));
        int[] pastel = {c(0xffc6e4), c(0xe3c8ff), c(0xc4e4ff), c(0xc8ffe6)};
        for (int j = 0; j < GRID; j++) for (int i = 0; i < GRID; i++) if (inEgg(i, j))
            a.px(i, j, pastel[(((i + j) / 11) % 4 + 4) % 4]);
        for (int k = 0; k < 6; k++) for (double an = Math.PI; an <= 2 * Math.PI; an += 0.02)    // rainbow
            a.oval(32 + (30 - k * 2) * Math.cos(an) * 0.9, 58 + (30 - k * 2) * Math.sin(an) * 0.9, 1.1, 1.1, RAINBOW[k]);
        a.tri(25, 46, 39, 46, 32, 8, c(0xc98d10)); a.tri(26.5, 45, 37.5, 45, 32, 11, c(0xffd23f));   // golden horn
        for (int y = 16; y <= 42; y += 5) { double hw = (y - 8) / 38.0 * 6.5; a.line((int) (32 - hw), y + 2, (int) (32 + hw), y - 2, c(0xe0a014)); }
        for (int[] s : new int[][]{{16, 22}, {48, 18}, {50, 38}, {15, 40}}) sparkle(a, s[0], s[1], c(0xffffff));
        return eggFinish(a, c(0xfff0a0));
    }

    static Pix cerberusEgg() {
        Pix a = eggBase(c(0x211c2a));
        Random r = new Random(9);
        for (int j = 0; j < GRID; j++) for (int i = 0; i < GRID; i++) if (inEgg(i, j) && r.nextInt(7) == 0) a.px(i, j, c(0x2e2838));
        int lava = c(0xff6a1a), hot = c(0xffd23f);
        int[][][] cracks = {{{20, 10}, {24, 18}, {18, 26}, {22, 34}}, {{44, 8}, {40, 17}, {46, 25}, {42, 32}}, {{14, 44}, {20, 48}, {26, 56}}, {{50, 44}, {44, 50}, {38, 58}}, {{32, 8}, {30, 14}}};
        for (int[][] cr : cracks) for (int i = 0; i + 1 < cr.length; i++) { a.line(cr[i][0], cr[i][1], cr[i + 1][0], cr[i + 1][1], lava); a.line(cr[i][0] + 1, cr[i][1], cr[i + 1][0] + 1, cr[i + 1][1], hot); }
        int[][] hd = {{23, 40, 6}, {41, 40, 6}, {32, 33, 7}};
        for (int[] h : hd) {
            a.oval(h[0], h[1], h[2] + 1, h[2] * 0.9 + 1, lava); a.oval(h[0], h[1], h[2], h[2] * 0.9, c(0x0c0910));
            a.tri(h[0] - h[2], h[1] - 2, h[0] - h[2] + 1, h[1] - h[2] - 3, h[0] - 1, h[1] - h[2] + 1, c(0x0c0910));
            a.tri(h[0] + h[2], h[1] - 2, h[0] + h[2] - 1, h[1] - h[2] - 3, h[0] + 1, h[1] - h[2] + 1, c(0x0c0910));
            a.rect(h[0] - 3, h[1] - 1, 2, 2, c(0xff2a2a)); a.rect(h[0] + 1, h[1] - 1, 2, 2, c(0xff2a2a));
        }
        return eggFinish(a, c(0xff9a4a));
    }

    static Pix phoenixEgg() {
        Pix a = eggBase(c(0xff7a1a));
        for (int j = 0; j < GRID; j++) for (int i = 0; i < GRID; i++) if (inEgg(i, j))
            a.px(i, j, bandMix(c(0xd9301a), c(0xffd23f), (j - 6) / 56.0, 6));
        double[][] fl = {{32, 56, 32, 12, 7}, {22, 54, 14, 24, 5}, {42, 54, 50, 24, 5}, {26, 55, 22, 16, 4}, {38, 55, 42, 16, 4}};
        for (double[] f : fl) feather(a, f[0], f[1], f[2], f[3], f[4], c(0xffd23f), c(0xe8431a));
        feather(a, 32, 55, 32, 24, 3.2, c(0xfff6c0), c(0xffd23f));
        Random r = new Random(5);
        for (int k = 0; k < 14; k++) a.px(10 + r.nextInt(44), 8 + r.nextInt(50), c(0xfff2a8));
        return eggFinish(a, c(0xfff2a8));
    }

    static Pix pegasusEgg() {
        Pix a = eggBase(c(0xe6f0ff));
        for (int j = 0; j < GRID; j++) for (int i = 0; i < GRID; i++) if (inEgg(i, j))
            a.px(i, j, bandMix(c(0xffffff), c(0xb4d0f4), (j - 6) / 56.0, 5));
        for (int s = -1; s <= 1; s += 2)                                                    // wings wrapped round the egg
            for (int k = 0; k < 6; k++) {
                double an = Math.toRadians(-60 + k * 22);
                feather(a, 32 + s * 5, 34, 32 + s * (5 + Math.cos(an) * 24), 34 + Math.sin(an) * 22, 3.6, c(0xffffff), c(0x8fb6f0));
            }
        a.oval(32, 34, 8, 8, c(0xd49a10)); a.oval(32, 34, 7, 7, c(0xffc83a)); a.oval(32, 34, 4.6, 4.6, c(0xfff0a8));   // gold medallion
        a.tri(32, 28, 34, 33, 30, 33, c(0xe0a014)); a.tri(32, 40, 34, 35, 30, 35, c(0xe0a014));
        for (int[] b : new int[][]{{18, 54}, {28, 57}, {40, 56}, {49, 53}}) a.oval(b[0], b[1], 5, 3, c(0xffffff));   // clouds
        return eggFinish(a, c(0xfff0a0));
    }

    // ---------------------------------------------------------------- UI PICTURES

    static final int WOOD = 0xb35c15, WOOD_HI = 0xd98a2b, WOOD_LO = 0x7a3c10;

    static void fillRectI(BufferedImage im, int x, int y, int w, int h, int rgb) {
        for (int j = y; j < y + h; j++) for (int i = x; i < x + w; i++)
            if (i >= 0 && j >= 0 && i < im.getWidth() && j < im.getHeight()) im.setRGB(i, j, 0xFF000000 | rgb);
    }

    /** A wooden plank with grain lines and a bevel. */
    static void plank(BufferedImage im, int x, int y, int w, int h, Random r) {
        fillRectI(im, x, y, w, h, WOOD);
        int bevel = Math.max(3, h / 9);
        fillRectI(im, x, y, w, bevel, WOOD_HI);
        fillRectI(im, x, y + h - bevel, w, bevel, WOOD_LO);
        for (int k = 0; k < Math.max(2, w * h / 2500); k++) {
            int gy = y + bevel + r.nextInt(Math.max(1, h - 2 * bevel)), gx = x + r.nextInt(Math.max(1, w - 30));
            fillRectI(im, gx, gy, 12 + r.nextInt(40), 2, r.nextBoolean() ? WOOD_LO : WOOD_HI);
        }
        fillRectI(im, x, y, w, 2, 0x3a2312); fillRectI(im, x, y + h - 2, w, 2, 0x3a2312);
        fillRectI(im, x, y, 2, h, 0x3a2312); fillRectI(im, x + w - 2, y, 2, h, 0x3a2312);
    }

    static void rivet(BufferedImage im, int cx, int cy, int s) {
        fillRectI(im, cx - s, cy - s, 2 * s, 2 * s, 0x2a2a30);
        fillRectI(im, cx - s + 2, cy - s + 2, 2 * s - 4, 2 * s - 4, 0x9aa2b0);
        fillRectI(im, cx - s + 2, cy - s + 2, s - 2, s - 2, 0xe8edf5);
    }

    // simple 5x7 pixel font for the signs
    static final String[][] FONT = {
        {"A", "01110", "10001", "10001", "11111", "10001", "10001", "10001"},
        {"H", "10001", "10001", "10001", "11111", "10001", "10001", "10001"},
        {"K", "10001", "10010", "10100", "11000", "10100", "10010", "10001"},
        {"O", "01110", "10001", "10001", "10001", "10001", "10001", "01110"},
        {"P", "11110", "10001", "10001", "11110", "10000", "10000", "10000"},
        {"S", "01111", "10000", "10000", "01110", "00001", "00001", "11110"},
        {"T", "11111", "00100", "00100", "00100", "00100", "00100", "00100"},
    };

    static void text(BufferedImage im, String s, int cx, int cy, int px, int fill, int shadow) {
        int width = s.length() * 6 * px - px;
        int x0 = cx - width / 2, y0 = cy - 7 * px / 2;
        for (int pass = 0; pass < 2; pass++) {
            int off = pass == 0 ? px : 0;
            int col = pass == 0 ? shadow : fill;
            for (int n = 0; n < s.length(); n++)
                for (String[] gl : FONT) {
                    if (!gl[0].equals(String.valueOf(s.charAt(n)))) continue;
                    for (int j = 0; j < 7; j++) for (int i = 0; i < 5; i++)
                        if (gl[j + 1].charAt(i) == '1') fillRectI(im, x0 + n * 6 * px + i * px + off, y0 + j * px + off, px, px, col);
                }
        }
    }

    /** Wooden frame with a dark inside; transparent corners. Used by the Tasks and Shop pictures. */
    static BufferedImage panel(int w, int h, String title, boolean awning, long seed) {
        BufferedImage im = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Random r = new Random(seed);
        int top = (int) (h * (awning ? 0.04 : 0.06));
        int bar = (int) (Math.min(w, h) * 0.055);
        int inner0 = top + (int) (h * 0.07);
        fillRectI(im, bar, inner0, w - 2 * bar, h - inner0 - bar, 0x121011);          // dark inside
        plank(im, 0, inner0 - bar / 2, bar, h - inner0 + bar / 2, r);                   // posts
        plank(im, w - bar, inner0 - bar / 2, bar, h - inner0 + bar / 2, r);
        plank(im, 0, h - bar, w, bar, r);                                               // bottom
        plank(im, 0, inner0 - bar / 2, w, bar, r);                                      // top rail
        fillRectI(im, bar, inner0 + bar / 2, w - 2 * bar, 6, 0x000000);                 // inner shadow
        int sw = (int) (w * 0.4), sh = (int) (h * (awning ? 0.075 : 0.14));
        plank(im, (w - sw) / 2, top, sw, sh, r);                                        // sign board
        text(im, title, w / 2, top + sh / 2, Math.max(4, sh / 11), 0xffe9a8, 0x7a3c10);
        if (awning) {                                                                   // red and white shop awning
            int ay = inner0 + bar / 2, ah = (int) (h * 0.045), stripe = (w - 2 * bar) / 9;
            for (int i = 0; i < 9; i++) {
                int col = i % 2 == 0 ? 0xc62828 : 0xf5e6c4;
                fillRectI(im, bar + i * stripe, ay, stripe, ah, col);
                for (int k = 0; k < stripe / 2; k++) {                                  // scalloped edge
                    int d = (int) Math.sqrt(Math.max(0, (stripe / 2.0) * (stripe / 2.0) - Math.pow(k - stripe / 2.0 + 0.5, 2)));
                    fillRectI(im, bar + i * stripe + k * 2, ay + ah, 2, d / 2, col);
                }
            }
        }
        for (int[] rv : new int[][]{{bar / 2, inner0}, {w - bar / 2, inner0}, {bar / 2, h - bar / 2}, {w - bar / 2, h - bar / 2}})
            rivet(im, rv[0], rv[1], Math.max(4, bar / 5));
        if (awning) {                                                                   // gold coin + close button
            int rr = (int) (bar * 0.8);
            fillRectI(im, (int) (w * 0.05), top, rr * 2, rr * 2, 0x3a2312);
            fillRectI(im, (int) (w * 0.05) + 3, top + 3, rr * 2 - 6, rr * 2 - 6, 0xffc83a);
            plank(im, w - bar - rr * 2, top, rr * 2, rr * 2, r);
        }
        // make the corners outside the frame transparent
        return im;
    }

    /**
     * Fallback background (the game normally uses the picture in assets/ui/bg.jpg).
     * A pasture with a wooden fence round the whole picture, laid out like the real art:
     * the inside of the fence is 3%..97% across and 19.5%..90% down.
     */
    static BufferedImage background() {
        int w = 1672, h = 941, T = 6;
        BufferedImage im = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Random r = new Random(7);
        int horizon = (int) (h * 0.14);
        for (int y = 0; y < horizon; y += T)
            fillRectI(im, 0, y, w, T, mix(c(0x3f8ee8), c(0x9fd2ff), y / (double) horizon) & 0xFFFFFF);
        for (int x = 0; x < w; x += 4 * T) {
            int hh = 24 + (int) (16 * Math.sin(x / 150.0)) + 12;
            fillRectI(im, x, horizon - hh, 4 * T, hh + T, 0x3a7fb0);
        }
        for (int y = horizon; y < h; y += T)
            for (int x = 0; x < w; x += T) {
                int base = ((x / T + y / T) % 2 == 0) ? 0x4fc934 : 0x47bd2e;
                if (r.nextInt(9) == 0) base = 0x62dc42;
                if (r.nextInt(30) == 0) base = 0x2f9a22;
                fillRectI(im, x, y, T, T, base);
            }
        for (int k = 0; k < 260; k++) {                                                  // grass tufts
            int x = 60 + r.nextInt((w - 120) / T) * T, y = (int) (h * 0.2) + r.nextInt((int) (h * 0.68));
            fillRectI(im, x, y, T, 3 * T, 0x2d8c1f); fillRectI(im, x - T, y + T, T, 2 * T, 0x2d8c1f); fillRectI(im, x + T, y + T, T, 2 * T, 0x2d8c1f);
        }
        for (int k = 0; k < 14; k++) {                                                   // little flowers
            int x = 80 + r.nextInt(w - 160), y = (int) (h * 0.22) + r.nextInt((int) (h * 0.62));
            fillRectI(im, x, y, 6, 6, 0xffffff); fillRectI(im, x + 2, y + 2, 2, 2, 0xffd23f);
        }
        for (int[] cl : new int[][]{{200, 30}, {700, 50}, {1180, 24}}) { fillRectI(im, cl[0], cl[1] + 14, 110, 16, 0xffffff); fillRectI(im, cl[0] + 22, cl[1], 64, 18, 0xffffff); }
        Random wr = new Random(21);
        int railTop = (int) (h * 0.13), railH = (int) (h * 0.05), railBot = (int) (h * 0.915), bar = (int) (w * 0.014);
        plank(im, 14, railTop, w - 28, railH, wr);                                       // top rail
        plank(im, 14, railBot, w - 28, railH, wr);                                       // bottom rail
        plank(im, 14, railTop, bar * 2, railBot + railH - railTop, wr);                  // left post line
        plank(im, w - 14 - bar * 2, railTop, bar * 2, railBot + railH - railTop, wr);    // right post line
        for (int x = 70; x < w - 40; x += 104) {                                          // posts
            fillRectI(im, x, railTop - 14, 24, railH + 28, WOOD_HI); fillRectI(im, x, railTop - 14, 3, railH + 28, 0x3a2312);
            fillRectI(im, x + 21, railTop - 14, 3, railH + 28, 0x3a2312); rivet(im, x + 12, railTop + railH / 2, 4);
            fillRectI(im, x, railBot - 14, 24, railH + 28, WOOD_HI); fillRectI(im, x, railBot - 14, 3, railH + 28, 0x3a2312);
            fillRectI(im, x + 21, railBot - 14, 3, railH + 28, 0x3a2312); rivet(im, x + 12, railBot + railH / 2, 4);
        }
        for (int[] t : new int[][]{{0, 20}, {w - 70, 10}}) tree(im, t[0], t[1]);
        for (int[] rk : new int[][]{{(int) (w * 0.84), (int) (h * 0.26)}, {(int) (w * 0.1), (int) (h * 0.84)}}) rock(im, rk[0], rk[1]);
        return im;
    }

    static void tree(BufferedImage im, int x, int y) {
        fillRectI(im, x + 22, y + 60, 16, 50, 0x6a3a14);
        fillRectI(im, x, y + 20, 60, 50, 0x1f7a22);
        fillRectI(im, x + 10, y, 40, 40, 0x2f9a2c);
        fillRectI(im, x + 12, y + 6, 14, 14, 0x55c040);
        fillRectI(im, x + 6, y + 34, 20, 12, 0x3fb23a);
        fillRectI(im, x + 36, y + 44, 20, 14, 0x14601a);
    }

    static void rock(BufferedImage im, int x, int y) {
        fillRectI(im, x, y + 12, 54, 24, 0x7c808a);
        fillRectI(im, x + 8, y, 38, 18, 0x9aa0ab);
        fillRectI(im, x + 12, y + 3, 14, 8, 0xc9ced8);
        fillRectI(im, x + 30, y + 24, 24, 12, 0x5b5f69);
    }

    /** Positions of the 16 mission nodes (fractions) - these match NODES in GameGUI. */
    static final double[][] NODES = {
        {.185, .281}, {.375, .281}, {.590, .279}, {.816, .271}, {.627, .416}, {.412, .429}, {.250, .480},
        {.502, .558}, {.724, .558}, {.809, .641}, {.587, .684}, {.375, .684}, {.200, .791}, {.418, .826},
        {.595, .826}, {.818, .812}};

    static BufferedImage map() {
        int w = 1240, h = 1269;
        BufferedImage im = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Random r = new Random(11);
        int T = 8;
        for (int y = 0; y < h; y += T) for (int x = 0; x < w; x += T) {                  // grass all around
            int base = ((x / T + y / T) % 2 == 0) ? 0x4fc934 : 0x47bd2e;
            if (r.nextInt(8) == 0) base = 0x62dc42;
            fillRectI(im, x, y, T, T, base);
        }
        for (int[] t : new int[][]{{0, 120}, {1160, 80}, {0, 700}, {1170, 640}}) tree(im, t[0], t[1]);
        Random wr = new Random(3);
        int fx = 60, fy = 100, fw = w - 120, fh = h - 180, bar = 60;
        fillRectI(im, fx, fy, fw, fh, 0x121011);                                          // dark playing field
        plank(im, fx, fy, bar, fh, wr); plank(im, fx + fw - bar, fy, bar, fh, wr);
        plank(im, fx, fy + fh - bar, fw, bar, wr); plank(im, fx, fy, fw, bar, wr);
        plank(im, w / 2 - 250, 30, 500, 130, wr);                                         // top sign (blank)
        for (int[] rv : new int[][]{{fx + bar / 2, fy + bar / 2}, {fx + fw - bar / 2, fy + bar / 2},
                                    {fx + bar / 2, fy + fh - bar / 2}, {fx + fw - bar / 2, fy + fh - bar / 2}}) rivet(im, rv[0], rv[1], 13);
        // sandy path joining all nodes in order
        for (int i = 0; i + 1 < NODES.length; i++) {
            int x0 = (int) (NODES[i][0] * w), y0 = (int) (NODES[i][1] * h);
            int x1 = (int) (NODES[i + 1][0] * w), y1 = (int) (NODES[i + 1][1] * h);
            int steps = Math.max(Math.abs(x1 - x0), Math.abs(y1 - y0));
            for (int s = 0; s <= steps; s++) {
                int x = x0 + (x1 - x0) * s / Math.max(1, steps), y = y0 + (y1 - y0) * s / Math.max(1, steps);
                fillRectI(im, x - 21, y - 21, 42, 42, 0xa3744b);                         // edge
            }
        }
        for (int i = 0; i + 1 < NODES.length; i++) {
            int x0 = (int) (NODES[i][0] * w), y0 = (int) (NODES[i][1] * h);
            int x1 = (int) (NODES[i + 1][0] * w), y1 = (int) (NODES[i + 1][1] * h);
            int steps = Math.max(Math.abs(x1 - x0), Math.abs(y1 - y0));
            for (int s = 0; s <= steps; s++) {
                int x = x0 + (x1 - x0) * s / Math.max(1, steps), y = y0 + (y1 - y0) * s / Math.max(1, steps);
                fillRectI(im, x - 16, y - 16, 32, 32, 0xe0b98a);                         // sand
                if (r.nextInt(5) == 0) fillRectI(im, x - 12 + r.nextInt(20), y - 12 + r.nextInt(20), 4, 4, 0xc59a68);
            }
        }
        for (int i = 0; i < NODES.length; i++) {                                         // empty sockets for the nodes
            int cx = (int) (NODES[i][0] * w), cy = (int) (NODES[i][1] * h), rr = 40;
            fillRectI(im, cx - rr, cy - rr, 2 * rr, 2 * rr, 0x3a2312);
            fillRectI(im, cx - rr + 6, cy - rr + 6, 2 * rr - 12, 2 * rr - 12, i == 0 ? 0xffc83a : 0x8a5420);
            fillRectI(im, cx - rr + 14, cy - rr + 14, 2 * rr - 28, 2 * rr - 28, i == 0 ? 0x3fcf3f : 0x2a2a30);
        }
        return im;
    }

    // ---------------------------------------------------------------- saving

    static void save(BufferedImage im, File dir, String name) throws IOException {
        File f = new File(dir, name);
        f.getParentFile().mkdirs();
        String fmt = name.endsWith(".jpg") ? "jpg" : "png";
        BufferedImage out = im;
        if (fmt.equals("jpg") && im.getType() != BufferedImage.TYPE_INT_RGB) {
            out = new BufferedImage(im.getWidth(), im.getHeight(), BufferedImage.TYPE_INT_RGB);
            Graphics2D g = out.createGraphics();
            g.drawImage(im, 0, 0, null);
            g.dispose();
        }
        ImageIO.write(out, fmt, f);
        System.out.println("  made assets/" + name + "  (" + im.getWidth() + "x" + im.getHeight() + ")");
    }

    public static void main(String[] args) throws IOException {
        File dir = data.AppPaths.assets();
        System.out.println("Drawing the Nest & Quest pictures into " + dir.getAbsolutePath());
        save(slime().scaled(SCALE), dir, "slime.png");
        save(dog().scaled(SCALE), dir, "dog.png");
        save(spider().scaled(SCALE), dir, "spider.png");
        save(wolf().scaled(SCALE), dir, "wolf.png");
        save(unicorn().scaled(SCALE), dir, "unicorn.png");
        save(cerberus().scaled(SCALE), dir, "cerberus.png");
        save(phoenix().scaled(SCALE), dir, "phoenix.png");
        save(pegasus().scaled(SCALE), dir, "pegasus.png");
        save(slimeEgg().scaled(SCALE), dir, "slime_egg.png");
        save(dogEgg().scaled(SCALE), dir, "dog_egg.png");
        save(spiderEgg().scaled(SCALE), dir, "spider_egg.png");
        save(wolfEgg().scaled(SCALE), dir, "wolf_egg.png");
        save(unicornEgg().scaled(SCALE), dir, "unicorn_egg.png");
        save(cerberusEgg().scaled(SCALE), dir, "cerberus_egg.png");
        save(phoenixEgg().scaled(SCALE), dir, "phoenix_egg.png");
        save(pegasusEgg().scaled(SCALE), dir, "pegasus_egg.png");
        if (new File(dir, "ui/bg.jpg").exists()) System.out.println("  kept assets/ui/bg.jpg  (your own background picture)");
        else save(background(), dir, "ui/bg.jpg");
        save(map(), dir, "ui/map.jpg");
        save(panel(1235, 655, "TASKS", false, 5), dir, "ui/tasks.png");
        save(panel(1003, 1463, "SHOP", true, 9), dir, "ui/shop.png");
        System.out.println("Done! Now run the game:  java -cp out Main");
    }
}
