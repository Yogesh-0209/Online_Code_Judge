package com.judge.model;

import java.sql.Timestamp;

/**
 * Question represents a programming problem in the Online Code Judge system.
 * Contains problem statement, difficulty, and video hint information.
 */
public class Question {

    private int id;
    private String title;
    private String description;
    private String difficulty;
    private String videoUrl;
    private Timestamp createdAt;

    // Default constructor
    public Question() {}

    // Constructor for creating new questions
    public Question(String title, String description, String difficulty, String videoUrl) {
        this.title = title;
        this.description = description;
        this.difficulty = difficulty;
        this.videoUrl = videoUrl;
    }

    // Getters
    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public String getVideoUrl() {
        return videoUrl;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    // Setters
    public void setId(int id) {
        this.id = id;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }

    public void setVideoUrl(String videoUrl) {
        this.videoUrl = videoUrl;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    /**
     * Returns a user-friendly string representation
     */
    @Override
    public String toString() {
        return "Question{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", difficulty='" + difficulty + '\'' +
                ", hasVideo=" + (videoUrl != null && !videoUrl.isEmpty()) +
                '}';
    }

    /**
     * Gets the difficulty as a CSS class name for styling
     * @return CSS class name
     */
    public String getDifficultyClass() {
        if (difficulty == null) return "difficulty-unknown";
        
        switch (difficulty.toLowerCase()) {
            case "easy":
                return "difficulty-easy";
            case "medium":
                return "difficulty-medium";
            case "hard":
                return "difficulty-hard";
            default:
                return "difficulty-unknown";
        }
    }

    /**
     * Checks if this question has a video hint available
     * @return true if video URL is available, false otherwise
     */
    public boolean hasVideoHint() {
        return videoUrl != null && !videoUrl.trim().isEmpty();
    }
}
