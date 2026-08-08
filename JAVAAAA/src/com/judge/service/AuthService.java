package com.judge.service;

import com.judge.dao.UserDAO;
import com.judge.model.User;
import com.judge.config.PasswordHasher;
import java.util.UUID;
import java.sql.Timestamp;

/**
 * AuthService handles user authentication operations.
 * Provides registration, login, and session management functionality.
 */
public class AuthService {

    private UserDAO userDAO;
    
    // Session duration: 24 hours
    private static final long SESSION_DURATION_MS = 24 * 60 * 60 * 1000;

    public AuthService() {
        this.userDAO = new UserDAO();
    }

    /**
     * Registers a new user.
     * @param username the desired username
     * @param email the user's email
     * @param password the plain text password
     * @return AuthResult with success status and message
     */
    public AuthResult register(String username, String email, String password) {
        // Validate input
        if (username == null || username.trim().isEmpty()) {
            return new AuthResult(false, "Username cannot be empty");
        }
        
        if (email == null || email.trim().isEmpty()) {
            return new AuthResult(false, "Email cannot be empty");
        }
        
        if (password == null || password.length() < 6) {
            return new AuthResult(false, "Password must be at least 6 characters");
        }
        
        // Check if username already exists
        if (userDAO.usernameExists(username)) {
            return new AuthResult(false, "Username already taken");
        }
        
        // Check if email already exists
        if (userDAO.emailExists(email)) {
            return new AuthResult(false, "Email already registered");
        }
        
        // Hash the password
        String hashedPassword = PasswordHasher.hashPassword(password);
        
        // Create user
        User user = new User(username, email, hashedPassword);
        int userId = userDAO.createUser(user);
        
        if (userId > 0) {
            user.setId(userId);
            return new AuthResult(true, "Registration successful", user, createSessionToken(userId));
        } else {
            return new AuthResult(false, "Registration failed");
        }
    }

    /**
     * Logs in a user.
     * @param username the username or email
     * @param password the plain text password
     * @return AuthResult with success status and message
     */
    public AuthResult login(String username, String password) {
        // Validate input
        if (username == null || username.trim().isEmpty()) {
            return new AuthResult(false, "Username cannot be empty");
        }
        
        if (password == null || password.trim().isEmpty()) {
            return new AuthResult(false, "Password cannot be empty");
        }
        
        // Try to find user by username first, then by email
        User user = userDAO.getUserByUsername(username);
        if (user == null) {
            user = userDAO.getUserByEmail(username);
        }
        
        if (user == null) {
            return new AuthResult(false, "User not found");
        }
        
        // Verify password
        if (!PasswordHasher.verifyPassword(password, user.getPasswordHash())) {
            return new AuthResult(false, "Invalid password");
        }
        
        // Create session token
        String sessionToken = createSessionToken(user.getId());
        
        return new AuthResult(true, "Login successful", user, sessionToken);
    }

    /**
     * Validates a session token.
     * @param token the session token to validate
     * @return the user if valid, null otherwise
     */
    public User validateSession(String token) {
        if (token == null || token.trim().isEmpty()) {
            return null;
        }
        
        // For simplicity, we'll decode the token to get user ID
        // In production, store sessions in database and validate properly
        try {
            // Token format: UUID-timestamp-userId
            String[] parts = token.split("-");
            if (parts.length < 3) {
                return null;
            }
            
            int userId = Integer.parseInt(parts[parts.length - 1]);
            User user = userDAO.getUserById(userId);
            
            if (user != null) {
                // Check if token is still valid (not expired)
                long tokenTimestamp = Long.parseLong(parts[parts.length - 2]);
                long currentTime = System.currentTimeMillis();
                
                if (currentTime - tokenTimestamp < SESSION_DURATION_MS) {
                    return user;
                }
            }
            
        } catch (Exception e) {
            System.err.println("Error validating session: " + e.getMessage());
        }
        
        return null;
    }

    /**
     * Creates a simple session token.
     * @param userId the user ID
     * @return session token string
     */
    private String createSessionToken(int userId) {
        long timestamp = System.currentTimeMillis();
        String uuid = UUID.randomUUID().toString().replace("-", "");
        return uuid + "-" + timestamp + "-" + userId;
    }

    /**
     * Result object for authentication operations.
     */
    public static class AuthResult {
        private boolean success;
        private String message;
        private User user;
        private String sessionToken;

        public AuthResult(boolean success, String message) {
            this.success = success;
            this.message = message;
        }

        public AuthResult(boolean success, String message, User user, String sessionToken) {
            this.success = success;
            this.message = message;
            this.user = user;
            this.sessionToken = sessionToken;
        }

        // Getters
        public boolean isSuccess() { return success; }
        public String getMessage() { return message; }
        public User getUser() { return user; }
        public String getSessionToken() { return sessionToken; }
    }
}
