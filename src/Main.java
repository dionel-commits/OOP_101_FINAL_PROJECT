import model.*;
import exceptions.*;
import ui.*;
import data.*;
import java.awt.GraphicsEnvironment;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Nest & Quest - answer coding missions, earn eggs, hatch and grow collectible pets.
 *
 * Program flow: Start -> Main interface -> Enter profile -> View missions ->
 * Validate input -> Acquire rewards -> Display achievements / eggs / pets -> Exit
 */
public class Main {
    private static final Scanner INPUT = new Scanner(System.in);
    private static final ArrayList<Mission> MISSIONS = QuestionBank.createMissions();
    private static Player player;

    public static void main(String[] args) {
        boolean wantConsole = false;
        for (String a : args) {
            if (a.equals("--console")) {
                wantConsole = true;
            }
        }
        if (!wantConsole && !GraphicsEnvironment.isHeadless()) {
            javax.swing.SwingUtilities.invokeLater(GameGUI::launch);   // window interface
            return;
        }
        showTitle();
        player = enterProfile();

        boolean running = true;
        while (running) {
            showMainMenu();
            switch (readInt("Choose an option: ", 1, 6)) {
                case 1: playMission(); break;
                case 2: hatchEgg(); break;
                case 3: buddyBloom(); break;
                case 4: showProgress(); break;
                case 5:
                    System.out.println("Pictures are now " + (ImageViewer.toggle() ? "ON" : "OFF") + ".");
                    break;
                case 6: running = false; break;
                default: break;
            }
        }
        SaveManager.save(player);
        System.out.println("\nProgress saved. Keep practicing, " + player.getUsername() + "! Bye!");
    }

    // ------------------------------------------------------------------ screens

    private static void showTitle() {
        System.out.println("==========================================");
        System.out.println("            NEST & QUEST");
        System.out.println("   Code missions. Earn eggs. Hatch pets.");
        System.out.println("==========================================");
    }

    private static Player enterProfile() {
        String name = "";
        while (name.isEmpty()) {
            String raw = readLine("Enter your username (letters/numbers, max 16): ");
            if (raw.matches("[A-Za-z0-9_]{1,16}")) {
                name = raw;
            } else {
                System.out.println("  Invalid username. Use only letters, numbers or _ (1-16 characters).");
            }
        }
        if (SaveManager.exists(name)) {
            Player loaded = SaveManager.load(name);
            if (loaded != null) {
                System.out.println("Welcome back, " + name + "! Your progress was loaded.");
                return loaded;
            }
        }
        System.out.println("Welcome, " + name + "! You start with 30 coins. Good luck!");
        return new Player(name);
    }

    private static void showMainMenu() {
        System.out.println("\n==== MAIN MENU ====  Lv." + player.getLevel() + " | Score " + player.getScore()
                + " | Coins " + player.getCoins() + " | Eggs " + player.getEggInventory().size()
                + " | Pets " + player.getPetCollection().size());
        System.out.println("  1. Missions (Logic Ladder & Quest Forge)");
        System.out.println("  2. Hatch an egg (Prism Eggs)");
        System.out.println("  3. Treat shop & pet growth (Buddy Bloom)");
        System.out.println("  4. My collection & achievements");
        System.out.println("  5. Pictures ON/OFF (currently " + (ImageViewer.isEnabled() ? "ON" : "OFF") + ")");
        System.out.println("  6. Save & exit");
    }

    // ------------------------------------------------------------------ missions

    private static void playMission() {
        System.out.println("\n---- MISSIONS ----");
        for (int i = 0; i < MISSIONS.size(); i++) {
            Mission m = MISSIONS.get(i);
            boolean locked = player.getLevel() < m.getRequiredLevel();
            System.out.println("  " + (i + 1) + ". " + m.getTitle() + " - " + m.getTopic()
                    + " [" + m.getDifficulty().getLabel() + ", " + m.getQuestionCount() + " questions]"
                    + (locked ? "  (LOCKED: reach level " + m.getRequiredLevel() + ")" : ""));
        }
        int pick = readInt("Pick a mission (0 to go back): ", 0, MISSIONS.size());
        if (pick == 0) {
            return;
        }
        Mission mission = MISSIONS.get(pick - 1);
        if (player.getLevel() < mission.getRequiredLevel()) {
            System.out.println("That mission is locked. Reach level " + mission.getRequiredLevel()
                    + " first (you are level " + player.getLevel() + ").");
            return;
        }

        System.out.println("\n>>> " + mission.getTitle() + " <<<   Questions get harder as you climb!");
        mission.startMission();
        while (!mission.isCompleted()) {
            Question q = mission.getCurrentQuestion();
            System.out.println("\nQuestion " + mission.getCurrentNumber() + "/" + mission.getQuestionCount()
                    + "  [" + q.getDifficulty().getLabel() + ", " + q.getPoints() + " pts]");
            System.out.println(q.display());

            boolean answered = false;
            while (!answered) {
                String answer = readLine("Your answer: ");
                try {
                    boolean correct = mission.checkAnswer(answer);
                    answered = true;
                    if (correct) {
                        System.out.println("  Correct! +" + q.getPoints() + " pts. " + q.getExplanation());
                    } else {
                        System.out.println("  Not quite. The answer was " + q.getCorrectAnswer());
                        System.out.println("  Why: " + q.getExplanation());
                    }
                } catch (InvalidAnswerException e) {
                    System.out.println("  [!] " + e.getMessage());   // ask again; question not used up
                }
            }
        }

        System.out.printf("%nMission complete! You got %d/%d right: %d/%d points (%.0f%%).%n",
                mission.getCorrectCount(), mission.getQuestionCount(),
                mission.calculateScore(), mission.getMaxScore(), mission.getScorePercent());

        Reward egg = player.completeMission(mission);
        System.out.println("REWARD: you earned a " + egg.getRarity().getLabel().toUpperCase()
                + " egg! (+" + egg.getBonusPoints() + " bonus points)");
        ImageViewer.show("New egg!", egg.getRarity().getLabel() + " Egg #" + egg.getEggId(), egg.getSpriteFile());
        printNotices();
        SaveManager.save(player);
    }

    private static void printNotices() {
        List<String> notices = player.drainNotices();
        for (String n : notices) {
            System.out.println("*** " + n + " ***");
        }
    }

    // ------------------------------------------------------------------ hatching

    private static void hatchEgg() {
        try {
            List<Reward> eggs = player.getEggInventory();
            if (eggs.isEmpty()) {
                throw new NoEggAvailableException("You have no eggs to hatch. Complete a mission first!");
            }
            System.out.println("\n---- YOUR EGGS ----");
            for (int i = 0; i < eggs.size(); i++) {
                System.out.println("  " + (i + 1) + ". " + eggs.get(i));
            }
            int pick = readInt("Which egg do you want to hatch? (0 to go back): ", 0, eggs.size());
            if (pick == 0) {
                return;
            }
            Pet pet = player.hatchEgg(pick - 1);
            playHatchAnimation();
            System.out.println("\nIt's a " + pet.getRarity().getLabel().toUpperCase() + " " + pet.getSpecies() + "!  "
                    + pet.makeSound());
            System.out.println("Ability - " + pet.showAbility());
            ImageViewer.show("Your new pet!", pet.getRarity().getLabel() + " " + pet.getSpecies(), pet.getSpriteFile());

            String nickname = readLine("Give your pet a name (Enter to keep \"" + pet.getName() + "\"): ");
            pet.setName(nickname);
            System.out.println(pet.getName() + " joined your collection!");
            SaveManager.save(player);
        } catch (NoEggAvailableException e) {
            System.out.println("  [!] " + e.getMessage());
        }
    }

    private static void playHatchAnimation() {
        String[] frames = {
            "     ( o )     The egg wobbles...",
            "     ( o/ )    Crack!",
            "     (\\o/ )    CRACK! CRACK!",
            "    \\ (*) /    Something is hatching..."
        };
        for (String frame : frames) {
            System.out.println(frame);
            pause(450);
        }
    }

    private static void pause(int millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    // ------------------------------------------------------------------ Buddy Bloom

    private static void buddyBloom() {
        List<Pet> pets = player.getPetCollection();
        if (pets.isEmpty()) {
            System.out.println("\nYou have no pets yet. Hatch an egg first!");
            return;
        }
        System.out.println("\n---- BUDDY BLOOM ---- You have " + player.getCoins() + " coins.");
        for (int i = 0; i < pets.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + pets.get(i));
        }
        int petPick = readInt("Which pet do you want to feed? (0 to go back): ", 0, pets.size());
        if (petPick == 0) {
            return;
        }
        Treat[] treats = Treat.values();
        for (int i = 0; i < treats.length; i++) {
            System.out.println("  " + (i + 1) + ". " + treats[i].getLabel() + " - " + treats[i].getCost()
                    + " coins (+" + treats[i].getXp() + " XP)");
        }
        int treatPick = readInt("Which treat? (0 to go back): ", 0, treats.length);
        if (treatPick == 0) {
            return;
        }
        try {
            Pet pet = pets.get(petPick - 1);
            int gained = player.feedPet(petPick - 1, treats[treatPick - 1]);
            System.out.println("Yum! " + pet.getName() + " enjoyed the " + treats[treatPick - 1].getLabel() + ". "
                    + pet.makeSound());
            if (gained > 0) {
                System.out.println("*** " + pet.getName() + " grew to level " + pet.getLevel() + "! ***");
            }
            SaveManager.save(player);
        } catch (InsufficientFundsException e) {
            System.out.println("  [!] " + e.getMessage() + " Complete missions to earn coins.");
        }
    }

    // ------------------------------------------------------------------ progress

    private static void showProgress() {
        System.out.println();
        player.viewCollection();
        System.out.println("---- Progress ----");
        System.out.println("Level " + player.getLevel() + " | Score " + player.getScore()
                + " | " + player.getPointsToNextLevel() + " pts to next level | Missions done: "
                + player.getMissionsCompleted());
        ArrayList<String> achievements = player.getAchievements();
        System.out.println("Achievements (" + achievements.size() + "):");
        if (achievements.isEmpty()) {
            System.out.println("  none yet - complete a mission!");
        }
        for (String a : achievements) {
            System.out.println("  * " + a);
        }
    }

    // ------------------------------------------------------------------ input helpers

    private static String readLine(String prompt) {
        System.out.print(prompt);
        if (!INPUT.hasNextLine()) {
            System.out.println();
            if (player != null) {
                SaveManager.save(player);
            }
            System.out.println("Input closed. Progress saved. Bye!");
            System.exit(0);
        }
        return INPUT.nextLine().trim();
    }

    /** Keeps asking until the player types a whole number between min and max. */
    private static int readInt(String prompt, int min, int max) {
        while (true) {
            String raw = readLine(prompt);
            try {
                int value = Integer.parseInt(raw);
                if (value < min || value > max) {
                    throw new InvalidAnswerException("Please enter a number from " + min + " to " + max + ".");
                }
                return value;
            } catch (NumberFormatException e) {
                System.out.println("  [!] \"" + raw + "\" is not a number. Try again.");
            } catch (InvalidAnswerException e) {
                System.out.println("  [!] " + e.getMessage());
            }
        }
    }
}
