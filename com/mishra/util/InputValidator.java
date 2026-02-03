/******************************************************************************
*   Input Validation Utility for Banking Application
*   Provides validation and sanitization to prevent injection attacks
*******************************************************************************/
package com.mishra.util;

import java.util.regex.Pattern;

public class InputValidator {
    
    private static InputValidator instance;
    private final BankingLogger logger = BankingLogger.getInstance();
    
    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[a-zA-Z0-9_]{3,50}$");
    private static final Pattern NAME_PATTERN = Pattern.compile("^[a-zA-Z\\s'-]{1,100}$");
    private static final Pattern ACCOUNT_NUMBER_PATTERN = Pattern.compile("^[a-zA-Z0-9-]{5,50}$");
    private static final Pattern AMOUNT_PATTERN = Pattern.compile("^\\d+(\\.\\d{1,2})?$");
    private static final Pattern DATE_PATTERN = Pattern.compile("^\\d{4}-\\d{2}-\\d{2}$");
    
    private static final float MAX_TRANSACTION_AMOUNT = 1000000.00f;
    private static final float MIN_TRANSACTION_AMOUNT = 0.01f;
    
    private InputValidator() {}
    
    public static synchronized InputValidator getInstance() {
        if (instance == null) {
            instance = new InputValidator();
        }
        return instance;
    }
    
    public ValidationResult validateUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            return ValidationResult.invalid("Username is required");
        }
        
        String trimmed = username.trim();
        
        if (trimmed.length() < 3) {
            return ValidationResult.invalid("Username must be at least 3 characters");
        }
        
        if (trimmed.length() > 50) {
            return ValidationResult.invalid("Username must not exceed 50 characters");
        }
        
        if (!USERNAME_PATTERN.matcher(trimmed).matches()) {
            return ValidationResult.invalid("Username can only contain letters, numbers, and underscores");
        }
        
        if (containsSqlInjection(trimmed)) {
            logger.warn("InputValidator", "Potential SQL injection attempt in username: " + maskSensitive(trimmed));
            return ValidationResult.invalid("Invalid characters in username");
        }
        
        return ValidationResult.valid(trimmed);
    }
    
    public ValidationResult validatePassword(String password) {
        if (password == null || password.isEmpty()) {
            return ValidationResult.invalid("Password is required");
        }
        
        if (password.length() < 6) {
            return ValidationResult.invalid("Password must be at least 6 characters");
        }
        
        if (password.length() > 100) {
            return ValidationResult.invalid("Password must not exceed 100 characters");
        }
        
        return ValidationResult.valid(password);
    }
    
    public ValidationResult validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return ValidationResult.invalid("Name is required");
        }
        
        String trimmed = name.trim();
        
        if (trimmed.length() > 100) {
            return ValidationResult.invalid("Name must not exceed 100 characters");
        }
        
        if (!NAME_PATTERN.matcher(trimmed).matches()) {
            return ValidationResult.invalid("Name contains invalid characters");
        }
        
        if (containsSqlInjection(trimmed)) {
            logger.warn("InputValidator", "Potential SQL injection attempt in name");
            return ValidationResult.invalid("Invalid characters in name");
        }
        
        return ValidationResult.valid(trimmed);
    }
    
    public ValidationResult validateAccountNumber(String accountNumber) {
        if (accountNumber == null || accountNumber.trim().isEmpty()) {
            return ValidationResult.invalid("Account number is required");
        }
        
        String trimmed = accountNumber.trim();
        
        if (!ACCOUNT_NUMBER_PATTERN.matcher(trimmed).matches()) {
            return ValidationResult.invalid("Invalid account number format");
        }
        
        if (containsSqlInjection(trimmed)) {
            logger.warn("InputValidator", "Potential SQL injection attempt in account number");
            return ValidationResult.invalid("Invalid characters in account number");
        }
        
        return ValidationResult.valid(trimmed);
    }
    
    public ValidationResult validateAmount(String amountStr) {
        if (amountStr == null || amountStr.trim().isEmpty()) {
            return ValidationResult.invalid("Amount is required");
        }
        
        String trimmed = amountStr.trim();
        
        if (!AMOUNT_PATTERN.matcher(trimmed).matches()) {
            return ValidationResult.invalid("Invalid amount format");
        }
        
        try {
            float amount = Float.parseFloat(trimmed);
            return validateAmount(amount);
        } catch (NumberFormatException e) {
            return ValidationResult.invalid("Invalid amount value");
        }
    }
    
    public ValidationResult validateAmount(float amount) {
        if (amount < MIN_TRANSACTION_AMOUNT) {
            return ValidationResult.invalid(
                String.format("Amount must be at least $%.2f", MIN_TRANSACTION_AMOUNT));
        }
        
        if (amount > MAX_TRANSACTION_AMOUNT) {
            return ValidationResult.invalid(
                String.format("Amount cannot exceed $%.2f", MAX_TRANSACTION_AMOUNT));
        }
        
        if (Float.isNaN(amount) || Float.isInfinite(amount)) {
            return ValidationResult.invalid("Invalid amount value");
        }
        
        return ValidationResult.valid(String.valueOf(amount));
    }
    
    public ValidationResult validateDate(String date) {
        if (date == null || date.trim().isEmpty()) {
            return ValidationResult.invalid("Date is required");
        }
        
        String trimmed = date.trim();
        
        if (!DATE_PATTERN.matcher(trimmed).matches()) {
            return ValidationResult.invalid("Date must be in YYYY-MM-DD format");
        }
        
        try {
            String[] parts = trimmed.split("-");
            int year = Integer.parseInt(parts[0]);
            int month = Integer.parseInt(parts[1]);
            int day = Integer.parseInt(parts[2]);
            
            if (year < 1900 || year > 2100) {
                return ValidationResult.invalid("Invalid year");
            }
            if (month < 1 || month > 12) {
                return ValidationResult.invalid("Invalid month");
            }
            if (day < 1 || day > 31) {
                return ValidationResult.invalid("Invalid day");
            }
            
        } catch (NumberFormatException e) {
            return ValidationResult.invalid("Invalid date format");
        }
        
        return ValidationResult.valid(trimmed);
    }
    
    public ValidationResult validateAccountType(String accountType) {
        if (accountType == null || accountType.trim().isEmpty()) {
            return ValidationResult.invalid("Account type is required");
        }
        
        String trimmed = accountType.trim().toLowerCase();
        
        if (!trimmed.equals("checking") && !trimmed.equals("savings")) {
            return ValidationResult.invalid("Account type must be 'Checking' or 'Savings'");
        }
        
        return ValidationResult.valid(trimmed);
    }
    
    private boolean containsSqlInjection(String input) {
        if (input == null) return false;
        
        String lower = input.toLowerCase();
        
        String[] sqlKeywords = {
            "select ", "insert ", "update ", "delete ", "drop ", "truncate ",
            "union ", "exec ", "execute ", "--", "/*", "*/", ";--",
            "' or ", "' and ", "1=1", "1 = 1", "' --", "admin'--"
        };
        
        for (String keyword : sqlKeywords) {
            if (lower.contains(keyword)) {
                return true;
            }
        }
        
        if (input.contains("'") && (lower.contains(" or ") || lower.contains(" and "))) {
            return true;
        }
        
        return false;
    }
    
    public String sanitizeForDisplay(String input) {
        if (input == null) return "";
        
        return input
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&#x27;");
    }
    
    private String maskSensitive(String input) {
        if (input == null || input.length() <= 4) {
            return "****";
        }
        return input.substring(0, 2) + "****" + input.substring(input.length() - 2);
    }
    
    public static class ValidationResult {
        private final boolean valid;
        private final String message;
        private final String sanitizedValue;
        
        private ValidationResult(boolean valid, String message, String sanitizedValue) {
            this.valid = valid;
            this.message = message;
            this.sanitizedValue = sanitizedValue;
        }
        
        public static ValidationResult valid(String sanitizedValue) {
            return new ValidationResult(true, null, sanitizedValue);
        }
        
        public static ValidationResult invalid(String message) {
            return new ValidationResult(false, message, null);
        }
        
        public boolean isValid() {
            return valid;
        }
        
        public String getMessage() {
            return message;
        }
        
        public String getSanitizedValue() {
            return sanitizedValue;
        }
    }
}
