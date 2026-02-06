/******************************************************************************
*	Program Author: Kavita Mishra for CSCI 6810 Java and the Internet	  *
*	Date: September, 2018													      *
*   Modernized for Java 17 with generics, PreparedStatement and try-with-resources *
*******************************************************************************/
package com.mishra;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Random;
import java.time.format.DateTimeFormatter;
import java.time.LocalTime;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Transaction {
    private String TransactionNumber;
    private String TransactionType;
    private String TransactionTime;
    private String TransactionDate;
    private String FromAccount;
    private String ToAccount;
    private String CustomerID;
    private float Amount = -1;
    private String Startdate;
    private String Enddate;
    private List<List<String>> TransStore = new ArrayList<>();

    public Transaction(String AccountType, String Cust_ID, String Amt) {
        ToAccount = AccountType;
        CustomerID = Cust_ID;
        Amount = Float.parseFloat(Amt);
    }

    public Transaction(String ToAcc, String FromAcc, String Cust_ID, String Amt, String Trans_type) {
        ToAccount = ToAcc;
        FromAccount = FromAcc;
        CustomerID = Cust_ID;
        TransactionType = Trans_type;
        Amount = Float.parseFloat(Amt);
    }

    public Transaction(String SD, String ED) {
        Startdate = SD;
        Enddate = ED;
    }

    public String recordTransaction() {
        try (DBConnection ToDB = new DBConnection();
             Connection DBConn = ToDB.openConn()) {
            
            Random rand = new Random();
            boolean exists = true;
            
            while (exists) {
                int n = rand.nextInt(9999) + 1000;
                TransactionNumber = Integer.toString(n);
                
                String checkSQL = "SELECT TransactionNumber FROM Transactions WHERE TransactionNumber = ?";
                try (PreparedStatement checkStmt = DBConn.prepareStatement(checkSQL)) {
                    checkStmt.setString(1, TransactionNumber);
                    try (ResultSet Rslt = checkStmt.executeQuery()) {
                        exists = Rslt.next();
                    }
                }
            }
            
            LocalTime nowTime = LocalTime.now();
            LocalDate nowDate = LocalDate.now();
            DateTimeFormatter formatterTime = DateTimeFormatter.ofPattern("HH:mm:ss");
            DateTimeFormatter formatterDate = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            TransactionTime = nowTime.format(formatterTime);
            TransactionDate = nowDate.format(formatterDate);
            
            String insertSQL = "INSERT INTO Transactions(TransactionNumber, TransactionType, TransactionAmount, TransactionTime, TransactionDate, FromAccount, ToAccount, CustomerID) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement insertStmt = DBConn.prepareStatement(insertSQL)) {
                insertStmt.setString(1, TransactionNumber);
                insertStmt.setString(2, TransactionType);
                insertStmt.setFloat(3, Amount);
                insertStmt.setString(4, TransactionTime);
                insertStmt.setString(5, TransactionDate);
                insertStmt.setString(6, FromAccount);
                insertStmt.setString(7, ToAccount);
                insertStmt.setString(8, CustomerID);
                insertStmt.executeUpdate();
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
        
        return TransactionNumber;
    }

    public List<List<String>> searchTransaction(String UName) {
        if (Startdate == null || Enddate == null || Startdate.equals("") || Enddate.equals("")) {
            return TransStore;
        }
        
        try (DBConnection ToDB = new DBConnection();
             Connection DBConn = ToDB.openConn()) {
            
            String SQL_Command = "SELECT * FROM Transactions WHERE TransactionDate BETWEEN ? AND ?";
            try (PreparedStatement pstmt = DBConn.prepareStatement(SQL_Command)) {
                pstmt.setString(1, Startdate);
                pstmt.setString(2, Enddate);
                try (ResultSet Rslt = pstmt.executeQuery()) {
                    while (Rslt.next()) {
                        List<String> columnValues = new ArrayList<>();
                        
                        String TransNumber = Rslt.getString("TransactionNumber");
                        String TransAmount = Rslt.getString("TransactionAmount");
                        String TransType = Rslt.getString("TransactionType");
                        String TransTime = Rslt.getString("TransactionTime");
                        String TransDate = Rslt.getString("TransactionDate");
                        String FromAcc = Rslt.getString("FromAccount");
                        String ToAcc = Rslt.getString("ToAccount");
                        
                        columnValues.add(TransNumber);
                        columnValues.add(TransAmount);
                        columnValues.add(TransType);
                        columnValues.add(TransTime);
                        columnValues.add(TransDate);
                        columnValues.add(FromAcc);
                        columnValues.add(ToAcc);
                        
                        TransStore.add(columnValues);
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
        
        return TransStore;
    }
}
