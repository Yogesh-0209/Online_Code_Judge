package com.judge.service;

import com.judge.dao.QuestionDAO;
import com.judge.model.Question;
import java.util.List;

/**
 * QuestionService provides business logic for question operations.
 * Handles question retrieval, filtering, and management.
 */
public class QuestionService {

    private QuestionDAO questionDAO;

    public QuestionService() {
        this.questionDAO = new QuestionDAO();
    }

    /**
     * Gets all questions available in the system.
     * @return List of all questions
     */
    public List<Question> getAllQuestions() {
        return questionDAO.getAllQuestions();
    }

    /**
     * Gets a specific question by its ID.
     * @param questionId The question ID
     * @return Question object if found, null otherwise
     */
    public Question getQuestionById(int questionId) {
        return questionDAO.getQuestionById(questionId);
    }

    /**
     * Gets questions filtered by difficulty level.
     * @param difficulty The difficulty level (Easy, Medium, Hard)
     * @return List of questions with specified difficulty
     */
    public List<Question> getQuestionsByDifficulty(String difficulty) {
        if (difficulty == null || difficulty.trim().isEmpty()) {
            return getAllQuestions();
        }
        return questionDAO.getQuestionsByDifficulty(difficulty);
    }

    /**
     * Gets the video hint URL for a specific question.
     * @param questionId The question ID
     * @return Video URL string if available, null otherwise
     */
    public String getVideoHint(int questionId) {
        return questionDAO.getVideoUrl(questionId);
    }

    /**
     * Creates a new question in the system.
     * @param question The question to create
     * @return The generated question ID, or -1 if creation failed
     */
    public int createQuestion(Question question) {
        // Validate question data
        if (question == null) {
            return -1;
        }

        if (question.getTitle() == null || question.getTitle().trim().isEmpty()) {
            return -1;
        }

        if (question.getDescription() == null || question.getDescription().trim().isEmpty()) {
            return -1;
        }

        if (question.getDifficulty() == null || question.getDifficulty().trim().isEmpty()) {
            return -1;
        }

        // Validate difficulty level
        String difficulty = question.getDifficulty().toLowerCase();
        if (!difficulty.equals("easy") && !difficulty.equals("medium") && !difficulty.equals("hard")) {
            return -1;
        }

        return questionDAO.createQuestion(question);
    }

    /**
     * Updates an existing question.
     * @param question The question with updated information
     * @return true if update successful, false otherwise
     */
    public boolean updateQuestion(Question question) {
        // Validate question data
        if (question == null || question.getId() <= 0) {
            return false;
        }

        // Check if question exists
        Question existing = questionDAO.getQuestionById(question.getId());
        if (existing == null) {
            return false;
        }

        // Validate required fields
        if (question.getTitle() == null || question.getTitle().trim().isEmpty()) {
            return false;
        }

        if (question.getDescription() == null || question.getDescription().trim().isEmpty()) {
            return false;
        }

        if (question.getDifficulty() == null || question.getDifficulty().trim().isEmpty()) {
            return false;
        }

        // Validate difficulty level
        String difficulty = question.getDifficulty().toLowerCase();
        if (!difficulty.equals("easy") && !difficulty.equals("medium") && !difficulty.equals("hard")) {
            return false;
        }

        return questionDAO.updateQuestion(question);
    }

    /**
     * Deletes a question from the system.
     * @param questionId The question ID to delete
     * @return true if deletion successful, false otherwise
     */
    public boolean deleteQuestion(int questionId) {
        if (questionId <= 0) {
            return false;
        }

        // Check if question exists
        Question existing = questionDAO.getQuestionById(questionId);
        if (existing == null) {
            return false;
        }

        return questionDAO.deleteQuestion(questionId);
    }

    /**
     * Gets all available difficulty levels.
     * @return List of difficulty strings
     */
    public List<String> getDifficultyLevels() {
        return questionDAO.getDifficultyLevels();
    }

    /**
     * Checks if a question has a video hint available.
     * @param questionId The question ID
     * @return true if video hint is available, false otherwise
     */
    public boolean hasVideoHint(int questionId) {
        String videoUrl = getVideoHint(questionId);
        return videoUrl != null && !videoUrl.trim().isEmpty();
    }

    /**
     * Gets questions as JSON format for API responses.
     * @param questions List of questions to convert
     * @return JSON string representation
     */
    public String questionsToJson(List<Question> questions) {
        if (questions == null || questions.isEmpty()) {
            return "{\"success\":true,\"data\":[]}";
        }

        StringBuilder json = new StringBuilder();
        json.append("{\"success\":true,\"data\":[");
        
        for (int i = 0; i < questions.size(); i++) {
            Question q = questions.get(i);
            json.append("{");
            json.append("\"id\":").append(q.getId()).append(",");
            json.append("\"title\":\"").append(escapeJson(q.getTitle())).append("\",");
            json.append("\"description\":\"").append(escapeJson(q.getDescription())).append("\",");
            json.append("\"difficulty\":\"").append(escapeJson(q.getDifficulty())).append("\",");
            json.append("\"hasVideo\":").append(q.hasVideoHint());
            json.append("}");
            
            if (i < questions.size() - 1) {
                json.append(",");
            }
        }
        
        json.append("]}");
        return json.toString();
    }

    /**
     * Gets a single question as JSON format for API responses.
     * @param question The question to convert
     * @return JSON string representation
     */
    public String questionToJson(Question question) {
        if (question == null) {
            return "{\"success\":false,\"message\":\"Question not found\"}";
        }

        StringBuilder json = new StringBuilder();
        json.append("{\"success\":true,\"data\":{");
        json.append("\"id\":").append(question.getId()).append(",");
        json.append("\"title\":\"").append(escapeJson(question.getTitle())).append("\",");
        json.append("\"description\":\"").append(escapeJson(question.getDescription())).append("\",");
        json.append("\"difficulty\":\"").append(escapeJson(question.getDifficulty())).append("\",");
        json.append("\"videoUrl\":\"").append(escapeJson(question.getVideoUrl() != null ? question.getVideoUrl() : "")).append("\"");
        json.append("}}");
        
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
