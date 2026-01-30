package com.mishra;

import at.favre.lib.crypto.bcrypt.BCrypt;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Utility class for secure password hashing using BCrypt.
 * Replaces plaintext password storage with industry-standard hashing.
 */
public final class PasswordUtils {

    private static final Logger logger = LoggerFactory.getLogger(PasswordUtils.class);
    
    private static final int BCRYPT_COST = 12;

    private PasswordUtils() {
    }

    /**
     * Hashes a plaintext password using BCrypt.
     * 
     * @param plainPassword the plaintext password to hash
     * @return BCrypt hash string
     */
    public static String hashPassword(String plainPassword) {
        if (plainPassword == null || plainPassword.isEmpty()) {
            throw new IllegalArgumentException("Password cannot be null or empty");
        }
        String hash = BCrypt.withDefaults().hashToString(BCRYPT_COST, plainPassword.toCharArray());
        logger.debug("Password hashed successfully");
        return hash;
    }

    /**
     * Verifies a plaintext password against a BCrypt hash.
     * 
     * @param plainPassword the plaintext password to verify
     * @param hashedPassword the BCrypt hash to verify against
     * @return true if password matches, false otherwise
     */
    public static boolean verifyPassword(String plainPassword, String hashedPassword) {
        if (plainPassword == null || hashedPassword == null) {
            return false;
        }
        BCrypt.Result result = BCrypt.verifyer().verify(plainPassword.toCharArray(), hashedPassword);
        return result.verified;
    }

    /**
     * Checks if a password is already hashed with BCrypt.
     * BCrypt hashes start with $2a$, $2b$, or $2y$.
     * 
     * @param password the password to check
     * @return true if password appears to be a BCrypt hash
     */
    public static boolean isBCryptHash(String password) {
        if (password == null || password.length() < 4) {
            return false;
        }
        return password.startsWith("$2a$") || 
               password.startsWith("$2b$") || 
               password.startsWith("$2y$");
    }
}
