package model;

import exceptions.*;
import ui.*;
import data.*;

/**
 * Egg / pet rarity (Prism Eggs). A better mission score "luck" shifts the odds
 * toward the rarer eggs: weight = baseWeight * (1 + luck * luckBoost).
 */
public enum Rarity {
    COMMON("Common", 50, -0.6, 5, 80),
    UNCOMMON("Uncommon", 28, -0.1, 10, 160),
    RARE("Rare", 14, 0.8, 20, 320),
    LEGENDARY("Legendary", 6, 2.0, 45, 700),
    MYTHICAL("Mythical", 2, 4.0, 100, 1500),
    /** No pet uses this tier any more (weight 0 = never rolled). It stays so old save files that hold a Divine pet still load. */
    DIVINE("Divine", 0, 0.0, 0, 0);

    private final String label;
    private final int baseWeight;
    private final double luckBoost;
    private final int bonusPoints;
    private final int eggPrice;

    Rarity(String label, int baseWeight, double luckBoost, int bonusPoints, int eggPrice) {
        this.label = label;
        this.baseWeight = baseWeight;
        this.luckBoost = luckBoost;
        this.bonusPoints = bonusPoints;
        this.eggPrice = eggPrice;
    }

    public String getLabel() { return label; }
    public int getBonusPoints() { return bonusPoints; }

    /** What an egg of this rarity costs in the shop (0 = not for sale). */
    public int getEggPrice() { return eggPrice; }

    /** @param luck a value from 0.0 (no luck) to 1.0 (perfect mission score) */
    public double getWeight(double luck) {
        return baseWeight * (1.0 + luck * luckBoost);
    }
}
