-- ══════════════════════════════════════════════════════════
-- Online Code Judge — Database Schema Updates
-- Run this after Updated_DB_Questions.sql to add new features
-- ══════════════════════════════════════════════════════════

USE online_judge;

-- ─── STEP 1: Add video_url column to questions table ───
ALTER TABLE questions 
ADD COLUMN video_url VARCHAR(500) NULL 
AFTER description;

-- Update existing questions with sample video URLs (YouTube tutorials)
UPDATE questions SET video_url = 'https://www.youtube.com/watch?v=KlBPN_ewcOA' WHERE id = 1; -- Two Sum
UPDATE questions SET video_url = 'https://www.youtube.com/watch?v=DEJAZBqT9pU' WHERE id = 2; -- Remove Duplicates
UPDATE questions SET video_url = 'https://www.youtube.com/watch?v=AaGKfjBK24M' WHERE id = 3; -- Remove Element

-- ─── STEP 2: Create users table for authentication ───
CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_username (username),
    INDEX idx_email (email)
);

-- ─── STEP 3: Update submissions table to include user_id ───
-- First check if user_id column already exists
SET @columnExists = 0;
SELECT COUNT(*) INTO @columnExists 
FROM INFORMATION_SCHEMA.COLUMNS 
WHERE TABLE_SCHEMA = 'online_judge' 
  AND TABLE_NAME = 'submissions' 
  AND COLUMN_NAME = 'user_id';

-- Add user_id column if it doesn't exist
SET @sql = IF(@columnExists = 0, 
    'ALTER TABLE submissions ADD COLUMN user_id INT NOT NULL AFTER id, ADD INDEX idx_user_id (user_id)',
    'SELECT "Column user_id already exists"');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- Add foreign key constraint if it doesn't exist
SET @fkExists = 0;
SELECT COUNT(*) INTO @fkExists
FROM INFORMATION_SCHEMA.TABLE_CONSTRAINTS 
WHERE TABLE_SCHEMA = 'online_judge' 
  AND TABLE_NAME = 'submissions' 
  AND CONSTRAINT_NAME = 'fk_submissions_user_id';

SET @sql = IF(@fkExists = 0,
    'ALTER TABLE submissions ADD CONSTRAINT fk_submissions_user_id FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE',
    'SELECT "Foreign key already exists"');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- ─── STEP 4: Create leaderboard view/table ───
CREATE TABLE IF NOT EXISTS leaderboard (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT UNIQUE NOT NULL,
    username VARCHAR(50) NOT NULL,
    total_score INT DEFAULT 0,
    problems_solved INT DEFAULT 0,
    total_submissions INT DEFAULT 0,
    last_updated TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_score (total_score DESC),
    INDEX idx_problems_solved (problems_solved DESC)
);

-- ─── STEP 5: Create user_sessions table for simple session management ───
CREATE TABLE IF NOT EXISTS user_sessions (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    session_token VARCHAR(255) UNIQUE NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    expires_at TIMESTAMP NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_token (session_token),
    INDEX idx_user_id (user_id)
);

-- ─── STEP 6: Insert sample users for testing ───
-- Passwords are hashed with BCrypt (default rounds)
INSERT INTO users (username, email, password_hash) VALUES
('admin', 'admin@judge.com', '$2a$10$rOzJqQjQjQjQjQjQjQjQjOzJqQjQjQjQjQjQjQjQjQjQjQjQjQjQjQ'),
('testuser', 'test@judge.com', '$2a$10$rOzJqQjQjQjQjQjQjQjQjOzJqQjQjQjQjQjQjQjQjQjQjQjQjQjQjQ'),
('coder', 'coder@judge.com', '$2a$10$rOzJqQjQjQjQjQjQjQjQjOzJqQjQjQjQjQjQjQjQjQjQjQjQjQjQjQ')
ON DUPLICATE KEY UPDATE username = username;

-- ─── STEP 7: Initialize leaderboard for existing users ───
INSERT INTO leaderboard (user_id, username, total_score, problems_solved, total_submissions)
SELECT u.id, u.username, 0, 0, 0
FROM users u
LEFT JOIN leaderboard l ON u.id = l.user_id
WHERE l.user_id IS NULL;

-- ─── STEP 8: Verify the schema updates ───
SELECT 'users table:' AS check_name;
DESCRIBE users;

SELECT 'questions table (with video_url):' AS check_name;
DESCRIBE questions;

SELECT 'submissions table (with user_id):' AS check_name;
DESCRIBE submissions;

SELECT 'leaderboard table:' AS check_name;
DESCRIBE leaderboard;

SELECT 'user_sessions table:' AS check_name;
DESCRIBE user_sessions;

SELECT 'Sample users:' AS check_name;
SELECT id, username, email, created_at FROM users;

SELECT 'Sample questions with video URLs:' AS check_name;
SELECT id, title, video_url FROM questions;
