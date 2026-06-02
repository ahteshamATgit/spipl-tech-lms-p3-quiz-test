package com.spipl.quiz.html;

import com.spipl.quiz.model.Submission;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class HtmlGenerator {
    public void writeLeaderboard(List<Submission> submissions, Path outputPath) throws IOException {
        Files.createDirectories(outputPath.getParent());

        StringBuilder html = new StringBuilder();
        html.append("""
                <!DOCTYPE html>
                <html lang="en">
                <head>
                    <meta charset="UTF-8">
                    <meta name="viewport" content="width=device-width, initial-scale=1.0">
                    <title>Quiz Leaderboard</title>
                    <style>
                        body {
                            margin: 0;
                            font-family: Arial, sans-serif;
                            background: #f4f7fb;
                            color: #172033;
                        }
                        main {
                            width: min(960px, calc(100% - 32px));
                            margin: 32px auto;
                        }
                        h1 {
                            margin: 0 0 8px;
                            font-size: 32px;
                        }
                        p {
                            margin: 0 0 24px;
                            color: #526071;
                        }
                        table {
                            width: 100%;
                            border-collapse: collapse;
                            background: #ffffff;
                            border: 1px solid #d9e1ec;
                        }
                        th, td {
                            padding: 12px 14px;
                            border-bottom: 1px solid #d9e1ec;
                            text-align: left;
                        }
                        th {
                            background: #183b56;
                            color: #ffffff;
                        }
                        tr:nth-child(even) {
                            background: #f8fafc;
                        }
                        .rank {
                            font-weight: 700;
                        }
                    </style>
                </head>
                <body>
                <main>
                    <h1>Quiz Leaderboard</h1>
                    <p>Ranked by highest score. Same score is ranked by fastest time.</p>
                    <table>
                        <thead>
                        <tr>
                            <th>Rank</th>
                            <th>Name</th>
                            <th>Score</th>
                            <th>Percentage</th>
                            <th>Time</th>
                            <th>Submitted At</th>
                        </tr>
                        </thead>
                        <tbody>
                """);

        for (int i = 0; i < submissions.size(); i++) {
            Submission submission = submissions.get(i);
            html.append("            <tr>\n");
            html.append("                <td class=\"rank\">").append(i + 1).append("</td>\n");
            html.append("                <td>").append(escapeHtml(submission.getStudentName())).append("</td>\n");
            html.append("                <td>")
                    .append(submission.getScore())
                    .append("/")
                    .append(submission.getTotalQuestions())
                    .append("</td>\n");
            html.append("                <td>")
                    .append(String.format("%.2f", submission.getPercentage()))
                    .append("%</td>\n");
            html.append("                <td>")
                    .append(formatSeconds(submission.getTimeTakenSeconds()))
                    .append("</td>\n");
            html.append("                <td>")
                    .append(escapeHtml(submission.getSubmittedAt()))
                    .append("</td>\n");
            html.append("            </tr>\n");
        }

        if (submissions.isEmpty()) {
            html.append("""
                            <tr>
                                <td colspan="6">No submissions yet.</td>
                            </tr>
                    """);
        }

        html.append("""
                        </tbody>
                    </table>
                </main>
                </body>
                </html>
                """);

        Files.writeString(outputPath, html.toString());
    }

    private String formatSeconds(int totalSeconds) {
        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;
        return minutes + "m " + seconds + "s";
    }

    private String escapeHtml(String value) {
        if (value == null) {
            return "";
        }

        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}
