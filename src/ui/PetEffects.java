package ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.geom.Arc2D;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Random;

/**
 * Short pixel-art effects that pets play for a moment: the Phoenix breathes fire, the Unicorn
 * throws rainbow sparkles, the Spider shoots webs, and so on. Everything is drawn from chunky squares.
 *
 * Positions are written for a pet that faces right, in "sprite units" (0..1 across the picture);
 * when the pet is mirrored, the effect is mirrored with it.
 */
final class PetEffects {
    private PetEffects() { }

    private static final int FIRE = 0, HEART = 1, STAR = 2, FEATHER = 3, TEXT = 4, RING = 5, WEB = 6, DROP = 7,
            BANANA = 8, STREAK = 9, SLASH = 10;

    private static final Color[] RAINBOW = {
        new Color(255, 90, 90), new Color(255, 160, 60), new Color(255, 230, 80), new Color(110, 220, 100),
        new Color(90, 190, 255), new Color(170, 120, 255), new Color(255, 130, 220)};

    static Fx start(String species, Random rnd) { return new Fx(species, rnd); }

    private static final class Particle {
        int kind, pal;                  // pal = which fire colours to use
        double x, y, vx, vy, gy, age, life, size, angle;
        Color color = Color.WHITE;
        String text = "";
    }

    /** One running effect. Call update() every frame and paint() after the pet is drawn. */
    static final class Fx {
        private final String species;
        private final Random rnd;
        private final ArrayList<Particle> ps = new ArrayList<Particle>();
        private final double dur;
        private final double side;           // for pets that face the front: which way the flames go
        private double t, acc, acc2;
        private int stage;

        Fx(String species, Random rnd) {
            this.species = species;
            this.rnd = rnd;
            this.side = species.equals("Phoenix") ? 1 : (rnd.nextBoolean() ? 1 : -1);   // Phoenix breathes forward
            switch (species) {
                case "Phoenix": dur = 1.3; break;
                case "Cerberus": dur = 1.4; break;
                case "Dog": dur = 1.5; break;
                case "Wolf": dur = 1.7; break;
                case "Spider": dur = 1.4; break;
                case "Slime": dur = 1.2; break;
                case "Unicorn": dur = 1.5; break;
                case "Monkey": dur = 1.5; break;
                case "T-Rex": dur = 1.5; break;
                case "Philippine Eagle": dur = 1.4; break;
                case "Tiger": dur = 1.3; break;
                case "Griffin": dur = 1.5; break;
                case "Qilin": dur = 1.8; break;
                case "Kitsune": dur = 1.7; break;
                case "Dragon": dur = 1.5; break;
                default: dur = 1.6; break;      // Pegasus
            }
        }

        boolean done() { return t >= dur && ps.isEmpty(); }

        /** How far the pet itself jumps during the effect, in pet-heights. */
        double lift() {
            if (species.equals("Slime") && t < 0.6) return 0.22 * Math.sin(Math.PI * t / 0.6);
            if (species.equals("Dog") && t < 0.9) return 0.09 * Math.abs(Math.sin(t * Math.PI / 0.45));
            if (species.equals("Monkey") && t < 0.9) return 0.11 * Math.abs(Math.sin(t * Math.PI / 0.45));
            if (species.equals("T-Rex") && t < 0.6) return 0.05 * Math.abs(Math.sin(t * Math.PI / 0.3));
            return 0;
        }

        private Particle add(int kind, double x, double y, double vx, double vy, double gy,
                             double life, double size, Color c) {
            Particle p = new Particle();
            p.kind = kind; p.x = x; p.y = y; p.vx = vx; p.vy = vy; p.gy = gy;
            p.life = life; p.size = size; p.color = c;
            ps.add(p);
            return p;
        }

        private void fire(double x, double y, double vx, double vy, double gy, double life, double size) {
            add(FIRE, x, y, vx, vy, gy, life, size, Color.WHITE);
        }

        private void fire(double x, double y, double vx, double vy, double gy, double life, double size, int pal) {
            add(FIRE, x, y, vx, vy, gy, life, size, Color.WHITE).pal = pal;
        }

        void update(double dt) {
            double before = t;
            t += dt;
            spawn(before, dt);
            for (Iterator<Particle> it = ps.iterator(); it.hasNext();) {
                Particle p = it.next();
                p.age += dt;
                if (p.age >= p.life) { it.remove(); continue; }
                if (p.kind == FEATHER) p.vx += Math.sin(p.age * 7 + p.angle) * 0.7 * dt;
                p.x += p.vx * dt;
                p.y += p.vy * dt;
                p.vy += p.gy * dt;
            }
        }

        private boolean crossed(double before, double at) { return before < at && t >= at; }

        private void spawn(double before, double dt) {
            switch (species) {
                case "Phoenix":
                    if (t < 1.0) {
                        acc += 130 * dt;
                        while (acc >= 1) {
                            acc--;
                            fire(0.68 + (rnd.nextDouble() - 0.5) * 0.04, 0.31, side * (0.8 + rnd.nextDouble() * 0.9),
                                    -0.12 + (rnd.nextDouble() - 0.5) * 0.45, -0.3, 0.35 + rnd.nextDouble() * 0.3,
                                    2 + rnd.nextDouble() * 2.5);
                        }
                    }
                    break;
                case "Cerberus": {
                    double[] hx = {0.12, 0.48, 0.73}, hy = {0.40, 0.30, 0.42};
                    if (t < 1.0) {
                        acc += 150 * dt;
                        while (acc >= 1) {
                            acc--;
                            int h = rnd.nextInt(3);
                            fire(hx[h] + (rnd.nextDouble() - 0.5) * 0.07, hy[h], (rnd.nextDouble() - 0.5) * 0.25,
                                    -(0.7 + rnd.nextDouble() * 0.5), -0.2, 0.35 + rnd.nextDouble() * 0.25,
                                    2 + rnd.nextDouble() * 2);
                        }
                    }
                    break;
                }
                case "Dog":
                    if (before == 0) {
                        Particle p = add(TEXT, 0.86, 0.06, 0, -0.3, 0, 1.1, 1, Color.WHITE);
                        p.text = "Woof!";
                    }
                    if (t < 0.8) {
                        acc += 6 * dt;
                        while (acc >= 1) {
                            acc--;
                            add(HEART, 0.4 + rnd.nextDouble() * 0.35, 0.12, (rnd.nextDouble() - 0.5) * 0.1,
                                    -(0.3 + rnd.nextDouble() * 0.2), 0, 0.9 + rnd.nextDouble() * 0.3, 1.5,
                                    new Color(255, 105, 150));
                        }
                    }
                    break;
                case "Wolf":
                    if (crossed(before, 0.15)) {
                        Particle p = add(TEXT, 0.8, 0.1, 0, -0.12, 0, 1.3, 1, Color.WHITE);
                        p.text = "Awoo!";
                    }
                    for (double at : new double[] {0.1, 0.5, 0.9}) {
                        if (crossed(before, at)) add(RING, 0.96, 0.37, 0, 0, 0, 0.8, 1, new Color(210, 235, 255));
                    }
                    break;
                case "Spider":
                    if (before == 0) {
                        for (double a : new double[] {-0.7, 0.0, 0.7}) {
                            Particle p = add(WEB, 0.5, 0.62, 0, 0, 0, 1.1, 0.75, Color.WHITE);
                            p.angle = a;
                        }
                    }
                    break;
                case "Slime":
                    if (before == 0) splash(0.5, 0.4, 6, 0.8);
                    if (crossed(before, 0.6)) splash(0.5, 0.96, 14, 1.2);
                    break;
                case "Unicorn":
                    if (t < 0.9) {
                        acc += 55 * dt;
                        while (acc >= 1) {
                            acc--;
                            double a = rnd.nextDouble() * Math.PI * 2, sp = 0.25 + rnd.nextDouble() * 0.45;
                            add(STAR, 0.9, 0.06, Math.cos(a) * sp, Math.sin(a) * sp, 0.4, 0.6 + rnd.nextDouble() * 0.5,
                                    1 + rnd.nextDouble() * 1.2, RAINBOW[rnd.nextInt(RAINBOW.length)]);
                        }
                    }
                    break;
                case "Monkey":
                    if (before == 0) {
                        Particle p = add(TEXT, 0.5, 0.0, 0, -0.25, 0, 1.2, 1, Color.WHITE);
                        p.text = "Ooh ooh!";
                    }
                    if (t < 0.7) {
                        acc += 8 * dt;
                        while (acc >= 1) {
                            acc--;
                            add(BANANA, 0.5 + (rnd.nextDouble() - 0.5) * 0.2, 0.3, (rnd.nextDouble() - 0.5) * 1.7,
                                    -(1.4 + rnd.nextDouble() * 0.5), 2.6, 1.15, 2.4, new Color(255, 214, 60));
                        }
                    }
                    break;
                case "T-Rex":
                    if (crossed(before, 0.05)) {
                        Particle p = add(TEXT, 0.82, 0.06, 0, -0.1, 0, 1.2, 1, Color.WHITE);
                        p.text = "ROAR!";
                    }
                    for (double at : new double[] {0.1, 0.35, 0.6}) {
                        if (crossed(before, at)) add(RING, 0.94, 0.34, 0, 0, 0, 0.8, 1, new Color(255, 230, 190));
                    }
                    for (double at : new double[] {0.15, 0.45}) {                // dust from the stomps
                        if (crossed(before, at)) {
                            for (int i = 0; i < 9; i++) {
                                add(DROP, 0.2 + rnd.nextDouble() * 0.6, 0.97, (rnd.nextDouble() - 0.5) * 0.9,
                                        -(0.15 + rnd.nextDouble() * 0.3), 1.0, 0.6, 1.4 + rnd.nextDouble(),
                                        new Color(196, 168, 120));
                            }
                        }
                    }
                    break;
                case "Philippine Eagle":
                    if (before == 0) {
                        Particle p = add(TEXT, 0.82, 0.08, 0, -0.15, 0, 1.2, 1, Color.WHITE);
                        p.text = "Skree!";
                    }
                    if (t < 0.9) {
                        acc += 16 * dt;
                        while (acc >= 1) {
                            acc--;
                            add(STREAK, 0.45 + rnd.nextDouble() * 0.3, 0.2 + rnd.nextDouble() * 0.6, -1.3, 0, 0, 0.5,
                                    0.2 + rnd.nextDouble() * 0.15, new Color(255, 255, 255));
                        }
                        acc2 += 14 * dt;
                        while (acc2 >= 1) {
                            acc2--;
                            Particle f = add(FEATHER, 0.3 + rnd.nextDouble() * 0.2, 0.5 + rnd.nextDouble() * 0.2,
                                    -(0.3 + rnd.nextDouble() * 0.5), (rnd.nextDouble() - 0.5) * 0.3, 0.3,
                                    0.8 + rnd.nextDouble() * 0.4, 1.4,
                                    rnd.nextBoolean() ? new Color(240, 215, 180) : new Color(120, 80, 55));
                            f.angle = rnd.nextDouble() * 6;
                        }
                    }
                    break;
                case "Tiger":
                    if (before == 0) {
                        Particle p = add(TEXT, 0.85, 0.28, 0, -0.1, 0, 1.0, 1, Color.WHITE);
                        p.text = "Grrr!";
                    }
                    for (double at : new double[] {0.0, 0.12, 0.24}) {
                        if (before == 0 && at == 0.0 || (at > 0 && crossed(before, at))) {
                            add(SLASH, 0.78 + at * 0.7, 0.5, 0, 0, 0, 0.55, 1, new Color(255, 150, 40));
                        }
                    }
                    if (t < 0.8) {
                        acc += 16 * dt;
                        while (acc >= 1) {
                            acc--;
                            double a = rnd.nextDouble() * Math.PI * 2, sp = 0.2 + rnd.nextDouble() * 0.4;
                            add(STAR, 0.8, 0.5, Math.cos(a) * sp, Math.sin(a) * sp, 0.3, 0.6, 1.2,
                                    rnd.nextBoolean() ? new Color(255, 215, 90) : new Color(255, 245, 200));
                        }
                    }
                    break;
                case "Griffin":
                    if (before == 0) {
                        Particle p = add(TEXT, 0.8, 0.1, 0, -0.15, 0, 1.2, 1, Color.WHITE);
                        p.text = "Screech!";
                        for (int i = 0; i < 24; i++) {
                            double a = rnd.nextDouble() * Math.PI * 2, sp = 0.3 + rnd.nextDouble() * 0.6;
                            Particle f = add(FEATHER, 0.28, 0.3, Math.cos(a) * sp, Math.sin(a) * sp - 0.1, 0.35,
                                    0.9 + rnd.nextDouble() * 0.5, 1.5,
                                    rnd.nextBoolean() ? new Color(248, 238, 215) : new Color(150, 95, 55));
                            f.angle = rnd.nextDouble() * 6;
                        }
                    }
                    if (t < 0.9) {
                        acc += 18 * dt;
                        while (acc >= 1) {
                            acc--;
                            double a = rnd.nextDouble() * Math.PI * 2, sp = 0.15 + rnd.nextDouble() * 0.35;
                            add(STAR, 0.86, 0.42, Math.cos(a) * sp, Math.sin(a) * sp, 0.2, 0.6, 1.2, new Color(255, 215, 80));
                        }
                    }
                    break;
                case "Qilin":
                    if (t < 1.3) {
                        acc += 26 * dt;
                        while (acc >= 1) {
                            acc--;
                            add(STAR, 0.1 + rnd.nextDouble() * 0.8, 0.35 + rnd.nextDouble() * 0.55, (rnd.nextDouble() - 0.5) * 0.1,
                                    -(0.15 + rnd.nextDouble() * 0.3), 0, 0.9, 1 + rnd.nextDouble() * 1.2,
                                    rnd.nextInt(3) == 0 ? new Color(255, 140, 110) : new Color(255, 220, 100));
                        }
                        acc2 += 28 * dt;
                        while (acc2 >= 1) {
                            acc2--;
                            fire(0.08 + rnd.nextDouble() * 0.3, 0.45 + rnd.nextDouble() * 0.2, (rnd.nextDouble() - 0.5) * 0.2,
                                    -(0.3 + rnd.nextDouble() * 0.5), -0.1, 0.6 + rnd.nextDouble() * 0.4, 1.1 + rnd.nextDouble() * 1.0, 3);
                        }
                    }
                    break;
                case "Kitsune":
                    if (t < 1.2) {
                        acc += 26 * dt;
                        while (acc >= 1) {
                            acc--;
                            fire(0.05 + rnd.nextDouble() * 0.55, 0.3 + rnd.nextDouble() * 0.3, (rnd.nextDouble() - 0.5) * 0.2,
                                    -(0.4 + rnd.nextDouble() * 0.5), -0.15, 0.7 + rnd.nextDouble() * 0.4, 1.6 + rnd.nextDouble() * 1.4, 1);
                        }
                        acc2 += 10 * dt;
                        while (acc2 >= 1) {
                            acc2--;
                            add(STAR, 0.7 + rnd.nextDouble() * 0.25, 0.25 + rnd.nextDouble() * 0.3, (rnd.nextDouble() - 0.5) * 0.2,
                                    -0.15, 0, 0.8, 1.2, new Color(255, 215, 90));
                        }
                    }
                    break;
                case "Dragon":
                    if (t < 1.1) {
                        acc += 120 * dt;
                        while (acc >= 1) {
                            acc--;
                            fire(0.88 + (rnd.nextDouble() - 0.5) * 0.04, 0.5, 0.9 + rnd.nextDouble() * 1.0,
                                    -0.05 + (rnd.nextDouble() - 0.5) * 0.4, -0.2, 0.4 + rnd.nextDouble() * 0.35,
                                    2 + rnd.nextDouble() * 2.2, 2);
                        }
                    }
                    break;
                case "Pegasus":
                    if (t < 1.1) {
                        acc += 26 * dt;
                        while (acc >= 1) {
                            acc--;
                            double x = 0.08 + rnd.nextDouble() * 0.34, y = 0.28 + rnd.nextDouble() * 0.25;
                            if (rnd.nextInt(4) == 0) {
                                add(STAR, x, y, (rnd.nextDouble() - 0.5) * 0.3, -0.1, 0.1, 0.7, 1.3, new Color(255, 225, 110));
                            } else {
                                Particle p = add(FEATHER, x, y, (rnd.nextDouble() - 0.5) * 0.4 - 0.1,
                                        -0.05 + rnd.nextDouble() * 0.1, 0.22, 0.9 + rnd.nextDouble() * 0.5, 1.4,
                                        rnd.nextBoolean() ? new Color(245, 250, 255) : new Color(165, 210, 255));
                                p.angle = rnd.nextDouble() * 6;
                            }
                        }
                    }
                    break;
            }
        }

        private void splash(double x, double y, int n, double power) {
            Color[] greens = {new Color(110, 224, 90), new Color(182, 255, 138), new Color(70, 180, 70)};
            for (int i = 0; i < n; i++) {
                add(DROP, x + (rnd.nextDouble() - 0.5) * 0.3, y, (rnd.nextDouble() - 0.5) * 1.2 * power,
                        -(0.5 + rnd.nextDouble() * 0.7) * power, 2.4, 0.6, 1.2 + rnd.nextDouble(),
                        greens[rnd.nextInt(greens.length)]);
            }
        }

        // ------------------------------------------------------------ drawing

        private static Color fade(Color c, double alpha) {
            return new Color(c.getRed(), c.getGreen(), c.getBlue(), (int) (255 * Math.max(0, Math.min(1, alpha))));
        }

        private static Color fireColor(double k, int pal) {
            int a = (int) (255 * Math.max(0, 1 - k * k));
            if (pal == 1) {                                   // foxfire: white, pink, red
                if (k < 0.25) return new Color(255, 205, 220, a);
                if (k < 0.5) return new Color(255, 120, 150, a);
                if (k < 0.78) return new Color(230, 50, 70, a);
                return new Color(110, 30, 50, a);
            }
            if (pal == 2) {                                   // dragon fire: orange, red, black smoke
                if (k < 0.25) return new Color(255, 200, 90, a);
                if (k < 0.5) return new Color(240, 90, 30, a);
                if (k < 0.78) return new Color(170, 25, 25, a);
                return new Color(45, 20, 25, a);
            }
            if (pal == 3) {                                   // golden embers
                if (k < 0.3) return new Color(255, 245, 170, a);
                if (k < 0.6) return new Color(255, 205, 80, a);
                if (k < 0.85) return new Color(240, 120, 70, a);
                return new Color(150, 60, 50, a);
            }
            if (k < 0.25) return new Color(255, 245, 140, a);
            if (k < 0.5) return new Color(255, 180, 50, a);
            if (k < 0.78) return new Color(235, 70, 25, a);
            return new Color(80, 40, 35, a);
        }

        private static void cell(Graphics2D g, double x, double y, int c, int block) {
            int px = (int) Math.floor(x / block) * block, py = (int) Math.floor(y / block) * block;
            g.fillRect(px, py, c, c);
        }

        /**
         * Draws the effect. (feetX, feetY) is the bottom centre of the pet picture, box its size in pixels,
         * flip = the pet is drawn mirrored (walking left).
         */
        void paint(Graphics2D g, double feetX, double feetY, int box, boolean flip) {
            int block = Math.max(2, box / 28);
            double dir = flip ? -1 : 1;
            Object oldAa = g.getRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING);
            g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_OFF);
            for (Particle p : ps) {
                double sx = feetX + (p.x - 0.5) * box * dir, sy = feetY - box + p.y * box;
                double k = p.age / p.life;
                switch (p.kind) {
                    case FIRE: {
                        g.setColor(fireColor(k, p.pal));
                        int c = Math.max(2, (int) (block * p.size * (1 - 0.5 * k)));
                        cell(g, sx, sy, c, block);
                        break;
                    }
                    case DROP: {
                        g.setColor(fade(p.color, 1 - k * k));
                        cell(g, sx, sy, Math.max(2, (int) (block * p.size)), block);
                        break;
                    }
                    case HEART: {
                        String[] rows = {".X.X.", "XXXXX", ".XXX.", "..X.."};
                        int c = Math.max(2, (int) (block * p.size * 0.8));
                        g.setColor(fade(p.color, k < 0.7 ? 1 : (1 - k) / 0.3));
                        for (int r = 0; r < rows.length; r++) {
                            for (int q = 0; q < 5; q++) {
                                if (rows[r].charAt(q) == 'X') g.fillRect((int) sx + (q - 2) * c, (int) sy + r * c, c, c);
                            }
                        }
                        break;
                    }
                    case STAR: {
                        int c = Math.max(2, (int) (block * p.size * 0.7));
                        g.setColor(fade(p.color, k < 0.6 ? 1 : (1 - k) / 0.4));
                        int x = (int) sx, y = (int) sy;
                        g.fillRect(x, y, c, c);
                        if (((int) (p.age * 14)) % 2 == 0) {
                            g.fillRect(x - c, y, c, c);
                            g.fillRect(x + c, y, c, c);
                            g.fillRect(x, y - c, c, c);
                            g.fillRect(x, y + c, c, c);
                        }
                        break;
                    }
                    case FEATHER: {
                        int c = Math.max(2, (int) (block * p.size * 0.6));
                        g.setColor(fade(p.color, k < 0.7 ? 1 : (1 - k) / 0.3));
                        int x = (int) sx, y = (int) sy;
                        g.fillRect(x, y, c, c);
                        g.fillRect(x + c, y - c, c, c);
                        g.fillRect(x + 2 * c, y - 2 * c, c, c);
                        g.fillRect(x + c, y, c, c);
                        break;
                    }
                    case TEXT: {
                        g.setFont(new Font(Font.MONOSPACED, Font.BOLD, Math.max(11, box / 6)));
                        FontMetrics fm = g.getFontMetrics();
                        int w = fm.stringWidth(p.text) + 12, h = fm.getHeight() + 2;
                        double a = k < 0.7 ? 1 : (1 - k) / 0.3;
                        g.setColor(new Color(0, 0, 0, (int) (170 * a)));
                        g.fillRoundRect((int) sx - w / 2, (int) sy - h / 2, w, h, 8, 8);
                        g.setColor(fade(new Color(255, 240, 200), a));
                        g.drawString(p.text, (int) sx - w / 2 + 6, (int) sy + fm.getAscent() / 2 - 1);
                        break;
                    }
                    case BANANA: {
                        String[] rows = {".....B", "....XX", "...XXX", "..XXX.", ".XXX..", "XX...."};
                        int c = Math.max(2, (int) (block * p.size * 0.6));
                        double a = k < 0.8 ? 1 : (1 - k) / 0.2;
                        for (int r = 0; r < rows.length; r++) {
                            for (int q = 0; q < 6; q++) {
                                char ch = rows[r].charAt(q);
                                if (ch == '.') continue;
                                g.setColor(fade(ch == 'B' ? new Color(120, 80, 20) : p.color, a));
                                g.fillRect((int) sx + (q - 3) * c, (int) sy + (r - 3) * c, c, c);
                            }
                        }
                        break;
                    }
                    case STREAK: {
                        double len = p.size * box;
                        g.setColor(fade(p.color, (k < 0.6 ? 0.9 : (1 - k) / 0.4 * 0.9)));
                        g.setStroke(new BasicStroke(Math.max(2, block * 0.6f)));
                        g.drawLine((int) sx, (int) sy, (int) (sx + dir * len), (int) sy);   // trails behind (to the right when moving left)
                        break;
                    }
                    case SLASH: {
                        double grow = Math.min(1, p.age / 0.12), len = 0.3 * box * grow;
                        double a = k < 0.45 ? 1 : (1 - k) / 0.55;
                        int x1 = (int) (sx - 0.3 * len * dir), y1 = (int) (sy - 0.5 * len);
                        int x2 = (int) (sx + 0.3 * len * dir), y2 = (int) (sy + 0.5 * len);
                        g.setStroke(new BasicStroke(Math.max(4, block * 1.4f)));
                        g.setColor(fade(p.color, a));
                        g.drawLine(x1, y1, x2, y2);
                        g.setStroke(new BasicStroke(Math.max(2, block * 0.6f)));
                        g.setColor(fade(new Color(255, 250, 235), a));
                        g.drawLine(x1, y1, x2, y2);
                        break;
                    }
                    case RING: {
                        double r = (0.05 + 0.4 * k) * box;
                        g.setColor(fade(p.color, 1 - k));
                        g.setStroke(new BasicStroke(Math.max(2, block * 0.8f)));
                        double start = flip ? 105 : 5;
                        g.draw(new Arc2D.Double(sx - r, sy - r, 2 * r, 2 * r, start, 70, Arc2D.OPEN));
                        break;
                    }
                    case WEB: {
                        double grow = Math.min(1, p.age / 0.25), len = p.size * box * grow;
                        double dx = Math.cos(p.angle) * dir, dy = Math.sin(p.angle);
                        double a = k < 0.65 ? 1 : (1 - k) / 0.35;
                        g.setColor(fade(new Color(245, 245, 245), a));
                        g.setStroke(new BasicStroke(Math.max(2, block * 0.6f)));
                        g.drawLine((int) sx, (int) sy, (int) (sx + dx * len), (int) (sy + dy * len));
                        for (double at : new double[] {0.55, 0.85}) {
                            if (grow < at) continue;
                            double cx = sx + dx * len * at, cy = sy + dy * len * at, tick = box * 0.07;
                            g.drawLine((int) (cx - dy * tick), (int) (cy + dx * tick), (int) (cx + dy * tick), (int) (cy - dx * tick));
                        }
                        break;
                    }
                    default: break;
                }
            }
            g.setStroke(new BasicStroke(1f));
            if (oldAa != null) g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, oldAa);
        }
    }
}
