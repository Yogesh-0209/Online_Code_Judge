package com.judge.dao;

import com.judge.config.DBConnection;
import com.judge.model.Leaderboard;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * LeaderboardDAO handles database operations for the leaderboard table.
 * Provides CRUD operations and ranking queries.
 */
public class LeaderboardDAO {

    /**
     * Gets the entire leaderboard ordered by score (descending).
     * @return List of Leaderboard entries sorted by score
     */
    public List<Leaderboard> getLeaderboard() {
        List<Leaderboard> leaderboard = new ArrayList<>();
        String sql = "SELECT id, user_id, username, total_score, problems_solved, total_submissions, last_updated " +
                     "FROM leaderboard ORDER BY total_score DESC, problems_solved DESC, last_updated ASC";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Leaderboard entry = extractLeaderboardFromResultSet(rs);
                leaderboard.add(entry);
            }

        } catch (SQLException e) {
            System.err.println("Error fetching leaderboard: " + e.getMessage());
        }

        return leaderboard;
    }

    /**
     * Gets the top N entries from the leaderboard.
     * @param limit Maximum number of entries to return
     * @return List of top Leaderboard entries
     */
    public List<Leaderboard> getTopLeaderboard(int limit) {
        List<Leaderboard> leaderboard = new ArrayList<>();
        String sql = "SELECT id, user_id, username, total_score, problems_solved, total_submissions, last_updated " +
                     "FROM leaderboard ORDER BY total_score DESC, problems_solved DESC, last_updated ASC LIMIT ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, limit);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Leaderboard entry = extractLeaderboardFromResultSet(rs);
                leaderboard.add(entry);
            }

        } catch (SQLException e) {
            System.err.println("Error fetching top leaderboard: " + e.getMessage());
        }

        return leaderboard;
    }

    /**
     * Gets a specific user's leaderboard entry.
     * @param userId The user ID
     * @return Leaderboard entry for the user, or null if not found
     */
    public Leaderboard getUserEntry(int userId) {
        String sql = "SELECT id, user_id, username, total_score, problems_solved, total_submissions, last_updated " +
                     "FROM leaderboard WHERE user_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return extractLeaderboardFromResultSet(rs);
            }

        } catch (SQLException e) {
            System.err.println("Error fetching user leaderboard entry: " + e.getMessage());
        }

        return null;
    }

    /**
     * Gets a user's rank in the leaderboard.
     * @param userId The user ID
     * @return Rank position (1-based), or -1 if user not found
     */
    public int getUserRank(int userId) {
        String sql = "SELECT COUNT(*) + 1 as rank FROM leaderboard " +
                     "WHERE total_score > (SELECT total_score FROM leaderboard WHERE user_id = ?) " +
                     "OR (total_score = (SELECT total_score FROM leaderboard WHERE user_id = ?) " +
                     "AND problems_solved > (SELECT problems_solved FROM leaderboard WHERE user_id = ?)) " +
                     "OR (total_score = (SELECT total_score FROM leaderboard WHERE user_id = ?) " +
                     "AND problems_solved = (SELECT problems_solved FROM leaderboard WHERE user_id = ?) " +
                     "AND last_updated < (SELECT last_updated FROM leaderboard WHERE user_id = ?))";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            for (int i = 1; i <= 6; i++) {
                pstmt.setInt(i, userId);
            }

            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("rank");
            }

        } catch (SQLException e) {
            System.err.println("Error fetching user rank: " + e.getMessage());
        }

        return -1;
    }

    /**
     * Creates a new leaderboard entry for a user.
     * @param entry Leaderboard entry to create
     * @return the generated entry ID, or -1 if creation failed
     */
    public int createEntry(Leaderboard entry) {
        String sql = "INSERT INTO leaderboard (user_id, username, total_score, problems_solved, total_submissions) " +
                     "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setInt(1, entry.getUserId());
            pstmt.setString(2, entry.getUsername());
            pstmt.setInt(3, entry.getTotalScore());
            pstmt.setInt(4, entry.getProblemsSolved());
            pstmt.setInt(5, entry.getTotalSubmissions());

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }

        } catch (SQLException e) {
            System.err.println("Error creating leaderboard entry: " + e.getMessage());
        }

        return -1;
    }

    /**
     * Updates an existing leaderboard entry.
     * @param entry Leaderboard entry with updated information
     * @return true if update successful, false otherwise
     */
    public boolean updateEntry(Leaderboard entry) {
        String sql = "UPDATE leaderboard SET username = ?, total_score = ?, problems_solved = ?, " +
                     "total_submissions = ?, last_updated = CURRENT_TIMESTAMP WHERE user_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, entry.getUsername());
            pstmt.setInt(2, entry.getTotalScore());
            pstmt.setInt(3, entry.getProblemsSolved());
            pstmt.setInt(4, entry.getTotalSubmissions());
            pstmt.setInt(5, entry.getUserId());

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException e) {
            System.err.println("Error updating leaderboard entry: " + e.getMessage());
        }

        return false;
    }

    /**
     * Updates user statistics after a submission.
     * @param userId The user ID
     * @param score Points to add (0 for wrong answer, positive for accepted)
     * @param problemsSolved Whether to increment problems solved (true for accepted)
     * @return true if update successful, false otherwise
     */
    public boolean updateUserStats(int userId, int score, boolean problemsSolved) {
        // First check if entry exists
        Leaderboard entry = getUserEntry(userId);
        
        if (entry == null) {
            // Create new entry
            // Get username from users table
            String username = getUsernameById(userId);
            if (username == null) return false;
            
            entry = new Leaderboard(userId, username);
            entry.addScore(score);
            entry.incrementTotalSubmissions();
            if (problemsSolved) {
                entry.incrementProblemsSolved();
            }
            
            return createEntry(entry) > 0;
        } else {
            // Update existing entry
            entry.addScore(score);
            entry.incrementTotalSubmissions();
            if (problemsSolved) {
                entry.incrementProblemsSolved();
            }
            
            return updateEntry(entry);
        }
    }

    /**
     * Gets username by user ID.
     * @param userId The user ID
     * @return Username string, or null if not found
     */
    private String getUsernameById(int userId) {
        String sql = "SELECT username FROM users WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getString("username");
            }

        } catch (SQLException e) {
            System.err.println("Error fetching username by ID: " + e.getMessage());
        }

        return null;
    }

    /**
     * Deletes a leaderboard entry.
     * @param userId The user ID whose entry to delete
     * @return true if deletion successful, false otherwise
     */
    public boolean deleteEntry(int userId) {
        String sql = "DELETE FROM leaderboard WHERE user_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException e) {
            System.err.println("Error deleting leaderboard entry: " + e.getMessage());
        }

        return false;
    }

    /**
     * Helper method to extract Leaderboard object from ResultSet
     * @param rs ResultSet with leaderboard data
     * @return Leaderboard object
     * @throws SQLException if database access error occurs
     */
    private Leaderboard extractLeaderboardFromResultSet(ResultSet rs) throws SQLException {
        Leaderboard entry = new Leaderboard();
        entry.setId(rs.getInt("id"));
        entry.setUserId(rs.getInt("user_id"));
        entry.setUsername(rs.getString("username"));
        entry.setTotalScore(rs.getInt("total_score"));
        entry.setProblemsSolved(rs.getInt("problems_solved"));
        entry.setTotalSubmissions(rs.getInt("total_submissions"));
        entry.setLastUpdated(rs.getTimestamp("last_updated"));
        return entry;
    }

    /**
     * Gets total number of users in leaderboard.
     * @return Total count of leaderboard entries
     */
    public int getTotalUsers() {
        String sql = "SELECT COUNT(*) FROM leaderboard";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (SQLException e) {
            System.err.println("Error counting leaderboard users: " + e.getMessage());
        }

        return 0;
    }
}
