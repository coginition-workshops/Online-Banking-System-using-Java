/******************************************************************************
*   Program Author: Kavita Mishra for CSCI 6810 Java and the Internet
*   Date: September, 2018
*   Updated: Added reliability patterns - prepared statements, idempotency,
*            database transactions, input validation, and structured logging
*******************************************************************************/
package com.mishra;

import java.sql.*;
import java.util.Random;
import java.time.format.DateTimeFormatter;
import java.time.LocalTime;
import java.time.LocalDate;
import java.util.*;
import com.mishra.util.*;

public class Transaction {
    
    private String TransactionNumber, TransactionType, TransactionTime, TransactionDate;
    private String FromAccount, ToAccount, CustomerID;
    private float Amount = -1;
    private String Startdate, Enddate;
    private String idempotencyKey;
    
    @SuppressWarnings("rawtypes")
    private Vector TransStore = new Vector();
    
    private static final BankingLogger logger = BankingLogger.getInstance();
    private static final InputValidator validator = InputValidator.getInstance();
    private static final IdempotencyManager idempotencyManager = IdempotencyManager.getInstance();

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
    
    public void setIdempotencyKey(String key) {
        this.idempotencyKey = key;
    }
    
    public String generateIdempotencyKey() {
        String timestamp = String.valueOf(System.currentTimeMillis());
        this.idempotencyKey = idempotencyManager.generateIdempotencyKey(
            CustomerID, TransactionType, String.valueOf(Amount), timestamp);
        return this.idempotencyKey;
    }

    public String recordTransaction() {
        String correlationId = logger.generateCorrelationId();
        
        InputValidator.ValidationResult amountValidation = validator.validateAmount(Amount);
        if (!amountValidation.isValid()) {
            logger.warn("Transaction", "RecordTransaction validation failed: " + amountValidation.getMessage(), correlationId);
            return null;
        }
        
        if (idempotencyKey != null && idempotencyManager.isDuplicate(idempotencyKey, correlationId)) {
            String existingTxn = idempotencyManager.getExistingTransactionNumber(idempotencyKey);
            logger.warn("Transaction", "Duplicate transaction detected, returning existing: " + existingTxn, correlationId);
            return existingTxn;
        }
        
        DBConnection ToDB = new DBConnection(correlationId);
        Connection DBConn = null;
        PreparedStatement checkStmt = null;
        PreparedStatement insertStmt = null;
        ResultSet Rslt = null;
        
        try {
            DBConn = ToDB.openConnWithTransaction();
            if (DBConn == null) {
                logger.error("Transaction", "RecordTransaction failed: could not connect to database", correlationId, null);
                return null;
            }
            
            boolean uniqueFound = false;
            int maxAttempts = 10;
            int attempts = 0;
            
            while (!uniqueFound && attempts < maxAttempts) {
                Random rand = new Random();
                int n = rand.nextInt(9999) + 1000;
                TransactionNumber = Integer.toString(n);
                
                String checkSQL = "SELECT TransactionNumber FROM Transactions WHERE TransactionNumber = ?";
                checkStmt = DBConn.prepareStatement(checkSQL);
                checkStmt.setString(1, TransactionNumber);
                checkStmt.setQueryTimeout(30);
                Rslt = checkStmt.executeQuery();
                
                uniqueFound = !Rslt.next();
                closeQuietly(Rslt);
                closeQuietly(checkStmt);
                attempts++;
            }
            
            if (!uniqueFound) {
                logger.error("Transaction", "RecordTransaction failed: could not generate unique transaction number", correlationId, null);
                ToDB.rollbackTransaction();
                return null;
            }
            
            LocalTime nowTime = LocalTime.now();
            LocalDate nowDate = LocalDate.now();
            DateTimeFormatter formatterTime = DateTimeFormatter.ofPattern("HH:mm:ss");
            DateTimeFormatter formatterDate = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            TransactionTime = nowTime.format(formatterTime);
            TransactionDate = nowDate.format(formatterDate);
            
            String insertSQL = "INSERT INTO Transactions(TransactionNumber, TransactionType, TransactionAmount, " +
                              "TransactionTime, TransactionDate, FromAccount, ToAccount, CustomerID) " +
                              "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
            insertStmt = DBConn.prepareStatement(insertSQL);
            insertStmt.setString(1, TransactionNumber);
            insertStmt.setString(2, TransactionType);
            insertStmt.setFloat(3, Amount);
            insertStmt.setString(4, TransactionTime);
            insertStmt.setString(5, TransactionDate);
            insertStmt.setString(6, FromAccount);
            insertStmt.setString(7, ToAccount);
            insertStmt.setString(8, CustomerID);
            insertStmt.setQueryTimeout(30);
            insertStmt.executeUpdate();
            
            ToDB.commitTransaction();
            
            if (idempotencyKey != null) {
                idempotencyManager.recordTransaction(idempotencyKey, TransactionNumber, correlationId);
            }
            
            logger.logTransaction(TransactionType, CustomerID, ToAccount, Amount, true, correlationId);
            logger.info("Transaction", "Transaction recorded: " + TransactionNumber, correlationId);
            
        } catch (SQLException e) {
            TransactionNumber = null;
            ToDB.rollbackTransaction();
            logger.error("Transaction", "RecordTransaction SQLException", correlationId, e);
        } catch (Exception e) {
            TransactionNumber = null;
            ToDB.rollbackTransaction();
            logger.error("Transaction", "RecordTransaction Exception", correlationId, e);
        } finally {
            closeQuietly(Rslt);
            closeQuietly(checkStmt);
            closeQuietly(insertStmt);
            ToDB.closeConn();
        }
        
        return TransactionNumber;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    public Vector searchTransaction(String UName) {
        String correlationId = logger.generateCorrelationId();
        
        InputValidator.ValidationResult startDateValidation = validator.validateDate(Startdate);
        InputValidator.ValidationResult endDateValidation = validator.validateDate(Enddate);
        
        if (!startDateValidation.isValid()) {
            logger.warn("Transaction", "SearchTransaction validation failed: " + startDateValidation.getMessage(), correlationId);
            return TransStore;
        }
        if (!endDateValidation.isValid()) {
            logger.warn("Transaction", "SearchTransaction validation failed: " + endDateValidation.getMessage(), correlationId);
            return TransStore;
        }
        
        boolean done = !Startdate.equals("") && !Enddate.equals("");
        
        if (!done) {
            logger.warn("Transaction", "SearchTransaction failed: missing date range", correlationId);
            return TransStore;
        }
        
        DBConnection ToDB = new DBConnection(correlationId);
        Connection DBConn = null;
        PreparedStatement stmt = null;
        ResultSet Rslt = null;
        
        try {
            DBConn = ToDB.openConn();
            if (DBConn == null) {
                logger.error("Transaction", "SearchTransaction failed: could not connect to database", correlationId, null);
                return TransStore;
            }
            
            String sql = "SELECT * FROM Transactions WHERE TransactionDate BETWEEN ? AND ? AND CustomerID = ?";
            stmt = DBConn.prepareStatement(sql);
            stmt.setString(1, Startdate);
            stmt.setString(2, Enddate);
            stmt.setString(3, UName);
            stmt.setQueryTimeout(30);
            Rslt = stmt.executeQuery();
            
            while (Rslt.next()) {
                Vector Column_Names = new Vector();
                
                String TransNumber = Rslt.getString("TransactionNumber");
                String TransAmount = Rslt.getString("TransactionAmount");
                String TransType = Rslt.getString("TransactionType");
                String TransTime = Rslt.getString("TransactionTime");
                String TransDate = Rslt.getString("TransactionDate");
                String FromAcc = Rslt.getString("FromAccount");
                String ToAcc = Rslt.getString("ToAccount");
                
                Column_Names.add(0, TransNumber);
                Column_Names.add(1, TransAmount);
                Column_Names.add(2, TransType);
                Column_Names.add(3, TransTime);
                Column_Names.add(4, TransDate);
                Column_Names.add(5, FromAcc);
                Column_Names.add(6, ToAcc);
                TransStore.add(Column_Names);
            }
            
            logger.info("Transaction", 
                String.format("SearchTransaction found %d transactions for user %s", TransStore.size(), UName), 
                correlationId);
            
        } catch (SQLException e) {
            logger.error("Transaction", "SearchTransaction SQLException", correlationId, e);
        } catch (Exception e) {
            logger.error("Transaction", "SearchTransaction Exception", correlationId, e);
        } finally {
            closeQuietly(Rslt);
            closeQuietly(stmt);
            ToDB.closeConn();
        }
        
        return TransStore;
    }
    
    private void closeQuietly(AutoCloseable resource) {
        if (resource != null) {
            try {
                resource.close();
            } catch (Exception e) {
                logger.debug("Transaction", "Error closing resource: " + e.getMessage());
            }
        }
    }
}
