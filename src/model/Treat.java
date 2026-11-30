package model;

import exceptions.*;
import ui.*;
import data.*;

/**
 * Treats sold in the Buddy Bloom shop. Feeding a treat gives a pet experience (XP).
 */
public enum Treat {
    BISCUIT("Pet Biscuit", 10, 10, "biscuit.png"),
    MEATY_BONE("Meaty Bone", 25, 30, "meaty_bone.png"),
    GOLDEN_APPLE("Golden Apple", 60, 80, "golden_apple.png");

    private final String label;
    private final int cost;
    private final int xp;
    private final String sprite;

    Treat(String label, int cost, int xp, String sprite) {
        this.label = label;
        this.cost = cost;
        this.xp = xp;
        this.sprite = sprite;
    }

    public String getLabel() { return label; }
    public int getCost() { return cost; }
    public int getXp() { return xp; }

    /** Pixel-art picture of this treat, inside the assets folder (e.g. "treats/biscuit.png"). */
    public String getSpriteFile() { return "treats/" + sprite; }
}
