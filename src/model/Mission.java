package model;

import exceptions.*;
import ui.*;
import data.*;

import java.util.ArrayList;
import java.util.Comparator;

/**
 * A coding mission: a set of questions on one topic, ordered from easy to hard
 * (Logic Ladder). Finishing it earns the player an egg.
 */
public class Mission {
    private final int missionId;
    private final String title;
    private final String topic;
    private final Difficulty difficulty;
    private final int requiredLevel;
    private final ArrayList<Question> questions;

    private int currentIndex;
    private int score;
    private int correctCount;
    private boolean completed;

    public Mission(int missionId, String title, String topic, Difficulty difficulty,
                   int requiredLevel, ArrayList<Question> questions) {
        this.missionId = missionId;
        this.title = title;
        this.topic = topic;
        this.difficulty = difficulty;
        this.requiredLevel = requiredLevel;
        this.questions = new ArrayList<Question>(questions);
        // Logic Ladder: questions get progressively harder (stable sort keeps authored order).
        this.questions.sort(Comparator.comparingInt(q -> q.getDifficulty().ordinal()));
    }

    /** Resets progress so the mission can be played (or replayed) from question 1. */
    public void startMission() {
        currentIndex = 0;
        score = 0;
        correctCount = 0;
        completed = false;
    }

    public Question getCurrentQuestion() {
        if (completed) {
            throw new IllegalStateException("The mission is already finished.");
        }
        return questions.get(currentIndex);
    }

    /**
     * Checks the answer to the current question and moves on if it was a valid answer.
     * An invalid answer throws and does NOT use up the question.
     */
    public boolean checkAnswer(String input) throws InvalidAnswerException {
        Question q = getCurrentQuestion();
        boolean correct = q.checkAnswer(input);
        if (correct) {
            score += q.getPoints();
            correctCount++;
        }
        currentIndex++;
        if (currentIndex >= questions.size()) {
            completed = true;
        }
        return correct;
    }

    public int calculateScore() { return score; }

    public int getMaxScore() {
        int total = 0;
        for (Question q : questions) {
            total += q.getPoints();
        }
        return total;
    }

    public double getScorePercent() { return 100.0 * score / getMaxScore(); }
    public boolean isCompleted() { return completed; }

    public int getMissionId() { return missionId; }
    public String getTitle() { return title; }
    public String getTopic() { return topic; }
    public Difficulty getDifficulty() { return difficulty; }
    public int getRequiredLevel() { return requiredLevel; }
    public int getQuestionCount() { return questions.size(); }
    public int getCurrentNumber() { return Math.min(currentIndex + 1, questions.size()); }
    public int getCorrectCount() { return correctCount; }
}
