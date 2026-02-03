/******************************************************************************
*	Program Author: Kavita Mishra for CSCI 6810 Java and the Internet	  *
*	Date: September, 2018													      *
*******************************************************************************/
package com.mishra;

import java.lang.*;
import java.sql.*;
import com.mishra.*;

public class SavingAccount
{
	private String SavingAccountNumber, CustomerName, CustomerID;
	private float Balance = -1, Amount = -1;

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
		DatadogTracer.Span span = DatadogTracer.startAccountSpan("open_saving_account", "saving");
		boolean done = false;
		
		try {
			if (!done) {
				DBConnection ToDB = new DBConnection();
				Connection DBConn = ToDB.openConn();
				Statement Stmt = DBConn.createStatement();
				
				DatadogTracer.Span selectSpan = DatadogTracer.startDatabaseSpan("SELECT", "check_saving_account_exists");
				String SQL_Command = "SELECT SavingAccountNumber FROM SavingAccount WHERE SavingAccountNumber ='"+SavingAccountNumber+"'";
				ResultSet Rslt = Stmt.executeQuery(SQL_Command);
				done = !Rslt.next();
				DatadogTracer.finishDatabaseSpan(true, 0);
				
				if (done) {
					DatadogTracer.Span insertSpan = DatadogTracer.startDatabaseSpan("INSERT", "create_saving_account");
					SQL_Command = "INSERT INTO SavingAccount(SavingAccountNumber, CustomerName, Balance, CustomerID)"+
					              " VALUES ('"+SavingAccountNumber+"','"+CustomerName+"','"+Amount+"', '"+CustomerID+"')";
					Stmt.executeUpdate(SQL_Command);
					DatadogTracer.finishDatabaseSpan(true, 1);
					
					DatadogMetrics.recordAccountCreation("saving", true);
					DatadogMetrics.recordDeposit("saving", Amount, true);
					DatadogMetrics.recordHighValueTransaction("account_opening", Amount, "saving");
				} else {
					DatadogMetrics.recordAccountCreation("saving", false);
					span.setTag("failure_reason", "account_exists");
				}
				Stmt.close();
				ToDB.closeConn();
			}
		}
		catch(java.sql.SQLException e) {
			done = false;
			DatadogMetrics.recordAccountCreation("saving", false);
			DatadogMetrics.recordSQLException("open_saving_account", e.getSQLState());
			DatadogMetrics.recordError("SQLException", "open_saving_account");
			DatadogTracer.setSpanError("SQLException", e.getMessage());
			System.err.println("SQLException during account opening: " + e.getMessage());
		}
		catch (java.lang.Exception e) {
			done = false;
			DatadogMetrics.recordAccountCreation("saving", false);
			DatadogMetrics.recordError("Exception", "open_saving_account");
			DatadogTracer.setSpanError("Exception", e.getMessage());
			System.err.println("Exception during account opening: " + e.getMessage());
		}
		
		DatadogTracer.finishAccountSpan(done);
		return done;
	}
	public String getAccno(String C_ID) {
		DatadogTracer.Span span = DatadogTracer.startDatabaseSpan("SELECT", "get_saving_account_number");
		try {
			DBConnection ToDB = new DBConnection();
			Connection DBConn = ToDB.openConn();
			Statement Stmt = DBConn.createStatement();
			String SQL_Command = "SELECT SavingAccountNumber FROM SavingAccount WHERE CustomerID ='"+C_ID+"'";
			ResultSet Rslt = Stmt.executeQuery(SQL_Command);

			while (Rslt.next()) {
				SavingAccountNumber = Rslt.getString("SavingAccountNumber");
			}
			Stmt.close();
			ToDB.closeConn();
			DatadogTracer.finishDatabaseSpan(true, SavingAccountNumber != null ? 1 : 0);
		}
		catch(java.sql.SQLException e) {
			DatadogMetrics.recordSQLException("get_account_number", e.getSQLState());
			DatadogTracer.setSpanError("SQLException", e.getMessage());
			DatadogTracer.finishDatabaseSpan(false, 0);
			System.err.println("SQLException during getAccno: " + e.getMessage());
		}
		return SavingAccountNumber;
	}

	public float getBalance() {
		DatadogTracer.Span span = DatadogTracer.startDatabaseSpan("SELECT", "get_saving_balance");
		try {
			DBConnection ToDB = new DBConnection();
			Connection DBConn = ToDB.openConn();
			Statement Stmt = DBConn.createStatement();
			String SQL_Command = "SELECT Balance FROM SavingAccount WHERE SavingAccountNumber ='"+SavingAccountNumber+"'";
			ResultSet Rslt = Stmt.executeQuery(SQL_Command);

			while (Rslt.next()) {
				Balance = Rslt.getFloat(1);
			}
			Stmt.close();
			ToDB.closeConn();
			
			DatadogMetrics.recordBalanceCheck("saving", Balance);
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

	public float getBalance(String SaveAcctNumber) {
		DatadogTracer.Span span = DatadogTracer.startDatabaseSpan("SELECT", "get_saving_balance_by_number");
		try {
			DBConnection ToDB = new DBConnection();
			Connection DBConn = ToDB.openConn();
			Statement Stmt = DBConn.createStatement();
			String SQL_Command = "SELECT Balance FROM SavingAccount WHERE SavingAccountNumber ='"+SaveAcctNumber+"'";
			ResultSet Rslt = Stmt.executeQuery(SQL_Command);

			while (Rslt.next()) {
				Balance = Rslt.getFloat(1);
			}
			Stmt.close();
			ToDB.closeConn();
			
			DatadogMetrics.recordBalanceCheck("saving", Balance);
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
		DatadogTracer.Span span = DatadogTracer.startTransactionSpan("deposit", "saving");
		boolean done = !SavingAccountNumber.equals("") && !CustomerID.equals("");

		if (!done) {
			DatadogMetrics.recordDeposit("saving", Amount, false);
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
				String SQL_Command = "SELECT Balance FROM SavingAccount WHERE SavingAccountNumber = '"+SavingAccountNumber+"' AND CustomerID ='"+C_ID+"'";
				ResultSet reslt = stat.executeQuery(SQL_Command);

				while (reslt.next()) {
					Balance = reslt.getFloat(1);
				}
				DatadogTracer.finishDatabaseSpan(true, 1);
				
				Balance = Balance + Amount;

				DatadogTracer.Span updateSpan = DatadogTracer.startDatabaseSpan("UPDATE", "update_balance_deposit");
				SQL_Command = "UPDATE SavingAccount SET Balance = '" + Balance + "' WHERE SavingAccountNumber = '"+SavingAccountNumber+"'";
				stat.executeUpdate(SQL_Command);
				DatadogTracer.finishDatabaseSpan(true, 1);
				
				stat.close();
				DBconn.closeConn();
				
				DatadogMetrics.recordDeposit("saving", Amount, true);
				DatadogMetrics.recordHighValueTransaction("deposit", Amount, "saving");
			}
		}
		catch (SQLException e) {
			done = false;
			DatadogMetrics.recordDeposit("saving", Amount, false);
			DatadogMetrics.recordSQLException("deposit", e.getSQLState());
			DatadogMetrics.recordError("SQLException", "deposit");
			DatadogTracer.setSpanError("SQLException", e.getMessage());
			System.err.println("SQLException during deposit: " + e.getMessage());
		}
		catch (java.lang.Exception e) {
			done = false;
			DatadogMetrics.recordDeposit("saving", Amount, false);
			DatadogMetrics.recordError("Exception", "deposit");
			DatadogTracer.setSpanError("Exception", e.getMessage());
			System.err.println("Exception during deposit: " + e.getMessage());
		}

		DatadogTracer.finishTransactionSpan(done, Amount);
		return done;
	}

	public boolean Withdraw(String C_ID) {
		DatadogTracer.Span span = DatadogTracer.startTransactionSpan("withdrawal", "saving");
		boolean done = !SavingAccountNumber.equals("") && !CustomerID.equals("") && !(Balance == 0);

		if (!done) {
			DatadogMetrics.recordWithdrawal("saving", Amount, false, "invalid_input");
			DatadogTracer.setSpanError("validation_error", "Invalid account number, customer ID, or zero balance");
			DatadogTracer.finishTransactionSpan(false, Amount);
			return done;
		}

		try {
			if (done) {
				DBConnection DBconn = new DBConnection();
				Connection Conn = DBconn.openConn();
				Statement Stat = Conn.createStatement();

				DatadogTracer.Span selectSpan = DatadogTracer.startDatabaseSpan("SELECT", "get_balance_for_withdrawal");
				String SQL_Command = "SELECT Balance FROM SavingAccount WHERE SavingAccountNumber = '"+SavingAccountNumber+"' AND CustomerID= '"+C_ID+"' ";
				ResultSet rslt = Stat.executeQuery(SQL_Command);
				while (rslt.next()) {
					Balance = rslt.getFloat(1);
				}
				DatadogTracer.finishDatabaseSpan(true, 1);
				
				if (Balance >= Amount) {
					Balance = Balance - Amount;
					
					DatadogTracer.Span updateSpan = DatadogTracer.startDatabaseSpan("UPDATE", "update_balance_withdrawal");
					SQL_Command = "UPDATE SavingAccount SET Balance = '"+Balance+"' WHERE  SavingAccountNumber = '"+SavingAccountNumber+"'";
					Stat.executeUpdate(SQL_Command);
					DatadogTracer.finishDatabaseSpan(true, 1);
					
					Stat.close();
					DBconn.closeConn();
					
					DatadogMetrics.recordWithdrawal("saving", Amount, true, null);
					DatadogMetrics.recordHighValueTransaction("withdrawal", Amount, "saving");
				} else {
					DatadogMetrics.recordWithdrawal("saving", Amount, false, "insufficient_balance");
					span.setTag("failure_reason", "insufficient_balance");
					span.setTag("requested_amount", String.valueOf(Amount));
					span.setTag("available_balance", String.valueOf(Balance));
				}
			}
		}
		catch (java.sql.SQLException e) {
			done = false;
			DatadogMetrics.recordWithdrawal("saving", Amount, false, "sql_error");
			DatadogMetrics.recordSQLException("withdrawal", e.getSQLState());
			DatadogMetrics.recordError("SQLException", "withdrawal");
			DatadogTracer.setSpanError("SQLException", e.getMessage());
			System.err.println("SQLException during withdrawal: " + e.getMessage());
		}
		catch (java.lang.Exception e) {
			done = false;
			DatadogMetrics.recordWithdrawal("saving", Amount, false, "exception");
			DatadogMetrics.recordError("Exception", "withdrawal");
			DatadogTracer.setSpanError("Exception", e.getMessage());
			System.err.println("Exception during withdrawal: " + e.getMessage());
		}
		
		DatadogTracer.finishTransactionSpan(done, Amount);
		return done;
	}
}
