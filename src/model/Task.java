package model;

import exceptions.*;
import ui.*;
import data.*;

/**
 * One task on the Tasks board. A task reads a number from the player (its "meter"); when the
 * meter reaches the goal the task is done and the player can claim a random egg for it.
 */
public class Task {
    /** Reads the player's current progress for one task. */
    public interface Meter {
        int read(Player player);
    }

    private final String id;
    private final String title;
    private final String description;
    private final int goal;
    private final double luck;      // 0 - 100: better luck = better odds for rare eggs
    private final Meter meter;

    public Task(String id, String title, String description, int goal, double luck, Meter meter) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.goal = goal;
        this.luck = luck;
        this.meter = meter;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public int getGoal() { return goal; }
    public double getLuck() { return luck; }

    /** Progress shown to the player, never above the goal. */
    public int progress(Player player) { return Math.min(goal, meter.read(player)); }

    public boolean isDone(Player player) { return meter.read(player) >= goal; }
}
