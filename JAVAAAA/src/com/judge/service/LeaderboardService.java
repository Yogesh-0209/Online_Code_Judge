package com.judge.service;

import com.judge.dao.LeaderboardDAO;
import com.judge.model.Leaderboard;
import java.util.List;

/**
 * LeaderboardService provides business logic for leaderboard operations.
 * Handles ranking, statistics, and leaderboard management.
 */
public class LeaderboardService {

    private LeaderboardDAO leaderboardDAO;

    public LeaderboardService() {
        this.leaderboardDAO = new LeaderboardDAO();
    }

    /**
     * Gets the complete leaderboard ordered by rank.
     * @return List of Leaderboard entries with rankings
     */
    public List<Leaderboard> getFullLeaderboard() {
        return leaderboardDAO.getLeaderboard();
    }

    /**
     * Gets the top N entries from the leaderboard.
     * @param limit Maximum number of entries to return
     * @return List of top Leaderboard entries
     */
    public List<Leaderboard> getTopLeaderboard(int limit) {
        if (limit <= 0) {
            return getFullLeaderboard();
        }
        return leaderboardDAO.getTopLeaderboard(limit);
    }

    /**
     * Gets a specific user's leaderboard entry with rank.
     * @param userId The user ID
     * @return Leaderboard entry with rank information
     */
    public Leaderboard getUserEntry(int userId) {
        return leaderboardDAO.getUserEntry(userId);
    }

    /**
     * Gets a user's rank in the leaderboard.
     * @param userId The user ID
     * @return Rank position (1-based), or -1 if user not found
     */
    public int getUserRank(int userId) {
        return leaderboardDAO.getUserRank(userId);
    }

    /**
     * Updates user statistics after a submission.
     * @param userId The user ID
     * @param verdict The submission verdict ("Accepted", "Wrong Answer", etc.)
     * @return true if update successful, false otherwise
     */
    public boolean updateUserStats(int userId, String verdict) {
        if (userId <= 0 || verdict == null) {
            return false;
        }

        int score = 0;
        boolean problemsSolved = false;

        // Award points based on verdict
        switch (verdict.toLowerCase()) {
            case "accepted":
                score = 10; // 10 points for accepted solution
                problemsSolved = true;
                break;
            case "wrong answer":
                score = 0; // No points for wrong answer
                problemsSolved = false;
                break;
            case "compilation error":
                score = 0; // No points for compilation error
                problemsSolved = false;
                break;
            case "runtime error":
                score = 0; // No points for runtime error
                problemsSolved = false;
                break;
            case "time limit exceeded":
                score = 0; // No points for TLE
                problemsSolved = false;
                break;
            default:
                score = 0;
                problemsSolved = false;
        }

        return leaderboardDAO.updateUserStats(userId, score, problemsSolved);
    }

    /**
     * Gets leaderboard entries as JSON for API responses.
     * @param entries List of leaderboard entries
     * @return JSON string representation
     */
    public String leaderboardToJson(List<Leaderboard> entries) {
        if (entries == null || entries.isEmpty()) {
            return "{\"success\":true,\"data\":[]}";
        }

        StringBuilder json = new StringBuilder();
        json.append("{\"success\":true,\"data\":[");
        
        for (int i = 0; i < entries.size(); i++) {
            Leaderboard entry = entries.get(i);
            int rank = i + 1; // Rank is position in sorted list
            
            json.append("{");
            json.append("\"rank\":").append(rank).append(",");
            json.append("\"userId\":").append(entry.getUserId()).append(",");
            json.append("\"username\":\"").append(escapeJson(entry.getUsername())).append("\",");
            json.append("\"totalScore\":").append(entry.getTotalScore()).append(",");
            json.append("\"problemsSolved\":").append(entry.getProblemsSolved()).append(",");
            json.append("\"totalSubmissions\":").append(entry.getTotalSubmissions()).append(",");
            json.append("\"successRate\":").append(String.format("%.1f", entry.getSuccessRate())).append(",");
            json.append("\"rankTitle\":\"").append(escapeJson(entry.getRankTitle())).append("\",");
            json.append("\"rankClass\":\"").append(escapeJson(entry.getRankClass())).append("\"");
            json.append("}");
            
            if (i < entries.size() - 1) {
                json.append(",");
            }
        }
        
        json.append("]}");
        return json.toString();
    }

    /**
     * Gets a single user's leaderboard entry as JSON.
     * @param userId The user ID
     * @return JSON string representation with rank information
     */
    public String userLeaderboardToJson(int userId) {
        Leaderboard entry = getUserEntry(userId);
        if (entry == null) {
            return "{\"success\":false,\"message\":\"User not found in leaderboard\"}";
        }

        int rank = getUserRank(userId);
        if (rank == -1) {
            return "{\"success\":false,\"message\":\"Could not determine user rank\"}";
        }

        StringBuilder json = new StringBuilder();
        json.append("{\"success\":true,\"data\":{");
        json.append("\"rank\":").append(rank).append(",");
        json.append("\"userId\":").append(entry.getUserId()).append(",");
        json.append("\"username\":\"").append(escapeJson(entry.getUsername())).append("\",");
        json.append("\"totalScore\":").append(entry.getTotalScore()).append(",");
        json.append("\"problemsSolved\":").append(entry.getProblemsSolved()).append(",");
        json.append("\"totalSubmissions\":").append(entry.getTotalSubmissions()).append(",");
        json.append("\"successRate\":").append(String.format("%.1f", entry.getSuccessRate())).append(",");
        json.append("\"rankTitle\":\"").append(escapeJson(entry.getRankTitle())).append("\",");
        json.append("\"rankClass\":\"").append(escapeJson(entry.getRankClass())).append("\"");
        json.append("}}");
        
        return json.toString();
    }

    /**
     * Gets leaderboard statistics as JSON.
     * @return JSON string with overall statistics
     */
    public String getStatisticsJson() {
        int totalUsers = leaderboardDAO.getTotalUsers();
        List<Leaderboard> topUsers = getTopLeaderboard(5);
        
        StringBuilder json = new StringBuilder();
        json.append("{\"success\":true,\"data\":{");
        json.append("\"totalUsers\":").append(totalUsers).append(",");
        json.append("\"topUsers\":[");
        
        for (int i = 0; i < topUsers.size(); i++) {
            Leaderboard entry = topUsers.get(i);
            json.append("{");
            json.append("\"rank\":").append(i + 1).append(",");
            json.append("\"username\":\"").append(escapeJson(entry.getUsername())).append("\",");
            json.append("\"totalScore\":").append(entry.getTotalScore()).append(",");
            json.append("\"problemsSolved\":").append(entry.getProblemsSolved()).append("");
            json.append("}");
            
            if (i < topUsers.size() - 1) {
                json.append(",");
            }
        }
        
        json.append("]}");
        return json.toString();
    }

    /**
     * Creates a new leaderboard entry for a user.
     * @param userId The user ID
     * @param username The username
     * @return true if creation successful, false otherwise
     */
    public boolean createUserEntry(int userId, String username) {
        if (userId <= 0 || username == null || username.trim().isEmpty()) {
            return false;
        }

        Leaderboard entry = new Leaderboard(userId, username);
        return leaderboardDAO.createEntry(entry) > 0;
    }

    /**
     * Updates username in leaderboard when user changes their username.
     * @param userId The user ID
     * @param newUsername The new username
     * @return true if update successful, false otherwise
     */
    public boolean updateUsername(int userId, String newUsername) {
        if (userId <= 0 || newUsername == null || newUsername.trim().isEmpty()) {
            return false;
        }

        Leaderboard entry = getUserEntry(userId);
        if (entry == null) {
            return false;
        }

        entry.setUsername(newUsername);
        return leaderboardDAO.updateEntry(entry);
    }

    /**
     * Removes a user from the leaderboard.
     * @param userId The user ID to remove
     * @return true if removal successful, false otherwise
     */
    public boolean removeUser(int userId) {
        if (userId <= 0) {
            return false;
        }

        return leaderboardDAO.deleteEntry(userId);
    }

    /**
     * Gets users within a specific score range.
     * @param minScore Minimum score (inclusive)
     * @param maxScore Maximum score (inclusive)
     * @return List of users within the score range
     */
    public List<Leaderboard> getUsersByScoreRange(int minScore, int maxScore) {
        // This would require adding a method to LeaderboardDAO
        // For now, return all users and filter in service
        List<Leaderboard> allUsers = getFullLeaderboard();
        return allUsers.stream()
                .filter(entry -> entry.getTotalScore() >= minScore && entry.getTotalScore() <= maxScore)
                .toList();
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
