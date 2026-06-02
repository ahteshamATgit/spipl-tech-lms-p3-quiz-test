package com.spipl.quiz.model;

public class Option {
    private final int id;
    private final int questionId;
    private final String label;
    private final String text;
    private final boolean correct;

    public Option(int id, int questionId, String label, String text, boolean correct) {
        this.id = id;
        this.questionId = questionId;
        this.label = label;
        this.text = text;
        this.correct = correct;
    }

    public int getId() {
        return id;
    }

    public int getQuestionId() {
        return questionId;
    }

    public String getLabel() {
        return label;
    }

    public String getText() {
        return text;
    }

    public boolean isCorrect() {
        return correct;
    }
}
