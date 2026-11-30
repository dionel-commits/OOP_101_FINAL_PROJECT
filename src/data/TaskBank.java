package data;

import model.*;
import exceptions.*;
import ui.*;

import java.util.ArrayList;

/** Every task on the Tasks board. Finish one, press Claim, and roll a random egg. */
public final class TaskBank {
    private TaskBank() { }

    private static void add(ArrayList<Task> list, String id, String title, String desc, int goal,
                            double luck, Task.Meter meter) {
        list.add(new Task(id, title, desc, goal, luck, meter));
    }

    /** "Complete Level N" tasks look at one level of the map. */
    private static void level(ArrayList<Task> list, int n, String name, double luck) {
        add(list, "level" + n, "Complete Level " + n, "Clear " + name + " (Level " + n + ")", 1, luck,
                p -> p.hasClearedLevel(n) ? 1 : 0);
    }

    public static ArrayList<Task> createTasks() {
        ArrayList<Task> t = new ArrayList<Task>();

        // --- levels on the maps
        level(t, 1, "Variable Valley", 20);
        level(t, 2, "Conditional Cave", 20);
        level(t, 4, "Array Archipelago", 30);
        level(t, 6, "Debug Dungeon", 35);
        level(t, 10, "Class Castle", 45);
        level(t, 16, "Exception Keep", 60);
        level(t, 17, "ArrayList Alps", 60);
        level(t, 26, "Boss Tower", 90);
        add(t, "map1", "Meadow Master", "Clear every level on Map 1 (Green Meadow)", 16, 75,
                p -> p.countClearedLevels(1, 16));
        add(t, "map2", "Frost Conqueror", "Clear every level on Map 2 (Frostpeak)", 10, 95,
                p -> p.countClearedLevels(17, 26));

        // --- missions and scores
        add(t, "first", "First Steps", "Complete a mission", 1, 15, p -> p.getMissionsCompleted());
        add(t, "five", "Mission Master", "Complete 5 missions", 5, 30, p -> p.getMissionsCompleted());
        add(t, "fifteen", "Quest Veteran", "Complete 15 missions", 15, 55, p -> p.getMissionsCompleted());
        add(t, "explorer", "Level Explorer", "Clear 8 different levels", 8, 45, p -> p.countClearedLevels(1, 99));
        add(t, "perfect", "Perfectionist", "Finish a mission with every answer right", 1, 50, p -> p.getPerfectMissions());
        add(t, "perfect5", "Flawless", "Finish 5 missions with every answer right", 5, 75, p -> p.getPerfectMissions());
        add(t, "score500", "Score Hunter", "Reach 500 total points", 500, 40, p -> p.getScore());
        add(t, "score1500", "Point Tycoon", "Reach 1500 total points", 1500, 70, p -> p.getScore());
        add(t, "lv5", "Rising Coder", "Reach player level 5", 5, 35, p -> p.getLevel());
        add(t, "lv10", "Code Wizard", "Reach player level 10", 10, 65, p -> p.getLevel());

        // --- pets
        add(t, "friend", "New Friend", "Hatch your first pet", 1, 15, p -> p.getPetCollection().size());
        add(t, "collector", "Collector", "Own 5 pets", 5, 35, p -> p.getPetCollection().size());
        add(t, "zoo", "Zoo Keeper", "Own 10 pets", 10, 60, p -> p.getPetCollection().size());
        add(t, "species4", "Species Hunter", "Own 4 different kinds of pet", 4, 50, p -> p.getSpeciesOwned());
        add(t, "species8", "Wild Collector", "Own 8 different kinds of pet", 8, 70, p -> p.getSpeciesOwned());
        add(t, "zoo16", "Complete Zoo", "Own all " + Reward.allSpecies().size() + " kinds of pet", Reward.allSpecies().size(), 95,
                p -> p.getSpeciesOwned());
        add(t, "legend", "Rare Find", "Own a Legendary (or better) pet", 1, 55,
                p -> p.countPetsOfRarityAtLeast(Rarity.LEGENDARY));
        add(t, "mythic", "Mythical Magic", "Own a Mythical (or better) pet", 1, 75,
                p -> p.countPetsOfRarityAtLeast(Rarity.MYTHICAL));
        add(t, "pair", "Mythical Pair", "Own both Mythical pets: Kitsune and Dragon", 2, 90,
                p -> (p.ownsSpecies("Kitsune") ? 1 : 0) + (p.ownsSpecies("Dragon") ? 1 : 0));
        add(t, "uncommon", "Good Catch", "Own an Uncommon (or better) pet", 1, 25,
                p -> p.countPetsOfRarityAtLeast(Rarity.UNCOMMON));
        add(t, "train3", "Pet Trainer", "Raise a pet to level 3", 3, 30, p -> p.getHighestPetLevel());
        add(t, "train6", "Master Trainer", "Raise a pet to level 6", 6, 60, p -> p.getHighestPetLevel());

        // --- shop
        add(t, "feed5", "Snack Time", "Feed your pets 5 treats", 5, 25, p -> p.getTreatsFed());
        add(t, "feed20", "Gourmet Keeper", "Feed your pets 20 treats", 20, 55, p -> p.getTreatsFed());
        add(t, "rich", "Pocket Full of Coins", "Hold 150 coins at once", 150, 40, p -> p.getCoins());
        return t;
    }
}
