package com.spipl.quiz.service;

import com.spipl.quiz.db.DBConnection;
import com.spipl.quiz.model.Option;
import com.spipl.quiz.model.Question;
import com.spipl.quiz.model.Student;
import com.spipl.quiz.model.Submission;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class QuizService {
    public List<Question> loadQuestions() throws SQLException {
        String sql = """
                SELECT q.id AS question_id,
                       q.category,
                       q.difficulty,
                       q.question_text,
                       o.id AS option_id,
                       o.option_label,
                       o.option_text,
                       o.is_correct
                FROM questions q
                JOIN options o ON o.question_id = q.id
                ORDER BY q.id, o.option_label
                """;

        Map<Integer, Question> questionMap = new LinkedHashMap<>();

        try (
                Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet resultSet = statement.executeQuery()
        ) {
            while (resultSet.next()) {
                int questionId = resultSet.getInt("question_id");
                Question question = questionMap.get(questionId);

                if (question == null) {
                    question = new Question(
                            questionId,
                            resultSet.getString("category"),
                            resultSet.getString("difficulty"),
                            resultSet.getString("question_text")
                    );
                    questionMap.put(questionId, question);
                }

                question.addOption(new Option(
                        resultSet.getInt("option_id"),
                        questionId,
                        resultSet.getString("option_label"),
                        resultSet.getString("option_text"),
                        resultSet.getBoolean("is_correct")
                ));
            }
        }

        return new ArrayList<>(questionMap.values());
    }

    public List<String> getQuestionCountsByCategory() throws SQLException {
        String sql = """
                SELECT category, COUNT(*) AS question_count
                FROM questions
                GROUP BY category
                """;

        List<String> counts = new ArrayList<>();

        try (
                Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet resultSet = statement.executeQuery()
        ) {
            while (resultSet.next()) {
                counts.add(resultSet.getString("category") + ": " + resultSet.getInt("question_count"));
            }
        }

        return counts;
    }

    public Student createStudent(String name) throws SQLException {
        String sql = "INSERT INTO students (name) VALUES (?)";

        try (
                Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)
        ) {
            statement.setString(1, name);
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return new Student(keys.getInt(1), name);
                }
            }
        }

        throw new SQLException("Could not create student.");
    }

    public int saveSubmission(
            Student student,
            ScoreResult scoreResult,
            int timeTakenSeconds,
            List<Question> questions,
            Map<Integer, Integer> selectedOptionIds
    ) throws SQLException {
        String submissionSql = """
                INSERT INTO submissions (student_id, score, total_questions, percentage, time_taken_seconds)
                VALUES (?, ?, ?, ?, ?)
                """;

        String answerSql = """
                INSERT INTO submission_answers (submission_id, question_id, selected_option_id, is_correct)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);

            try (
                    PreparedStatement submissionStatement = connection.prepareStatement(
                            submissionSql,
                            Statement.RETURN_GENERATED_KEYS
                    );
                    PreparedStatement answerStatement = connection.prepareStatement(answerSql)
            ) {
                submissionStatement.setInt(1, student.getId());
                submissionStatement.setInt(2, scoreResult.getScore());
                submissionStatement.setInt(3, scoreResult.getTotalQuestions());
                submissionStatement.setDouble(4, scoreResult.getPercentage());
                submissionStatement.setInt(5, timeTakenSeconds);
                submissionStatement.executeUpdate();

                int submissionId;
                try (ResultSet keys = submissionStatement.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new SQLException("Could not save submission.");
                    }
                    submissionId = keys.getInt(1);
                }

                for (Question question : questions) {
                    Integer selectedOptionId = selectedOptionIds.get(question.getId());
                    boolean correct = isSelectedAnswerCorrect(question, selectedOptionId);

                    answerStatement.setInt(1, submissionId);
                    answerStatement.setInt(2, question.getId());
                    if (selectedOptionId == null) {
                        answerStatement.setNull(3, java.sql.Types.INTEGER);
                    } else {
                        answerStatement.setInt(3, selectedOptionId);
                    }
                    answerStatement.setBoolean(4, correct);
                    answerStatement.addBatch();
                }

                answerStatement.executeBatch();
                connection.commit();
                return submissionId;
            } catch (SQLException exception) {
                connection.rollback();
                throw exception;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    public List<Submission> loadLeaderboardSubmissions() throws SQLException {
        String sql = """
                SELECT s.id,
                       st.name,
                       s.score,
                       s.total_questions,
                       s.percentage,
                       s.time_taken_seconds,
                       s.submitted_at
                FROM submissions s
                JOIN students st ON st.id = s.student_id
                """;

        List<Submission> submissions = new ArrayList<>();

        try (
                Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet resultSet = statement.executeQuery()
        ) {
            while (resultSet.next()) {
                submissions.add(new Submission(
                        resultSet.getInt("id"),
                        resultSet.getString("name"),
                        resultSet.getInt("score"),
                        resultSet.getInt("total_questions"),
                        resultSet.getDouble("percentage"),
                        resultSet.getInt("time_taken_seconds"),
                        resultSet.getString("submitted_at")
                ));
            }
        }

        return submissions;
    }

    private boolean isSelectedAnswerCorrect(Question question, Integer selectedOptionId) {
        if (selectedOptionId == null) {
            return false;
        }

        for (Option option : question.getOptions()) {
            if (option.getId() == selectedOptionId && option.isCorrect()) {
                return true;
            }
        }

        return false;
    }
}
