/******************************************************************************
*   Program Author: Dr. Yongming Tang for CSCI 6810 Java and the Internet
*   Date: October, 2013
*   Updated: Added reliability patterns - prepared statements, database transactions,
*            optimistic locking, input validation, and structured logging
*******************************************************************************/
package com.mishra;

import java.sql.*;
import com.mishra.util.*;

public class CheckingAccount {
    
    private String CheckingAccountNumber, CustomerName, CustomerID;
    private float Balance = -1, Amount = -1;
    private static final BankingLogger logger = BankingLogger.getInstance();
    private static final InputValidator validator = InputValidator.getInstance();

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
        String correlationId = logger.generateCorrelationId();
        boolean done = false;
        
        InputValidator.ValidationResult accountValidation = validator.validateAccountNumber(CheckingAccountNumber);
        InputValidator.ValidationResult amountValidation = validator.validateAmount(Amount);
        
        if (!accountValidation.isValid()) {
            logger.warn("CheckingAccount", "OpenAcct validation failed: " + accountValidation.getMessage(), correlationId);
            return false;
        }
        if (!amountValidation.isValid()) {
            logger.warn("CheckingAccount", "OpenAcct validation failed: " + amountValidation.getMessage(), correlationId);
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
                logger.error("CheckingAccount", "OpenAcct failed: could not connect to database", correlationId, null);
                return false;
            }
            
            String checkSQL = "SELECT CheckingAccountNumber FROM CheckingAccount WHERE CheckingAccountNumber = ?";
            checkStmt = DBConn.prepareStatement(checkSQL);
            checkStmt.setString(1, CheckingAccountNumber);
            checkStmt.setQueryTimeout(30);
            Rslt = checkStmt.executeQuery();
            
            if (!Rslt.next()) {
                String insertSQL = "INSERT INTO CheckingAccount(CheckingAccountNumber, CustomerName, Balance, CustomerID) VALUES (?, ?, ?, ?)";
                insertStmt = DBConn.prepareStatement(insertSQL);
                insertStmt.setString(1, CheckingAccountNumber);
                insertStmt.setString(2, CustomerName);
                insertStmt.setFloat(3, Amount);
                insertStmt.setString(4, CustomerID);
                insertStmt.setQueryTimeout(30);
                insertStmt.executeUpdate();
                
                ToDB.commitTransaction();
                logger.logTransaction("OPEN_CHECKING", CustomerID, CheckingAccountNumber, Amount, true, correlationId);
                done = true;
            } else {
                logger.warn("CheckingAccount", "OpenAcct failed: account already exists", correlationId);
            }
            
        } catch (SQLException e) {
            done = false;
            ToDB.rollbackTransaction();
            logger.error("CheckingAccount", "OpenAcct SQLException", correlationId, e);
        } catch (Exception e) {
            done = false;
            ToDB.rollbackTransaction();
            logger.error("CheckingAccount", "OpenAcct Exception", correlationId, e);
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
                logger.error("CheckingAccount", "GetAccno failed: could not connect to database", correlationId, null);
                return null;
            }
            
            String sql = "SELECT CheckingAccountNumber FROM CheckingAccount WHERE CustomerID = ?";
            stmt = DBConn.prepareStatement(sql);
            stmt.setString(1, C_ID);
            stmt.setQueryTimeout(30);
            Rslt = stmt.executeQuery();
            
            if (Rslt.next()) {
                CheckingAccountNumber = Rslt.getString("CheckingAccountNumber");
            }
            
        } catch (SQLException e) {
            logger.error("CheckingAccount", "GetAccno SQLException", correlationId, e);
        } finally {
            closeQuietly(Rslt);
            closeQuietly(stmt);
            ToDB.closeConn();
        }
        
        return CheckingAccountNumber;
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
                logger.error("CheckingAccount", "GetBalance failed: could not connect to database", correlationId, null);
                return Balance;
            }
            
            String sql = "SELECT Balance FROM CheckingAccount WHERE CheckingAccountNumber = ?";
            stmt = DBConn.prepareStatement(sql);
            stmt.setString(1, CheckingAccountNumber);
            stmt.setQueryTimeout(30);
            Rslt = stmt.executeQuery();
            
            if (Rslt.next()) {
                Balance = Rslt.getFloat(1);
            }
            
        } catch (SQLException e) {
            logger.error("CheckingAccount", "GetBalance SQLException", correlationId, e);
        } catch (Exception e) {
            logger.error("CheckingAccount", "GetBalance Exception", correlationId, e);
        } finally {
            closeQuietly(Rslt);
            closeQuietly(stmt);
            ToDB.closeConn();
        }
        
        return Balance;
    }

    public float getBalance(String ChkAcctNumber) {
        String correlationId = logger.generateCorrelationId();
        
        DBConnection ToDB = new DBConnection(correlationId);
        Connection DBConn = null;
        PreparedStatement stmt = null;
        ResultSet Rslt = null;
        
        try {
            DBConn = ToDB.openConn();
            if (DBConn == null) {
                logger.error("CheckingAccount", "GetBalance failed: could not connect to database", correlationId, null);
                return Balance;
            }
            
            String sql = "SELECT Balance FROM CheckingAccount WHERE CheckingAccountNumber = ?";
            stmt = DBConn.prepareStatement(sql);
            stmt.setString(1, ChkAcctNumber);
            stmt.setQueryTimeout(30);
            Rslt = stmt.executeQuery();
            
            if (Rslt.next()) {
                Balance = Rslt.getFloat(1);
            }
            
        } catch (SQLException e) {
            logger.error("CheckingAccount", "GetBalance SQLException", correlationId, e);
        } catch (Exception e) {
            logger.error("CheckingAccount", "GetBalance Exception", correlationId, e);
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
            logger.warn("CheckingAccount", "Deposit validation failed: " + amountValidation.getMessage(), correlationId);
            return false;
        }
        
        boolean done = !CheckingAccountNumber.equals("") && !CustomerID.equals("");
        
        if (!done) {
            logger.warn("CheckingAccount", "Deposit failed: missing account or customer ID", correlationId);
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
                logger.error("CheckingAccount", "Deposit failed: could not connect to database", correlationId, null);
                return false;
            }
            
            String selectSQL = "SELECT Balance FROM CheckingAccount WHERE CheckingAccountNumber = ? AND CustomerID = ?";
            selectStmt = conn.prepareStatement(selectSQL);
            selectStmt.setString(1, CheckingAccountNumber);
            selectStmt.setString(2, C_ID);
            selectStmt.setQueryTimeout(30);
            reslt = selectStmt.executeQuery();
            
            if (reslt.next()) {
                Balance = reslt.getFloat(1);
                float newBalance = Balance + Amount;
                
                String updateSQL = "UPDATE CheckingAccount SET Balance = ? WHERE CheckingAccountNumber = ? AND Balance = ?";
                updateStmt = conn.prepareStatement(updateSQL);
                updateStmt.setFloat(1, newBalance);
                updateStmt.setString(2, CheckingAccountNumber);
                updateStmt.setFloat(3, Balance);
                updateStmt.setQueryTimeout(30);
                
                int rowsUpdated = updateStmt.executeUpdate();
                
                if (rowsUpdated == 1) {
                    DBconn.commitTransaction();
                    Balance = newBalance;
                    logger.logTransaction("DEPOSIT", C_ID, CheckingAccountNumber, Amount, true, correlationId);
                    done = true;
                } else {
                    DBconn.rollbackTransaction();
                    logger.warn("CheckingAccount", "Deposit failed: concurrent modification detected (optimistic lock)", correlationId);
                    done = false;
                }
            } else {
                logger.warn("CheckingAccount", "Deposit failed: account not found", correlationId);
                done = false;
            }
            
        } catch (SQLException e) {
            done = false;
            DBconn.rollbackTransaction();
            logger.error("CheckingAccount", "Deposit SQLException", correlationId, e);
        } catch (Exception e) {
            done = false;
            DBconn.rollbackTransaction();
            logger.error("CheckingAccount", "Deposit Exception", correlationId, e);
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
            logger.warn("CheckingAccount", "Withdraw validation failed: " + amountValidation.getMessage(), correlationId);
            return false;
        }
        
        boolean done = !CheckingAccountNumber.equals("") && !CustomerID.equals("");
        
        if (!done) {
            logger.warn("CheckingAccount", "Withdraw failed: missing account or customer ID", correlationId);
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
                logger.error("CheckingAccount", "Withdraw failed: could not connect to database", correlationId, null);
                return false;
            }
            
            String selectSQL = "SELECT Balance FROM CheckingAccount WHERE CheckingAccountNumber = ? AND CustomerID = ?";
            selectStmt = Conn.prepareStatement(selectSQL);
            selectStmt.setString(1, CheckingAccountNumber);
            selectStmt.setString(2, C_ID);
            selectStmt.setQueryTimeout(30);
            rslt = selectStmt.executeQuery();
            
            if (rslt.next()) {
                Balance = rslt.getFloat(1);
                
                if (Balance >= Amount) {
                    float newBalance = Balance - Amount;
                    
                    String updateSQL = "UPDATE CheckingAccount SET Balance = ? WHERE CheckingAccountNumber = ? AND Balance = ?";
                    updateStmt = Conn.prepareStatement(updateSQL);
                    updateStmt.setFloat(1, newBalance);
                    updateStmt.setString(2, CheckingAccountNumber);
                    updateStmt.setFloat(3, Balance);
                    updateStmt.setQueryTimeout(30);
                    
                    int rowsUpdated = updateStmt.executeUpdate();
                    
                    if (rowsUpdated == 1) {
                        DBconn.commitTransaction();
                        Balance = newBalance;
                        logger.logTransaction("WITHDRAW", C_ID, CheckingAccountNumber, Amount, true, correlationId);
                        done = true;
                    } else {
                        DBconn.rollbackTransaction();
                        logger.warn("CheckingAccount", "Withdraw failed: concurrent modification detected (optimistic lock)", correlationId);
                        done = false;
                    }
                } else {
                    logger.warn("CheckingAccount", "Withdraw failed: insufficient funds", correlationId);
                    done = false;
                }
            } else {
                logger.warn("CheckingAccount", "Withdraw failed: account not found", correlationId);
                done = false;
            }
            
        } catch (SQLException e) {
            done = false;
            DBconn.rollbackTransaction();
            logger.error("CheckingAccount", "Withdraw SQLException", correlationId, e);
        } catch (Exception e) {
            done = false;
            DBconn.rollbackTransaction();
            logger.error("CheckingAccount", "Withdraw Exception", correlationId, e);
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
                logger.debug("CheckingAccount", "Error closing resource: " + e.getMessage());
            }
        }
    }
}
