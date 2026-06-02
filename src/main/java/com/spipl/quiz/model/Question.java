package com.spipl.quiz.model;

import java.util.ArrayList;
import java.util.List;

public class Question {
    private final int id;
    private final String category;
    private final String difficulty;
    private final String text;
    private final List<Option> options;

    public Question(int id, String category, String difficulty, String text) {
        this.id = id;
        this.category = category;
        this.difficulty = difficulty;
        this.text = text;
        this.options = new ArrayList<>();
    }

    public int getId() {
        return id;
    }

    public String getCategory() {
        return category;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public String getText() {
        return text;
    }

    public List<Option> getOptions() {
        return options;
    }

    public void addOption(Option option) {
        options.add(option);
    }

    public Option findOptionByLabel(String label) {
        for (Option option : options) {
            if (option.getLabel().equalsIgnoreCase(label)) {
                return option;
            }
        }
        return null;
    }
}
