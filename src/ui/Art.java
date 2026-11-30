package ui;

import data.AppPaths;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;

/** Loads pictures from the assets folder once and keeps them. Missing pictures simply give null. */
final class Art {
    private static final Map<String, BufferedImage> RAW = new HashMap<String, BufferedImage>();
    private static final Map<String, ImageIcon> ICONS = new HashMap<String, ImageIcon>();

    private Art() { }

    static BufferedImage raw(String file) {
        if (!RAW.containsKey(file)) {
            BufferedImage im = null;
            try { im = ImageIO.read(new File(AppPaths.assets(), file)); } catch (Exception e) { /* optional art */ }
            RAW.put(file, im);
        }
        return RAW.get(file);
    }

    /** The same picture in dull grey, used for pets the player has not found yet. */
    static ImageIcon grayIcon(String file, int box) {
        String key = file + "@" + box + "g";
        if (ICONS.containsKey(key)) return ICONS.get(key);
        ImageIcon base = icon(file, box, false);
        ImageIcon result = null;
        if (base != null) {
            BufferedImage src = new BufferedImage(base.getIconWidth(), base.getIconHeight(), BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = src.createGraphics();
            g.drawImage(base.getImage(), 0, 0, null);
            g.dispose();
            for (int y = 0; y < src.getHeight(); y++) {
                for (int x = 0; x < src.getWidth(); x++) {
                    int argb = src.getRGB(x, y), a = argb >>> 24;
                    if (a == 0) continue;
                    int r = (argb >> 16) & 255, gr = (argb >> 8) & 255, b = argb & 255;
                    int v = (int) ((0.3 * r + 0.59 * gr + 0.11 * b) * 0.55 + 28);
                    src.setRGB(x, y, (a << 24) | (v << 16) | (v << 8) | v);
                }
            }
            result = new ImageIcon(src);
        }
        ICONS.put(key, result);
        return result;
    }

    /** A picture scaled to fit a box. crisp = true keeps hard pixel edges (for pixel-art treats). */
    static ImageIcon icon(String file, int box, boolean crisp) {
        String key = file + "@" + box + (crisp ? "c" : "s");
        if (ICONS.containsKey(key)) return ICONS.get(key);
        ImageIcon result = null;
        BufferedImage src = raw(file);
        if (src != null) {
            double s = Math.min((double) box / src.getWidth(), (double) box / src.getHeight());
            int w = Math.max(1, (int) (src.getWidth() * s)), h = Math.max(1, (int) (src.getHeight() * s));
            BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = out.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, crisp
                    ? RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR : RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.drawImage(src, 0, 0, w, h, null);
            g.dispose();
            result = new ImageIcon(out);
        }
        ICONS.put(key, result);
        return result;
    }
}
