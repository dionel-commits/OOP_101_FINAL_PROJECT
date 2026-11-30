package model;

import exceptions.*;
import ui.*;
import data.*;

/**
 * Abstract parent for every question type (Inheritance).
 * Subclasses decide how a question is shown and how an answer is checked (Polymorphism).
 */
public abstract class Question {
    private final String text;
    private final Difficulty difficulty;
    private final String explanation;

    protected Question(String text, Difficulty difficulty, String explanation) {
        this.text = text;
        this.difficulty = difficulty;
        this.explanation = explanation;
    }

    public String getText() { return text; }
    public Difficulty getDifficulty() { return difficulty; }
    public String getExplanation() { return explanation; }
    public int getPoints() { return difficulty.getPoints(); }

    /** The full text to print, including the answer choices. */
    public abstract String display();

    /** @return true if correct; throws if the input is not a valid choice. */
    public abstract boolean checkAnswer(String input) throws InvalidAnswerException;

    public abstract String getCorrectAnswer();
}
