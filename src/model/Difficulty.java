package model;

import exceptions.*;
import ui.*;
import data.*;

/**
 * Difficulty of a question (Logic Ladder). Harder questions are worth more points.
 */
public enum Difficulty {
    EASY("Easy", 10),
    MEDIUM("Medium", 20),
    HARD("Hard", 30);

    private final String label;
    private final int points;

    Difficulty(String label, int points) {
        this.label = label;
        this.points = points;
    }

    public String getLabel() { return label; }
    public int getPoints() { return points; }
}
