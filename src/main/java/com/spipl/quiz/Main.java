package com.spipl.quiz;

import com.spipl.quiz.algorithm.FisherYates;
import com.spipl.quiz.html.HtmlGenerator;
import com.spipl.quiz.model.Option;
import com.spipl.quiz.model.Question;
import com.spipl.quiz.model.Student;
import com.spipl.quiz.model.Submission;
import com.spipl.quiz.service.LeaderboardService;
import com.spipl.quiz.service.QuizService;
import com.spipl.quiz.service.ScoreResult;
import com.spipl.quiz.service.ScoringService;

import java.nio.file.Path;
import java.sql.SQLException;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Main {
    private static final int QUESTION_COUNT = 10;
    private static final int TIME_LIMIT_MINUTES = 10;
    private static final Path LEADERBOARD_PATH = Path.of("output", "leaderboard.html");

    public static void main(String[] args) {
        QuizService quizService = new QuizService();
        LeaderboardService leaderboardService = new LeaderboardService(quizService);
        ScoringService scoringService = new ScoringService();
        HtmlGenerator htmlGenerator = new HtmlGenerator();
        FisherYates fisherYates = new FisherYates();

        try (Scanner scanner = new Scanner(System.in)) {
            System.out.println("=== LMS P3 Quiz / Examination Engine ===");
            printCategoryCounts(quizService);

            System.out.print("Enter student name: ");
            String studentName = scanner.nextLine().trim();
            while (studentName.isBlank()) {
                System.out.print("Name cannot be empty. Enter student name: ");
                studentName = scanner.nextLine().trim();
            }

            Student student = quizService.createStudent(studentName);
            List<Question> questionBank = quizService.loadQuestions();
            List<Question> quizQuestions = fisherYates.pickRandomItems(questionBank, QUESTION_COUNT);

            if (quizQuestions.isEmpty()) {
                System.out.println("No questions found. Please run database/schema.sql and database/seed.sql first.");
                return;
            }

            Map<Integer, Integer> selectedOptionIds = runQuiz(scanner, quizQuestions);
            int timeTakenSeconds = calculateTimeTakenSeconds(selectedOptionIds);
            ScoreResult scoreResult = scoringService.calculateScore(quizQuestions, selectedOptionIds);

            quizService.saveSubmission(student, scoreResult, timeTakenSeconds, quizQuestions, selectedOptionIds);
            List<Submission> leaderboard = leaderboardService.getSortedLeaderboard();
            htmlGenerator.writeLeaderboard(leaderboard, LEADERBOARD_PATH);

            System.out.println();
            System.out.println("Quiz submitted.");
            System.out.println("Score: " + scoreResult.getScore() + "/" + scoreResult.getTotalQuestions());
            System.out.printf("Percentage: %.2f%%%n", scoreResult.getPercentage());
            System.out.println("Leaderboard updated: " + LEADERBOARD_PATH.toAbsolutePath());
        } catch (SQLException exception) {
            System.out.println("Database error: " + exception.getMessage());
            System.out.println("Check MySQL is running, quiz_db exists, and QUIZ_DB_USER / QUIZ_DB_PASSWORD are correct.");
        } catch (Exception exception) {
            System.out.println("Unexpected error: " + exception.getMessage());
        }
    }

    private static void printCategoryCounts(QuizService quizService) {
        try {
            List<String> counts = quizService.getQuestionCountsByCategory();
            if (!counts.isEmpty()) {
                System.out.println("Question bank:");
                for (String count : counts) {
                    System.out.println("- " + count);
                }
            }
        } catch (SQLException exception) {
            System.out.println("Could not read category counts yet: " + exception.getMessage());
        }
    }

    private static Map<Integer, Integer> runQuiz(Scanner scanner, List<Question> questions) {
        Map<Integer, Integer> selectedOptionIds = new HashMap<>();
        Instant startedAt = Instant.now();
        Instant endsAt = startedAt.plus(Duration.ofMinutes(TIME_LIMIT_MINUTES));

        System.out.println();
        System.out.println("Quiz started: " + questions.size() + " questions, " + TIME_LIMIT_MINUTES + " minutes.");
        System.out.println("Enter A, B, C, or D for each question.");

        for (int i = 0; i < questions.size(); i++) {
            if (Instant.now().isAfter(endsAt)) {
                System.out.println("Time expired. Auto-submitting your quiz.");
                break;
            }

            Question question = questions.get(i);
            System.out.println();
            System.out.println("Question " + (i + 1) + ": " + question.getText());
            for (Option option : question.getOptions()) {
                System.out.println(option.getLabel() + ". " + option.getText());
            }

            System.out.print("Your answer: ");
            String answer = scanner.nextLine().trim();

            Option selectedOption = question.findOptionByLabel(answer);
            while (selectedOption == null && Instant.now().isBefore(endsAt)) {
                System.out.print("Please enter A, B, C, or D: ");
                answer = scanner.nextLine().trim();
                selectedOption = question.findOptionByLabel(answer);
            }

            if (selectedOption != null) {
                selectedOptionIds.put(question.getId(), selectedOption.getId());
            }
        }

        selectedOptionIds.put(-1, (int) Duration.between(startedAt, Instant.now()).toSeconds());
        return selectedOptionIds;
    }

    private static int calculateTimeTakenSeconds(Map<Integer, Integer> selectedOptionIds) {
        Integer timeTaken = selectedOptionIds.remove(-1);
        if (timeTaken == null) {
            return TIME_LIMIT_MINUTES * 60;
        }

        return Math.min(timeTaken, TIME_LIMIT_MINUTES * 60);
    }
}
