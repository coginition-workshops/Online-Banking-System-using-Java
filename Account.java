/******************************************************************************
*	Program Author: Kavita Mishra for CSCI 6810 Java and the Internet	  *
*	Date: September, 2018													  *
*******************************************************************************/

package com.mishra;

import java.lang.*;
import java.sql.*;
import com.mishra.*;

public class Account
{
	private static final BankLogger logger = new BankLogger(Account.class);
	private String Username, Password, Password1, Name;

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
		logger.logOperationStart("signUp", Username);
		boolean done = !Username.equals("") && !Password.equals("") && !Password1.equals("") && Password.equals(Password1);
		
		if (!done) {
			logger.logOperationFailure("signUp", Username, "Invalid input - empty fields or password mismatch");
			return done;
		}
		
		try {
		    if (done) {
		        DBConnection ToDB = new DBConnection();
		        Connection DBConn = ToDB.openConn();
		        Statement Stmt = DBConn.createStatement();
		        String SQL_Command = "SELECT Username FROM Account WHERE Username ='"+Username+"'";
		        ResultSet Rslt = Stmt.executeQuery(SQL_Command);
		        done = done && !Rslt.next();
		        if (done) {
				    SQL_Command = "INSERT INTO Account(Username, Password, Name) VALUES ('"+Username+ "','"+Password+"','"+Name+"')";
				    Stmt.executeUpdate(SQL_Command);
				    logger.logAudit(Username, "ACCOUNT_CREATED", "New account created for: " + Name);
				    logger.logOperationSuccess("signUp", Username);
			    } else {
			    	logger.logOperationFailure("signUp", Username, "Username already exists");
			    }
			    Stmt.close();
			    ToDB.closeConn();
			}
		}
	    catch(java.sql.SQLException e)
	    {
	    	done = false;
	    	logger.logSQLException("signUp", e);
	    }
	    catch (java.lang.Exception e)
	    {
	    	done = false;
	    	logger.logException("signUp", e);
	    }
	    return done;
	}
  public String signIn()
  {
		logger.logOperationStart("signIn", Username);
		boolean done = !Username.equals("") && !Password.equals("");
		
		if (!done) {
			logger.logOperationFailure("signIn", Username, "Empty username or password");
			return Name;
		}
		
		try
		{
		    if (done)
		    {
		        DBConnection ToDB = new DBConnection();
		        Connection DBConn = ToDB.openConn();
		        Statement Stmt = DBConn.createStatement();
		        String SQL_Command = "SELECT Name FROM Account WHERE Username ='"+Username+ "'AND Password ='"+Password+"'";
		        ResultSet Rslt = Stmt.executeQuery(SQL_Command);
		        done = done && Rslt.next();
		        if (done)
		        {
				     Name=Rslt.getString(1);
				     logger.logAudit(Username, "LOGIN_SUCCESS", "User logged in successfully");
				     logger.logOperationSuccess("signIn", Username);
			    } else {
			    	logger.logAudit(Username, "LOGIN_FAILED", "Invalid credentials");
			    	logger.logOperationFailure("signIn", Username, "Invalid credentials");
			    }
			    Stmt.close();
			    ToDB.closeConn();
			}

	    }
	    catch(java.sql.SQLException e)
	    {
	    	done = false;
	    	logger.logSQLException("signIn", e);
	    }
	    catch (java.lang.Exception e)
	    {
	    	done = false;
	    	logger.logException("signIn", e);
	    }
	    return Name;
	}

	public boolean changePassword(String NewPassword) {
		logger.logOperationStart("changePassword", Username);
		boolean done = false;
		try {
		        DBConnection ToDB = new DBConnection();
		        Connection DBConn = ToDB.openConn();
		        Statement Stmt = DBConn.createStatement();
		        String SQL_Command = "SELECT * FROM Account WHERE Username ='"+Username+ "'AND Password ='"+Password+"'";
		        ResultSet Rslt = Stmt.executeQuery(SQL_Command);
		        if (Rslt.next()) {
				    SQL_Command = "UPDATE Account SET Password='"+NewPassword+"' WHERE Username ='"+Username+"'";
				    Stmt.executeUpdate(SQL_Command);
			        Stmt.close();
			        ToDB.closeConn();
                    done=true;
                    logger.logAudit(Username, "PASSWORD_CHANGED", "Password changed successfully");
                    logger.logOperationSuccess("changePassword", Username);
				} else {
					logger.logOperationFailure("changePassword", Username, "Invalid current credentials");
				}
		}
	    catch(java.sql.SQLException e)
	    {
	    	done = false;
	    	logger.logSQLException("changePassword", e);
	    }
	    catch (java.lang.Exception e)
	    {
	    	done = false;
	    	logger.logException("changePassword", e);
	    }
	    return done;
	}
}
