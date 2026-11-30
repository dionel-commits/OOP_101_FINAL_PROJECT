package ui;

import model.*;

import java.awt.*;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.Random;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/**
 * The egg roller shown when a task is claimed. A strip of eggs slides past the arrow in the middle,
 * slows down and stops on the prize (like the fruit roll in Blox Fruits).
 */
final class EggRoll extends JPanel {
    private static final int CARD_W = 128, CARD_H = 158, GAP = 12, PITCH = CARD_W + GAP, TOTAL = 70, WIN = 58;
    private static final double DURATION = 5.8;

    private static final class Card {
        final String species;
        final Rarity rarity;
        Card(String species, Rarity rarity) { this.species = species; this.rarity = rarity; }
        String file() { return Pet.fileKey(species) + "_egg.png"; }
    }

    private final ArrayList<Card> cards = new ArrayList<Card>();
    private final Random rnd = new Random();
    private final Reward prize;
    private final double jitter;               // where inside the winning card the arrow stops
    private final Strip strip = new Strip();
    private final JLabel result = GameGUI.label(" ", GameGUI.BIG.deriveFont(22f), GameGUI.GOLD);
    private final JLabel sub = GameGUI.label(" ", GameGUI.BASE, GameGUI.MUTED);
    private final JButton skip, collect;
    private javax.swing.Timer timer;
    private double elapsed, kick;
    private int lastIndex = -1;
    private boolean finished;
    private long last = System.nanoTime();
    private final ArrayList<double[]> sparks = new ArrayList<double[]>();   // x, y, vx, vy, age

    static void show(Window owner, Reward egg, String heading) {
        JDialog d = new JDialog(owner, Dialog.ModalityType.APPLICATION_MODAL);
        d.setUndecorated(true);
        GameGUI.Wood frame = new GameGUI.Wood(new BorderLayout(), GameGUI.PANEL);
        frame.setBorder(new EmptyBorder(20, 20, 16, 20));
        frame.add(new EggRoll(egg, heading, d::dispose));
        d.setContentPane(frame);
        d.setSize(Math.max(640, Math.min(1000, owner.getWidth() - 60)), 470);
        d.setLocationRelativeTo(owner);
        d.setVisible(true);
    }

    private EggRoll(Reward prize, String heading, Runnable close) {
        super(new BorderLayout(0, 10));
        setOpaque(false);
        this.prize = prize;
        for (int i = 0; i < TOTAL; i++) {
            if (i == WIN) {
                cards.add(new Card(prize.getSpecies(), prize.getRarity()));
            } else {
                Rarity r = Reward.determineRarity(35);
                String[] pool = Reward.speciesOf(r);
                cards.add(new Card(pool[rnd.nextInt(pool.length)], r));
            }
        }
        jitter = (rnd.nextDouble() - 0.5) * CARD_W * 0.6;

        JLabel title = GameGUI.label(heading, GameGUI.BIG, GameGUI.TEXT);
        title.setHorizontalAlignment(SwingConstants.CENTER);
        add(title, BorderLayout.NORTH);
        add(strip, BorderLayout.CENTER);

        skip = GameGUI.button("Skip", GameGUI.PANEL2, e -> elapsed = DURATION);
        collect = GameGUI.button("Collect", GameGUI.ACCENT, e -> { timer.stop(); close.run(); });
        collect.setEnabled(false);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 0));
        buttons.setOpaque(false);
        buttons.add(skip);
        buttons.add(collect);
        result.setHorizontalAlignment(SwingConstants.CENTER);
        sub.setHorizontalAlignment(SwingConstants.CENTER);
        JPanel south = new JPanel(new GridLayout(0, 1, 0, 6));
        south.setOpaque(false);
        south.add(result);
        south.add(sub);
        south.add(buttons);
        add(south, BorderLayout.SOUTH);

        timer = new javax.swing.Timer(16, e -> tick());
        timer.start();
    }

    @Override public void removeNotify() {
        timer.stop();
        super.removeNotify();
    }

    private void tick() {
        long now = System.nanoTime();
        double dt = Math.min(0.05, (now - last) / 1e9);
        last = now;
        if (!finished) {
            elapsed += dt;
            if (elapsed >= DURATION) finish();
        }
        kick = Math.max(0, kick - dt * 6);
        for (java.util.Iterator<double[]> it = sparks.iterator(); it.hasNext();) {
            double[] s = it.next();
            s[4] += dt;
            s[0] += s[2] * dt;
            s[1] += s[3] * dt;
            s[3] += 320 * dt;
            if (s[4] > 1.3) it.remove();
        }
        strip.repaint();
    }

    private void finish() {
        finished = true;
        elapsed = DURATION;
        skip.setEnabled(false);
        collect.setEnabled(true);
        Color c = GameGUI.rc(prize.getRarity());
        result.setForeground(c);
        result.setText(prize.getRarity().getLabel().toUpperCase() + " " + prize.getSpecies() + " Egg!");
        sub.setText("Added to your eggs. Hatch it from the Hatch eggs screen.");
        int w = Math.max(1, strip.getWidth()), h = strip.getHeight();
        for (int i = 0; i < 46; i++) {
            double a = rnd.nextDouble() * Math.PI * 2, sp = 90 + rnd.nextDouble() * 300;
            sparks.add(new double[] {w / 2.0, h / 2.0, Math.cos(a) * sp, Math.sin(a) * sp - 80, 0});
        }
    }

    private final class Strip extends JPanel {
        Strip() {
            setOpaque(false);
            setPreferredSize(new Dimension(600, CARD_H + 50));
        }

        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight(), cx = w / 2;
            g.setColor(new Color(0x0f151d));
            g.fillRect(0, 0, w, h);

            double p = Math.min(1, elapsed / DURATION);
            double ease = 1 - Math.pow(1 - p, 4);
            double target = WIN * PITCH + CARD_W / 2.0 + jitter - cx;
            double off = target * ease;
            int under = (int) Math.floor((off + cx) / PITCH);
            if (under != lastIndex) {
                lastIndex = under;
                if (!finished) kick = 1;
            }

            int top = (h - CARD_H) / 2;
            int first = Math.max(0, (int) (off / PITCH) - 1), lastCard = Math.min(TOTAL - 1, (int) ((off + w) / PITCH) + 1);
            for (int i = first; i <= lastCard; i++) {
                int x = (int) Math.round(i * PITCH - off);
                boolean hot = cx >= x && cx <= x + CARD_W;
                drawCard(g, cards.get(i), x, top, hot, finished && i == WIN);
            }

            // soft edges
            g.setPaint(new GradientPaint(0, 0, new Color(0x0f151d), 90, 0, new Color(15, 21, 29, 0)));
            g.fillRect(0, 0, 90, h);
            g.setPaint(new GradientPaint(w - 90, 0, new Color(15, 21, 29, 0), w, 0, new Color(0x0f151d)));
            g.fillRect(w - 90, 0, 90, h);

            // the arrow in the middle
            int dip = (int) (kick * 6);
            g.setColor(new Color(255, 210, 74, 210));
            g.fillRect(cx - 1, 8, 3, h - 16);
            g.setColor(new Color(0x3a2312));
            Polygon up = new Polygon(new int[] {cx - 15, cx + 15, cx}, new int[] {0, 0, 22 + dip}, 3);
            Polygon down = new Polygon(new int[] {cx - 15, cx + 15, cx}, new int[] {h, h, h - 22 - dip}, 3);
            g.fillPolygon(up);
            g.fillPolygon(down);
            g.setColor(GameGUI.GOLD);
            g.fillPolygon(new Polygon(new int[] {cx - 11, cx + 11, cx}, new int[] {0, 0, 17 + dip}, 3));
            g.fillPolygon(new Polygon(new int[] {cx - 11, cx + 11, cx}, new int[] {h, h, h - 17 - dip}, 3));

            // win sparks
            Color rc = GameGUI.rc(prize.getRarity());
            for (double[] s : sparks) {
                double a = 1 - s[4] / 1.3;
                g.setColor(new Color(rc.getRed(), rc.getGreen(), rc.getBlue(), (int) (255 * Math.max(0, a))));
                g.fillRect((int) s[0], (int) s[1], 6, 6);
            }
            g.dispose();
        }

        private void drawCard(Graphics2D g, Card c, int x, int y, boolean hot, boolean winner) {
            Color rc = GameGUI.rc(c.rarity);
            double pulse = winner ? 1 + 0.04 * Math.sin(elapsed * 9 + System.nanoTime() / 1.5e8) : 1;
            java.awt.geom.AffineTransform old = g.getTransform();
            if (hot) {
                g.translate(x + CARD_W / 2.0, y + CARD_H / 2.0);
                g.scale(1.07 * pulse, 1.07 * pulse);
                g.translate(-(x + CARD_W / 2.0), -(y + CARD_H / 2.0));
            }
            g.setColor(new Color(0x1c2733));
            g.fillRoundRect(x, y, CARD_W, CARD_H, 14, 14);
            g.setPaint(new GradientPaint(0, y + 40, new Color(rc.getRed(), rc.getGreen(), rc.getBlue(), 0),
                    0, y + CARD_H, new Color(rc.getRed(), rc.getGreen(), rc.getBlue(), 120)));
            g.fillRoundRect(x, y, CARD_W, CARD_H, 14, 14);
            g.setColor(rc);
            g.setStroke(new BasicStroke(hot ? 4f : 2f));
            g.drawRoundRect(x, y, CARD_W, CARD_H, 14, 14);
            ImageIcon ic = Art.icon(c.file(), 96, false);
            if (ic != null) ic.paintIcon(this, g, x + (CARD_W - ic.getIconWidth()) / 2, y + 12);
            g.setFont(GameGUI.BOLD.deriveFont(12f));
            FontMetrics fm = g.getFontMetrics();
            String sp = c.species;
            g.setColor(GameGUI.TEXT);
            g.drawString(sp, x + (CARD_W - fm.stringWidth(sp)) / 2, y + CARD_H - 30);
            String rl = c.rarity.getLabel();
            g.setColor(rc);
            g.drawString(rl, x + (CARD_W - fm.stringWidth(rl)) / 2, y + CARD_H - 12);
            g.setTransform(old);
        }
    }
}
