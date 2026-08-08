package com.judge.config;

import java.security.SecureRandom;
import java.util.Base64;

/**
 * Simple password hashing utility for the Online Code Judge.
 * Implements basic salted hashing with multiple iterations.
 * 
 * Note: For production, consider using a proper library like BCrypt.
 * This implementation provides reasonable security for educational purposes.
 */
public class PasswordHasher {

    private static final int SALT_LENGTH = 32;
    private static final int HASH_ITERATIONS = 10000;
    private static final int HASH_LENGTH = 32;
    
    private static final SecureRandom random = new SecureRandom();

    /**
     * Hashes a password with a random salt.
     * @param password the plain text password
     * @return the hashed password (base64 encoded)
     */
    public static String hashPassword(String password) {
        // Generate random salt
        byte[] salt = new byte[SALT_LENGTH];
        random.nextBytes(salt);
        
        // Hash the password with the salt
        byte[] hash = hashWithSalt(password.toCharArray(), salt);
        
        // Combine salt and hash
        byte[] combined = new byte[salt.length + hash.length];
        System.arraycopy(salt, 0, combined, 0, salt.length);
        System.arraycopy(hash, 0, combined, salt.length, hash.length);
        
        // Return base64 encoded string
        return Base64.getEncoder().encodeToString(combined);
    }

    /**
     * Verifies a password against a stored hash.
     * @param password the plain text password to verify
     * @param storedHash the stored hash (base64 encoded)
     * @return true if password matches, false otherwise
     */
    public static boolean verifyPassword(String password, String storedHash) {
        try {
            // Decode the stored hash
            byte[] combined = Base64.getDecoder().decode(storedHash);
            
            // Extract salt and hash
            byte[] salt = new byte[SALT_LENGTH];
            byte[] storedHashBytes = new byte[HASH_LENGTH];
            
            System.arraycopy(combined, 0, salt, 0, SALT_LENGTH);
            System.arraycopy(combined, SALT_LENGTH, storedHashBytes, 0, HASH_LENGTH);
            
            // Hash the provided password with the same salt
            byte[] computedHash = hashWithSalt(password.toCharArray(), salt);
            
            // Compare hashes
            return slowEquals(storedHashBytes, computedHash);
            
        } catch (Exception e) {
            System.err.println("Error verifying password: " + e.getMessage());
            return false;
        }
    }

    /**
     * Hashes password with salt using multiple iterations.
     * @param password the password character array
     * @param salt the salt bytes
     * @return the hashed password bytes
     */
    private static byte[] hashWithSalt(char[] password, byte[] salt) {
        try {
            java.security.MessageDigest digest = java.security.MessageDigest.getInstance("SHA-256");
            
            // Add salt to digest
            digest.update(salt);
            
            // Hash password multiple times
            byte[] hash = digest.digest(toBytes(password));
            
            for (int i = 0; i < HASH_ITERATIONS; i++) {
                digest.reset();
                digest.update(hash);
                digest.update(salt);
                hash = digest.digest(hash);
            }
            
            // Clear password from memory
            java.util.Arrays.fill(password, '\0');
            
            return hash;
            
        } catch (Exception e) {
            throw new RuntimeException("Hashing error", e);
        }
    }

    /**
     * Converts character array to byte array.
     * @param chars the character array
     * @return the byte array
     */
    private static byte[] toBytes(char[] chars) {
        byte[] bytes = new byte[chars.length * 2];
        for (int i = 0; i < chars.length; i++) {
            bytes[i * 2] = (byte) (chars[i] >> 8);
            bytes[i * 2 + 1] = (byte) chars[i];
        }
        return bytes;
    }

    /**
     * Compares two byte arrays in constant time to prevent timing attacks.
     * @param a first byte array
     * @param b second byte array
     * @return true if arrays are equal, false otherwise
     */
    private static boolean slowEquals(byte[] a, byte[] b) {
        int diff = a.length ^ b.length;
        for (int i = 0; i < a.length && i < b.length; i++) {
            diff |= a[i] ^ b[i];
        }
        return diff == 0;
    }

    /**
     * Main method for testing password hashing.
     */
    public static void main(String[] args) {
        String password = "test123";
        System.out.println("Testing password hashing...");
        
        // Hash the password
        String hash = hashPassword(password);
        System.out.println("Hash: " + hash);
        
        // Verify correct password
        boolean correct = verifyPassword(password, hash);
        System.out.println("Correct password verification: " + correct);
        
        // Verify incorrect password
        boolean incorrect = verifyPassword("wrong", hash);
        System.out.println("Incorrect password verification: " + incorrect);
        
        System.out.println("Password hashing test completed!");
    }
}
