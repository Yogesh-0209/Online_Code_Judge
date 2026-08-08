package com.judge.controller;

import com.judge.dao.QuestionDAO;
import com.judge.model.Question;
import com.judge.model.Submission;
import com.judge.service.SubmissionService;
import java.util.List;

/**
 * JudgeController handles incoming requests from the frontend.
 * It calls the right service/DAO and formats the response as JSON.
 *
 * It has 3 jobs:
 *   1. Give back all questions (for dropdown menu)
 *   2. Give back one question by ID (for showing problem)
 *   3. Accept a code submission and return the verdict
 */
public class JudgeController {

    private QuestionDAO questionDAO;
    private SubmissionService submissionService;

    public JudgeController() {
        this.questionDAO = new QuestionDAO();
        this.submissionService = new SubmissionService();
    }

    /**
     * Get all questions as a JSON string.
     * Called when frontend needs to fill the dropdown menu.
     */
    public String getAllQuestions() {
        List<Question> questions = questionDAO.getAllQuestions();

        // Build JSON array manually (no external library needed)
        StringBuilder json = new StringBuilder("[");

        for (int i = 0; i < questions.size(); i++) {
            Question q = questions.get(i);
            json.append("{")
                .append("\"id\":").append(q.getId()).append(",")
                .append("\"title\":\"").append(escapeJson(q.getTitle())).append("\",")
                .append("\"difficulty\":\"").append(q.getDifficulty()).append("\"")
                .append("}");

            if (i < questions.size() - 1) {
                json.append(","); // comma between items, not after last
            }
        }

        json.append("]");
        return json.toString();
    }

    /**
     * Get one question by ID as a JSON string.
     * Called when user selects a question from dropdown.
     */
    public String getQuestionById(int questionId) {
        Question q = questionDAO.getQuestionById(questionId);

        if (q == null) {
            return "{\"success\":false,\"message\":\"Question not found\"}";
        }

        return "{" +
            "\"success\":true," +
            "\"data\":{" +
                "\"id\":" + q.getId() + "," +
                "\"title\":\"" + escapeJson(q.getTitle()) + "\"," +
                "\"description\":\"" + escapeJson(q.getDescription()) + "\"," +
                "\"difficulty\":\"" + q.getDifficulty() + "\"" +
            "}" +
        "}";
    }

    /**
     * Judge a code submission and return verdict as JSON.
     * Called when user clicks Submit button.
     *
     * @param questionId  Which question
     * @param code        User's Java code
     * @return JSON string with verdict and details
     */
    public String submitCode(int questionId, String code) {
        // Run the judge (userId = 0 for unauthenticated users)
        Submission submission = submissionService.judge(0, questionId, code);

        String verdict = submission.getVerdict();
        String output  = submission.getOutput()       != null ? submission.getOutput()       : "";
        String error   = submission.getErrorMessage() != null ? submission.getErrorMessage() : "";

        // Build response JSON
        return "{" +
            "\"success\":true," +
            "\"data\":{" +
                "\"verdict\":\"" + verdict + "\"," +
                "\"output\":\"" + escapeJson(output) + "\"," +
                "\"error\":\"" + escapeJson(error) + "\"," +
                "\"timeTakenMs\":" + submission.getTimeTakenMs() +
            "}" +
        "}";
    }

    /**
     * Helper: escape special characters in JSON strings.
     * Prevents broken JSON if output contains quotes or newlines.
     */
    private String escapeJson(String text) {
        if (text == null) return "";
        return text
            .replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\n", "\\n")
            .replace("\r", "\\r")
            .replace("\t", "\\t");
    }
}
