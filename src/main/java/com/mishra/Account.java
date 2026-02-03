/******************************************************************************
*   Program Author: Kavita Mishra for CSCI 6810 Java and the Internet         *
*   Date: September, 2018                                                     *
*   Updated: February 2026 - Migrated to Java 21                              *
*******************************************************************************/

package com.mishra;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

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
        boolean done = !username.isEmpty() && !password.isEmpty() && !password1.isEmpty() && password.equals(password1);

        if (!done) {
            return false;
        }

        String checkUserSql = """
            SELECT Username FROM Account WHERE Username = ?
            """;

        String insertSql = """
            INSERT INTO Account(Username, Password, Name) VALUES (?, ?, ?)
            """;

        DBConnection toDB = new DBConnection();
        try (Connection dbConn = toDB.openConn();
             PreparedStatement checkStmt = dbConn.prepareStatement(checkUserSql)) {

            checkStmt.setString(1, username);
            try (ResultSet rslt = checkStmt.executeQuery()) {
                if (rslt.next()) {
                    return false;
                }
            }

            try (PreparedStatement insertStmt = dbConn.prepareStatement(insertSql)) {
                insertStmt.setString(1, username);
                insertStmt.setString(2, password);
                insertStmt.setString(3, name);
                insertStmt.executeUpdate();
            }

        } catch (SQLException e) {
            done = false;
            logSQLException(e);
        } catch (Exception e) {
            done = false;
            System.out.println("Exception: " + e);
            e.printStackTrace();
        }

        return done;
    }

    public String signIn() {
        if (username.isEmpty() || password.isEmpty()) {
            return name;
        }

        String sql = """
            SELECT Name FROM Account WHERE Username = ? AND Password = ?
            """;

        DBConnection toDB = new DBConnection();
        try (Connection dbConn = toDB.openConn();
             PreparedStatement stmt = dbConn.prepareStatement(sql)) {

            stmt.setString(1, username);
            stmt.setString(2, password);

            try (ResultSet rslt = stmt.executeQuery()) {
                if (rslt.next()) {
                    name = rslt.getString(1);
                }
            }

        } catch (SQLException e) {
            logSQLException(e);
        } catch (Exception e) {
            System.out.println("Exception: " + e);
            e.printStackTrace();
        }

        return name;
    }

    public boolean changePassword(String newPassword) {
        boolean done = false;

        String checkSql = """
            SELECT * FROM Account WHERE Username = ? AND Password = ?
            """;

        String updateSql = """
            UPDATE Account SET Password = ? WHERE Username = ?
            """;

        DBConnection toDB = new DBConnection();
        try (Connection dbConn = toDB.openConn();
             PreparedStatement checkStmt = dbConn.prepareStatement(checkSql)) {

            checkStmt.setString(1, username);
            checkStmt.setString(2, password);

            try (ResultSet rslt = checkStmt.executeQuery()) {
                if (rslt.next()) {
                    try (PreparedStatement updateStmt = dbConn.prepareStatement(updateSql)) {
                        updateStmt.setString(1, newPassword);
                        updateStmt.setString(2, username);
                        updateStmt.executeUpdate();
                        done = true;
                    }
                }
            }

        } catch (SQLException e) {
            done = false;
            logSQLException(e);
        } catch (Exception e) {
            done = false;
            System.out.println("Exception: " + e);
            e.printStackTrace();
        }

        return done;
    }

    private void logSQLException(SQLException e) {
        System.out.println("SQLException: " + e);
        while (e != null) {
            System.out.println("SQLState: " + e.getSQLState());
            System.out.println("Message: " + e.getMessage());
            System.out.println("Vendor: " + e.getErrorCode());
            e = e.getNextException();
            System.out.println();
        }
    }
}
