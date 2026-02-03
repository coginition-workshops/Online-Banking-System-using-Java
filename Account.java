/******************************************************************************
*   Program Author: Kavita Mishra for CSCI 6810 Java and the Internet
*   Date: September, 2018
*   Updated: Added reliability patterns - prepared statements, input validation,
*            structured logging, and retry logic
*******************************************************************************/

package com.mishra;

import java.sql.*;
import com.mishra.util.*;

public class Account {
    
    private String Username, Password, Password1, Name;
    private static final BankingLogger logger = BankingLogger.getInstance();
    private static final InputValidator validator = InputValidator.getInstance();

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
        String correlationId = logger.generateCorrelationId();
        
        InputValidator.ValidationResult usernameValidation = validator.validateUsername(Username);
        InputValidator.ValidationResult passwordValidation = validator.validatePassword(Password);
        InputValidator.ValidationResult nameValidation = validator.validateName(Name);
        
        if (!usernameValidation.isValid()) {
            logger.warn("Account", "SignUp validation failed: " + usernameValidation.getMessage(), correlationId);
            return false;
        }
        if (!passwordValidation.isValid()) {
            logger.warn("Account", "SignUp validation failed: " + passwordValidation.getMessage(), correlationId);
            return false;
        }
        if (!nameValidation.isValid()) {
            logger.warn("Account", "SignUp validation failed: " + nameValidation.getMessage(), correlationId);
            return false;
        }
        
        boolean done = !Username.equals("") && !Password.equals("") && !Password1.equals("") && Password.equals(Password1);
        
        if (!done) {
            logger.warn("Account", "SignUp failed: passwords do not match or empty fields", correlationId);
            return false;
        }
        
        DBConnection ToDB = new DBConnection(correlationId);
        Connection DBConn = null;
        PreparedStatement checkStmt = null;
        PreparedStatement insertStmt = null;
        ResultSet Rslt = null;
        
        try {
            DBConn = ToDB.openConn();
            if (DBConn == null) {
                logger.error("Account", "SignUp failed: could not connect to database", correlationId, null);
                return false;
            }
            
            String checkSQL = "SELECT Username FROM Account WHERE Username = ?";
            checkStmt = DBConn.prepareStatement(checkSQL);
            checkStmt.setString(1, Username);
            checkStmt.setQueryTimeout(30);
            Rslt = checkStmt.executeQuery();
            
            if (Rslt.next()) {
                logger.warn("Account", "SignUp failed: username already exists", correlationId);
                done = false;
            } else {
                String insertSQL = "INSERT INTO Account(Username, Password, Name) VALUES (?, ?, ?)";
                insertStmt = DBConn.prepareStatement(insertSQL);
                insertStmt.setString(1, Username);
                insertStmt.setString(2, Password);
                insertStmt.setString(3, Name);
                insertStmt.setQueryTimeout(30);
                insertStmt.executeUpdate();
                
                logger.logSecurityEvent("SIGNUP", Username, null, true, correlationId);
                done = true;
            }
            
        } catch (SQLException e) {
            done = false;
            logger.error("Account", "SignUp SQLException", correlationId, e);
        } catch (Exception e) {
            done = false;
            logger.error("Account", "SignUp Exception", correlationId, e);
        } finally {
            closeQuietly(Rslt);
            closeQuietly(checkStmt);
            closeQuietly(insertStmt);
            ToDB.closeConn();
        }
        
        return done;
    }

    public String signIn() {
        String correlationId = logger.generateCorrelationId();
        
        InputValidator.ValidationResult usernameValidation = validator.validateUsername(Username);
        InputValidator.ValidationResult passwordValidation = validator.validatePassword(Password);
        
        if (!usernameValidation.isValid() || !passwordValidation.isValid()) {
            logger.logSecurityEvent("LOGIN_ATTEMPT", Username, null, false, correlationId);
            return null;
        }
        
        boolean done = !Username.equals("") && !Password.equals("");
        
        if (!done) {
            logger.logSecurityEvent("LOGIN_ATTEMPT", Username, null, false, correlationId);
            return null;
        }
        
        DBConnection ToDB = new DBConnection(correlationId);
        Connection DBConn = null;
        PreparedStatement stmt = null;
        ResultSet Rslt = null;
        
        try {
            DBConn = ToDB.openConn();
            if (DBConn == null) {
                logger.error("Account", "SignIn failed: could not connect to database", correlationId, null);
                return null;
            }
            
            String sql = "SELECT Name FROM Account WHERE Username = ? AND Password = ?";
            stmt = DBConn.prepareStatement(sql);
            stmt.setString(1, Username);
            stmt.setString(2, Password);
            stmt.setQueryTimeout(30);
            Rslt = stmt.executeQuery();
            
            if (Rslt.next()) {
                Name = Rslt.getString(1);
                logger.logSecurityEvent("LOGIN", Username, null, true, correlationId);
            } else {
                Name = null;
                logger.logSecurityEvent("LOGIN_FAILED", Username, null, false, correlationId);
            }
            
        } catch (SQLException e) {
            Name = null;
            logger.error("Account", "SignIn SQLException", correlationId, e);
        } catch (Exception e) {
            Name = null;
            logger.error("Account", "SignIn Exception", correlationId, e);
        } finally {
            closeQuietly(Rslt);
            closeQuietly(stmt);
            ToDB.closeConn();
        }
        
        return Name;
    }

    public boolean changePassword(String NewPassword) {
        String correlationId = logger.generateCorrelationId();
        
        InputValidator.ValidationResult newPasswordValidation = validator.validatePassword(NewPassword);
        if (!newPasswordValidation.isValid()) {
            logger.warn("Account", "ChangePassword validation failed: " + newPasswordValidation.getMessage(), correlationId);
            return false;
        }
        
        boolean done = false;
        DBConnection ToDB = new DBConnection(correlationId);
        Connection DBConn = null;
        PreparedStatement checkStmt = null;
        PreparedStatement updateStmt = null;
        ResultSet Rslt = null;
        
        try {
            DBConn = ToDB.openConn();
            if (DBConn == null) {
                logger.error("Account", "ChangePassword failed: could not connect to database", correlationId, null);
                return false;
            }
            
            String checkSQL = "SELECT * FROM Account WHERE Username = ? AND Password = ?";
            checkStmt = DBConn.prepareStatement(checkSQL);
            checkStmt.setString(1, Username);
            checkStmt.setString(2, Password);
            checkStmt.setQueryTimeout(30);
            Rslt = checkStmt.executeQuery();
            
            if (Rslt.next()) {
                String updateSQL = "UPDATE Account SET Password = ? WHERE Username = ?";
                updateStmt = DBConn.prepareStatement(updateSQL);
                updateStmt.setString(1, NewPassword);
                updateStmt.setString(2, Username);
                updateStmt.setQueryTimeout(30);
                updateStmt.executeUpdate();
                
                logger.logSecurityEvent("PASSWORD_CHANGE", Username, null, true, correlationId);
                done = true;
            } else {
                logger.logSecurityEvent("PASSWORD_CHANGE_FAILED", Username, null, false, correlationId);
            }
            
        } catch (SQLException e) {
            done = false;
            logger.error("Account", "ChangePassword SQLException", correlationId, e);
        } catch (Exception e) {
            done = false;
            logger.error("Account", "ChangePassword Exception", correlationId, e);
        } finally {
            closeQuietly(Rslt);
            closeQuietly(checkStmt);
            closeQuietly(updateStmt);
            ToDB.closeConn();
        }
        
        return done;
    }
    
    private void closeQuietly(AutoCloseable resource) {
        if (resource != null) {
            try {
                resource.close();
            } catch (Exception e) {
                logger.debug("Account", "Error closing resource: " + e.getMessage());
            }
        }
    }
}
