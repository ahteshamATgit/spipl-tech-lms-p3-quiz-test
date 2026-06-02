package com.spipl.quiz.service;

import com.spipl.quiz.model.Option;
import com.spipl.quiz.model.Question;

import java.util.List;
import java.util.Map;

public class ScoringService {
    public ScoreResult calculateScore(List<Question> questions, Map<Integer, Integer> selectedOptionIds) {
        int score = 0;

        for (Question question : questions) {
            Integer selectedOptionId = selectedOptionIds.get(question.getId());
            if (selectedOptionId == null) {
                continue;
            }

            for (Option option : question.getOptions()) {
                if (option.getId() == selectedOptionId && option.isCorrect()) {
                    score++;
                    break;
                }
            }
        }

        return new ScoreResult(score, questions.size());
    }
}
