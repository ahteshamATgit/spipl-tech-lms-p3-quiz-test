package com.spipl.quiz.model;

public class Submission {
    private final int id;
    private final String studentName;
    private final int score;
    private final int totalQuestions;
    private final double percentage;
    private final int timeTakenSeconds;
    private final String submittedAt;

    public Submission(
            int id,
            String studentName,
            int score,
            int totalQuestions,
            double percentage,
            int timeTakenSeconds,
            String submittedAt
    ) {
        this.id = id;
        this.studentName = studentName;
        this.score = score;
        this.totalQuestions = totalQuestions;
        this.percentage = percentage;
        this.timeTakenSeconds = timeTakenSeconds;
        this.submittedAt = submittedAt;
    }

    public int getId() {
        return id;
    }

    public String getStudentName() {
        return studentName;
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

    public int getTimeTakenSeconds() {
        return timeTakenSeconds;
    }

    public String getSubmittedAt() {
        return submittedAt;
    }
}
