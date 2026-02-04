package com.mishra;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Account {

    private static final Logger logger = LoggerFactory.getLogger(Account.class);

    private String username;
    private String password;
    private String password1;
    private String name;

    public Account(String username, String password, String password1, String name) {
        this.username = username;
        this.password = password;
        this.password1 = password1;
        this.name = name;
    }

    public Account(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public boolean signUp() {
        boolean done = !username.equals("") && !password.equals("") && !password1.equals("") && password.equals(password1);

        if (!done) {
            logger.warn("Sign up validation failed: empty fields or password mismatch");
            return false;
        }

        DBConnection dbConnection = new DBConnection();
        String checkUserSql = "SELECT Username FROM Account WHERE Username = ?";
        String insertSql = "INSERT INTO Account(Username, Password, Name) VALUES (?, ?, ?)";

        try (Connection conn = dbConnection.openConn()) {
            if (conn == null) {
                logger.error("Failed to obtain database connection");
                return false;
            }

            try (PreparedStatement checkStmt = conn.prepareStatement(checkUserSql)) {
                checkStmt.setString(1, username);
                try (ResultSet rs = checkStmt.executeQuery()) {
                    if (rs.next()) {
                        logger.info("Username already exists: {}", username);
                        return false;
                    }
                }
            }

            try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                insertStmt.setString(1, username);
                insertStmt.setString(2, password);
                insertStmt.setString(3, name);
                insertStmt.executeUpdate();
                logger.info("Account created successfully for username: {}", username);
                return true;
            }

        } catch (SQLException e) {
            logger.error("SQL error during sign up for username: {}", username, e);
            return false;
        } catch (Exception e) {
            logger.error("Unexpected error during sign up for username: {}", username, e);
            return false;
        }
    }

    public String signIn() {
        boolean done = !username.equals("") && !password.equals("");

        if (!done) {
            logger.warn("Sign in validation failed: empty username or password");
            return "";
        }

        DBConnection dbConnection = new DBConnection();
        String sql = "SELECT Name FROM Account WHERE Username = ? AND Password = ?";

        try (Connection conn = dbConnection.openConn()) {
            if (conn == null) {
                logger.error("Failed to obtain database connection");
                return "";
            }

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, username);
                stmt.setString(2, password);

                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        name = rs.getString(1);
                        logger.info("User signed in successfully: {}", username);
                        return name;
                    }
                }
            }

        } catch (SQLException e) {
            logger.error("SQL error during sign in for username: {}", username, e);
        } catch (Exception e) {
            logger.error("Unexpected error during sign in for username: {}", username, e);
        }

        logger.info("Sign in failed for username: {}", username);
        return "";
    }

    public boolean changePassword(String newPassword) {
        DBConnection dbConnection = new DBConnection();
        String checkSql = "SELECT * FROM Account WHERE Username = ? AND Password = ?";
        String updateSql = "UPDATE Account SET Password = ? WHERE Username = ?";

        try (Connection conn = dbConnection.openConn()) {
            if (conn == null) {
                logger.error("Failed to obtain database connection");
                return false;
            }

            try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
                checkStmt.setString(1, username);
                checkStmt.setString(2, password);

                try (ResultSet rs = checkStmt.executeQuery()) {
                    if (!rs.next()) {
                        logger.warn("Password change failed: invalid current credentials for username: {}", username);
                        return false;
                    }
                }
            }

            try (PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                updateStmt.setString(1, newPassword);
                updateStmt.setString(2, username);
                updateStmt.executeUpdate();
                logger.info("Password changed successfully for username: {}", username);
                return true;
            }

        } catch (SQLException e) {
            logger.error("SQL error during password change for username: {}", username, e);
            return false;
        } catch (Exception e) {
            logger.error("Unexpected error during password change for username: {}", username, e);
            return false;
        }
    }

    public String getUsername() {
        return username;
    }

    public String getName() {
        return name;
    }
}
