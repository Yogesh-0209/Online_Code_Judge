package com.judge.service;

import com.judge.dao.SubmissionDAO;
import com.judge.dao.UserDAO;
import com.judge.model.Submission;
import java.util.List;

/**
 * UserStatsService provides user analytics and statistics.
 * Handles user dashboard data and performance metrics.
 */
public class UserStatsService {

    private SubmissionDAO submissionDAO;
    private UserDAO userDAO;

    public UserStatsService() {
        this.submissionDAO = new SubmissionDAO();
        this.userDAO = new UserDAO();
    }

    /**
     * Gets comprehensive statistics for a user.
     * @param userId The user ID
     * @return JSON string with user statistics
     */
    public String getUserStatsJson(int userId) {
        // Get user info
        var user = userDAO.getUserById(userId);
        if (user == null) {
            return "{\"success\":false,\"message\":\"User not found\"}";
        }

        // Get user's submissions
        List<Submission> submissions = submissionDAO.getUserSubmissions(userId);

        // Calculate statistics
        int totalSubmissions = submissions.size();
        int acceptedCount = 0;
        int wrongAnswerCount = 0;
        int compilationErrorCount = 0;
        int runtimeErrorCount = 0;
        int timeLimitExceededCount = 0;

        for (Submission sub : submissions) {
            String verdict = sub.getVerdict();
            if (verdict != null) {
                switch (verdict.toLowerCase()) {
                    case "accepted":
                        acceptedCount++;
                        break;
                    case "wrong answer":
                        wrongAnswerCount++;
                        break;
                    case "compilation error":
                        compilationErrorCount++;
                        break;
                    case "runtime error":
                        runtimeErrorCount++;
                        break;
                    case "time limit exceeded":
                        timeLimitExceededCount++;
                        break;
                }
            }
        }

        double acceptanceRate = totalSubmissions > 0 ? (acceptedCount * 100.0 / totalSubmissions) : 0.0;

        // Build JSON response
        StringBuilder json = new StringBuilder();
        json.append("{\"success\":true,\"data\":{");
        json.append("\"userId\":").append(userId).append(",");
        json.append("\"username\":\"").append(escapeJson(user.getUsername())).append("\",");
        json.append("\"email\":\"").append(escapeJson(user.getEmail())).append("\",");
        json.append("\"totalSubmissions\":").append(totalSubmissions).append(",");
        json.append("\"acceptedCount\":").append(acceptedCount).append(",");
        json.append("\"wrongAnswerCount\":").append(wrongAnswerCount).append(",");
        json.append("\"compilationErrorCount\":").append(compilationErrorCount).append(",");
        json.append("\"runtimeErrorCount\":").append(runtimeErrorCount).append(",");
        json.append("\"timeLimitExceededCount\":").append(timeLimitExceededCount).append(",");
        json.append("\"acceptanceRate\":").append(String.format("%.2f", acceptanceRate)).append(",");
        json.append("\"memberSince\":\"").append(user.getCreatedAt()).append("\"");
        json.append("}}");

        return json.toString();
    }

    /**
     * Gets recent submissions for a user.
     * @param userId The user ID
     * @param limit Maximum number of submissions to return
     * @return JSON string with recent submissions
     */
    public String getRecentSubmissionsJson(int userId, int limit) {
        List<Submission> submissions = submissionDAO.getUserSubmissions(userId);
        
        // Limit the results
        int end = Math.min(limit, submissions.size());
        List<Submission> recent = submissions.subList(0, end);

        StringBuilder json = new StringBuilder();
        json.append("{\"success\":true,\"data\":[");

        for (int i = 0; i < recent.size(); i++) {
            Submission sub = recent.get(i);
            json.append("{");
            json.append("\"questionId\":").append(sub.getQuestionId()).append(",");
            json.append("\"verdict\":\"").append(escapeJson(sub.getVerdict())).append("\",");
            json.append("\"timeTakenMs\":").append(sub.getTimeTakenMs()).append(",");
            json.append("\"submittedAt\":\"").append(sub.getSubmittedAt()).append("\"");
            json.append("}");

            if (i < recent.size() - 1) {
                json.append(",");
            }
        }

        json.append("]}");
        return json.toString();
    }

    /**
     * Escapes special characters for JSON.
     * @param str The string to escape
     * @return Escaped string
     */
    private String escapeJson(String str) {
        if (str == null) return "";
        return str.replace("\\", "\\\\")
                  .replace("\"", "\\\"")
                  .replace("\n", "\\n")
                  .replace("\r", "\\r")
                  .replace("\t", "\\t");
    }
}
