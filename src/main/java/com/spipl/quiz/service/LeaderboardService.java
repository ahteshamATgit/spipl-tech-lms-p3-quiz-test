package com.spipl.quiz.service;

import com.spipl.quiz.algorithm.LeaderboardSorter;
import com.spipl.quiz.model.Submission;

import java.sql.SQLException;
import java.util.List;

public class LeaderboardService {
    private final QuizService quizService;
    private final LeaderboardSorter leaderboardSorter;

    public LeaderboardService(QuizService quizService) {
        this.quizService = quizService;
        this.leaderboardSorter = new LeaderboardSorter();
    }

    public List<Submission> getSortedLeaderboard() throws SQLException {
        List<Submission> submissions = quizService.loadLeaderboardSubmissions();
        return leaderboardSorter.sort(submissions);
    }
}
