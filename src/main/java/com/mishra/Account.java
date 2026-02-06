/******************************************************************************
*	Program Author: Kavita Mishra for CSCI 6810 Java and the Internet	  *
*	Date: September, 2018													  *
*   Modernized for Java 17 with PreparedStatement and try-with-resources      *
*******************************************************************************/

package com.mishra;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Account {
    private String Username;
    private String Password;
    private String Password1;
    private String Name;

    public Account(String UN, String PassW, String PassW1, String NM) {
        Username = UN;
        Password = PassW;
        Password1 = PassW1;
        Name = NM;
    }

    public Account(String UN, String PassW) {
        Username = UN;
        Password = PassW;
    }

    public boolean signUp() {
        boolean done = !Username.equals("") && !Password.equals("") && !Password1.equals("") && Password.equals(Password1);
        
        if (!done) {
            return false;
        }
        
        try (DBConnection ToDB = new DBConnection();
             Connection DBConn = ToDB.openConn()) {
            
            String checkSQL = "SELECT Username FROM Account WHERE Username = ?";
            try (PreparedStatement checkStmt = DBConn.prepareStatement(checkSQL)) {
                checkStmt.setString(1, Username);
                try (ResultSet Rslt = checkStmt.executeQuery()) {
                    if (Rslt.next()) {
                        return false;
                    }
                }
            }
            
            String insertSQL = "INSERT INTO Account(Username, Password, Name) VALUES (?, ?, ?)";
            try (PreparedStatement insertStmt = DBConn.prepareStatement(insertSQL)) {
                insertStmt.setString(1, Username);
                insertStmt.setString(2, Password);
                insertStmt.setString(3, Name);
                insertStmt.executeUpdate();
            }
            
            return true;
            
        } catch (SQLException e) {
            System.out.println("SQLException: " + e);
            SQLException nextException = e;
            while (nextException != null) {
                System.out.println("SQLState: " + nextException.getSQLState());
                System.out.println("Message: " + nextException.getMessage());
                System.out.println("Vendor: " + nextException.getErrorCode());
                nextException = nextException.getNextException();
                System.out.println("");
            }
            return false;
        } catch (Exception e) {
            System.out.println("Exception: " + e);
            e.printStackTrace();
            return false;
        }
    }

    public String signIn() {
        boolean done = !Username.equals("") && !Password.equals("");
        
        if (!done) {
            return Name;
        }
        
        try (DBConnection ToDB = new DBConnection();
             Connection DBConn = ToDB.openConn()) {
            
            String SQL_Command = "SELECT Name FROM Account WHERE Username = ? AND Password = ?";
            try (PreparedStatement pstmt = DBConn.prepareStatement(SQL_Command)) {
                pstmt.setString(1, Username);
                pstmt.setString(2, Password);
                try (ResultSet Rslt = pstmt.executeQuery()) {
                    if (Rslt.next()) {
                        Name = Rslt.getString(1);
                    }
                }
            }
            
        } catch (SQLException e) {
            System.out.println("SQLException: " + e);
            SQLException nextException = e;
            while (nextException != null) {
                System.out.println("SQLState: " + nextException.getSQLState());
                System.out.println("Message: " + nextException.getMessage());
                System.out.println("Vendor: " + nextException.getErrorCode());
                nextException = nextException.getNextException();
                System.out.println("");
            }
        } catch (Exception e) {
            System.out.println("Exception: " + e);
            e.printStackTrace();
        }
        
        return Name;
    }

    public boolean changePassword(String NewPassword) {
        try (DBConnection ToDB = new DBConnection();
             Connection DBConn = ToDB.openConn()) {
            
            String checkSQL = "SELECT * FROM Account WHERE Username = ? AND Password = ?";
            try (PreparedStatement checkStmt = DBConn.prepareStatement(checkSQL)) {
                checkStmt.setString(1, Username);
                checkStmt.setString(2, Password);
                try (ResultSet Rslt = checkStmt.executeQuery()) {
                    if (!Rslt.next()) {
                        return false;
                    }
                }
            }
            
            String updateSQL = "UPDATE Account SET Password = ? WHERE Username = ?";
            try (PreparedStatement updateStmt = DBConn.prepareStatement(updateSQL)) {
                updateStmt.setString(1, NewPassword);
                updateStmt.setString(2, Username);
                updateStmt.executeUpdate();
            }
            
            return true;
            
        } catch (SQLException e) {
            System.out.println("SQLException: " + e);
            SQLException nextException = e;
            while (nextException != null) {
                System.out.println("SQLState: " + nextException.getSQLState());
                System.out.println("Message: " + nextException.getMessage());
                System.out.println("Vendor: " + nextException.getErrorCode());
                nextException = nextException.getNextException();
                System.out.println("");
            }
            return false;
        } catch (Exception e) {
            System.out.println("Exception: " + e);
            e.printStackTrace();
            return false;
        }
    }
}
