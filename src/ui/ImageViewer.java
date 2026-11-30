package ui;

import model.*;
import exceptions.*;
import data.*;

import java.awt.GraphicsEnvironment;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.SwingConstants;

/**
 * Shows a pixel-art egg or pet from the assets folder in a small window.
 * Pictures are optional: if there is no screen or the file is missing, the game
 * simply carries on in text.
 */
public final class ImageViewer {
    private static final File ASSET_DIR = data.AppPaths.assets();
    private static boolean enabled = true;

    private ImageViewer() { }

    public static boolean isEnabled() { return enabled; }

    public static boolean toggle() {
        enabled = !enabled;
        return enabled;
    }

    public static void show(String title, String caption, String fileName) {
        if (!enabled || GraphicsEnvironment.isHeadless()) {
            return;
        }
        try {
            File file = new File(ASSET_DIR, fileName);
            if (!file.exists()) {
                return;
            }
            BufferedImage img = ImageIO.read(file);
            if (img == null) {
                return;
            }
            System.out.println("  (A picture window opened - close it to continue.)");
            Image scaled = img.getScaledInstance(320, -1, Image.SCALE_FAST);
            JLabel label = new JLabel(caption, new ImageIcon(scaled), SwingConstants.CENTER);
            label.setVerticalTextPosition(SwingConstants.BOTTOM);
            label.setHorizontalTextPosition(SwingConstants.CENTER);
            JOptionPane.showMessageDialog(null, label, title, JOptionPane.PLAIN_MESSAGE);
        } catch (Exception e) {
            // Pictures are a bonus; never let them crash the game.
        }
    }
}
