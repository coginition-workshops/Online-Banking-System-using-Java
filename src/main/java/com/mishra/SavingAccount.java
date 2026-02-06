/******************************************************************************
*	Program Author: Kavita Mishra for CSCI 6810 Java and the Internet	  *
*	Date: September, 2018													      *
*   Modernized for Java 17 with PreparedStatement and try-with-resources      *
*******************************************************************************/
package com.mishra;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class SavingAccount {
    private String SavingAccountNumber;
    private String CustomerName;
    private String CustomerID;
    private float Balance = -1;
    private float Amount = -1;

    public SavingAccount(String SA_Num, String Cust_Name, String Cust_ID, String Amt) {
        SavingAccountNumber = SA_Num;
        CustomerName = Cust_Name;
        CustomerID = Cust_ID;
        Amount = Float.parseFloat(Amt);
    }

    public SavingAccount(String SA_Num) {
        SavingAccountNumber = SA_Num;
    }

    public SavingAccount() {
    }

    public boolean openAcct() {
        try (DBConnection ToDB = new DBConnection();
             Connection DBConn = ToDB.openConn()) {
            
            String checkSQL = "SELECT SavingAccountNumber FROM SavingAccount WHERE SavingAccountNumber = ?";
            try (PreparedStatement checkStmt = DBConn.prepareStatement(checkSQL)) {
                checkStmt.setString(1, SavingAccountNumber);
                try (ResultSet Rslt = checkStmt.executeQuery()) {
                    if (Rslt.next()) {
                        return false;
                    }
                }
            }
            
            String insertSQL = "INSERT INTO SavingAccount(SavingAccountNumber, CustomerName, Balance, CustomerID) VALUES (?, ?, ?, ?)";
            try (PreparedStatement insertStmt = DBConn.prepareStatement(insertSQL)) {
                insertStmt.setString(1, SavingAccountNumber);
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
            
            String SQL_Command = "SELECT SavingAccountNumber FROM SavingAccount WHERE CustomerID = ?";
            try (PreparedStatement pstmt = DBConn.prepareStatement(SQL_Command)) {
                pstmt.setString(1, C_ID);
                try (ResultSet Rslt = pstmt.executeQuery()) {
                    while (Rslt.next()) {
                        SavingAccountNumber = Rslt.getString("SavingAccountNumber");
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
        return SavingAccountNumber;
    }

    public float getBalance() {
        try (DBConnection ToDB = new DBConnection();
             Connection DBConn = ToDB.openConn()) {
            
            String SQL_Command = "SELECT Balance FROM SavingAccount WHERE SavingAccountNumber = ?";
            try (PreparedStatement pstmt = DBConn.prepareStatement(SQL_Command)) {
                pstmt.setString(1, SavingAccountNumber);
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

    public float getBalance(String SaveAcctNumber) {
        try (DBConnection ToDB = new DBConnection();
             Connection DBConn = ToDB.openConn()) {
            
            String SQL_Command = "SELECT Balance FROM SavingAccount WHERE SavingAccountNumber = ?";
            try (PreparedStatement pstmt = DBConn.prepareStatement(SQL_Command)) {
                pstmt.setString(1, SaveAcctNumber);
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
        boolean done = !SavingAccountNumber.equals("") && !CustomerID.equals("");
        
        if (!done) {
            return false;
        }
        
        try (DBConnection DBconn = new DBConnection();
             Connection conn = DBconn.openConn()) {
            
            String selectSQL = "SELECT Balance FROM SavingAccount WHERE SavingAccountNumber = ? AND CustomerID = ?";
            try (PreparedStatement selectStmt = conn.prepareStatement(selectSQL)) {
                selectStmt.setString(1, SavingAccountNumber);
                selectStmt.setString(2, C_ID);
                try (ResultSet reslt = selectStmt.executeQuery()) {
                    while (reslt.next()) {
                        Balance = reslt.getFloat(1);
                    }
                }
            }
            
            Balance = Balance + Amount;
            
            String updateSQL = "UPDATE SavingAccount SET Balance = ? WHERE SavingAccountNumber = ?";
            try (PreparedStatement updateStmt = conn.prepareStatement(updateSQL)) {
                updateStmt.setFloat(1, Balance);
                updateStmt.setString(2, SavingAccountNumber);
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
        boolean done = !SavingAccountNumber.equals("") && !CustomerID.equals("");
        
        if (!done) {
            return false;
        }
        
        try (DBConnection DBconn = new DBConnection();
             Connection Conn = DBconn.openConn()) {
            
            String selectSQL = "SELECT Balance FROM SavingAccount WHERE SavingAccountNumber = ? AND CustomerID = ?";
            try (PreparedStatement selectStmt = Conn.prepareStatement(selectSQL)) {
                selectStmt.setString(1, SavingAccountNumber);
                selectStmt.setString(2, C_ID);
                try (ResultSet rslt = selectStmt.executeQuery()) {
                    while (rslt.next()) {
                        Balance = rslt.getFloat(1);
                    }
                }
            }
            
            if (Balance >= Amount) {
                Balance = Balance - Amount;
                
                String updateSQL = "UPDATE SavingAccount SET Balance = ? WHERE SavingAccountNumber = ?";
                try (PreparedStatement updateStmt = Conn.prepareStatement(updateSQL)) {
                    updateStmt.setFloat(1, Balance);
                    updateStmt.setString(2, SavingAccountNumber);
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
