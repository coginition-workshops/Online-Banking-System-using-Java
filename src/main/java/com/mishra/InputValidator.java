package com.mishra;

import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Utility class for input validation to prevent injection attacks.
 */
public final class InputValidator {

    private static final Logger logger = LoggerFactory.getLogger(InputValidator.class);
    
    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[a-zA-Z0-9_]{3,50}$");
    private static final Pattern ACCOUNT_NUMBER_PATTERN = Pattern.compile("^[a-zA-Z0-9]{1,20}$");
    private static final Pattern NAME_PATTERN = Pattern.compile("^[a-zA-Z\\s'-]{1,100}$");
    private static final int MAX_PASSWORD_LENGTH = 128;
    private static final int MIN_PASSWORD_LENGTH = 8;

    private InputValidator() {
    }

    /**
     * Validates username format.
     * 
     * @param username the username to validate
     * @return true if valid, false otherwise
     */
    public static boolean isValidUsername(String username) {
        if (username == null || username.isEmpty()) {
            logger.warn("Username validation failed: null or empty");
            return false;
        }
        boolean valid = USERNAME_PATTERN.matcher(username).matches();
        if (!valid) {
            logger.warn("Username validation failed: invalid format");
        }
        return valid;
    }

    /**
     * Validates password meets minimum requirements.
     * 
     * @param password the password to validate
     * @return true if valid, false otherwise
     */
    public static boolean isValidPassword(String password) {
        if (password == null) {
            logger.warn("Password validation failed: null");
            return false;
        }
        if (password.length() < MIN_PASSWORD_LENGTH) {
            logger.warn("Password validation failed: too short");
            return false;
        }
        if (password.length() > MAX_PASSWORD_LENGTH) {
            logger.warn("Password validation failed: too long");
            return false;
        }
        return true;
    }

    /**
     * Validates account number format.
     * 
     * @param accountNumber the account number to validate
     * @return true if valid, false otherwise
     */
    public static boolean isValidAccountNumber(String accountNumber) {
        if (accountNumber == null || accountNumber.isEmpty()) {
            logger.warn("Account number validation failed: null or empty");
            return false;
        }
        boolean valid = ACCOUNT_NUMBER_PATTERN.matcher(accountNumber).matches();
        if (!valid) {
            logger.warn("Account number validation failed: invalid format");
        }
        return valid;
    }

    /**
     * Validates customer name format.
     * 
     * @param name the name to validate
     * @return true if valid, false otherwise
     */
    public static boolean isValidName(String name) {
        if (name == null || name.isEmpty()) {
            logger.warn("Name validation failed: null or empty");
            return false;
        }
        boolean valid = NAME_PATTERN.matcher(name).matches();
        if (!valid) {
            logger.warn("Name validation failed: invalid format");
        }
        return valid;
    }

    /**
     * Validates amount is positive and within reasonable bounds.
     * 
     * @param amount the amount to validate
     * @return true if valid, false otherwise
     */
    public static boolean isValidAmount(float amount) {
        if (amount <= 0) {
            logger.warn("Amount validation failed: must be positive");
            return false;
        }
        if (amount > 1_000_000_000) {
            logger.warn("Amount validation failed: exceeds maximum");
            return false;
        }
        return true;
    }

    /**
     * Parses amount string safely.
     * 
     * @param amountStr the amount string to parse
     * @return parsed float value, or -1 if invalid
     */
    public static float parseAmount(String amountStr) {
        if (amountStr == null || amountStr.isEmpty()) {
            return -1;
        }
        try {
            float amount = Float.parseFloat(amountStr);
            return isValidAmount(amount) ? amount : -1;
        } catch (NumberFormatException e) {
            logger.warn("Amount parsing failed: {}", e.getMessage());
            return -1;
        }
    }

    /**
     * Sanitizes string input by trimming whitespace.
     * 
     * @param input the input to sanitize
     * @return sanitized string or empty string if null
     */
    public static String sanitize(String input) {
        return input == null ? "" : input.trim();
    }
}
