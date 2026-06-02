package com.spipl.quiz.algorithm;

import com.spipl.quiz.model.Submission;

import java.util.ArrayList;
import java.util.List;

public class LeaderboardSorter {
    public List<Submission> sort(List<Submission> submissions) {
        if (submissions.size() <= 1) {
            return new ArrayList<>(submissions);
        }

        int mid = submissions.size() / 2;
        List<Submission> left = sort(new ArrayList<>(submissions.subList(0, mid)));
        List<Submission> right = sort(new ArrayList<>(submissions.subList(mid, submissions.size())));

        return merge(left, right);
    }

    private List<Submission> merge(List<Submission> left, List<Submission> right) {
        List<Submission> sorted = new ArrayList<>();
        int i = 0;
        int j = 0;

        while (i < left.size() && j < right.size()) {
            if (shouldComeBefore(left.get(i), right.get(j))) {
                sorted.add(left.get(i));
                i++;
            } else {
                sorted.add(right.get(j));
                j++;
            }
        }

        while (i < left.size()) {
            sorted.add(left.get(i));
            i++;
        }

        while (j < right.size()) {
            sorted.add(right.get(j));
            j++;
        }

        return sorted;
    }

    private boolean shouldComeBefore(Submission first, Submission second) {
        if (first.getScore() != second.getScore()) {
            return first.getScore() > second.getScore();
        }

        if (first.getTimeTakenSeconds() != second.getTimeTakenSeconds()) {
            return first.getTimeTakenSeconds() < second.getTimeTakenSeconds();
        }

        return first.getStudentName().compareToIgnoreCase(second.getStudentName()) <= 0;
    }
}
