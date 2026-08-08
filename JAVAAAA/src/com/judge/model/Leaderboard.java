package com.judge.model;

import java.sql.Timestamp;

/**
 * Leaderboard represents a user's ranking in the Online Code Judge system.
 * Contains user statistics and ranking information.
 */
public class Leaderboard {

    private int id;
    private int userId;
    private String username;
    private int totalScore;
    private int problemsSolved;
    private int totalSubmissions;
    private Timestamp lastUpdated;

    // Default constructor
    public Leaderboard() {}

    // Constructor for creating new entries
    public Leaderboard(int userId, String username) {
        this.userId = userId;
        this.username = username;
        this.totalScore = 0;
        this.problemsSolved = 0;
        this.totalSubmissions = 0;
    }

    // Constructor for full data
    public Leaderboard(int id, int userId, String username, int totalScore, int problemsSolved, int totalSubmissions, Timestamp lastUpdated) {
        this.id = id;
        this.userId = userId;
        this.username = username;
        this.totalScore = totalScore;
        this.problemsSolved = problemsSolved;
        this.totalSubmissions = totalSubmissions;
        this.lastUpdated = lastUpdated;
    }

    // Getters
    public int getId() {
        return id;
    }

    public int getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public int getTotalScore() {
        return totalScore;
    }

    public int getProblemsSolved() {
        return problemsSolved;
    }

    public int getTotalSubmissions() {
        return totalSubmissions;
    }

    public Timestamp getLastUpdated() {
        return lastUpdated;
    }

    // Setters
    public void setId(int id) {
        this.id = id;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setTotalScore(int totalScore) {
        this.totalScore = totalScore;
    }

    public void setProblemsSolved(int problemsSolved) {
        this.problemsSolved = problemsSolved;
    }

    public void setTotalSubmissions(int totalSubmissions) {
        this.totalSubmissions = totalSubmissions;
    }

    public void setLastUpdated(Timestamp lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    /**
     * Calculates the success rate (problems solved / total submissions).
     * @return Success rate as percentage (0-100)
     */
    public double getSuccessRate() {
        if (totalSubmissions == 0) return 0.0;
        return (double) problemsSolved / totalSubmissions * 100;
    }

    /**
     * Adds score to the total score.
     * @param score Score to add
     */
    public void addScore(int score) {
        this.totalScore += score;
    }

    /**
     * Increments the problems solved count.
     */
    public void incrementProblemsSolved() {
        this.problemsSolved++;
    }

    /**
     * Increments the total submissions count.
     */
    public void incrementTotalSubmissions() {
        this.totalSubmissions++;
    }

    /**
     * Updates the last updated timestamp to current time.
     */
    public void updateTimestamp() {
        this.lastUpdated = new Timestamp(System.currentTimeMillis());
    }

    /**
     * Returns a user-friendly string representation
     */
    @Override
    public String toString() {
        return "Leaderboard{" +
                "id=" + id +
                ", userId=" + userId +
                ", username='" + username + '\'' +
                ", totalScore=" + totalScore +
                ", problemsSolved=" + problemsSolved +
                ", totalSubmissions=" + totalSubmissions +
                ", successRate=" + String.format("%.1f%%", getSuccessRate()) +
                '}';
    }

    /**
     * Gets the rank badge color based on score.
     * @return CSS class name for styling
     */
    public String getRankClass() {
        if (totalScore >= 1000) return "rank-gold";
        if (totalScore >= 500) return "rank-silver";
        if (totalScore >= 100) return "rank-bronze";
        return "rank-default";
    }

    /**
     * Gets the rank title based on score.
     * @return Rank title string
     */
    public String getRankTitle() {
        if (totalScore >= 1000) return "🏆 Master";
        if (totalScore >= 500) return "🥈 Expert";
        if (totalScore >= 100) return "🥉 Advanced";
        if (totalScore >= 50) return "⭐ Intermediate";
        return "🌱 Beginner";
    }
}
