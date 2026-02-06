/******************************************************************************
*	Program Author: Dr. Yongming Tang for CSCI 6810 Java and the Internet	  *
*	Date: October, 2013													      *
*   Modernized for Java 17 with PreparedStatement and try-with-resources      *
*******************************************************************************/
package com.mishra;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class CheckingAccount {
    private String CheckingAccountNumber;
    private String CustomerName;
    private String CustomerID;
    private float Balance = -1;
    private float Amount = -1;

    public CheckingAccount(String CA_Num, String Cust_Name, String Cust_ID, String Amt) {
        CheckingAccountNumber = CA_Num;
        CustomerName = Cust_Name;
        CustomerID = Cust_ID;
        Amount = Float.parseFloat(Amt);
    }

    public CheckingAccount(String CA_Num) {
        CheckingAccountNumber = CA_Num;
    }

    public CheckingAccount() {
    }

    public boolean openAcct() {
        try (DBConnection ToDB = new DBConnection();
             Connection DBConn = ToDB.openConn()) {
            
            String checkSQL = "SELECT CheckingAccountNumber FROM CheckingAccount WHERE CheckingAccountNumber = ?";
            try (PreparedStatement checkStmt = DBConn.prepareStatement(checkSQL)) {
                checkStmt.setString(1, CheckingAccountNumber);
                try (ResultSet Rslt = checkStmt.executeQuery()) {
                    if (Rslt.next()) {
                        return false;
                    }
                }
            }
            
            String insertSQL = "INSERT INTO CheckingAccount(CheckingAccountNumber, CustomerName, Balance, CustomerID) VALUES (?, ?, ?, ?)";
            try (PreparedStatement insertStmt = DBConn.prepareStatement(insertSQL)) {
                insertStmt.setString(1, CheckingAccountNumber);
                insertStmt.setString(2, CustomerName);
                insertStmt.setFloat(3, Amount);
                insertStmt.setString(4, CustomerID);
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

    public String getAccno(String C_ID) {
        try (DBConnection ToDB = new DBConnection();
             Connection DBConn = ToDB.openConn()) {
            
            String SQL_Command = "SELECT CheckingAccountNumber FROM CheckingAccount WHERE CustomerID = ?";
            try (PreparedStatement pstmt = DBConn.prepareStatement(SQL_Command)) {
                pstmt.setString(1, C_ID);
                try (ResultSet Rslt = pstmt.executeQuery()) {
                    while (Rslt.next()) {
                        CheckingAccountNumber = Rslt.getString("CheckingAccountNumber");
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
        }
        return CheckingAccountNumber;
    }

    public float getBalance() {
        try (DBConnection ToDB = new DBConnection();
             Connection DBConn = ToDB.openConn()) {
            
            String SQL_Command = "SELECT Balance FROM CheckingAccount WHERE CheckingAccountNumber = ?";
            try (PreparedStatement pstmt = DBConn.prepareStatement(SQL_Command)) {
                pstmt.setString(1, CheckingAccountNumber);
                try (ResultSet Rslt = pstmt.executeQuery()) {
                    while (Rslt.next()) {
                        Balance = Rslt.getFloat(1);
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
        return Balance;
    }

    public float getBalance(String ChkAcctNumber) {
        try (DBConnection ToDB = new DBConnection();
             Connection DBConn = ToDB.openConn()) {
            
            String SQL_Command = "SELECT Balance FROM CheckingAccount WHERE CheckingAccountNumber = ?";
            try (PreparedStatement pstmt = DBConn.prepareStatement(SQL_Command)) {
                pstmt.setString(1, ChkAcctNumber);
                try (ResultSet Rslt = pstmt.executeQuery()) {
                    while (Rslt.next()) {
                        Balance = Rslt.getFloat(1);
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
        return Balance;
    }

    public boolean deposit(String C_ID) {
        boolean done = !CheckingAccountNumber.equals("") && !CustomerID.equals("");
        
        if (!done) {
            return false;
        }
        
        try (DBConnection DBconn = new DBConnection();
             Connection conn = DBconn.openConn()) {
            
            String selectSQL = "SELECT Balance FROM CheckingAccount WHERE CheckingAccountNumber = ? AND CustomerID = ?";
            try (PreparedStatement selectStmt = conn.prepareStatement(selectSQL)) {
                selectStmt.setString(1, CheckingAccountNumber);
                selectStmt.setString(2, C_ID);
                try (ResultSet reslt = selectStmt.executeQuery()) {
                    while (reslt.next()) {
                        Balance = reslt.getFloat(1);
                    }
                }
            }
            
            Balance = Balance + Amount;
            
            String updateSQL = "UPDATE CheckingAccount SET Balance = ? WHERE CheckingAccountNumber = ?";
            try (PreparedStatement updateStmt = conn.prepareStatement(updateSQL)) {
                updateStmt.setFloat(1, Balance);
                updateStmt.setString(2, CheckingAccountNumber);
                updateStmt.executeUpdate();
            }
            
            return true;
            
        } catch (SQLException e) {
            System.out.println("SQLException: " + e);
            System.out.println("SQLExceptionState: " + e.getSQLState());
            System.out.println("Message: " + e.getMessage());
            System.out.println("Vendor: " + e.getErrorCode());
            return false;
        } catch (Exception e) {
            System.out.println("Exception: " + e);
            e.printStackTrace();
            return false;
        }
    }

    public boolean Withdraw(String C_ID) {
        boolean done = !CheckingAccountNumber.equals("") && !CustomerID.equals("");
        
        if (!done) {
            return false;
        }
        
        try (DBConnection DBconn = new DBConnection();
             Connection Conn = DBconn.openConn()) {
            
            String selectSQL = "SELECT Balance FROM CheckingAccount WHERE CheckingAccountNumber = ? AND CustomerID = ?";
            try (PreparedStatement selectStmt = Conn.prepareStatement(selectSQL)) {
                selectStmt.setString(1, CheckingAccountNumber);
                selectStmt.setString(2, C_ID);
                try (ResultSet rslt = selectStmt.executeQuery()) {
                    while (rslt.next()) {
                        Balance = rslt.getFloat(1);
                    }
                }
            }
            
            if (Balance >= Amount) {
                Balance = Balance - Amount;
                
                String updateSQL = "UPDATE CheckingAccount SET Balance = ? WHERE CheckingAccountNumber = ?";
                try (PreparedStatement updateStmt = Conn.prepareStatement(updateSQL)) {
                    updateStmt.setFloat(1, Balance);
                    updateStmt.setString(2, CheckingAccountNumber);
                    updateStmt.executeUpdate();
                }
            }
            
            return true;
            
        } catch (SQLException e) {
            System.out.println("SQLException: " + e);
            SQLException nextException = e;
            while (nextException != null) {
                System.out.println("SqlExceptionState: " + nextException.getSQLState());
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
