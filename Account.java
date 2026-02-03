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
		DatadogTracer.Span span = DatadogTracer.startAuthSpan("signup", Username);
		boolean done = !Username.equals("") && !Password.equals("") && !Password1.equals("") && Password.equals(Password1);
		
		if (!done) {
			DatadogMetrics.recordSignupAttempt(Username, false);
			DatadogTracer.setSpanError("validation_error", "Invalid input - empty fields or password mismatch");
			DatadogTracer.finishAuthSpan(false);
			return done;
		}
		
		try {
			if (done) {
				DBConnection ToDB = new DBConnection();
				Connection DBConn = ToDB.openConn();
				Statement Stmt = DBConn.createStatement();
				
				DatadogTracer.Span dbSpan = DatadogTracer.startDatabaseSpan("SELECT", "check_username_exists");
				String SQL_Command = "SELECT Username FROM Account WHERE Username ='"+Username+"'";
				ResultSet Rslt = Stmt.executeQuery(SQL_Command);
				done = done && !Rslt.next();
				DatadogTracer.finishDatabaseSpan(true, 0);
				
				if (done) {
					DatadogTracer.Span insertSpan = DatadogTracer.startDatabaseSpan("INSERT", "create_account");
					SQL_Command = "INSERT INTO Account(Username, Password, Name) VALUES ('"+Username+ "','"+Password+"','"+Name+"')";
					Stmt.executeUpdate(SQL_Command);
					DatadogTracer.finishDatabaseSpan(true, 1);
					
					DatadogMetrics.recordSignupAttempt(Username, true);
					DatadogMetrics.recordBusinessEvent("Account Created", "New account created for user: " + Username);
				} else {
					DatadogMetrics.recordSignupAttempt(Username, false);
					span.setTag("failure_reason", "username_exists");
				}
				Stmt.close();
				ToDB.closeConn();
			}
		}
		catch(java.sql.SQLException e) {
			done = false;
			DatadogMetrics.recordSignupAttempt(Username, false);
			DatadogMetrics.recordSQLException("signup", e.getSQLState());
			DatadogMetrics.recordError("SQLException", "signup");
			DatadogTracer.setSpanError("SQLException", e.getMessage());
			System.err.println("SQLException during signup: " + e.getMessage());
		}
		catch (java.lang.Exception e) {
			done = false;
			DatadogMetrics.recordSignupAttempt(Username, false);
			DatadogMetrics.recordError("Exception", "signup");
			DatadogTracer.setSpanError("Exception", e.getMessage());
			System.err.println("Exception during signup: " + e.getMessage());
		}
		
		DatadogTracer.finishAuthSpan(done);
		return done;
	}

	public String signIn() {
		DatadogTracer.Span span = DatadogTracer.startAuthSpan("login", Username);
		boolean done = !Username.equals("") && !Password.equals("");
		
		if (!done) {
			DatadogMetrics.recordLoginAttempt(Username, false);
			DatadogTracer.setSpanError("validation_error", "Empty username or password");
			DatadogTracer.finishAuthSpan(false);
			return Name;
		}
		
		try {
			if (done) {
				DBConnection ToDB = new DBConnection();
				Connection DBConn = ToDB.openConn();
				Statement Stmt = DBConn.createStatement();
				
				DatadogTracer.Span dbSpan = DatadogTracer.startDatabaseSpan("SELECT", "authenticate_user");
				String SQL_Command = "SELECT Name FROM Account WHERE Username ='"+Username+ "'AND Password ='"+Password+"'";
				ResultSet Rslt = Stmt.executeQuery(SQL_Command);
				done = done && Rslt.next();
				
				if (done) {
					Name = Rslt.getString(1);
					DatadogTracer.finishDatabaseSpan(true, 1);
					DatadogMetrics.recordLoginAttempt(Username, true);
				} else {
					DatadogTracer.finishDatabaseSpan(true, 0);
					DatadogMetrics.recordLoginAttempt(Username, false);
					span.setTag("failure_reason", "invalid_credentials");
				}
				Stmt.close();
				ToDB.closeConn();
			}
		}
		catch(java.sql.SQLException e) {
			done = false;
			DatadogMetrics.recordLoginAttempt(Username, false);
			DatadogMetrics.recordSQLException("login", e.getSQLState());
			DatadogMetrics.recordError("SQLException", "login");
			DatadogTracer.setSpanError("SQLException", e.getMessage());
			System.err.println("SQLException during login: " + e.getMessage());
		}
		catch (java.lang.Exception e) {
			done = false;
			DatadogMetrics.recordLoginAttempt(Username, false);
			DatadogMetrics.recordError("Exception", "login");
			DatadogTracer.setSpanError("Exception", e.getMessage());
			System.err.println("Exception during login: " + e.getMessage());
		}
		
		DatadogTracer.finishAuthSpan(done);
		return Name;
	}

	public boolean changePassword(String NewPassword) {
		DatadogTracer.Span span = DatadogTracer.startAuthSpan("change_password", Username);
		boolean done = false;
		
		try {
			DBConnection ToDB = new DBConnection();
			Connection DBConn = ToDB.openConn();
			Statement Stmt = DBConn.createStatement();
			
			DatadogTracer.Span selectSpan = DatadogTracer.startDatabaseSpan("SELECT", "verify_current_password");
			String SQL_Command = "SELECT * FROM Account WHERE Username ='"+Username+ "'AND Password ='"+Password+"'";
			ResultSet Rslt = Stmt.executeQuery(SQL_Command);
			boolean userFound = Rslt.next();
			DatadogTracer.finishDatabaseSpan(true, userFound ? 1 : 0);
			
			if (userFound) {
				DatadogTracer.Span updateSpan = DatadogTracer.startDatabaseSpan("UPDATE", "update_password");
				SQL_Command = "UPDATE Account SET Password='"+NewPassword+"' WHERE Username ='"+Username+"'";
				Stmt.executeUpdate(SQL_Command);
				DatadogTracer.finishDatabaseSpan(true, 1);
				
				Stmt.close();
				ToDB.closeConn();
				done = true;
				
				DatadogMetrics.recordPasswordChange(Username, true);
				DatadogMetrics.recordBusinessEvent("Password Changed", "Password changed for user: " + Username);
			} else {
				DatadogMetrics.recordPasswordChange(Username, false);
				span.setTag("failure_reason", "invalid_current_credentials");
			}
		}
		catch(java.sql.SQLException e) {
			done = false;
			DatadogMetrics.recordPasswordChange(Username, false);
			DatadogMetrics.recordSQLException("change_password", e.getSQLState());
			DatadogMetrics.recordError("SQLException", "change_password");
			DatadogTracer.setSpanError("SQLException", e.getMessage());
			System.err.println("SQLException during password change: " + e.getMessage());
		}
		catch (java.lang.Exception e) {
			done = false;
			DatadogMetrics.recordPasswordChange(Username, false);
			DatadogMetrics.recordError("Exception", "change_password");
			DatadogTracer.setSpanError("Exception", e.getMessage());
			System.err.println("Exception during password change: " + e.getMessage());
		}
		
		DatadogTracer.finishAuthSpan(done);
		return done;
	}
}
