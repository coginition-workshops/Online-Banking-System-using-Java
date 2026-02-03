/******************************************************************************
*   Program Author: Kavita Mishra for CSCI 6810 Java and the Internet
*   Date: September, 2018
*   Updated: Added reliability patterns - prepared statements, database transactions,
*            optimistic locking, input validation, and structured logging
*******************************************************************************/
package com.mishra;

import java.sql.*;
import com.mishra.util.*;

public class SavingAccount {
    
    private String SavingAccountNumber, CustomerName, CustomerID;
    private float Balance = -1, Amount = -1;
    private static final BankingLogger logger = BankingLogger.getInstance();
    private static final InputValidator validator = InputValidator.getInstance();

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
        String correlationId = logger.generateCorrelationId();
        boolean done = false;
        
        InputValidator.ValidationResult accountValidation = validator.validateAccountNumber(SavingAccountNumber);
        InputValidator.ValidationResult amountValidation = validator.validateAmount(Amount);
        
        if (!accountValidation.isValid()) {
            logger.warn("SavingAccount", "OpenAcct validation failed: " + accountValidation.getMessage(), correlationId);
            return false;
        }
        if (!amountValidation.isValid()) {
            logger.warn("SavingAccount", "OpenAcct validation failed: " + amountValidation.getMessage(), correlationId);
            return false;
        }
        
        DBConnection ToDB = new DBConnection(correlationId);
        Connection DBConn = null;
        PreparedStatement checkStmt = null;
        PreparedStatement insertStmt = null;
        ResultSet Rslt = null;
        
        try {
            DBConn = ToDB.openConnWithTransaction();
            if (DBConn == null) {
                logger.error("SavingAccount", "OpenAcct failed: could not connect to database", correlationId, null);
                return false;
            }
            
            String checkSQL = "SELECT SavingAccountNumber FROM SavingAccount WHERE SavingAccountNumber = ?";
            checkStmt = DBConn.prepareStatement(checkSQL);
            checkStmt.setString(1, SavingAccountNumber);
            checkStmt.setQueryTimeout(30);
            Rslt = checkStmt.executeQuery();
            
            if (!Rslt.next()) {
                String insertSQL = "INSERT INTO SavingAccount(SavingAccountNumber, CustomerName, Balance, CustomerID) VALUES (?, ?, ?, ?)";
                insertStmt = DBConn.prepareStatement(insertSQL);
                insertStmt.setString(1, SavingAccountNumber);
                insertStmt.setString(2, CustomerName);
                insertStmt.setFloat(3, Amount);
                insertStmt.setString(4, CustomerID);
                insertStmt.setQueryTimeout(30);
                insertStmt.executeUpdate();
                
                ToDB.commitTransaction();
                logger.logTransaction("OPEN_SAVINGS", CustomerID, SavingAccountNumber, Amount, true, correlationId);
                done = true;
            } else {
                logger.warn("SavingAccount", "OpenAcct failed: account already exists", correlationId);
            }
            
        } catch (SQLException e) {
            done = false;
            ToDB.rollbackTransaction();
            logger.error("SavingAccount", "OpenAcct SQLException", correlationId, e);
        } catch (Exception e) {
            done = false;
            ToDB.rollbackTransaction();
            logger.error("SavingAccount", "OpenAcct Exception", correlationId, e);
        } finally {
            closeQuietly(Rslt);
            closeQuietly(checkStmt);
            closeQuietly(insertStmt);
            ToDB.closeConn();
        }
        
        return done;
    }

    public String getAccno(String C_ID) {
        String correlationId = logger.generateCorrelationId();
        
        DBConnection ToDB = new DBConnection(correlationId);
        Connection DBConn = null;
        PreparedStatement stmt = null;
        ResultSet Rslt = null;
        
        try {
            DBConn = ToDB.openConn();
            if (DBConn == null) {
                logger.error("SavingAccount", "GetAccno failed: could not connect to database", correlationId, null);
                return null;
            }
            
            String sql = "SELECT SavingAccountNumber FROM SavingAccount WHERE CustomerID = ?";
            stmt = DBConn.prepareStatement(sql);
            stmt.setString(1, C_ID);
            stmt.setQueryTimeout(30);
            Rslt = stmt.executeQuery();
            
            if (Rslt.next()) {
                SavingAccountNumber = Rslt.getString("SavingAccountNumber");
            }
            
        } catch (SQLException e) {
            logger.error("SavingAccount", "GetAccno SQLException", correlationId, e);
        } finally {
            closeQuietly(Rslt);
            closeQuietly(stmt);
            ToDB.closeConn();
        }
        
        return SavingAccountNumber;
    }

    public float getBalance() {
        String correlationId = logger.generateCorrelationId();
        
        DBConnection ToDB = new DBConnection(correlationId);
        Connection DBConn = null;
        PreparedStatement stmt = null;
        ResultSet Rslt = null;
        
        try {
            DBConn = ToDB.openConn();
            if (DBConn == null) {
                logger.error("SavingAccount", "GetBalance failed: could not connect to database", correlationId, null);
                return Balance;
            }
            
            String sql = "SELECT Balance FROM SavingAccount WHERE SavingAccountNumber = ?";
            stmt = DBConn.prepareStatement(sql);
            stmt.setString(1, SavingAccountNumber);
            stmt.setQueryTimeout(30);
            Rslt = stmt.executeQuery();
            
            if (Rslt.next()) {
                Balance = Rslt.getFloat(1);
            }
            
        } catch (SQLException e) {
            logger.error("SavingAccount", "GetBalance SQLException", correlationId, e);
        } catch (Exception e) {
            logger.error("SavingAccount", "GetBalance Exception", correlationId, e);
        } finally {
            closeQuietly(Rslt);
            closeQuietly(stmt);
            ToDB.closeConn();
        }
        
        return Balance;
    }

    public float getBalance(String SaveAcctNumber) {
        String correlationId = logger.generateCorrelationId();
        
        DBConnection ToDB = new DBConnection(correlationId);
        Connection DBConn = null;
        PreparedStatement stmt = null;
        ResultSet Rslt = null;
        
        try {
            DBConn = ToDB.openConn();
            if (DBConn == null) {
                logger.error("SavingAccount", "GetBalance failed: could not connect to database", correlationId, null);
                return Balance;
            }
            
            String sql = "SELECT Balance FROM SavingAccount WHERE SavingAccountNumber = ?";
            stmt = DBConn.prepareStatement(sql);
            stmt.setString(1, SaveAcctNumber);
            stmt.setQueryTimeout(30);
            Rslt = stmt.executeQuery();
            
            if (Rslt.next()) {
                Balance = Rslt.getFloat(1);
            }
            
        } catch (SQLException e) {
            logger.error("SavingAccount", "GetBalance SQLException", correlationId, e);
        } catch (Exception e) {
            logger.error("SavingAccount", "GetBalance Exception", correlationId, e);
        } finally {
            closeQuietly(Rslt);
            closeQuietly(stmt);
            ToDB.closeConn();
        }
        
        return Balance;
    }

    public boolean deposit(String C_ID) {
        String correlationId = logger.generateCorrelationId();
        
        InputValidator.ValidationResult amountValidation = validator.validateAmount(Amount);
        if (!amountValidation.isValid()) {
            logger.warn("SavingAccount", "Deposit validation failed: " + amountValidation.getMessage(), correlationId);
            return false;
        }
        
        boolean done = !SavingAccountNumber.equals("") && !CustomerID.equals("");
        
        if (!done) {
            logger.warn("SavingAccount", "Deposit failed: missing account or customer ID", correlationId);
            return false;
        }
        
        DBConnection DBconn = new DBConnection(correlationId);
        Connection conn = null;
        PreparedStatement selectStmt = null;
        PreparedStatement updateStmt = null;
        ResultSet reslt = null;
        
        try {
            conn = DBconn.openConnWithTransaction();
            if (conn == null) {
                logger.error("SavingAccount", "Deposit failed: could not connect to database", correlationId, null);
                return false;
            }
            
            String selectSQL = "SELECT Balance FROM SavingAccount WHERE SavingAccountNumber = ? AND CustomerID = ?";
            selectStmt = conn.prepareStatement(selectSQL);
            selectStmt.setString(1, SavingAccountNumber);
            selectStmt.setString(2, C_ID);
            selectStmt.setQueryTimeout(30);
            reslt = selectStmt.executeQuery();
            
            if (reslt.next()) {
                Balance = reslt.getFloat(1);
                float newBalance = Balance + Amount;
                
                String updateSQL = "UPDATE SavingAccount SET Balance = ? WHERE SavingAccountNumber = ? AND Balance = ?";
                updateStmt = conn.prepareStatement(updateSQL);
                updateStmt.setFloat(1, newBalance);
                updateStmt.setString(2, SavingAccountNumber);
                updateStmt.setFloat(3, Balance);
                updateStmt.setQueryTimeout(30);
                
                int rowsUpdated = updateStmt.executeUpdate();
                
                if (rowsUpdated == 1) {
                    DBconn.commitTransaction();
                    Balance = newBalance;
                    logger.logTransaction("DEPOSIT", C_ID, SavingAccountNumber, Amount, true, correlationId);
                    done = true;
                } else {
                    DBconn.rollbackTransaction();
                    logger.warn("SavingAccount", "Deposit failed: concurrent modification detected (optimistic lock)", correlationId);
                    done = false;
                }
            } else {
                logger.warn("SavingAccount", "Deposit failed: account not found", correlationId);
                done = false;
            }
            
        } catch (SQLException e) {
            done = false;
            DBconn.rollbackTransaction();
            logger.error("SavingAccount", "Deposit SQLException", correlationId, e);
        } catch (Exception e) {
            done = false;
            DBconn.rollbackTransaction();
            logger.error("SavingAccount", "Deposit Exception", correlationId, e);
        } finally {
            closeQuietly(reslt);
            closeQuietly(selectStmt);
            closeQuietly(updateStmt);
            DBconn.closeConn();
        }
        
        return done;
    }

    public boolean Withdraw(String C_ID) {
        String correlationId = logger.generateCorrelationId();
        
        InputValidator.ValidationResult amountValidation = validator.validateAmount(Amount);
        if (!amountValidation.isValid()) {
            logger.warn("SavingAccount", "Withdraw validation failed: " + amountValidation.getMessage(), correlationId);
            return false;
        }
        
        boolean done = !SavingAccountNumber.equals("") && !CustomerID.equals("");
        
        if (!done) {
            logger.warn("SavingAccount", "Withdraw failed: missing account or customer ID", correlationId);
            return false;
        }
        
        DBConnection DBconn = new DBConnection(correlationId);
        Connection Conn = null;
        PreparedStatement selectStmt = null;
        PreparedStatement updateStmt = null;
        ResultSet rslt = null;
        
        try {
            Conn = DBconn.openConnWithTransaction();
            if (Conn == null) {
                logger.error("SavingAccount", "Withdraw failed: could not connect to database", correlationId, null);
                return false;
            }
            
            String selectSQL = "SELECT Balance FROM SavingAccount WHERE SavingAccountNumber = ? AND CustomerID = ?";
            selectStmt = Conn.prepareStatement(selectSQL);
            selectStmt.setString(1, SavingAccountNumber);
            selectStmt.setString(2, C_ID);
            selectStmt.setQueryTimeout(30);
            rslt = selectStmt.executeQuery();
            
            if (rslt.next()) {
                Balance = rslt.getFloat(1);
                
                if (Balance >= Amount) {
                    float newBalance = Balance - Amount;
                    
                    String updateSQL = "UPDATE SavingAccount SET Balance = ? WHERE SavingAccountNumber = ? AND Balance = ?";
                    updateStmt = Conn.prepareStatement(updateSQL);
                    updateStmt.setFloat(1, newBalance);
                    updateStmt.setString(2, SavingAccountNumber);
                    updateStmt.setFloat(3, Balance);
                    updateStmt.setQueryTimeout(30);
                    
                    int rowsUpdated = updateStmt.executeUpdate();
                    
                    if (rowsUpdated == 1) {
                        DBconn.commitTransaction();
                        Balance = newBalance;
                        logger.logTransaction("WITHDRAW", C_ID, SavingAccountNumber, Amount, true, correlationId);
                        done = true;
                    } else {
                        DBconn.rollbackTransaction();
                        logger.warn("SavingAccount", "Withdraw failed: concurrent modification detected (optimistic lock)", correlationId);
                        done = false;
                    }
                } else {
                    logger.warn("SavingAccount", "Withdraw failed: insufficient funds", correlationId);
                    done = false;
                }
            } else {
                logger.warn("SavingAccount", "Withdraw failed: account not found", correlationId);
                done = false;
            }
            
        } catch (SQLException e) {
            done = false;
            DBconn.rollbackTransaction();
            logger.error("SavingAccount", "Withdraw SQLException", correlationId, e);
        } catch (Exception e) {
            done = false;
            DBconn.rollbackTransaction();
            logger.error("SavingAccount", "Withdraw Exception", correlationId, e);
        } finally {
            closeQuietly(rslt);
            closeQuietly(selectStmt);
            closeQuietly(updateStmt);
            DBconn.closeConn();
        }
        
        return done;
    }
    
    private void closeQuietly(AutoCloseable resource) {
        if (resource != null) {
            try {
                resource.close();
            } catch (Exception e) {
                logger.debug("SavingAccount", "Error closing resource: " + e.getMessage());
            }
        }
    }
}
