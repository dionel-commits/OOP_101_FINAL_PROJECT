package ui;

import model.*;
import exceptions.*;
import data.*;

import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

/** Windowed interface for Nest & Quest. Uses the same game classes as the console version. */
public class GameGUI extends JFrame {
    static final Color BG = new Color(0x4f9d3e), PANEL = new Color(0x17202c), PANEL2 = new Color(0x8a5a2b),
            ACCENT = new Color(0xc08a3e), TEXT = new Color(0xf6ead0), MUTED = new Color(0xb9a98a),
            GOOD = new Color(0x6fcf5a), BAD = new Color(0xf0675a), GOLD = new Color(0xffd24a);
    static final Font BASE = new Font(Font.MONOSPACED, Font.PLAIN, 14), BOLD = BASE.deriveFont(Font.BOLD),
            BIG = BASE.deriveFont(Font.BOLD, 26f), MONO = new Font(Font.MONOSPACED, Font.BOLD, 16);

    private final ArrayList<Mission> missions = QuestionBank.createMissions();
    private final ArrayList<Task> tasks = TaskBank.createTasks();
    private final Map<String, ImageIcon> icons = new HashMap<String, ImageIcon>();
    private final JPanel body = new JPanel(new BorderLayout());
    private final JPanel status = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 8));
    private Player player;

    public static void launch() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) { /* default look is fine */ }
        new GameGUI().setVisible(true);
    }

    /** The window background in use. Each map has its own (see MAPS); everything else uses the pasture. */
    static final String DEFAULT_BG = "ui/bg.jpg";
    private String bgFile = DEFAULT_BG;
    private String nextBg = DEFAULT_BG;     // set by a screen just before it calls show(); show() then resets it

    private GameGUI() {
        super("Nest & Quest");
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) { quit(); }
        });
        setContentPane(new Grass());
        setLayout(new BorderLayout());
        status.setBackground(new Color(0x2c1a0c));
        body.setOpaque(false);
        add(status, BorderLayout.NORTH);
        add(body, BorderLayout.CENTER);
        setSize(1280, 720);
        setMinimumSize(new Dimension(960, 600));
        setLocationRelativeTo(null);
        login();
    }

    /** The inside of the fence in ui/bg.jpg, as fractions of the picture: left, top, right, bottom. */
    static final double[] FENCE = {0.032, 0.195, 0.968, 0.90};

    /** Where the inside of the fence lands on screen, in the coordinates of the window background. */
    private java.awt.geom.Rectangle2D.Double fenceRect(Container grass) {
        if (!DEFAULT_BG.equals(bgFile)) return null;          // only the pasture has a fence
        BufferedImage bg = raw(DEFAULT_BG);
        if (bg == null || grass.getWidth() <= 0 || grass.getHeight() <= 0) return null;
        double k = Math.max((double) grass.getWidth() / bg.getWidth(), (double) grass.getHeight() / bg.getHeight());
        double dw = bg.getWidth() * k, dh = bg.getHeight() * k;
        double ox = (grass.getWidth() - dw) / 2, oy = (grass.getHeight() - dh) / 2;
        return new java.awt.geom.Rectangle2D.Double(ox + FENCE[0] * dw, oy + FENCE[1] * dh,
                (FENCE[2] - FENCE[0]) * dw, (FENCE[3] - FENCE[1]) * dh);
    }

    /** A dark, see-through card: text stays readable while the map background shows through. */
    static class Glass extends JPanel {
        private final int alpha;
        Glass(LayoutManager lm, int alpha) {
            super(lm);
            this.alpha = alpha;
            setOpaque(false);
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(PANEL.getRed(), PANEL.getGreen(), PANEL.getBlue(), alpha));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
            g2.setColor(new Color(0x5a3a1c));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
            g2.dispose();
        }
    }

    /** A panel that is never wider than maxW: the extra width is left empty so the background shows at the sides. */
    static class Capped extends JPanel {
        private final int maxW;
        Capped(LayoutManager lm, int maxW) {
            super(lm);
            this.maxW = maxW;
            setOpaque(false);
        }
        @Override public Insets getInsets() {
            int extra = Math.max(0, (getWidth() - maxW) / 2);
            return new Insets(0, extra, 0, extra);
        }
    }

    /** A screen layout whose side and bottom margins keep its content inside the fence of the background. */
    class Fenced extends JPanel {
        private final int top, side, bottom;
        Fenced(LayoutManager lm, int top, int side, int bottom) {
            super(lm);
            this.top = top;
            this.side = side;
            this.bottom = bottom;
            setOpaque(false);
        }
        @Override public Insets getInsets() {
            Container cp = SwingUtilities.getAncestorOfClass(Grass.class, this);
            java.awt.geom.Rectangle2D.Double f = cp == null ? null : fenceRect(cp);
            if (f == null || getWidth() <= 0) return new Insets(top, side, bottom, side);
            Point o = SwingUtilities.convertPoint(this, 0, 0, cp);
            int l = (int) Math.max(side, f.getX() - o.x + 12);
            int r = (int) Math.max(side, o.x + getWidth() - f.getMaxX() + 12);
            int b = (int) Math.max(bottom, o.y + getHeight() - f.getMaxY() + 12);
            return new Insets(top, l, b, r);
        }
    }

    // ------------------------------------------------------------------ helpers

    static Color rc(Rarity r) {
        switch (r) {
            case COMMON: return new Color(0x9aa5b1);
            case UNCOMMON: return new Color(0x5fd068);
            case RARE: return new Color(0x4da3ff);
            case LEGENDARY: return GOLD;
            case MYTHICAL: return new Color(0xff5c8a);
            default: return new Color(0xc4a1ff);
        }
    }

    static JLabel label(String t, Font f, Color c) {
        JLabel l = new JLabel(t);
        l.setFont(f);
        l.setForeground(c);
        return l;
    }

    static JButton button(String t, Color bg, ActionListener a) {
        JButton b = new WoodButton(t, bg);
        b.setFont(BOLD);
        b.setForeground(TEXT);
        b.setBorder(new EmptyBorder(10, 18, 14, 18));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addActionListener(a);
        return b;
    }

    static JPanel plain(LayoutManager lm) {
        JPanel p = new JPanel(lm);
        p.setOpaque(false);
        return p;
    }

    static JPanel card(LayoutManager lm) {
        Wood p = new Wood(lm, PANEL);
        p.setBorder(new EmptyBorder(14, 16, 14, 16));
        return p;
    }

    static JTextArea note(String text, Font f, Color c) {
        JTextArea t = new JTextArea(text);
        t.setFont(f);
        t.setForeground(c);
        t.setOpaque(false);
        t.setEditable(false);
        t.setFocusable(false);
        t.setLineWrap(true);
        t.setWrapStyleWord(true);
        return t;
    }

    static JProgressBar bar(int value, int max, Color c) {
        JProgressBar b = new JProgressBar(0, Math.max(1, max));
        b.setValue(value);
        b.setForeground(c);
        b.setBackground(BG);
        b.setBorderPainted(false);
        return b;
    }

    /** Vertical stack of centered components. */
    static JPanel column(JComponent... items) {
        JPanel col = plain(null);
        col.setLayout(new BoxLayout(col, BoxLayout.Y_AXIS));
        for (JComponent c : items) {
            c.setAlignmentX(Component.CENTER_ALIGNMENT);
            col.add(c);
            col.add(Box.createVerticalStrut(10));
        }
        return col;
    }

    static JPanel centered(JComponent c) {
        JPanel p = plain(new GridBagLayout());
        Wood w = new Wood(new BorderLayout(), PANEL);
        w.setBorder(new EmptyBorder(22, 30, 22, 30));
        w.add(c);
        p.add(w);
        return p;
    }

    static void click(JComponent c, Runnable r) {
        c.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        c.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { r.run(); }
        });
    }

    static JScrollPane scroll(JComponent c) {
        JPanel wrap = plain(new BorderLayout());
        wrap.add(c, BorderLayout.NORTH);
        JScrollPane s = new JScrollPane(wrap);
        s.setBorder(null);
        s.setOpaque(false);
        s.getViewport().setOpaque(false);
        s.getVerticalScrollBar().setUnitIncrement(16);
        return s;
    }

    private ImageIcon icon(String file, int box) {
        String key = file + box;
        if (icons.containsKey(key)) return icons.get(key);
        ImageIcon result = null;
        try {
            BufferedImage src = ImageIO.read(new File(data.AppPaths.assets(), file));
            if (src != null) {
                double s = Math.min((double) box / src.getWidth(), (double) box / src.getHeight());
                int w = (int) (src.getWidth() * s), h = (int) (src.getHeight() * s);
                BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
                Graphics2D g = out.createGraphics();
                g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                g.drawImage(src, 0, 0, w, h, null);
                g.dispose();
                result = new ImageIcon(out);
            }
        } catch (Exception e) { /* missing art: show text only */ }
        icons.put(key, result);
        return result;
    }

    private JLabel picture(String file, int box) {
        JLabel l = new JLabel(icon(file, box));
        l.setHorizontalAlignment(SwingConstants.CENTER);
        return l;
    }

    private JPanel screen(String title, JComponent content) {
        JPanel p = new Fenced(new BorderLayout(0, 14), 14, 26, 20);
        JPanel top = plain(new BorderLayout());
        Glass titleBox = new Glass(new BorderLayout(), 150);
        titleBox.setBorder(new EmptyBorder(2, 14, 4, 14));
        titleBox.add(label(title, BIG, TEXT), BorderLayout.CENTER);
        JPanel titleWrap = plain(new FlowLayout(FlowLayout.LEFT, 0, 0));
        titleWrap.add(titleBox);
        top.add(titleWrap, BorderLayout.WEST);
        if (player != null) top.add(button("Home", PANEL2, e -> hub()), BorderLayout.EAST);
        p.add(top, BorderLayout.NORTH);
        p.add(content, BorderLayout.CENTER);
        return p;
    }

    private void show(JComponent c) {
        bgFile = nextBg == null ? DEFAULT_BG : nextBg;
        nextBg = DEFAULT_BG;
        body.removeAll();
        body.add(c, BorderLayout.CENTER);
        status.removeAll();
        if (player != null) {
            int into = 100 - player.getPointsToNextLevel();
            status.add(label(player.getUsername(), BOLD, GOLD));
            status.add(label("Level " + player.getLevel(), BOLD, TEXT));
            JProgressBar xp = bar(into, 100, ACCENT);
            xp.setPreferredSize(new Dimension(110, 10));
            status.add(xp);
            status.add(label("Score " + player.getScore(), BASE, TEXT));
            status.add(label("Coins " + player.getCoins(), BASE, GOLD));
            status.add(label("Eggs " + player.getEggInventory().size(), BASE, TEXT));
            status.add(label("Pets " + player.getPetCollection().size(), BASE, TEXT));
        }
        status.setVisible(player != null);
        status.revalidate();
        status.repaint();
        body.revalidate();
        body.repaint();
    }

    private void quit() {
        if (player != null) SaveManager.save(player);
        dispose();
        System.exit(0);
    }

    // ------------------------------------------------------------------ login + hub

    private void login() {
        JTextField name = new JTextField(14);
        name.setFont(BIG.deriveFont(20f));
        name.setHorizontalAlignment(JTextField.CENTER);
        name.setMaximumSize(new Dimension(280, 44));
        JLabel err = label(" ", BASE, BAD);
        ActionListener go = e -> {
            String raw = name.getText().trim();
            if (!raw.matches("[A-Za-z0-9_]{1,16}")) {
                err.setText("Use letters, numbers or _ (1-16 characters).");
                return;
            }
            Player loaded = SaveManager.exists(raw) ? SaveManager.load(raw) : null;
            player = loaded != null ? loaded : new Player(raw);
            hub();
        };
        name.addActionListener(go);
        JPanel col = column(label("NEST & QUEST", BIG.deriveFont(44f), GOLD),
                label("Code missions. Earn eggs. Hatch pets.", BASE, MUTED),
                new JLabel(" "),
                label("Enter your username", BOLD, TEXT), name, err, button("Start", ACCENT, go));
        show(centered(col));
        name.requestFocusInWindow();
    }

    private void hub() {
        JPanel root = new Fenced(new BorderLayout(0, 14), 12, 18, 14);

        // top: player card + egg counter
        Wood me = new Wood(new BorderLayout(12, 0), PANEL);
        JLabel av = label(player.getUsername().substring(0, 1).toUpperCase(), BIG, GOLD);
        av.setOpaque(true);
        av.setBackground(PANEL2);
        av.setHorizontalAlignment(SwingConstants.CENTER);
        av.setPreferredSize(new Dimension(54, 54));
        JPanel who = plain(new GridLayout(0, 1, 0, 3));
        who.add(label(player.getUsername() + "   Lv. " + player.getLevel(), BOLD, TEXT));
        who.add(bar(100 - player.getPointsToNextLevel(), 100, GOLD));
        who.add(label("Score " + player.getScore() + "   Coins " + player.getCoins(), BASE, MUTED));
        me.add(av, BorderLayout.WEST);
        me.add(who, BorderLayout.CENTER);
        me.setPreferredSize(new Dimension(360, 92));
        List<Reward> eggs = player.getEggInventory();
        Wood eggBox = new Wood(new FlowLayout(FlowLayout.CENTER, 10, 0), PANEL);
        eggBox.add(picture(eggs.isEmpty() ? "slime_egg.png" : eggs.get(0).getSpriteFile(), 36));
        eggBox.add(label(String.valueOf(eggs.size()), BIG, GOLD));
        click(eggBox, this::hatchScreen);
        JPanel eggWrap = plain(new GridBagLayout());
        eggWrap.add(eggBox);
        JPanel top = plain(new BorderLayout());
        top.add(me, BorderLayout.WEST);
        top.add(eggWrap, BorderLayout.CENTER);

        // left: big buttons
        int ready = claimableTasks();
        JButton bt = button(ready > 0 ? "TASKS (" + ready + ")" : "TASKS", ACCENT, e -> tasksScreen());
        JButton bs = button("SHOP", ACCENT, e -> shopScreen(0, " "));
        JButton bm = button("MAP", ACCENT, e -> mapScreen(0));
        JPanel side = plain(new GridLayout(0, 1, 0, 12));
        for (JButton b : new JButton[] {bt, bs, bm}) {
            b.setFont(BIG);
            side.add(b);
        }
        side.setPreferredSize(new Dimension(250, 0));

        // centre: the pasture - every pet wanders around inside the fence of the background picture
        Pasture yard = new Pasture();
        JPanel midRow = plain(new BorderLayout(14, 0));
        midRow.add(side, BorderLayout.WEST);
        midRow.add(yard, BorderLayout.CENTER);

        // bottom: the four shortcuts (no START button - missions start from the MAP)
        JPanel bottom = plain(new GridLayout(1, 4, 12, 0));
        JButton[] shortcuts = {
            button("Hatch eggs", PANEL2, e -> hatchScreen()),
            button("Pets", PANEL2, e -> petsScreen(-1, " ")),
            button("Inventory", PANEL2, e -> inventory()),
            button("Save & exit", PANEL2, e -> quit())};
        for (JButton b : shortcuts) {
            b.setFont(BOLD.deriveFont(18f));
            bottom.add(b);
        }
        bottom.setPreferredSize(new Dimension(0, 68));

        root.add(top, BorderLayout.NORTH);
        root.add(midRow, BorderLayout.CENTER);
        root.add(bottom, BorderLayout.SOUTH);
        show(root);
        status.setVisible(false);
    }

    private JPanel task(String text, boolean done, String prize) {
        JPanel r = plain(new GridLayout(0, 1, 0, 2));
        r.add(label((done ? "[x] " : "[ ] ") + text, BASE, done ? GOOD : TEXT));
        r.add(label("      " + prize, BASE, GOLD));
        return r;
    }

    // ------------------------------------------------------------------ missions

    private void missionList() {
        JPanel list = plain(new GridLayout(0, 1, 0, 10));
        for (Mission m : missions) {
            boolean locked = player.getLevel() < m.getRequiredLevel();
            JPanel row = card(new BorderLayout(12, 0));
            JPanel info = plain(new GridLayout(0, 1));
            info.add(label("Level " + m.getMissionId() + " - " + m.getTitle(), BOLD.deriveFont(17f), locked ? MUTED : TEXT));
            info.add(label(m.getTopic() + "  |  " + m.getDifficulty().getLabel() + "  |  "
                    + m.getQuestionCount() + " questions", BASE, MUTED));
            row.add(info, BorderLayout.CENTER);
            if (locked) {
                row.add(label("Locked - reach level " + m.getRequiredLevel(), BASE, BAD), BorderLayout.EAST);
            } else {
                row.add(button("Play", ACCENT, e -> { m.startMission(); question(m); }), BorderLayout.EAST);
            }
            list.add(row);
        }
        show(screen("Missions", scroll(list)));
    }

    private void question(Mission m) {
        final int mapIndex = mapOf(m.getMissionId());
        nextBg = MAPS[mapIndex].background;                 // keep the map's scenery behind the question
        Question q = m.getCurrentQuestion();
        Glass head = new Glass(new BorderLayout(0, 8), 205);
        head.setBorder(new EmptyBorder(10, 16, 12, 16));
        head.add(label("Level " + m.getMissionId() + ": " + m.getTitle() + "  |  Question " + m.getCurrentNumber() + "/" + m.getQuestionCount()
                + "  |  " + q.getDifficulty().getLabel() + ", " + q.getPoints() + " pts", BOLD, TEXT), BorderLayout.NORTH);
        head.add(bar(m.getCurrentNumber() - 1, m.getQuestionCount(), GOOD), BorderLayout.SOUTH);

        JTextArea text = note(q.getText(), MONO, TEXT);
        text.setOpaque(false);
        text.setBorder(new EmptyBorder(18, 18, 18, 18));
        JScrollPane sp = new JScrollPane(text);
        sp.setBorder(null);
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        Glass textBox = new Glass(new BorderLayout(), 200);
        textBox.add(sp, BorderLayout.CENTER);

        JPanel answers = plain(new GridLayout(0, 2, 10, 10));
        if (q instanceof MultipleChoiceQuestion) {
            String[] opts = ((MultipleChoiceQuestion) q).getOptions();
            for (int i = 0; i < opts.length; i++) {
                final String letter = String.valueOf((char) ('A' + i));
                answers.add(button(letter + ")  " + opts[i], PANEL2, e -> answer(m, q, letter)));
            }
        } else {
            answers.add(button("True", PANEL2, e -> answer(m, q, "T")));
            answers.add(button("False", PANEL2, e -> answer(m, q, "F")));
        }
        Capped content = new Capped(new BorderLayout(0, 14), 940);
        content.add(head, BorderLayout.NORTH);
        JPanel textWrap = plain(new GridBagLayout());          // the card is only as tall as its text (scrolls when long)
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.weightx = 1;
        gc.weighty = 0;
        gc.fill = GridBagConstraints.BOTH;
        gc.anchor = GridBagConstraints.NORTH;
        textWrap.add(textBox, gc);
        GridBagConstraints fill = new GridBagConstraints();     // empty filler pushes the card to the top
        fill.gridx = 0;
        fill.gridy = 1;
        fill.weighty = 1;
        textWrap.add(plain(new BorderLayout()), fill);
        content.add(textWrap, BorderLayout.CENTER);
        content.add(answers, BorderLayout.SOUTH);
        show(screen(MAPS[mapIndex].name, content));
    }

    /** Puts a screen's content on a see-through card so it is readable on top of the map background. */
    private JPanel glassWrap(JComponent inner) {
        Glass g = new Glass(new BorderLayout(), 205);
        g.setBorder(new EmptyBorder(20, 34, 20, 34));
        g.add(inner, BorderLayout.CENTER);
        return g;
    }

    private void answer(Mission m, Question q, String input) {
        try {
            boolean ok = m.checkAnswer(input);
            JPanel col = column(
                    label(ok ? "Correct!  +" + q.getPoints() + " pts" : "Not quite", BIG, ok ? GOOD : BAD),
                    ok ? new JLabel(" ") : label("Answer: " + q.getCorrectAnswer(), BOLD, TEXT),
                    note(q.getExplanation(), BASE, MUTED),
                    button(m.isCompleted() ? "Finish mission" : "Next question", ACCENT,
                            e -> { if (m.isCompleted()) finish(m); else question(m); }));
            ((JComponent) col.getComponent(4)).setMaximumSize(new Dimension(560, 200));
            nextBg = MAPS[mapOf(m.getMissionId())].background;
            show(screen(m.getTitle(), centered(glassWrap(col))));
        } catch (InvalidAnswerException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void finish(Mission m) {
        Reward egg = player.completeMission(m);
        List<String> notices = player.drainNotices();
        SaveManager.save(player);
        ArrayList<JComponent> items = new ArrayList<JComponent>();
        items.add(label("Mission complete!", BIG, GOLD));
        items.add(label(String.format("%d/%d correct  |  %d/%d points (%.0f%%)", m.getCorrectCount(),
                m.getQuestionCount(), m.calculateScore(), m.getMaxScore(), m.getScorePercent()), BASE, TEXT));
        items.add(picture(egg.getSpriteFile(), 200));
        items.add(label("You earned a " + egg.getRarity().getLabel().toUpperCase() + " egg!  (+"
                + egg.getBonusPoints() + " bonus points)", BOLD, rc(egg.getRarity())));
        for (String n : notices) items.add(label(n, BOLD, GOLD));
        if (claimableTasks() > 0) items.add(label("A task is ready to claim - check the TASKS board!", BOLD, GOOD));
        items.add(button("Back to map", ACCENT, e -> mapScreen(mapOf(m.getMissionId()))));
        nextBg = MAPS[mapOf(m.getMissionId())].background;
        show(screen("Rewards", centered(glassWrap(column(items.toArray(new JComponent[0]))))));
    }

    // ------------------------------------------------------------------ hatching

    private void hatchScreen() {
        List<Reward> eggs = player.getEggInventory();
        if (eggs.isEmpty()) {
            show(screen("Hatch eggs", centered(column(
                    label("You have no eggs yet.", BOLD, TEXT),
                    label("Complete a mission or level up to earn one!", BASE, MUTED),
                    button("Go to the map", ACCENT, e -> mapScreen(0))))));
            return;
        }
        JPanel grid = plain(new GridLayout(0, 3, 12, 12));
        for (int i = 0; i < eggs.size(); i++) {
            final int idx = i;
            Reward egg = eggs.get(i);
            JPanel c = card(new BorderLayout(0, 6));
            c.add(picture(egg.getSpriteFile(), 120), BorderLayout.NORTH);
            JPanel mid = plain(new GridLayout(0, 1));
            mid.add(label("Egg #" + egg.getEggId(), BOLD, TEXT));
            mid.add(label(egg.getRarity().getLabel(), BOLD, rc(egg.getRarity())));
            ((JLabel) mid.getComponent(0)).setHorizontalAlignment(SwingConstants.CENTER);
            ((JLabel) mid.getComponent(1)).setHorizontalAlignment(SwingConstants.CENTER);
            c.add(mid, BorderLayout.CENTER);
            c.add(button("Hatch", ACCENT, e -> hatch(idx)), BorderLayout.SOUTH);
            grid.add(c);
        }
        show(screen("Hatch eggs  (" + eggs.size() + ")", scroll(grid)));
    }

    private void hatch(int index) {
        final Pet pet;
        try {
            pet = player.hatchEgg(index);
        } catch (NoEggAvailableException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
            hatchScreen();
            return;
        }
        JPanel wrap = plain(new BorderLayout());
        wrap.add(picture(Pet.fileKey(pet.getSpecies()) + "_egg.png", 260), BorderLayout.CENTER);
        JLabel msg = label("The egg wobbles...", BOLD, MUTED);
        show(screen("Hatching", centered(column(wrap, msg))));
        final int[] t = {0};
        final javax.swing.Timer timer = new javax.swing.Timer(45, null);
        timer.addActionListener(ev -> {
            t[0]++;
            int dx = (int) (Math.sin(t[0] * 0.9) * Math.min(30, t[0] * 1.2));
            wrap.setBorder(new EmptyBorder(0, 40 + dx, 0, 40 - dx));
            wrap.revalidate();
            if (t[0] == 14) msg.setText("Crack!  Something is hatching...");
            if (t[0] >= 32) {
                timer.stop();
                reveal(pet);
            }
        });
        timer.start();
    }

    private void reveal(Pet pet) {
        JTextField name = new JTextField(pet.getName(), 14);
        name.setFont(BOLD.deriveFont(18f));
        name.setHorizontalAlignment(JTextField.CENTER);
        name.setMaximumSize(new Dimension(280, 40));
        ActionListener keep = e -> {
            pet.setName(name.getText());
            SaveManager.save(player);
            petsScreen(player.getPetCollection().size() - 1, pet.getName() + " joined your collection!");
        };
        name.addActionListener(keep);
        JComponent ability = note(pet.showAbility(), BASE, MUTED);
        ability.setMaximumSize(new Dimension(460, 80));
        show(screen("It hatched!", centered(column(
                new PetStage(pet, 190),
                label(pet.getRarity().getLabel().toUpperCase() + " " + pet.getSpecies(), BIG, rc(pet.getRarity())),
                label(pet.makeSound(), BOLD, TEXT), ability,
                label("Give your pet a name", BASE, MUTED), name, button("Keep", ACCENT, keep)))));
    }

    // ------------------------------------------------------------------ pets + shop

    private void petsScreen(int selected, String flash) {
        List<Pet> pets = player.getPetCollection();
        if (pets.isEmpty()) {
            JPanel empty = plain(new BorderLayout(0, 10));
            empty.add(petTabs(false), BorderLayout.NORTH);
            empty.add(centered(column(
                    label("You have no pets yet. Hatch an egg first!", BOLD, TEXT),
                    button("Hatch eggs", ACCENT, e -> hatchScreen()))), BorderLayout.CENTER);
            show(screen("Pets & treats", empty));
            return;
        }
        JPanel grid = plain(new GridLayout(0, 3, 12, 12));
        for (int i = 0; i < pets.size(); i++) {
            final int idx = i;
            Pet p = pets.get(i);
            JPanel c = card(new BorderLayout(0, 4));
            c.setBorder(new javax.swing.border.CompoundBorder(new LineBorder(i == selected ? GOLD : new Color(0, 0, 0, 0), 3), new EmptyBorder(8, 10, 8, 10)));
            c.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            c.add(picture(p.getSpriteFile(), 110), BorderLayout.NORTH);
            JPanel mid = plain(new GridLayout(0, 1));
            JLabel n = label(p.getName(), BOLD, TEXT);
            JLabel s = label(p.getSpecies() + " - " + p.getRarity().getLabel(), BASE, rc(p.getRarity()));
            JLabel lv = label(p.getLevel() >= Pet.MAX_LEVEL ? "Level " + p.getLevel() + " (MAX)"
                    : "Level " + p.getLevel() + "  " + p.getXp() + "/" + p.getXpToNextLevel() + " XP", BASE, MUTED);
            for (JLabel l : new JLabel[] {n, s, lv}) {
                l.setHorizontalAlignment(SwingConstants.CENTER);
                mid.add(l);
            }
            c.add(mid, BorderLayout.CENTER);
            c.add(p.getLevel() >= Pet.MAX_LEVEL ? bar(1, 1, GOLD) : bar(p.getXp(), p.getXpToNextLevel(), GOOD),
                    BorderLayout.SOUTH);
            c.addMouseListener(new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent e) { petsScreen(idx, " "); }
            });
            grid.add(c);
        }
        JPanel shop = plain(new FlowLayout(FlowLayout.CENTER, 10, 4));
        if (selected >= 0) {
            shop.add(label("Feed " + pets.get(selected).getName() + ":", BOLD, TEXT));
            for (Treat t : Treat.values()) {
                JButton b = button(t.getLabel() + " - " + t.getCost() + " coins (+" + t.getXp() + " XP)", ACCENT,
                        e -> feed(selected, t));
                b.setIcon(Art.icon(t.getSpriteFile(), 32, true));
                b.setEnabled(player.getCoins() >= t.getCost());
                shop.add(b);
            }
        } else {
            shop.add(label("Click a pet to feed it. You have " + player.getCoins() + " coins.", BASE, MUTED));
        }
        JPanel south = plain(new BorderLayout());
        south.add(label(flash, BOLD, GOLD), BorderLayout.NORTH);
        south.add(shop, BorderLayout.SOUTH);
        JPanel content = plain(new BorderLayout(0, 10));
        content.add(petTabs(false), BorderLayout.NORTH);
        content.add(scroll(grid), BorderLayout.CENTER);
        content.add(south, BorderLayout.SOUTH);
        show(screen("Pets & treats", content));
    }

    /** The two tabs at the top of the pet screens: your pets, and the collection list of every pet. */
    private JPanel petTabs(boolean collection) {
        JPanel t = plain(new FlowLayout(FlowLayout.LEFT, 10, 0));
        t.add(button("My pets", collection ? PANEL2 : ACCENT, e -> petsScreen(-1, " ")));
        t.add(button("Collection", collection ? ACCENT : PANEL2, e -> collectionScreen()));
        return t;
    }

    /** Every pet in the game. Pets you own show in full colour, the others in dull grey. */
    private void collectionScreen() {
        ArrayList<String> all = Reward.allSpecies();
        int owned = 0;
        for (String sp : all) if (player.ownsSpecies(sp)) owned++;
        JPanel grid = plain(new GridLayout(0, 4, 12, 12));
        grid.setBorder(new EmptyBorder(0, 4, 4, 8));
        for (String sp : all) grid.add(collectionCard(sp));
        JPanel top = plain(new BorderLayout());
        top.add(petTabs(true), BorderLayout.WEST);
        top.add(label("Found " + owned + " / " + all.size() + " pets", BOLD, owned == all.size() ? GOLD : TEXT), BorderLayout.EAST);
        JPanel content = plain(new BorderLayout(0, 10));
        content.add(top, BorderLayout.NORTH);
        content.add(scroll(grid), BorderLayout.CENTER);
        show(screen("Pet collection", content));
    }

    private JPanel collectionCard(String species) {
        boolean have = player.ownsSpecies(species);
        Rarity r = Reward.rarityOf(species);
        JPanel c = card(new BorderLayout(0, 4));
        c.setBorder(new javax.swing.border.CompoundBorder(
                new LineBorder(have ? rc(r) : new Color(0x3a4a5e), 2), new EmptyBorder(8, 8, 8, 8)));
        String file = Pet.fileKey(species) + ".png";
        JLabel pic = new JLabel(have ? icon(file, 104) : Art.grayIcon(file, 104));
        pic.setHorizontalAlignment(SwingConstants.CENTER);
        pic.setPreferredSize(new Dimension(110, 110));
        c.add(pic, BorderLayout.NORTH);
        JPanel mid = plain(new GridLayout(0, 1));
        JLabel name = label(species, BOLD, have ? TEXT : MUTED);
        JLabel rar = label(r.getLabel(), BASE, have ? rc(r) : MUTED);
        int n = player.countSpecies(species);
        JLabel st = label(have ? (n > 1 ? "Owned  x" + n : "Owned") : "Not found yet", BASE, have ? GOOD : MUTED);
        for (JLabel l : new JLabel[] {name, rar, st}) {
            l.setHorizontalAlignment(SwingConstants.CENTER);
            mid.add(l);
        }
        c.add(mid, BorderLayout.CENTER);
        if (have) {
            Pet sample = Reward.createPet(species);
            c.setToolTipText("<html><b>" + species + "</b><br>" + sample.makeSound() + "<br>" + sample.showAbility() + "</html>");
        } else {
            c.setToolTipText("Hatch an egg to find this pet!");
        }
        return c;
    }

    private void buyEgg(Rarity rarity) {
        try {
            player.buyEgg(rarity);
            SaveManager.save(player);
            shopScreen(0, "You bought a " + rarity.getLabel() + " egg! Hatch it from the Hatch eggs screen.");
        } catch (InsufficientFundsException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void feed(int index, Treat treat) {
        Pet pet = player.getPetCollection().get(index);
        try {
            int gained = player.feedPet(index, treat);
            SaveManager.save(player);
            petsScreen(index, pet.getName() + " enjoyed the " + treat.getLabel() + "! " + pet.makeSound()
                    + (gained > 0 ? "  Grew to level " + pet.getLevel() + "!" : ""));
        } catch (InsufficientFundsException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    // ------------------------------------------------------------------ art screens: tasks, shop, map

    /** Node spots on the Map 1 picture (fractions), in path order from start to finish. */
    private static final double[][] NODES1 = {
        {.185, .281}, {.375, .281}, {.590, .279}, {.816, .271}, {.627, .416}, {.412, .429}, {.250, .480},
        {.502, .558}, {.724, .558}, {.809, .641}, {.587, .684}, {.375, .684}, {.200, .791}, {.418, .826},
        {.595, .826}, {.818, .812}};

    /** Node spots on the Map 2 picture (Frostpeak). */
    private static final double[][] NODES2 = {
        {.20, .80}, {.40, .80}, {.60, .80}, {.80, .66}, {.60, .52}, {.40, .52}, {.20, .45},
        {.36, .28}, {.58, .27}, {.80, .21}};

    /** One map of the game: its picture, where its level nodes sit, and the number of its first level. */
    static final class MapDef {
        final String name, file, background;
        final double[][] nodes;
        final int firstLevel;
        MapDef(String name, String file, String background, double[][] nodes, int firstLevel) {
            this.name = name;
            this.file = file;
            this.background = background;      // the window background while you play on this map
            this.nodes = nodes;
            this.firstLevel = firstLevel;
        }
    }

    static final MapDef[] MAPS = {
        new MapDef("Map 1: Green Meadow", "ui/map.png", "ui/bg_meadow.jpg", NODES1, 1),      // levels 1 - 16
        new MapDef("Map 2: Frostpeak", "ui/map2.png", "ui/bg_frost.jpg", NODES2, 17)};      // levels 17 - 26

    private int mapOf(int level) {
        for (int i = MAPS.length - 1; i >= 0; i--) if (level >= MAPS[i].firstLevel) return i;
        return 0;
    }

    private Mission levelMission(int level) {
        for (Mission m : missions) if (m.getMissionId() == level) return m;
        return null;
    }

    private final Map<String, BufferedImage> raws = new HashMap<String, BufferedImage>();

    private BufferedImage raw(String file) {
        if (!raws.containsKey(file)) {
            BufferedImage im = null;
            try { im = ImageIO.read(new File(data.AppPaths.assets(), file)); } catch (Exception e) { /* optional art */ }
            raws.put(file, im);
        }
        return raws.get(file);
    }

    static Rectangle fit(BufferedImage im, int w, int h) {
        double k = Math.min((double) w / im.getWidth(), (double) h / im.getHeight());
        int iw = (int) (im.getWidth() * k), ih = (int) (im.getHeight() * k);
        return new Rectangle((w - iw) / 2, (h - ih) / 2, iw, ih);
    }

    private JPanel artScreen(JComponent art, JComponent... extra) {
        JPanel p = new Fenced(new BorderLayout(0, 8), 12, 24, 16);
        JPanel top = plain(new FlowLayout(FlowLayout.RIGHT));
        for (JComponent c : extra) top.add(c);
        top.add(button("Home", PANEL2, e -> hub()));
        p.add(top, BorderLayout.NORTH);
        p.add(art, BorderLayout.CENTER);
        return p;
    }

    /** A picture frame that scales to fit; children are laid out inside its dark inner area. */
    class ArtFrame extends JPanel {
        private final BufferedImage img;
        private final double l, t, r, b;
        ArtFrame(String file, double l, double t, double r, double b) {
            super(new BorderLayout());
            this.img = raw(file);
            this.l = l; this.t = t; this.r = r; this.b = b;
            setOpaque(false);
        }
        @Override public Insets getInsets() {
            if (img == null) return new Insets(20, 20, 20, 20);
            Rectangle f = fit(img, getWidth(), getHeight());
            return new Insets(f.y + (int) (f.height * t), f.x + (int) (f.width * l),
                    getHeight() - f.y - (int) (f.height * b), getWidth() - f.x - (int) (f.width * r));
        }
        @Override protected void paintComponent(Graphics g0) {
            if (img == null) return;
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            Rectangle f = fit(img, getWidth(), getHeight());
            g.drawImage(img, f.x, f.y, f.width, f.height, null);
            g.dispose();
        }
    }

    private int claimableTasks() {
        int n = 0;
        for (Task t : tasks) if (t.isDone(player) && !player.isTaskClaimed(t)) n++;
        return n;
    }

    /** Ready to claim first, then in progress, then already claimed. */
    private int taskRank(Task t) {
        return player.isTaskClaimed(t) ? 2 : t.isDone(player) ? 0 : 1;
    }

    private void tasksScreen() {
        ArtFrame f = new ArtFrame("ui/tasks.png", 0.057, 0.215, 0.943, 0.88);
        f.setLayout(new BorderLayout(0, 6));
        ArrayList<Task> order = new ArrayList<Task>(tasks);
        java.util.Collections.sort(order, (a, b) -> Integer.compare(taskRank(a), taskRank(b)));
        int ready = claimableTasks(), claimed = 0;
        for (Task t : tasks) if (player.isTaskClaimed(t)) claimed++;
        JLabel head = label((ready > 0 ? ready + " ready to claim!   " : "") + "Claimed " + claimed + "/" + tasks.size()
                + "   -   every claimed task rolls a random egg", BOLD, ready > 0 ? GOLD : MUTED);
        head.setBorder(new EmptyBorder(6, 10, 4, 0));
        JPanel grid = plain(new GridLayout(0, 2, 12, 10));
        grid.setBorder(new EmptyBorder(0, 4, 4, 8));
        for (Task t : order) grid.add(taskRow(t));
        f.add(head, BorderLayout.NORTH);
        f.add(scroll(grid), BorderLayout.CENTER);
        show(artScreen(f));
    }

    private JPanel taskRow(Task t) {
        boolean claimed = player.isTaskClaimed(t), done = t.isDone(player);
        Color edge = claimed ? new Color(0x3d6b35) : done ? GOLD : new Color(0x3a4a5e);
        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setBackground(new Color(0x1c2733));
        row.setBorder(new javax.swing.border.CompoundBorder(new LineBorder(edge, 2), new EmptyBorder(8, 12, 8, 12)));

        JPanel info = plain(new GridLayout(0, 1, 0, 2));
        info.add(label(t.getTitle(), BOLD.deriveFont(15f), claimed ? GOOD : TEXT));
        info.add(label(t.getDescription(), BASE.deriveFont(12f), MUTED));
        JPanel prog = plain(new BorderLayout(8, 0));
        JProgressBar pb = bar(t.progress(player), t.getGoal(), claimed ? GOOD : done ? GOLD : ACCENT);
        pb.setPreferredSize(new Dimension(10, 8));
        JPanel pbWrap = plain(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1;
        pbWrap.add(pb, gc);
        prog.add(pbWrap, BorderLayout.CENTER);
        prog.add(label(t.progress(player) + "/" + t.getGoal(), BASE.deriveFont(12f), done ? GOLD : MUTED), BorderLayout.EAST);
        info.add(prog);
        info.add(label("Reward: random egg", BASE.deriveFont(12f), GOLD));
        row.add(info, BorderLayout.CENTER);

        JPanel side = plain(new GridBagLayout());
        side.setPreferredSize(new Dimension(104, 0));
        if (claimed) {
            side.add(label("Claimed", BOLD, GOOD));
        } else if (done) {
            JButton claim = button("CLAIM", new Color(0x2e9d3a), e -> claim(t));
            claim.setFont(BOLD.deriveFont(15f));
            side.add(claim);
        } else {
            side.add(label("In progress", BASE, MUTED));
        }
        row.add(side, BorderLayout.EAST);
        return row;
    }

    /** Claims a finished task, then plays the egg roll. */
    private void claim(Task t) {
        final Reward egg;
        try {
            egg = player.claimTask(t);
        } catch (IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
            tasksScreen();
            return;
        }
        SaveManager.save(player);
        EggRoll.show(this, egg, "Task complete: " + t.getTitle());
        tasksScreen();
    }

    private int shopTab = 0;       // 0 = treats, 1 = eggs

    private void shopScreen(int sel, String flash) {
        ArtFrame f = new ArtFrame("ui/shop.png", 0.093, 0.225, 0.906, 0.91);
        JPanel tabs = plain(new FlowLayout(FlowLayout.LEFT, 8, 0));
        tabs.add(button("Treats", shopTab == 0 ? ACCENT : PANEL2, e -> { shopTab = 0; shopScreen(sel, " "); }));
        tabs.add(button("Eggs", shopTab == 1 ? ACCENT : PANEL2, e -> { shopTab = 1; shopScreen(sel, " "); }));
        if (shopTab == 1) {
            JPanel rows = plain(new GridLayout(0, 1, 0, 4));
            for (Rarity r : Rarity.values()) {
                if (r.getEggPrice() <= 0) continue;
                JPanel row = plain(new BorderLayout(10, 0));
                row.setPreferredSize(new Dimension(10, 58));
                String[] pool = Reward.speciesOf(r);
                JLabel pic = new JLabel(Art.icon(Pet.fileKey(pool[0]) + "_egg.png", 46, false));
                pic.setPreferredSize(new Dimension(54, 54));
                row.add(pic, BorderLayout.WEST);
                JPanel info = plain(new GridLayout(0, 1));
                info.add(label(r.getLabel() + " Egg", BOLD, rc(r)));
                info.add(label(r.getEggPrice() + " coins", BASE, GOLD));
                row.add(info, BorderLayout.CENTER);
                JButton buy = button("Buy", ACCENT, e -> buyEgg(r));
                buy.setEnabled(player.getCoins() >= r.getEggPrice());
                String hatches = String.join(", ", pool);
                row.setToolTipText("<html>Hatches into one of:<br>" + hatches + "</html>");
                buy.setToolTipText(row.getToolTipText());
                row.add(buy, BorderLayout.EAST);
                rows.add(row);
            }
            tabs.add(label("Coins: " + player.getCoins(), BOLD, GOLD));
            JPanel head = plain(new GridLayout(0, 1, 0, 4));
            head.add(tabs);
            JPanel in = plain(new BorderLayout(0, 8));
            in.setBorder(new EmptyBorder(6, 8, 6, 8));
            in.add(head, BorderLayout.NORTH);
            in.add(scroll(rows), BorderLayout.CENTER);
            in.add(note(flash, BOLD, GOOD), BorderLayout.SOUTH);
            f.add(in);
            show(artScreen(f));
            return;
        }
        List<Pet> pets = player.getPetCollection();
        final JComboBox<String> box = pets.isEmpty() ? null : new JComboBox<String>();
        JPanel head = plain(new GridLayout(0, 1, 0, 6));
        head.add(tabs);
        head.add(label("Coins: " + player.getCoins(), BOLD, GOLD));
        if (box == null) {
            head.add(note("Hatch a pet first, then come back to feed it!", BASE, MUTED));
        } else {
            for (Pet p : pets) box.addItem(p.getName() + " (Lv. " + p.getLevel() + ")");
            box.setSelectedIndex(Math.max(0, Math.min(sel, pets.size() - 1)));
            box.setFont(BOLD);
            box.setBackground(PANEL2);
            box.setForeground(TEXT);
            head.add(label("Feed which pet?", BASE, MUTED));
            head.add(box);
        }
        JPanel rows = plain(new GridLayout(0, 1, 0, 10));
        for (Treat t : Treat.values()) {
            JPanel r = plain(new BorderLayout(10, 0));
            JLabel pic = new JLabel(Art.icon(t.getSpriteFile(), 64, true));
            pic.setPreferredSize(new Dimension(72, 72));
            r.add(pic, BorderLayout.WEST);
            JPanel info = plain(new GridLayout(0, 1));
            info.add(label(t.getLabel(), BOLD, TEXT));
            info.add(label(t.getCost() + " coins  +" + t.getXp() + " XP", BASE, GOLD));
            JButton buy = button("Buy", ACCENT, e -> buyTreat(box.getSelectedIndex(), t));
            buy.setEnabled(box != null && player.getCoins() >= t.getCost());
            r.add(info, BorderLayout.CENTER);
            r.add(buy, BorderLayout.EAST);
            rows.add(r);
        }
        JPanel in = plain(new BorderLayout(0, 12));
        in.setBorder(new EmptyBorder(6, 8, 6, 8));
        in.add(head, BorderLayout.NORTH);
        in.add(rows, BorderLayout.CENTER);
        in.add(note(flash, BOLD, GOOD), BorderLayout.SOUTH);
        f.add(in);
        show(artScreen(f));
    }

    private void buyTreat(int idx, Treat t) {
        Pet pet = player.getPetCollection().get(idx);
        try {
            int gained = player.feedPet(idx, t);
            SaveManager.save(player);
            shopScreen(idx, pet.getName() + " enjoyed the " + t.getLabel() + "!"
                    + (gained > 0 ? " Grew to level " + pet.getLevel() + "!" : ""));
        } catch (InsufficientFundsException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void mapScreen(int index) {
        nextBg = MAPS[index].background;
        JComponent[] tabs = new JComponent[MAPS.length];
        for (int i = 0; i < MAPS.length; i++) {
            final int idx = i;
            tabs[i] = button(MAPS[i].name, i == index ? ACCENT : PANEL2, e -> mapScreen(idx));
        }
        show(artScreen(new MapPanel(index), tabs));
    }

    /** The quest map: each level sits on a node of the path; click one to play it. */
    class MapPanel extends JPanel {
        private final MapDef def;
        private final BufferedImage img;
        private final Mission[] ms;
        private int hover = -1;

        MapPanel(int index) {
            def = MAPS[index];
            img = raw(def.file);
            ms = new Mission[def.nodes.length];
            for (int i = 0; i < ms.length; i++) ms[i] = levelMission(def.firstLevel + i);
            setOpaque(false);
            addMouseMotionListener(new MouseMotionAdapter() {
                @Override public void mouseMoved(MouseEvent e) {
                    int h = hit(e.getPoint());
                    if (h != hover) {
                        hover = h;
                        setCursor(Cursor.getPredefinedCursor(h >= 0 ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
                        repaint();
                    }
                }
            });
            addMouseListener(new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent e) {
                    int h = hit(e.getPoint());
                    if (h >= 0) open(h);
                }
            });
        }

        private Point center(int i, Rectangle f) {
            return new Point(f.x + (int) (def.nodes[i][0] * f.width), f.y + (int) (def.nodes[i][1] * f.height));
        }

        private int hit(Point p) {
            if (img == null) return -1;
            Rectangle f = fit(img, getWidth(), getHeight());
            for (int i = 0; i < ms.length; i++) {
                if (ms[i] != null && center(i, f).distance(p) <= f.width * 0.036) return i;
            }
            return -1;
        }

        private void open(int i) {
            Mission m = ms[i];
            if (player.getLevel() < m.getRequiredLevel()) {
                JOptionPane.showMessageDialog(GameGUI.this, "Locked - reach player level " + m.getRequiredLevel()
                        + " first (you are level " + player.getLevel() + ").");
                return;
            }
            m.startMission();
            question(m);
        }

        @Override protected void paintComponent(Graphics g0) {
            if (img == null) return;
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Rectangle f = fit(img, getWidth(), getHeight());
            g.drawImage(img, f.x, f.y, f.width, f.height, null);
            int r = (int) (f.width * 0.034);
            Color edge = new Color(0x3a2312);
            int cleared = 0;
            for (int i = 0; i < ms.length; i++) {
                if (ms[i] == null) continue;
                Point c = center(i, f);
                boolean locked = player.getLevel() < ms[i].getRequiredLevel();
                boolean done = player.hasClearedLevel(ms[i].getMissionId());
                if (done) cleared++;
                g.setColor(edge);
                g.fillOval(c.x - r - 3, c.y - r - 3, 2 * r + 6, 2 * r + 6);
                g.setColor(locked ? new Color(0x707070) : i == hover ? GOLD.brighter() : GOLD);
                g.fillOval(c.x - r, c.y - r, 2 * r, 2 * r);
                g.setColor(edge);
                g.setFont(BOLD.deriveFont(Font.BOLD, r * 1.0f));
                String num = String.valueOf(ms[i].getMissionId());
                g.drawString(num, c.x - g.getFontMetrics().stringWidth(num) / 2, c.y + r / 3);
                if (done) {                                   // green tick badge on cleared levels
                    int br = Math.max(7, (int) (r * 0.5)), bx = c.x + (int) (r * 0.8), by = c.y - (int) (r * 0.8);
                    g.setColor(edge);
                    g.fillOval(bx - br - 2, by - br - 2, 2 * br + 4, 2 * br + 4);
                    g.setColor(GOOD);
                    g.fillOval(bx - br, by - br, 2 * br, 2 * br);
                    g.setColor(edge);
                    g.setStroke(new BasicStroke(Math.max(2f, br * 0.28f)));
                    g.drawLine(bx - br / 2, by, bx - br / 6, by + br / 2);
                    g.drawLine(bx - br / 6, by + br / 2, bx + br / 2, by - br / 2);
                    g.setStroke(new BasicStroke(1f));
                }
            }
            String cap = "Click a level to play it   (" + cleared + "/" + ms.length + " cleared)";
            if (hover >= 0) {
                Mission m = ms[hover];
                cap = "Level " + m.getMissionId() + ": " + m.getTitle() + " - " + m.getTopic() + "  ["
                        + m.getDifficulty().getLabel() + ", " + m.getQuestionCount() + " questions]"
                        + (player.getLevel() < m.getRequiredLevel() ? "  LOCKED: player level " + m.getRequiredLevel()
                                : player.hasClearedLevel(m.getMissionId()) ? "  (cleared)" : "");
            }
            g.setFont(BOLD);
            int tw = g.getFontMetrics().stringWidth(cap) + 24;
            g.setColor(new Color(0, 0, 0, 190));
            g.fillRoundRect(f.x + (f.width - tw) / 2, f.y + f.height - 70, tw, 30, 12, 12);
            g.setColor(TEXT);
            g.drawString(cap, f.x + (f.width - tw) / 2 + 12, f.y + f.height - 50);
            g.dispose();
        }
    }

    // ------------------------------------------------------------------ inventory (Minecraft style)

    private void inventory() {
        ArrayList<Object> items = new ArrayList<Object>(player.getPetCollection());
        items.addAll(player.getEggInventory());
        int total = Math.max(36, (items.size() + 8) / 9 * 9);
        Color ink = new Color(0x3f3f3f);
        McPanel mc = new McPanel(new BorderLayout(0, 10));
        mc.add(label("Level " + player.getLevel() + "   Score " + player.getScore() + "   Missions done "
                + player.getMissionsCompleted() + "   Pets " + player.getPetCollection().size() + "   Eggs "
                + player.getEggInventory().size(), BOLD, ink), BorderLayout.NORTH);
        JTextArea detail = note("Click an item to inspect it.", BASE, new Color(0x2b2b2b));
        detail.setRows(3);
        JPanel grid = plain(new GridLayout(0, 9, 0, 0));
        ArrayList<Slot> slots = new ArrayList<Slot>();
        for (int i = 0; i < total; i++) {
            Slot sl = new Slot();
            if (i < items.size() && items.get(i) instanceof Pet) {
                Pet p = (Pet) items.get(i);
                sl.set(icon(p.getSpriteFile(), 50), "Lv." + p.getLevel(), rc(p.getRarity()), p.getName() + " the " + p.getSpecies(),
                        p + "\n" + p.makeSound() + "  Ability - " + p.showAbility());
            } else if (i < items.size()) {
                Reward r = (Reward) items.get(i);
                sl.set(icon(r.getSpriteFile(), 50), "Egg", rc(r.getRarity()), r.toString(),
                        r + "\nHatch it from the Hatch eggs screen.");
            }
            slots.add(sl);
            grid.add(sl);
        }
        for (Slot sl : slots) {
            sl.onClick = () -> {
                for (Slot o : slots) o.selected = (o == sl);
                detail.setText(sl.info);
                grid.repaint();
            };
        }
        mc.add(grid, BorderLayout.CENTER);
        mc.add(detail, BorderLayout.SOUTH);
        JPanel hold = plain(new FlowLayout(FlowLayout.CENTER));
        hold.add(mc);
        show(screen("Inventory", scroll(hold)));
    }

    /** Grey Minecraft-style window. */
    static class McPanel extends JPanel {
        McPanel(LayoutManager lm) {
            super(lm);
            setOpaque(false);
            setBorder(new EmptyBorder(16, 16, 14, 16));
        }
        @Override protected void paintComponent(Graphics g) {
            int w = getWidth(), h = getHeight();
            g.setColor(Color.BLACK);
            g.fillRect(0, 0, w, h);
            g.setColor(new Color(0xc6c6c6));
            g.fillRect(2, 2, w - 4, h - 4);
            g.setColor(Color.WHITE);
            g.fillRect(2, 2, w - 4, 3);
            g.fillRect(2, 2, 3, h - 4);
            g.setColor(new Color(0x555555));
            g.fillRect(2, h - 5, w - 4, 3);
            g.fillRect(w - 5, 2, 3, h - 4);
        }
    }

    /** One inventory square: holds a pet or an egg (or nothing). */
    static class Slot extends JComponent {
        ImageIcon icon;
        String badge, info;
        Color tint;
        Runnable onClick;
        boolean selected, hover;

        Slot() {
            setPreferredSize(new Dimension(64, 64));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover = info != null; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
                @Override public void mouseClicked(MouseEvent e) { if (onClick != null) onClick.run(); }
            });
        }

        void set(ImageIcon icon, String badge, Color tint, String tip, String info) {
            this.icon = icon;
            this.badge = badge;
            this.tint = tint;
            this.info = info;
            setToolTipText(tip);
        }

        @Override protected void paintComponent(Graphics g) {
            int w = getWidth(), h = getHeight();
            g.setColor(new Color(0x8b8b8b));
            g.fillRect(0, 0, w, h);
            g.setColor(new Color(0x373737));
            g.fillRect(0, 0, w, 2);
            g.fillRect(0, 0, 2, h);
            g.setColor(Color.WHITE);
            g.fillRect(0, h - 2, w, 2);
            g.fillRect(w - 2, 0, 2, h);
            if (icon != null) icon.paintIcon(this, g, (w - icon.getIconWidth()) / 2, (h - icon.getIconHeight()) / 2 - 3);
            if (tint != null) {
                g.setColor(tint);
                g.fillRect(5, h - 7, w - 10, 3);
            }
            if (badge != null) {
                g.setFont(BOLD.deriveFont(12f));
                int x = w - 6 - g.getFontMetrics().stringWidth(badge);
                g.setColor(new Color(0x3f3f3f));
                g.drawString(badge, x + 1, h - 9);
                g.setColor(Color.WHITE);
                g.drawString(badge, x, h - 10);
            }
            if (hover || selected) {
                g.setColor(new Color(255, 255, 255, selected ? 110 : 70));
                g.fillRect(2, 2, w - 4, h - 4);
            }
            if (selected) {
                g.setColor(GOLD);
                g.drawRect(1, 1, w - 3, h - 3);
            }
        }
    }

    /** Wooden frame around a dark (or coloured) panel. */
    static class Wood extends JPanel {
        Color fill;
        Wood(LayoutManager lm, Color fill) {
            super(lm);
            this.fill = fill;
            setOpaque(false);
            setBorder(new EmptyBorder(18, 18, 16, 18));
        }
        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            int w = getWidth(), h = getHeight();
            g.setColor(new Color(0x3a2312));
            g.fillRect(0, 0, w, h);
            g.setColor(new Color(0x9c6b36));
            g.fillRect(3, 3, w - 6, h - 6);
            g.setColor(new Color(0x80562a));
            for (int y = 8; y < h - 4; y += 7) g.drawLine(4, y, w - 5, y);
            g.setColor(new Color(0xc79556));
            g.drawRect(4, 4, w - 9, h - 9);
            g.setColor(new Color(0x3a2312));
            g.fillRect(9, 9, w - 18, h - 18);
            g.setColor(fill);
            g.fillRect(11, 11, w - 22, h - 22);
            g.dispose();
        }
    }

    /** Chunky wooden plank button. */
    static class WoodButton extends JButton {
        private final Color base;
        WoodButton(String text, Color base) {
            super(text);
            this.base = base;
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
        }
        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            int w = getWidth(), h = getHeight();
            Color c = !isEnabled() ? new Color(0x5b5148) : getModel().isRollover() ? base.brighter() : base;
            boolean down = getModel().isPressed();
            g.setColor(new Color(0x2c1a0c));
            g.fillRect(0, 0, w, h);
            g.setColor(c.darker());
            g.fillRect(2, 2, w - 4, h - 4);
            g.setColor(c);
            g.fillRect(2, down ? 4 : 2, w - 4, h - (down ? 8 : 8));
            g.setColor(c.brighter());
            g.fillRect(2, down ? 4 : 2, w - 4, 2);
            g.dispose();
            super.paintComponent(g0);
        }
    }

    /**
     * The pasture on the home screen. Every pet you own wanders around inside the fence that is
     * drawn in the background picture. Pets hop and squash as they walk, breathe when they stop,
     * and the flying ones (Phoenix, Pegasus) hover. The pet pictures themselves are never changed.
     * Hover a pet to see its name, click it to open its page.
     */
    class Pasture extends JPanel {
        class Walker {
            final int index;
            final Pet pet;
            double u, v, tu, tv;        // position and target, 0..1 inside the walking area
            double wait, phase, speed;  // seconds to rest, hop cycle, pixels per second
            boolean moving, flies, flip;   // flip = walking to the left, so the picture is mirrored
            PetEffects.Fx fx;              // the effect playing right now (fire, sparkles ...), or null
            double nextFx;                 // clock time of the next random effect
            double squash = 1;          // how bouncy this kind of pet is
            double flapRate = 0;        // wing beats per second-ish; above 0 means this pet flies
            boolean heavy;              // heavy pets kick up more dust when they walk
            double lastB;               // previous step height (to spot the moment a foot lands)
            Rectangle bounds = new Rectangle();

            Walker(int index, Pet pet) {
                this.index = index;
                this.pet = pet;
                String sp = pet.getSpecies();
                speed = 52;
                if (sp.equals("Spider")) speed = 78;
                else if (sp.equals("Wolf")) speed = 66;
                else if (sp.equals("Dog")) speed = 60;
                else if (sp.equals("Slime")) { speed = 34; squash = 2.2; }
                else if (sp.equals("Cerberus")) speed = 46;
                else if (sp.equals("Monkey")) { speed = 66; squash = 1.5; }
                else if (sp.equals("T-Rex")) { speed = 44; squash = 0.6; heavy = true; }
                else if (sp.equals("Tiger")) speed = 70;
                else if (sp.equals("Kitsune")) speed = 62;
                else if (sp.equals("Qilin")) speed = 56;
                else if (sp.equals("Phoenix")) { speed = 62; flapRate = 10; }
                else if (sp.equals("Pegasus")) { speed = 66; flapRate = 12; }
                else if (sp.equals("Philippine Eagle")) { speed = 70; flapRate = 12; }
                else if (sp.equals("Griffin")) { speed = 58; flapRate = 11; }
                else if (sp.equals("Dragon")) { speed = 50; flapRate = 7; heavy = true; }
                flies = flapRate > 0;
                u = rnd.nextDouble();
                v = rnd.nextDouble();
                tu = u;
                tv = v;
                wait = rnd.nextDouble() * 2;
                phase = rnd.nextDouble() * 6.28;
                nextFx = 1.5 + rnd.nextDouble() * 5;
            }
        }

        private final java.util.Random rnd = new java.util.Random();
        private final ArrayList<Walker> walkers = new ArrayList<Walker>();
        private final ArrayList<double[]> dust = new ArrayList<double[]>();   // x, y, vx, vy, age
        private final javax.swing.Timer timer;
        private long lastTick = System.nanoTime();
        private double clock = 0;
        private Walker hover;
        private double ax, ay, aw = 1, ah = 1;  // where the feet may walk (pixels in this panel)
        private int box = 96;                   // how big each pet is drawn

        Pasture() {
            setOpaque(false);
            List<Pet> pets = player.getPetCollection();
            for (int i = 0; i < pets.size(); i++) walkers.add(new Walker(i, pets.get(i)));
            timer = new javax.swing.Timer(33, e -> tick());
            addMouseMotionListener(new MouseMotionAdapter() {
                @Override public void mouseMoved(MouseEvent e) {
                    Walker w = walkerAt(e.getPoint());
                    if (w != hover || walkers.isEmpty()) {
                        hover = w;
                        if (w != null && w.fx == null) startFx(w);     // pets show off when you point at them
                    }
                    setCursor(Cursor.getPredefinedCursor(w != null || walkers.isEmpty()
                            ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
                }
            });
            addMouseListener(new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent e) {
                    if (walkers.isEmpty()) { hatchScreen(); return; }
                    Walker w = walkerAt(e.getPoint());
                    if (w != null) petsScreen(w.index, " ");
                }
                @Override public void mouseExited(MouseEvent e) { hover = null; }
            });
        }

        @Override public void addNotify() {
            super.addNotify();
            lastTick = System.nanoTime();
            timer.start();
        }

        @Override public void removeNotify() {
            timer.stop();
            super.removeNotify();
        }

        private Walker walkerAt(Point p) {
            Walker found = null;
            for (Walker w : walkers) if (w.bounds.contains(p)) found = w;  // later = in front
            return found;
        }

        /** Finds the fence on screen (same scaling as the background) and the area pets may walk in. */
        private void measure() {
            double x0, y0, x1, y1;
            Container cp = SwingUtilities.getAncestorOfClass(Grass.class, this);   // the window background
            java.awt.geom.Rectangle2D.Double f = cp == null || getWidth() <= 0 ? null : fenceRect(cp);
            if (f != null) {
                Point o = SwingUtilities.convertPoint(this, 0, 0, cp);
                x0 = f.getX() - o.x;
                y0 = f.getY() - o.y;
                x1 = f.getMaxX() - o.x;
                y1 = f.getMaxY() - o.y;
            } else {
                x0 = getWidth() * 0.05; y0 = getHeight() * 0.05; x1 = getWidth() * 0.95; y1 = getHeight() * 0.95;
            }
            x0 = Math.max(x0, 0); y0 = Math.max(y0, 0);
            x1 = Math.min(x1, getWidth()); y1 = Math.min(y1, getHeight());
            int size = (int) Math.max(72, Math.min(112, (y1 - y0) * 0.26));
            box = size / 8 * 8;
            ax = x0 + box * 0.45;
            ay = y0 + box * 0.8;
            aw = Math.max(1, (x1 - x0) - box * 0.9);
            ah = Math.max(1, (y1 - 8) - ay);
        }

        private void tick() {
            long now = System.nanoTime();
            double dt = Math.min(0.1, (now - lastTick) / 1e9);
            lastTick = now;
            clock += dt;
            measure();
            for (java.util.Iterator<double[]> it = dust.iterator(); it.hasNext();) {
                double[] d = it.next();
                d[4] += dt;
                d[0] += d[2] * dt;
                d[1] += d[3] * dt;
                if (d[4] > 0.45) it.remove();
            }
            for (Walker w : walkers) {
                if (w.fx != null) {
                    w.fx.update(dt);
                    if (w.fx.done()) {
                        w.fx = null;
                        w.nextFx = clock + 5 + rnd.nextDouble() * 8;
                    }
                } else if (!w.moving && clock >= w.nextFx) {
                    startFx(w);
                }
                if (w.moving) {
                    double dx = (w.tu - w.u) * aw, dy = (w.tv - w.v) * ah;
                    double dist = Math.hypot(dx, dy), step = w.speed * dt;
                    if (dist <= step) {
                        w.u = w.tu;
                        w.v = w.tv;
                        w.moving = false;
                        w.wait = 0.8 + rnd.nextDouble() * 2.6;
                    } else {
                        w.u += (w.tu - w.u) * step / dist;
                        w.v += (w.tv - w.v) * step / dist;
                        w.phase += dt * (8 + w.speed / 14.0);
                        if (!w.flies) {                                     // a foot lands: kick up a little dust
                            double b = Math.abs(Math.sin(w.phase));
                            if (w.lastB > 0.3 && b <= 0.3) {
                                double fx = ax + w.u * aw, fy = ay + w.v * ah;
                                for (int i = 0; i < (w.heavy ? 5 : 2); i++) {
                                    dust.add(new double[] {fx + (rnd.nextDouble() - 0.5) * box * 0.3, fy,
                                            (rnd.nextDouble() - 0.5) * 40, -10 - rnd.nextDouble() * 25, 0});
                                }
                            }
                            w.lastB = b;
                        }
                    }
                } else {
                    w.wait -= dt;
                    if (w.wait <= 0 && w.fx == null) {
                        w.tu = rnd.nextDouble();
                        w.tv = rnd.nextDouble();
                        w.flip = w.tu < w.u;
                        w.moving = true;
                    }
                }
            }
            repaint();
        }

        private void startFx(Walker w) {
            w.fx = PetEffects.start(w.pet.getSpecies(), rnd);
            w.wait = Math.max(w.wait, 1.9);
        }

        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            measure();
            if (walkers.isEmpty()) {
                paintEmpty(g);
                g.dispose();
                return;
            }
            ArrayList<Walker> order = new ArrayList<Walker>(walkers);
            java.util.Collections.sort(order, (p, q) -> Double.compare(p.v, q.v));  // back to front
            for (double[] d : dust) {                       // dust puffs stay under the pets
                int s = Math.max(3, box / 22);
                g.setColor(new Color(214, 196, 150, (int) (200 * (1 - d[4] / 0.45))));
                g.fillRect((int) d[0], (int) d[1] - s, s, s);
            }
            for (Walker w : order) draw(g, w);
            for (Walker w : order) if (w == hover) tag(g, w);
            g.dispose();
        }

        private void draw(Graphics2D g, Walker w) {
            ImageIcon ic = icon(w.pet.getSpriteFile(), box);
            if (ic == null) return;
            Image img = ic.getImage();
            int iw = img.getWidth(null), ih = img.getHeight(null);
            double fx = ax + w.u * aw, fy = ay + w.v * ah;
            double hop = 0, sx = 1, sy = 1, tilt = 0, lift = 0;
            if (w.flies) {                                          // flying: wings beat, body floats and leans forward
                double flap = Math.sin(clock * w.flapRate + w.phase);
                double amp = w.moving ? 1.0 : 0.55;
                sy = 1 + 0.06 * amp * flap;
                sx = 1 - 0.04 * amp * flap;
                lift = box * 0.20 + Math.sin(clock * 2.6 + w.phase) * box * 0.05 + (w.moving ? box * 0.04 : 0);
                tilt = (w.moving ? (w.flip ? -0.09 : 0.09) : 0) + Math.sin(clock * 2.1 + w.phase) * 0.025;
            } else if (w.moving) {                                  // walking: step bounce, squash and a rocking stride
                double b = Math.abs(Math.sin(w.phase));
                hop = b * box * (w.heavy ? 0.06 : 0.10);
                sy = 1 - (0.06 * w.squash) * (1 - b) + 0.03 * b;
                sx = 1 + (0.05 * w.squash) * (1 - b) - 0.02 * b;
                tilt = Math.sin(w.phase) * (w.heavy ? 0.035 : 0.06) + (w.flip ? -0.02 : 0.02);
            } else {                                                // resting: slow breathing
                double br = Math.sin(clock * 2.4 + w.phase);
                sy = 1 + 0.025 * w.squash * br;
                sx = 1 - 0.012 * w.squash * br;
            }
            if (w.fx != null) hop += w.fx.lift() * box;                 // Slime and Dog jump during their effect
            double shrink = 1 - Math.min(0.4, (hop + lift) / box * 1.3);
            g.setColor(new Color(0, 0, 0, 70));                     // shadow stays on the grass
            g.fill(new java.awt.geom.Ellipse2D.Double(fx - box * 0.28 * shrink, fy - box * 0.05,
                    box * 0.56 * shrink, box * 0.12 * shrink));
            java.awt.geom.AffineTransform old = g.getTransform();
            g.translate(fx, fy - hop - lift);
            g.rotate(tilt);
            g.scale(w.flip ? -sx : sx, sy);
            g.drawImage(img, -iw / 2, -ih + (int) (ih * 0.04), null);
            g.setTransform(old);
            if (w.fx != null) w.fx.paint(g, fx, fy - hop - lift, box, w.flip);
            w.bounds.setBounds((int) fx - iw / 2, (int) (fy - hop - lift) - ih, iw, ih);
        }

        private void tag(Graphics2D g, Walker w) {
            String text = w.pet.getName() + "  Lv. " + w.pet.getLevel();
            g.setFont(BOLD);
            int tw = g.getFontMetrics().stringWidth(text) + 16;
            int x = w.bounds.x + w.bounds.width / 2 - tw / 2, y = w.bounds.y - 4;
            g.setColor(new Color(0, 0, 0, 190));
            g.fillRoundRect(x, y - 22, tw, 24, 10, 10);
            g.setColor(rc(w.pet.getRarity()));
            g.drawString(text, x + 8, y - 5);
        }

        private void paintEmpty(Graphics2D g) {
            ImageIcon ic = icon("slime_egg.png", (int) (box * 1.3));
            double cx = ax + aw / 2, cy = ay + ah * 0.55;
            if (ic != null) {
                Image img = ic.getImage();
                java.awt.geom.AffineTransform old = g.getTransform();
                g.translate(cx, cy);
                g.rotate(Math.sin(clock * 3) * 0.1 * Math.max(0, Math.sin(clock * 0.8) + 0.3));
                g.drawImage(img, -img.getWidth(null) / 2, -img.getHeight(null), null);
                g.setTransform(old);
            }
            String text = "No pets yet - click to hatch an egg!";
            g.setFont(BOLD);
            int tw = g.getFontMetrics().stringWidth(text);
            g.setColor(new Color(0, 0, 0, 170));
            g.fillRoundRect((int) cx - tw / 2 - 10, (int) cy + 8, tw + 20, 28, 12, 12);
            g.setColor(TEXT);
            g.drawString(text, (int) cx - tw / 2, (int) cy + 27);
        }
    }

    /** Pets that fly instead of walk. */
    static boolean isFlier(String species) {
        return species.equals("Phoenix") || species.equals("Pegasus") || species.equals("Philippine Eagle")
                || species.equals("Griffin") || species.equals("Dragon");
    }

    /** A pet picture that plays its effect now and then (hatch screen). Click it to play the effect again. */
    class PetStage extends JComponent {
        private final Pet pet;
        private final int size;
        private final java.util.Random rnd = new java.util.Random();
        private final javax.swing.Timer timer;
        private PetEffects.Fx fx;
        private double clock, next = 0.8;
        private long lastTick = System.nanoTime();

        PetStage(Pet pet, int size) {
            this.pet = pet;
            this.size = size;
            Dimension d = new Dimension((int) (size * 1.6), (int) (size * 1.25));
            setPreferredSize(d);
            setMinimumSize(d);
            setMaximumSize(d);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            timer = new javax.swing.Timer(33, e -> tick());
            addMouseListener(new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent e) { if (fx == null) fx = PetEffects.start(pet.getSpecies(), rnd); }
            });
        }

        @Override public void addNotify() {
            super.addNotify();
            lastTick = System.nanoTime();
            timer.start();
        }

        @Override public void removeNotify() {
            timer.stop();
            super.removeNotify();
        }

        private void tick() {
            long now = System.nanoTime();
            double dt = Math.min(0.1, (now - lastTick) / 1e9);
            lastTick = now;
            clock += dt;
            if (fx != null) {
                fx.update(dt);
                if (fx.done()) {
                    fx = null;
                    next = clock + 2.5;
                }
            } else if (clock >= next) {
                fx = PetEffects.start(pet.getSpecies(), rnd);
            }
            repaint();
        }

        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            ImageIcon ic = icon(pet.getSpriteFile(), size);
            double feetX = getWidth() / 2.0, feetY = getHeight() - 6 - (fx == null ? 0 : fx.lift() * size);
            boolean flier = isFlier(pet.getSpecies());
            double sx = 1, sy = 1, float0 = 0;
            if (flier) {                                      // flying pets hover and beat their wings
                double flap = Math.sin(clock * 9);
                sy = 1 + 0.05 * flap;
                sx = 1 - 0.035 * flap;
                float0 = Math.sin(clock * 2.4) * size * 0.04 + size * 0.04;
            } else {
                double br = Math.sin(clock * 2.4);
                sy = 1 + 0.02 * br;
            }
            if (ic != null) {
                java.awt.geom.AffineTransform old = g.getTransform();
                g.translate(feetX, feetY - float0);
                g.scale(sx, sy);
                g.drawImage(ic.getImage(), -ic.getIconWidth() / 2, -ic.getIconHeight(), null);
                g.setTransform(old);
            }
            if (fx != null) fx.paint(g, feetX, feetY - float0, size, false);
            g.dispose();
        }
    }

    /** The pasture picture as window background (falls back to a plain checkerboard). */
    class Grass extends JPanel {
        @Override protected void paintComponent(Graphics g) {
            BufferedImage im = raw(bgFile == null ? DEFAULT_BG : bgFile);
            if (im == null) im = raw(DEFAULT_BG);
            if (im != null) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                double k = Math.max((double) getWidth() / im.getWidth(), (double) getHeight() / im.getHeight());
                int w = (int) (im.getWidth() * k), h = (int) (im.getHeight() * k);
                g2.drawImage(im, (getWidth() - w) / 2, (getHeight() - h) / 2, w, h, null);
                return;
            }
            int s = 32;
            for (int y = 0; y < getHeight(); y += s) {
                for (int x = 0; x < getWidth(); x += s) {
                    g.setColor(((x / s + y / s) % 2 == 0) ? new Color(0x58a845) : BG);
                    g.fillRect(x, y, s, s);
                }
            }
        }
    }
}
