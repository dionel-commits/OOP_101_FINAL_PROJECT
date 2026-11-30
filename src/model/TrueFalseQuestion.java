package model;

import exceptions.*;
import ui.*;
import data.*;

/** A True / False question. Accepts T, F, true or false. */
public class TrueFalseQuestion extends Question {
    private final boolean answer;

    public TrueFalseQuestion(String text, Difficulty difficulty, boolean answer, String explanation) {
        super(text, difficulty, explanation);
        this.answer = answer;
    }

    @Override
    public String display() {
        return getText() + "\n   (T) True    (F) False\n";
    }

    @Override
    public boolean checkAnswer(String input) throws InvalidAnswerException {
        if (input == null) {
            throw new InvalidAnswerException("Please type T or F.");
        }
        String s = input.trim().toLowerCase();
        if (s.equals("t") || s.equals("true")) {
            return answer;
        }
        if (s.equals("f") || s.equals("false")) {
            return !answer;
        }
        throw new InvalidAnswerException("\"" + input.trim() + "\" is not valid. Type T or F.");
    }

    @Override
    public String getCorrectAnswer() {
        return answer ? "True" : "False";
    }
}
