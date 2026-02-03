/******************************************************************************
*	Program Author: Kavita Mishra for CSCI 6810 Java and the Internet	  *
*	Date: September, 2018													  *
*   Updated: Performance improvements - PreparedStatement, try-with-resources *
*******************************************************************************/

package com.mishra;

import java.sql.*;

public class Account {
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
        if (username == null || username.isEmpty() || 
            password == null || password.isEmpty() || 
            password1 == null || password1.isEmpty() || 
            !password.equals(password1)) {
            return false;
        }

        String checkSql = "SELECT Username FROM Account WHERE Username = ?";
        String insertSql = "INSERT INTO Account(Username, Password, Name) VALUES (?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement checkStmt = conn.prepareStatement(checkSql);
             PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {

            checkStmt.setString(1, username);
            try (ResultSet rs = checkStmt.executeQuery()) {
                if (rs.next()) {
                    return false;
                }
            }

            insertStmt.setString(1, username);
            insertStmt.setString(2, password);
            insertStmt.setString(3, name);
            insertStmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            logSQLException(e);
            return false;
        }
    }

    public String signIn() {
        if (username == null || username.isEmpty() || 
            password == null || password.isEmpty()) {
            return "";
        }

        String sql = "SELECT Name FROM Account WHERE Username = ? AND Password = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            pstmt.setString(2, password);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    name = rs.getString(1);
                    return name;
                }
            }
        } catch (SQLException e) {
            logSQLException(e);
        }
        return "";
    }

    public boolean changePassword(String newPassword) {
        if (newPassword == null || newPassword.isEmpty()) {
            return false;
        }

        String verifySql = "SELECT Username FROM Account WHERE Username = ? AND Password = ?";
        String updateSql = "UPDATE Account SET Password = ? WHERE Username = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement verifyStmt = conn.prepareStatement(verifySql);
             PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {

            verifyStmt.setString(1, username);
            verifyStmt.setString(2, password);

            try (ResultSet rs = verifyStmt.executeQuery()) {
                if (!rs.next()) {
                    return false;
                }
            }

            updateStmt.setString(1, newPassword);
            updateStmt.setString(2, username);
            int rowsAffected = updateStmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            logSQLException(e);
            return false;
        }
    }

    private void logSQLException(SQLException e) {
        System.err.println("SQLException: " + e.getMessage());
        while (e != null) {
            System.err.println("SQLState: " + e.getSQLState());
            System.err.println("Error Code: " + e.getErrorCode());
            e = e.getNextException();
        }
    }
}
