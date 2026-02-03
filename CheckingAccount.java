/******************************************************************************
*	Program Author: Dr. Yongming Tang for CSCI 6810 Java and the Internet	  *
*	Date: October, 2013													      *
*******************************************************************************/
package com.mishra;

import java.lang.*;
import java.sql.*;
import com.mishra.*;

public class CheckingAccount
{
	private String CheckingAccountNumber, CustomerName, CustomerID;
	private float Balance = -1, Amount = -1;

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
		DatadogTracer.Span span = DatadogTracer.startAccountSpan("open_checking_account", "checking");
		boolean done = false;
		
		try {
			if (!done) {
				DBConnection ToDB = new DBConnection();
				Connection DBConn = ToDB.openConn();
				Statement Stmt = DBConn.createStatement();
				
				DatadogTracer.Span selectSpan = DatadogTracer.startDatabaseSpan("SELECT", "check_account_exists");
				String SQL_Command = "SELECT CheckingAccountNumber FROM CheckingAccount WHERE CheckingAccountNumber ='"+CheckingAccountNumber+"'";
				ResultSet Rslt = Stmt.executeQuery(SQL_Command);
				done = !Rslt.next();
				DatadogTracer.finishDatabaseSpan(true, 0);
				
				if (done) {
					DatadogTracer.Span insertSpan = DatadogTracer.startDatabaseSpan("INSERT", "create_checking_account");
					SQL_Command = "INSERT INTO CheckingAccount(CheckingAccountNumber, CustomerName, Balance, CustomerID)"+
					              " VALUES ('"+CheckingAccountNumber+"','"+CustomerName+"',"+Amount+", '"+CustomerID+"')";
					Stmt.executeUpdate(SQL_Command);
					DatadogTracer.finishDatabaseSpan(true, 1);
					
					DatadogMetrics.recordAccountCreation("checking", true);
					DatadogMetrics.recordDeposit("checking", Amount, true);
					DatadogMetrics.recordHighValueTransaction("account_opening", Amount, "checking");
				} else {
					DatadogMetrics.recordAccountCreation("checking", false);
					span.setTag("failure_reason", "account_exists");
				}
				Stmt.close();
				ToDB.closeConn();
			}
		}
		catch(java.sql.SQLException e) {
			done = false;
			DatadogMetrics.recordAccountCreation("checking", false);
			DatadogMetrics.recordSQLException("open_checking_account", e.getSQLState());
			DatadogMetrics.recordError("SQLException", "open_checking_account");
			DatadogTracer.setSpanError("SQLException", e.getMessage());
			System.err.println("SQLException during account opening: " + e.getMessage());
		}
		catch (java.lang.Exception e) {
			done = false;
			DatadogMetrics.recordAccountCreation("checking", false);
			DatadogMetrics.recordError("Exception", "open_checking_account");
			DatadogTracer.setSpanError("Exception", e.getMessage());
			System.err.println("Exception during account opening: " + e.getMessage());
		}
		
		DatadogTracer.finishAccountSpan(done);
		return done;
	}

	public String getAccno(String C_ID) {
		DatadogTracer.Span span = DatadogTracer.startDatabaseSpan("SELECT", "get_checking_account_number");
		try {
			DBConnection ToDB = new DBConnection();
			Connection DBConn = ToDB.openConn();
			Statement Stmt = DBConn.createStatement();
			String SQL_Command = "SELECT CheckingAccountNumber FROM CheckingAccount WHERE CustomerID ='"+C_ID+"'";
			ResultSet Rslt = Stmt.executeQuery(SQL_Command);

			while (Rslt.next()) {
				CheckingAccountNumber = Rslt.getString("CheckingAccountNumber");
			}
			Stmt.close();
			ToDB.closeConn();
			DatadogTracer.finishDatabaseSpan(true, CheckingAccountNumber != null ? 1 : 0);
		}
		catch(java.sql.SQLException e) {
			DatadogMetrics.recordSQLException("get_account_number", e.getSQLState());
			DatadogTracer.setSpanError("SQLException", e.getMessage());
			DatadogTracer.finishDatabaseSpan(false, 0);
			System.err.println("SQLException during getAccno: " + e.getMessage());
		}
		return CheckingAccountNumber;
	}

	public float getBalance() {
		DatadogTracer.Span span = DatadogTracer.startDatabaseSpan("SELECT", "get_checking_balance");
		try {
			DBConnection ToDB = new DBConnection();
			Connection DBConn = ToDB.openConn();
			Statement Stmt = DBConn.createStatement();
			String SQL_Command = "SELECT Balance FROM CheckingAccount WHERE CheckingAccountNumber ='"+CheckingAccountNumber+"'";
			ResultSet Rslt = Stmt.executeQuery(SQL_Command);

			while (Rslt.next()) {
				Balance = Rslt.getFloat(1);
			}
			Stmt.close();
			ToDB.closeConn();
			
			DatadogMetrics.recordBalanceCheck("checking", Balance);
			DatadogTracer.finishDatabaseSpan(true, 1);
		}
		catch(java.sql.SQLException e) {
			DatadogMetrics.recordSQLException("get_balance", e.getSQLState());
			DatadogTracer.setSpanError("SQLException", e.getMessage());
			DatadogTracer.finishDatabaseSpan(false, 0);
			System.err.println("SQLException during getBalance: " + e.getMessage());
		}
		catch (java.lang.Exception e) {
			DatadogMetrics.recordError("Exception", "get_balance");
			DatadogTracer.setSpanError("Exception", e.getMessage());
			DatadogTracer.finishDatabaseSpan(false, 0);
			System.err.println("Exception during getBalance: " + e.getMessage());
		}
		return Balance;
	}

	public float getBalance(String ChkAcctNumber) {
		DatadogTracer.Span span = DatadogTracer.startDatabaseSpan("SELECT", "get_checking_balance_by_number");
		try {
			DBConnection ToDB = new DBConnection();
			Connection DBConn = ToDB.openConn();
			Statement Stmt = DBConn.createStatement();
			String SQL_Command = "SELECT Balance FROM CheckingAccount WHERE CheckingAccountNumber ='"+ChkAcctNumber+"'";
			ResultSet Rslt = Stmt.executeQuery(SQL_Command);

			while (Rslt.next()) {
				Balance = Rslt.getFloat(1);
			}
			Stmt.close();
			ToDB.closeConn();
			
			DatadogMetrics.recordBalanceCheck("checking", Balance);
			DatadogTracer.finishDatabaseSpan(true, 1);
		}
		catch(java.sql.SQLException e) {
			DatadogMetrics.recordSQLException("get_balance", e.getSQLState());
			DatadogTracer.setSpanError("SQLException", e.getMessage());
			DatadogTracer.finishDatabaseSpan(false, 0);
			System.err.println("SQLException during getBalance: " + e.getMessage());
		}
		catch (java.lang.Exception e) {
			DatadogMetrics.recordError("Exception", "get_balance");
			DatadogTracer.setSpanError("Exception", e.getMessage());
			DatadogTracer.finishDatabaseSpan(false, 0);
			System.err.println("Exception during getBalance: " + e.getMessage());
		}
		return Balance;
	}

	public boolean deposit(String C_ID) {
		DatadogTracer.Span span = DatadogTracer.startTransactionSpan("deposit", "checking");
		boolean done = !CheckingAccountNumber.equals("") && !CustomerID.equals("");

		if (!done) {
			DatadogMetrics.recordDeposit("checking", Amount, false);
			DatadogTracer.setSpanError("validation_error", "Invalid account number or customer ID");
			DatadogTracer.finishTransactionSpan(false, Amount);
			return done;
		}

		try {
			if (done) {
				DBConnection DBconn = new DBConnection();
				Connection conn = DBconn.openConn();
				Statement stat = conn.createStatement();
				
				DatadogTracer.Span selectSpan = DatadogTracer.startDatabaseSpan("SELECT", "get_balance_for_deposit");
				String SQL_Command = "SELECT Balance FROM CheckingAccount WHERE CheckingAccountNumber = '"+CheckingAccountNumber+"' AND CustomerID ='"+C_ID+"'";
				ResultSet reslt = stat.executeQuery(SQL_Command);

				while (reslt.next()) {
					Balance = reslt.getFloat(1);
				}
				DatadogTracer.finishDatabaseSpan(true, 1);
				
				Balance = Balance + Amount;
				
				DatadogTracer.Span updateSpan = DatadogTracer.startDatabaseSpan("UPDATE", "update_balance_deposit");
				SQL_Command = "UPDATE CheckingAccount SET Balance = '" + Balance + "' WHERE CheckingAccountNumber = '"+CheckingAccountNumber+"'";
				stat.executeUpdate(SQL_Command);
				DatadogTracer.finishDatabaseSpan(true, 1);
				
				stat.close();
				DBconn.closeConn();
				
				DatadogMetrics.recordDeposit("checking", Amount, true);
				DatadogMetrics.recordHighValueTransaction("deposit", Amount, "checking");
			}
		}
		catch (SQLException e) {
			done = false;
			DatadogMetrics.recordDeposit("checking", Amount, false);
			DatadogMetrics.recordSQLException("deposit", e.getSQLState());
			DatadogMetrics.recordError("SQLException", "deposit");
			DatadogTracer.setSpanError("SQLException", e.getMessage());
			System.err.println("SQLException during deposit: " + e.getMessage());
		}
		catch (java.lang.Exception e) {
			done = false;
			DatadogMetrics.recordDeposit("checking", Amount, false);
			DatadogMetrics.recordError("Exception", "deposit");
			DatadogTracer.setSpanError("Exception", e.getMessage());
			System.err.println("Exception during deposit: " + e.getMessage());
		}

		DatadogTracer.finishTransactionSpan(done, Amount);
		return done;
	}

	public boolean Withdraw(String C_ID) {
		DatadogTracer.Span span = DatadogTracer.startTransactionSpan("withdrawal", "checking");
		boolean done = !CheckingAccountNumber.equals("") && !CustomerID.equals("");

		if (!done) {
			DatadogMetrics.recordWithdrawal("checking", Amount, false, "invalid_input");
			DatadogTracer.setSpanError("validation_error", "Invalid account number or customer ID");
			DatadogTracer.finishTransactionSpan(false, Amount);
			return done;
		}

		try {
			if (done) {
				DBConnection DBconn = new DBConnection();
				Connection Conn = DBconn.openConn();
				Statement Stat = Conn.createStatement();
				
				DatadogTracer.Span selectSpan = DatadogTracer.startDatabaseSpan("SELECT", "get_balance_for_withdrawal");
				String SQL_Command = "SELECT Balance FROM CheckingAccount WHERE CheckingAccountNumber = '"+CheckingAccountNumber+"' AND CustomerID= '"+C_ID+"' ";
				ResultSet rslt = Stat.executeQuery(SQL_Command);
				while (rslt.next()) {
					Balance = rslt.getFloat(1);
				}
				DatadogTracer.finishDatabaseSpan(true, 1);
				
				if (Balance >= Amount) {
					Balance = Balance - Amount;
					
					DatadogTracer.Span updateSpan = DatadogTracer.startDatabaseSpan("UPDATE", "update_balance_withdrawal");
					SQL_Command = "UPDATE CheckingAccount SET Balance = '"+Balance+"' WHERE  CheckingAccountNumber = '"+CheckingAccountNumber+"'";
					Stat.executeUpdate(SQL_Command);
					DatadogTracer.finishDatabaseSpan(true, 1);
					
					Stat.close();
					DBconn.closeConn();
					
					DatadogMetrics.recordWithdrawal("checking", Amount, true, null);
					DatadogMetrics.recordHighValueTransaction("withdrawal", Amount, "checking");
				} else {
					DatadogMetrics.recordWithdrawal("checking", Amount, false, "insufficient_balance");
					span.setTag("failure_reason", "insufficient_balance");
					span.setTag("requested_amount", String.valueOf(Amount));
					span.setTag("available_balance", String.valueOf(Balance));
				}
			}
		}
		catch (java.sql.SQLException e) {
			done = false;
			DatadogMetrics.recordWithdrawal("checking", Amount, false, "sql_error");
			DatadogMetrics.recordSQLException("withdrawal", e.getSQLState());
			DatadogMetrics.recordError("SQLException", "withdrawal");
			DatadogTracer.setSpanError("SQLException", e.getMessage());
			System.err.println("SQLException during withdrawal: " + e.getMessage());
		}
		catch (java.lang.Exception e) {
			done = false;
			DatadogMetrics.recordWithdrawal("checking", Amount, false, "exception");
			DatadogMetrics.recordError("Exception", "withdrawal");
			DatadogTracer.setSpanError("Exception", e.getMessage());
			System.err.println("Exception during withdrawal: " + e.getMessage());
		}
		
		DatadogTracer.finishTransactionSpan(done, Amount);
		return done;
	}
}
