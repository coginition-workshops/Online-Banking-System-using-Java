package com.mishra;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Account class for user authentication and management.
 * Security improvements:
 * - PreparedStatement for SQL injection prevention
 * - BCrypt password hashing
 * - Input validation
 */
public class Account {

    private static final Logger logger = LoggerFactory.getLogger(Account.class);

    private final String username;
    private final String password;
    private final String password1;
    private final String name;

    /**
     * Constructor for sign-up with password confirmation.
     */
    public Account(String username, String password, String password1, String name) {
        this.username = InputValidator.sanitize(username);
        this.password = password;
        this.password1 = password1;
        this.name = InputValidator.sanitize(name);
    }

    /**
     * Constructor for sign-in.
     */
    public Account(String username, String password) {
        this.username = InputValidator.sanitize(username);
        this.password = password;
        this.password1 = null;
        this.name = null;
    }

    /**
     * Registers a new user account with hashed password.
     * 
     * @return true if sign-up successful, false otherwise
     */
    public boolean signUp() {
        if (!validateSignUpInput()) {
            return false;
        }

        String checkSql = "SELECT Username FROM Account WHERE Username = ?";
        String insertSql = "INSERT INTO Account(Username, Password, Name) VALUES (?, ?, ?)";

        try (DBConnection toDB = new DBConnection();
             Connection dbConn = toDB.openConn()) {
            
            if (dbConn == null) {
                logger.error("Failed to open database connection");
                return false;
            }

            try (PreparedStatement checkStmt = dbConn.prepareStatement(checkSql)) {
                checkStmt.setString(1, username);
                try (ResultSet rslt = checkStmt.executeQuery()) {
                    if (rslt.next()) {
                        logger.warn("Sign-up failed: username already exists");
                        return false;
                    }
                }
            }

            String hashedPassword = PasswordUtils.hashPassword(password);

            try (PreparedStatement insertStmt = dbConn.prepareStatement(insertSql)) {
                insertStmt.setString(1, username);
                insertStmt.setString(2, hashedPassword);
                insertStmt.setString(3, name);
                insertStmt.executeUpdate();
                logger.info("User account created successfully: {}", username);
                return true;
            }

        } catch (SQLException e) {
            logger.error("Database error during sign-up", e);
            return false;
        } catch (Exception e) {
            logger.error("Unexpected error during sign-up", e);
            return false;
        }
    }

    /**
     * Authenticates user and returns customer name if successful.
     * Supports legacy plaintext password migration to BCrypt.
     * 
     * @return customer name if authenticated, empty string otherwise
     */
    public String signIn() {
        if (username.isEmpty() || password == null || password.isEmpty()) {
            logger.warn("Sign-in failed: empty credentials");
            return "";
        }

        String sql = "SELECT Name, Password FROM Account WHERE Username = ?";

        try (DBConnection toDB = new DBConnection();
             Connection dbConn = toDB.openConn()) {
            
            if (dbConn == null) {
                logger.error("Failed to open database connection");
                return "";
            }

            try (PreparedStatement stmt = dbConn.prepareStatement(sql)) {
                stmt.setString(1, username);
                try (ResultSet rslt = stmt.executeQuery()) {
                    if (rslt.next()) {
                        String storedPassword = rslt.getString("Password");
                        String customerName = rslt.getString("Name");

                        if (PasswordUtils.isBCryptHash(storedPassword)) {
                            if (PasswordUtils.verifyPassword(password, storedPassword)) {
                                logger.info("User signed in successfully: {}", username);
                                return customerName;
                            }
                        } else {
                            if (password.equals(storedPassword)) {
                                migrateLegacyPassword();
                                logger.info("User signed in with legacy password, migrated to BCrypt: {}", username);
                                return customerName;
                            }
                        }
                    }
                }
            }

            logger.warn("Sign-in failed: invalid credentials for user: {}", username);
            return "";

        } catch (SQLException e) {
            logger.error("Database error during sign-in", e);
            return "";
        } catch (Exception e) {
            logger.error("Unexpected error during sign-in", e);
            return "";
        }
    }

    /**
     * Changes user password with proper hashing.
     * 
     * @param newPassword the new password
     * @return true if password changed successfully
     */
    public boolean changePassword(String newPassword) {
        if (newPassword == null || newPassword.isEmpty()) {
            logger.warn("Password change failed: new password is empty");
            return false;
        }

        String verifySql = "SELECT * FROM Account WHERE Username = ? AND Password = ?";
        String updateSql = "UPDATE Account SET Password = ? WHERE Username = ?";

        try (DBConnection toDB = new DBConnection();
             Connection dbConn = toDB.openConn()) {
            
            if (dbConn == null) {
                logger.error("Failed to open database connection");
                return false;
            }

            try (PreparedStatement verifyStmt = dbConn.prepareStatement(verifySql)) {
                verifyStmt.setString(1, username);
                
                String storedPasswordHash = getStoredPasswordHash();
                if (storedPasswordHash == null) {
                    return false;
                }
                
                if (!PasswordUtils.verifyPassword(password, storedPasswordHash) && 
                    !password.equals(storedPasswordHash)) {
                    logger.warn("Password change failed: current password incorrect");
                    return false;
                }
            }

            String newHashedPassword = PasswordUtils.hashPassword(newPassword);

            try (PreparedStatement updateStmt = dbConn.prepareStatement(updateSql)) {
                updateStmt.setString(1, newHashedPassword);
                updateStmt.setString(2, username);
                int rowsUpdated = updateStmt.executeUpdate();
                if (rowsUpdated > 0) {
                    logger.info("Password changed successfully for user: {}", username);
                    return true;
                }
            }

            return false;

        } catch (SQLException e) {
            logger.error("Database error during password change", e);
            return false;
        } catch (Exception e) {
            logger.error("Unexpected error during password change", e);
            return false;
        }
    }

    private boolean validateSignUpInput() {
        if (username.isEmpty()) {
            logger.warn("Sign-up validation failed: empty username");
            return false;
        }
        if (password == null || password.isEmpty()) {
            logger.warn("Sign-up validation failed: empty password");
            return false;
        }
        if (password1 == null || password1.isEmpty()) {
            logger.warn("Sign-up validation failed: empty password confirmation");
            return false;
        }
        if (!password.equals(password1)) {
            logger.warn("Sign-up validation failed: passwords do not match");
            return false;
        }
        return true;
    }

    private void migrateLegacyPassword() {
        String updateSql = "UPDATE Account SET Password = ? WHERE Username = ?";
        
        try (DBConnection toDB = new DBConnection();
             Connection dbConn = toDB.openConn()) {
            
            if (dbConn == null) {
                return;
            }

            String hashedPassword = PasswordUtils.hashPassword(password);
            
            try (PreparedStatement stmt = dbConn.prepareStatement(updateSql)) {
                stmt.setString(1, hashedPassword);
                stmt.setString(2, username);
                stmt.executeUpdate();
                logger.info("Legacy password migrated to BCrypt for user: {}", username);
            }
        } catch (SQLException e) {
            logger.error("Failed to migrate legacy password", e);
        }
    }

    private String getStoredPasswordHash() {
        String sql = "SELECT Password FROM Account WHERE Username = ?";
        
        try (DBConnection toDB = new DBConnection();
             Connection dbConn = toDB.openConn()) {
            
            if (dbConn == null) {
                return null;
            }

            try (PreparedStatement stmt = dbConn.prepareStatement(sql)) {
                stmt.setString(1, username);
                try (ResultSet rslt = stmt.executeQuery()) {
                    if (rslt.next()) {
                        return rslt.getString("Password");
                    }
                }
            }
        } catch (SQLException e) {
            logger.error("Failed to retrieve stored password", e);
        }
        return null;
    }
}
