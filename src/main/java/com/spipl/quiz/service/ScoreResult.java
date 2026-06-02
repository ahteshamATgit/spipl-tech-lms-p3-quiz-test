package com.spipl.quiz.service;

public class ScoreResult {
    private final int score;
    private final int totalQuestions;
    private final double percentage;

    public ScoreResult(int score, int totalQuestions) {
        this.score = score;
        this.totalQuestions = totalQuestions;
        this.percentage = totalQuestions == 0 ? 0 : (score * 100.0) / totalQuestions;
    }

    public int getScore() {
        return score;
    }

    public int getTotalQuestions() {
        return totalQuestions;
    }

    public double getPercentage() {
        return percentage;
    }
}
