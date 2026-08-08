package com.judge.dao;

import com.judge.config.DBConnection;
import com.judge.model.TestCase;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * TestCaseDAO talks to the 'test_cases' table in MySQL.
 * Given a question ID, it fetches all the test cases for that question.
 */
public class TestCaseDAO {

    /**
     * Get all test cases for a specific question.
     *
     * Example: getTestCases(2) → returns all test cases for question 2
     *
     * @param questionId The question's ID
     * @return List of TestCase objects
     */
    public List<TestCase> getTestCases(int questionId) {
        List<TestCase> testCases = new ArrayList<>();

        String sql = "SELECT id, question_id, input, expected_output, is_sample " +
                     "FROM test_cases WHERE question_id = ? ORDER BY id ASC";

        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, questionId);

            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                TestCase tc = new TestCase(
                    rs.getInt("id"),
                    rs.getInt("question_id"),
                    rs.getString("input"),
                    rs.getString("expected_output"),
                    rs.getBoolean("is_sample")
                );
                testCases.add(tc);
            }

            rs.close();
            pstmt.close();
            conn.close();

        } catch (SQLException e) {
            System.out.println("Error fetching test cases: " + e.getMessage());
        }

        return testCases;
    }
}
