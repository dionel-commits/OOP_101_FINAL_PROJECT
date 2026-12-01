package model;

import exceptions.*;
import ui.*;
import data.*;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;

/**
 * The user: stores progress, egg inventory and pet collection.
 * All data is private and changed only through methods (Encapsulation), so nobody
 * can give themselves a Divine pet without earning it.
 */
public class Player implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final int POINTS_PER_LEVEL = 100;   // Logic Ascend

    private final String username;
    private int score;
    private int level = 1;
    private int coins = 30;
    private int eggsEarned;
    private int missionsCompleted;
    private final ArrayList<Reward> eggInventory = new ArrayList<Reward>();
    private final ArrayList<Pet> petCollection = new ArrayList<Pet>();
    private final ArrayList<String> notices = new ArrayList<String>();

    // Added later. Old save files do not have these, so they are created on first use (see levels()/claimed()).
    private HashSet<Integer> clearedLevels;
    private HashSet<String> claimedTasks;
    private int perfectMissions;
    private int treatsFed;

    public Player(String username) {
        this.username = username;
    }

    /** Finishes a mission: adds points and coins and returns the egg that was earned. */
    public Reward completeMission(Mission mission) {
        if (!mission.isCompleted()) {
            throw new IllegalStateException("Finish all the questions first.");
        }
        int earned = mission.calculateScore();
        missionsCompleted++;
        levels().add(mission.getMissionId());
        if (mission.getCorrectCount() == mission.getQuestionCount()) perfectMissions++;
        coins += earned / 2;
        Reward egg = Reward.generateReward(++eggsEarned, mission.getScorePercent());
        addScore(earned + egg.claimReward());
        addEgg(egg);
        return egg;
    }

    /** Logic Ascend: every 100 points is a new level, and each level gives an egg. */
    public void addScore(int points) {
        if (points < 0) {
            throw new IllegalArgumentException("Points cannot be negative.");
        }
        score += points;
        while (level < 1 + score / POINTS_PER_LEVEL) {
            level++;
            Rarity prize = (level % 5 == 0) ? Rarity.LEGENDARY : Rarity.RARE;
            Reward levelEgg = Reward.generateReward(++eggsEarned, prize);
            levelEgg.claimReward();               // level-up eggs carry no bonus points
            eggInventory.add(levelEgg);
            coins += 20;
            notices.add("LEVEL UP! You reached level " + level + " - free " + prize.getLabel()
                    + " egg and 20 coins!");
        }
    }

    public void addEgg(Reward egg) {
        eggInventory.add(egg);
    }

    public void addPet(Pet pet) {
        petCollection.add(pet);
    }

    /** Hatches the egg at the given 0-based slot and adds the new pet to the collection. */
    public Pet hatchEgg(int index) throws NoEggAvailableException {
        if (eggInventory.isEmpty()) {
            throw new NoEggAvailableException("You have no eggs to hatch. Complete a mission first!");
        }
        if (index < 0 || index >= eggInventory.size()) {
            throw new NoEggAvailableException("There is no egg in slot " + (index + 1) + ".");
        }
        Reward egg = eggInventory.remove(index);
        Pet pet = egg.hatch();
        addPet(pet);
        return pet;
    }

    /** Buddy Bloom: spend coins on a treat and feed it to a pet. Returns levels gained. */
    public int feedPet(int petIndex, Treat treat) throws InsufficientFundsException {
        if (coins < treat.getCost()) {
            throw new InsufficientFundsException("You need " + treat.getCost() + " coins for a "
                    + treat.getLabel() + " but only have " + coins + ".");
        }
        coins -= treat.getCost();
        treatsFed++;
        return petCollection.get(petIndex).feed(treat);
    }

    /** Shop: buy an egg of the chosen rarity. Its species is still a surprise until it hatches. */
    public Reward buyEgg(Rarity rarity) throws InsufficientFundsException {
        int price = rarity.getEggPrice();
        if (price <= 0) {
            throw new IllegalArgumentException("That egg is not for sale.");
        }
        if (coins < price) {
            throw new InsufficientFundsException("You need " + price + " coins for a " + rarity.getLabel()
                    + " egg but only have " + coins + ".");
        }
        coins -= price;
        Reward egg = Reward.generateReward(++eggsEarned, rarity);
        egg.claimReward();                   // bought eggs carry no bonus points
        eggInventory.add(egg);
        return egg;
    }

    // ------------------------------------------------------------------ levels and tasks

    private HashSet<Integer> levels() {
        if (clearedLevels == null) clearedLevels = new HashSet<Integer>();
        return clearedLevels;
    }

    private HashSet<String> claimed() {
        if (claimedTasks == null) claimedTasks = new HashSet<String>();
        return claimedTasks;
    }

    public boolean hasClearedLevel(int levelNumber) { return levels().contains(levelNumber); }

    /** How many different levels from first to last (inclusive) the player has cleared. */
    public int countClearedLevels(int first, int last) {
        int n = 0;
        for (int id : levels()) if (id >= first && id <= last) n++;
        return n;
    }

    public boolean isTaskClaimed(Task task) { return claimed().contains(task.getId()); }

    /** Claims a finished task and gives a random egg. Its rarity odds depend on the task's luck. */
    public Reward claimTask(Task task) {
        if (!task.isDone(this)) {
            throw new IllegalStateException("That task is not finished yet.");
        }
        if (isTaskClaimed(task)) {
            throw new IllegalStateException("That task was already claimed.");
        }
        claimed().add(task.getId());
        Reward egg = Reward.generateReward(++eggsEarned, task.getLuck());
        egg.claimReward();                   // task eggs carry no bonus points
        eggInventory.add(egg);
        return egg;
    }

    public int getPerfectMissions() { return perfectMissions; }

    public boolean ownsSpecies(String species) { return countSpecies(species) > 0; }

    public int countSpecies(String species) {
        int n = 0;
        for (Pet p : petCollection) if (p.getSpecies().equals(species)) n++;
        return n;
    }
    public int getTreatsFed() { return treatsFed; }

    public int getHighestPetLevel() {
        int best = 0;
        for (Pet p : petCollection) best = Math.max(best, p.getLevel());
        return best;
    }

    public int getSpeciesOwned() {
        HashSet<String> kinds = new HashSet<String>();
        for (Pet p : petCollection) kinds.add(p.getSpecies());
        return kinds.size();
    }

    public int countPetsOfRarityAtLeast(Rarity rarity) {
        int n = 0;
        for (Pet p : petCollection) if (p.getRarity().ordinal() >= rarity.ordinal()) n++;
        return n;
    }

    /** Returns and clears the pending messages (such as level-ups). */
    public List<String> drainNotices() {
        ArrayList<String> copy = new ArrayList<String>(notices);
        notices.clear();
        return copy;
    }

    /** Prints every pet and egg the player owns. */
    public void viewCollection() {
        System.out.println("---- " + username + "'s Collection ----");
        if (petCollection.isEmpty()) {
            System.out.println("Pets: none yet. Hatch an egg!");
        } else {
            System.out.println("Pets (" + petCollection.size() + "):");
            for (int i = 0; i < petCollection.size(); i++) {
                Pet p = petCollection.get(i);
                System.out.println("  " + (i + 1) + ". " + p + "  " + p.makeSound());
                System.out.println("       Ability - " + p.showAbility());
            }
        }
        if (eggInventory.isEmpty()) {
            System.out.println("Eggs: none.");
        } else {
            System.out.println("Eggs (" + eggInventory.size() + "):");
            for (int i = 0; i < eggInventory.size(); i++) {
                System.out.println("  " + (i + 1) + ". " + eggInventory.get(i));
            }
        }
    }

    /** Achievements are worked out from the player's current progress. */
    public ArrayList<String> getAchievements() {
        ArrayList<String> list = new ArrayList<String>();
        if (missionsCompleted >= 1) list.add("First Steps - complete a mission");
        if (missionsCompleted >= 5) list.add("Mission Master - complete 5 missions");
        if (petCollection.size() >= 1) list.add("New Friend - hatch your first pet");
        if (petCollection.size() >= 5) list.add("Collector - own 5 pets");
        if (level >= 5) list.add("Rising Coder - reach level 5");
        boolean legendary = false, mythical = false, trained = false;
        for (Pet p : petCollection) {
            if (p.getRarity().ordinal() >= Rarity.LEGENDARY.ordinal()) legendary = true;
            if (p.getRarity() == Rarity.MYTHICAL) mythical = true;
            if (p.getLevel() >= 3) trained = true;
        }
        if (legendary) list.add("Rare Find - own a Legendary (or better) pet");
        if (mythical) list.add("Mythical Magic - own a Mythical pet");
        if (trained) list.add("Pet Trainer - raise a pet to level 3");
        return list;
    }

    public String getUsername() { return username; }
    public int getScore() { return score; }
    public int getLevel() { return level; }
    public int getCoins() { return coins; }
    public int getMissionsCompleted() { return missionsCompleted; }
    public int getPointsToNextLevel() { return level * POINTS_PER_LEVEL - score; }

    /** Read-only views, so outside code cannot edit the lists directly. */
    public List<Reward> getEggInventory() { return Collections.unmodifiableList(eggInventory); }
    public List<Pet> getPetCollection() { return Collections.unmodifiableList(petCollection); }
}
