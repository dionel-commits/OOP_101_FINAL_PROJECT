package model;

import exceptions.*;
import ui.*;
import data.*;

import java.io.Serializable;

/**
 * Abstract parent of every pet (Inheritance + Abstraction).
 * Shared data (name, rarity, level, xp) is private (Encapsulation);
 * subclasses override makeSound() and showAbility() (Polymorphism).
 */
public abstract class Pet implements Serializable {
    private static final long serialVersionUID = 1L;
    public static final int MAX_LEVEL = 10;

    private String name;
    private final String species;
    private final Rarity rarity;
    private int level = 1;
    private int xp = 0;

    protected Pet(String species, Rarity rarity) {
        this.species = species;
        this.name = species;
        this.rarity = rarity;
    }

    public abstract String makeSound();
    public abstract String showAbility();

    public String getName() { return name; }
    public String getSpecies() { return species; }
    /** The rarity comes from the species table, so old save files get the current rarity too. */
    public Rarity getRarity() {
        Rarity current = Reward.rarityOf(species);
        return current != null ? current : rarity;
    }
    public int getLevel() { return level; }
    public int getXp() { return xp; }
    public int getXpToNextLevel() { return level * 20; }

    /** Image file for this pet inside the assets folder, e.g. "dog.png". */
    public String getSpriteFile() { return fileKey(species) + ".png"; }

    /** File-name form of a species name: "Philippine Eagle" becomes "philippine_eagle", "T-Rex" becomes "t_rex". */
    public static String fileKey(String species) {
        return species.toLowerCase().replaceAll("[^a-z0-9]+", "_");
    }

    public void setName(String newName) {
        if (newName != null && !newName.trim().isEmpty()) {
            this.name = newName.trim();
        }
    }

    /** Feeds a treat and returns how many levels the pet gained (Buddy Bloom). */
    public int feed(Treat treat) {
        if (level >= MAX_LEVEL) {
            return 0;
        }
        xp += treat.getXp();
        int gained = 0;
        while (level < MAX_LEVEL && xp >= getXpToNextLevel()) {
            xp -= getXpToNextLevel();
            level++;
            gained++;
        }
        if (level >= MAX_LEVEL) {
            xp = 0;
        }
        return gained;
    }

    @Override
    public String toString() {
        return name + " the " + species + " [" + rarity.getLabel() + "] Lv." + level
                + (level >= MAX_LEVEL ? " (MAX)" : " (" + xp + "/" + getXpToNextLevel() + " XP)");
    }
}
