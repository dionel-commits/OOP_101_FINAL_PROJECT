package model;

import exceptions.*;
import ui.*;
import data.*;

/** A question with 2 - 4 lettered choices (A, B, C, D). */
public class MultipleChoiceQuestion extends Question {
    private final String[] options;
    private final int correctIndex;

    public MultipleChoiceQuestion(String text, Difficulty difficulty, int correctIndex,
                                  String explanation, String... options) {
        super(text, difficulty, explanation);
        this.options = options;
        this.correctIndex = correctIndex;
    }

    /** The answer choices in order (used by the window interface to draw its buttons). */
    public String[] getOptions() {
        return options.clone();
    }

    @Override
    public String display() {
        StringBuilder sb = new StringBuilder(getText()).append("\n");
        for (int i = 0; i < options.length; i++) {
            sb.append("   ").append((char) ('A' + i)).append(") ").append(options[i]).append("\n");
        }
        return sb.toString();
    }

    @Override
    public boolean checkAnswer(String input) throws InvalidAnswerException {
        char last = (char) ('A' + options.length - 1);
        if (input == null || input.trim().length() != 1) {
            throw new InvalidAnswerException("Please type a single letter from A to " + last + ".");
        }
        char c = Character.toUpperCase(input.trim().charAt(0));
        int chosen = -1;
        if (c >= 'A' && c <= last) {
            chosen = c - 'A';
        } else if (c >= '1' && c < '1' + options.length) {
            chosen = c - '1';
        }
        if (chosen < 0) {
            throw new InvalidAnswerException("\"" + input.trim() + "\" is not a choice. Type A to " + last + ".");
        }
        return chosen == correctIndex;
    }

    @Override
    public String getCorrectAnswer() {
        return (char) ('A' + correctIndex) + ") " + options[correctIndex];
    }
}
