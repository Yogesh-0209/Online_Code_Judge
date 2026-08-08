package com.judge.dao;

import com.judge.config.DBConnection;
import com.judge.model.Question;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * QuestionDAO talks to the 'questions' table in MySQL.
 * Provides CRUD operations for Question objects.
 */
public class QuestionDAO {

    /**
     * Get ALL questions from the database.
     * @return List of Question objects
     */
    public List<Question> getAllQuestions() {
        List<Question> questions = new ArrayList<>();
        String sql = "SELECT id, title, description, difficulty, video_url, created_at FROM questions ORDER BY id ASC";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Question question = extractQuestionFromResultSet(rs);
                questions.add(question);
            }

        } catch (SQLException e) {
            System.err.println("Error fetching questions: " + e.getMessage());
        }

        return questions;
    }

    /**
     * Get ONE question by its ID.
     * @param questionId The question's ID number
     * @return Question object, or null if not found
     */
    public Question getQuestionById(int questionId) {
        String sql = "SELECT id, title, description, difficulty, video_url, created_at FROM questions WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, questionId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return extractQuestionFromResultSet(rs);
            }

        } catch (SQLException e) {
            System.err.println("Error fetching question by id: " + e.getMessage());
        }

        return null;
    }

    /**
     * Get questions by difficulty level.
     * @param difficulty The difficulty level (Easy, Medium, Hard)
     * @return List of Question objects with specified difficulty
     */
    public List<Question> getQuestionsByDifficulty(String difficulty) {
        List<Question> questions = new ArrayList<>();
        String sql = "SELECT id, title, description, difficulty, video_url, created_at FROM questions WHERE difficulty = ? ORDER BY id ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, difficulty);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Question question = extractQuestionFromResultSet(rs);
                questions.add(question);
            }

        } catch (SQLException e) {
            System.err.println("Error fetching questions by difficulty: " + e.getMessage());
        }

        return questions;
    }

    /**
     * Creates a new question in the database.
     * @param question Question object to create
     * @return the generated question ID, or -1 if creation failed
     */
    public int createQuestion(Question question) {
        String sql = "INSERT INTO questions (title, description, difficulty, video_url) VALUES (?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, question.getTitle());
            pstmt.setString(2, question.getDescription());
            pstmt.setString(3, question.getDifficulty());
            pstmt.setString(4, question.getVideoUrl());

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }

        } catch (SQLException e) {
            System.err.println("Error creating question: " + e.getMessage());
        }

        return -1;
    }

    /**
     * Updates an existing question.
     * @param question Question object with updated information
     * @return true if update successful, false otherwise
     */
    public boolean updateQuestion(Question question) {
        String sql = "UPDATE questions SET title = ?, description = ?, difficulty = ?, video_url = ? WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, question.getTitle());
            pstmt.setString(2, question.getDescription());
            pstmt.setString(3, question.getDifficulty());
            pstmt.setString(4, question.getVideoUrl());
            pstmt.setInt(5, question.getId());

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException e) {
            System.err.println("Error updating question: " + e.getMessage());
        }

        return false;
    }

    /**
     * Deletes a question from the database.
     * @param questionId The question ID to delete
     * @return true if deletion successful, false otherwise
     */
    public boolean deleteQuestion(int questionId) {
        String sql = "DELETE FROM questions WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, questionId);
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException e) {
            System.err.println("Error deleting question: " + e.getMessage());
        }

        return false;
    }

    /**
     * Gets the video URL for a specific question.
     * @param questionId The question ID
     * @return Video URL string, or null if not found
     */
    public String getVideoUrl(int questionId) {
        String sql = "SELECT video_url FROM questions WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, questionId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getString("video_url");
            }

        } catch (SQLException e) {
            System.err.println("Error fetching video URL: " + e.getMessage());
        }

        return null;
    }

    /**
     * Helper method to extract Question object from ResultSet
     * @param rs ResultSet with question data
     * @return Question object
     * @throws SQLException if database access error occurs
     */
    private Question extractQuestionFromResultSet(ResultSet rs) throws SQLException {
        Question question = new Question();
        question.setId(rs.getInt("id"));
        question.setTitle(rs.getString("title"));
        question.setDescription(rs.getString("description"));
        question.setDifficulty(rs.getString("difficulty"));
        question.setVideoUrl(rs.getString("video_url"));
        question.setCreatedAt(rs.getTimestamp("created_at"));
        return question;
    }

    /**
     * Gets all distinct difficulty levels available.
     * @return List of difficulty strings
     */
    public List<String> getDifficultyLevels() {
        List<String> difficulties = new ArrayList<>();
        String sql = "SELECT DISTINCT difficulty FROM questions ORDER BY difficulty";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                difficulties.add(rs.getString("difficulty"));
            }

        } catch (SQLException e) {
            System.err.println("Error fetching difficulty levels: " + e.getMessage());
        }

        return difficulties;
    }
}
