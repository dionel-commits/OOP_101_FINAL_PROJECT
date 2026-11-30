package model;

import exceptions.*;
import ui.*;
import data.*;

import java.io.Serializable;
import java.util.Random;

/**
 * The egg a player earns after a mission (Quest Forge + Prism Eggs).
 * It holds the rarity, bonus points and claim status, and can be hatched into a pet.
 */
public class Reward implements Rewardable, Serializable {
    private static final long serialVersionUID = 1L;
    private static final Random RANDOM = new Random();

    /** Which pets can come from which rarity. The order follows the Rarity enum. */
    private static final String[][] SPECIES_BY_RARITY = {
        /* COMMON    */ {"Monkey", "Slime", "Dog", "Spider"},
        /* UNCOMMON  */ {"T-Rex", "Wolf", "Philippine Eagle", "Tiger"},
        /* RARE      */ {"Unicorn", "Cerberus", "Griffin"},
        /* LEGENDARY */ {"Phoenix", "Pegasus", "Qilin"},
        /* MYTHICAL  */ {"Kitsune", "Dragon"},
        /* DIVINE    */ {}
    };

    private final int eggId;
    private final Rarity rarity;
    private final String species;
    private final int bonusPoints;
    private boolean isClaimed;
    private boolean isHatched;

    private Reward(int eggId, Rarity rarity) {
        this.eggId = eggId;
        this.rarity = rarity;
        String[] pool = SPECIES_BY_RARITY[rarity.ordinal()];
        this.species = pool[RANDOM.nextInt(pool.length)];
        this.bonusPoints = rarity.getBonusPoints();
    }

    /** Creates a reward whose rarity depends on the mission score (0 - 100 %). */
    public static Reward generateReward(int eggId, double scorePercent) {
        return new Reward(eggId, determineRarity(scorePercent));
    }

    /** Creates a reward of a fixed rarity (used by Logic Ascend level-up rewards). */
    public static Reward generateReward(int eggId, Rarity fixedRarity) {
        return new Reward(eggId, fixedRarity);
    }

    /** Weighted random roll: a higher score gives better odds for rarer eggs. */
    public static Rarity determineRarity(double scorePercent) {
        double luck = Math.max(0.0, Math.min(1.0, scorePercent / 100.0));
        Rarity[] all = Rarity.values();
        double total = 0;
        for (Rarity r : all) {
            total += r.getWeight(luck);
        }
        double roll = RANDOM.nextDouble() * total;
        for (Rarity r : all) {
            roll -= r.getWeight(luck);
            if (roll < 0) {
                return r;
            }
        }
        return Rarity.COMMON;
    }

    @Override
    public int claimReward() {
        if (isClaimed) {
            throw new IllegalStateException("Egg #" + eggId + " was already claimed.");
        }
        isClaimed = true;
        return bonusPoints;
    }

    /** Hatches this egg into a brand-new pet. */
    public Pet hatch() {
        if (!isClaimed) {
            throw new IllegalStateException("Claim the egg before hatching it.");
        }
        if (isHatched) {
            throw new IllegalStateException("Egg #" + eggId + " was already hatched.");
        }
        isHatched = true;
        return generatePet();
    }

    private Pet generatePet() {
        return createPet(species);
    }

    /** Builds a brand-new pet of the given species (also used by the pet collection screen). */
    public static Pet createPet(String species) {
        switch (species) {
            case "Monkey":           return new Monkey();
            case "Slime":            return new Slime();
            case "Dog":              return new Dog();
            case "Spider":           return new Spider();
            case "T-Rex":            return new TRex();
            case "Wolf":             return new Wolf();
            case "Philippine Eagle": return new PhilippineEagle();
            case "Tiger":            return new Tiger();
            case "Unicorn":          return new Unicorn();
            case "Cerberus":         return new Cerberus();
            case "Griffin":          return new Griffin();
            case "Phoenix":          return new Phoenix();
            case "Pegasus":          return new Pegasus();
            case "Qilin":            return new Qilin();
            case "Kitsune":          return new Kitsune();
            case "Dragon":           return new Dragon();
            default: throw new IllegalStateException("Unknown species: " + species);
        }
    }

    /** Every species in the game, from Common to Mythical. */
    public static java.util.ArrayList<String> allSpecies() {
        java.util.ArrayList<String> list = new java.util.ArrayList<String>();
        for (String[] pool : SPECIES_BY_RARITY) for (String s : pool) list.add(s);
        return list;
    }

    /** The rarity a species belongs to, or null if there is no such species. */
    public static Rarity rarityOf(String species) {
        Rarity[] all = Rarity.values();
        for (int i = 0; i < SPECIES_BY_RARITY.length; i++) {
            for (String s : SPECIES_BY_RARITY[i]) if (s.equals(species)) return all[i];
        }
        return null;
    }

    /** The pets that can hatch from eggs of this rarity (used by the egg roller for its look-alikes). */
    public static String[] speciesOf(Rarity rarity) {
        return SPECIES_BY_RARITY[rarity.ordinal()].clone();
    }

    public String getSpecies() { return species; }
    public int getEggId() { return eggId; }
    @Override public Rarity getRarity() { return rarity; }
    @Override public int getBonusPoints() { return bonusPoints; }
    @Override public boolean isClaimed() { return isClaimed; }
    public boolean isHatched() { return isHatched; }

    /** Egg image file inside the assets folder, e.g. "dog_egg.png". */
    public String getSpriteFile() { return Pet.fileKey(species) + "_egg.png"; }

    @Override
    public String toString() {
        return "Egg #" + eggId + " - " + rarity.getLabel() + " Egg (+" + bonusPoints + " bonus pts)";
    }
}
