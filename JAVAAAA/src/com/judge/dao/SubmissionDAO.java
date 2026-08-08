package com.judge.dao;

import com.judge.config.DBConnection;
import com.judge.model.Submission;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * SubmissionDAO saves every submission to the 'submissions' table.
 * This way, teacher can see all past submissions in MySQL.
 */
public class SubmissionDAO {

    /**
     * Save a submission result to the database.
     * Called after every judge run — success or failure.
     *
     * @param submission The Submission object with all results filled in
     */
    public void saveSubmission(Submission submission) {

        String sql = "INSERT INTO submissions " +
                     "(user_id, question_id, code, verdict, output, error_msg, time_taken, submitted_at) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP)";

        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);

            pstmt.setInt(1,    submission.getUserId());
            pstmt.setInt(2,    submission.getQuestionId());
            pstmt.setString(3, submission.getCode());
            pstmt.setString(4, submission.getVerdict());
            pstmt.setString(5, submission.getOutput());
            pstmt.setString(6, submission.getErrorMessage());
            pstmt.setLong(7,   submission.getTimeTakenMs());

            pstmt.executeUpdate(); // actually runs the INSERT query

            pstmt.close();
            conn.close();

            System.out.println("Submission saved to DB — verdict: " + submission.getVerdict());

        } catch (SQLException e) {
            System.out.println("Error saving submission: " + e.getMessage());
        }
    }

    /**
     * Get all submissions for a specific user.
     * @param userId The user ID
     * @return List of submissions for the user, ordered by most recent first
     */
    public List<Submission> getUserSubmissions(int userId) {
        List<Submission> submissions = new ArrayList<>();
        String sql = "SELECT id, user_id, question_id, code, verdict, output, error_msg, time_taken, submitted_at " +
                     "FROM submissions WHERE user_id = ? ORDER BY submitted_at DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Submission sub = new Submission(
                    rs.getInt("user_id"),
                    rs.getInt("question_id"),
                    rs.getString("code")
                );
                sub.setId(rs.getInt("id"));
                sub.setVerdict(rs.getString("verdict"));
                sub.setOutput(rs.getString("output"));
                sub.setErrorMessage(rs.getString("error_msg"));
                sub.setTimeTakenMs(rs.getLong("time_taken"));
                sub.setSubmittedAt(rs.getTimestamp("submitted_at"));
                submissions.add(sub);
            }

        } catch (SQLException e) {
            System.err.println("Error fetching user submissions: " + e.getMessage());
        }

        return submissions;
    }
}
