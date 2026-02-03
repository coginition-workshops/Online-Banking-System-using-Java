/******************************************************************************
*	Program Author: Kavita Mishra for CSCI 6810 Java and the Internet	  *
*	Date: September, 2018													      *
*******************************************************************************/
package com.mishra;

import java.sql.*;

public class SavingAccount
{
	private String SavingAccountNumber, CustomerName, CustomerID;
	private float Balance = -1, Amount = -1;
	private String lastError;

	public SavingAccount(String SA_Num, String Cust_Name, String Cust_ID, String Amt) {
		SavingAccountNumber = SA_Num != null ? SA_Num : "";
		CustomerName = Cust_Name != null ? Cust_Name : "";
		CustomerID = Cust_ID != null ? Cust_ID : "";
		lastError = "";
		try {
			Amount = Float.parseFloat(Amt);
		} catch (NumberFormatException e) {
			Amount = 0;
			lastError = "Invalid amount format";
		}
	}

	public SavingAccount(String SA_Num) {
		SavingAccountNumber = SA_Num != null ? SA_Num : "";
		CustomerName = "";
		CustomerID = "";
		lastError = "";
	}

	public SavingAccount() {
		SavingAccountNumber = "";
		CustomerName = "";
		CustomerID = "";
		lastError = "";
	}

	public String getLastError() {
		return lastError;
	}

	public boolean openAcct() {
		if (SavingAccountNumber == null || SavingAccountNumber.equals("")) {
			lastError = "Account number is required";
			return false;
		}

		DBConnection ToDB = null;
		Statement Stmt = null;
		ResultSet Rslt = null;
		boolean done = false;

		try {
			ToDB = new DBConnection();
			Connection DBConn = ToDB.openConn();
			if (DBConn == null) {
				lastError = "Unable to connect to database. Please try again later.";
				return false;
			}

			Stmt = DBConn.createStatement();
			String SQL_Command = "SELECT SavingAccountNumber FROM SavingAccount WHERE SavingAccountNumber ='"+SavingAccountNumber+"'";
			Rslt = Stmt.executeQuery(SQL_Command);
			
			if (Rslt.next()) {
				lastError = "Account number already exists";
				done = false;
			} else {
				SQL_Command = "INSERT INTO SavingAccount(SavingAccountNumber, CustomerName, Balance, CustomerID)"+
				              " VALUES ('"+SavingAccountNumber+"','"+CustomerName+"',"+Amount+", '"+CustomerID+"')";
				Stmt.executeUpdate(SQL_Command);
				done = true;
			}
		}
		catch(SQLException e) {
			done = false;
			lastError = "Database error while opening account: " + e.getMessage();
			logSQLException(e);
		}
		catch (Exception e) {
			done = false;
			lastError = "Unexpected error while opening account: " + e.getMessage();
			System.err.println("Exception: " + e);
			e.printStackTrace();
		}
		finally {
			DBConnection.closeQuietly(Rslt);
			DBConnection.closeQuietly(Stmt);
			if (ToDB != null) {
				ToDB.closeConn();
			}
		}
		return done;
	}

	public String getAccno(String C_ID) {
		if (C_ID == null || C_ID.equals("")) {
			lastError = "Customer ID is required";
			return "";
		}

		DBConnection ToDB = null;
		Statement Stmt = null;
		ResultSet Rslt = null;
		String accountNumber = "";

		try {
			ToDB = new DBConnection();
			Connection DBConn = ToDB.openConn();
			if (DBConn == null) {
				lastError = "Unable to connect to database. Please try again later.";
				return "";
			}

			Stmt = DBConn.createStatement();
			String SQL_Command = "SELECT SavingAccountNumber FROM SavingAccount WHERE CustomerID ='"+C_ID+"'";
			Rslt = Stmt.executeQuery(SQL_Command);

			if (Rslt.next()) {
				accountNumber = Rslt.getString("SavingAccountNumber");
				if (accountNumber == null) {
					accountNumber = "";
				}
				SavingAccountNumber = accountNumber;
			} else {
				lastError = "No saving account found for customer";
			}
		}
		catch(SQLException e) {
			lastError = "Database error while fetching account number: " + e.getMessage();
			logSQLException(e);
		}
		finally {
			DBConnection.closeQuietly(Rslt);
			DBConnection.closeQuietly(Stmt);
			if (ToDB != null) {
				ToDB.closeConn();
			}
		}
		return accountNumber;
	}

	public float getBalance() {
		if (SavingAccountNumber == null || SavingAccountNumber.equals("")) {
			lastError = "Account number is required";
			return -1;
		}

		DBConnection ToDB = null;
		Statement Stmt = null;
		ResultSet Rslt = null;
		float balance = -1;

		try {
			ToDB = new DBConnection();
			Connection DBConn = ToDB.openConn();
			if (DBConn == null) {
				lastError = "Unable to connect to database. Please try again later.";
				return -1;
			}

			Stmt = DBConn.createStatement();
			String SQL_Command = "SELECT Balance FROM SavingAccount WHERE SavingAccountNumber ='"+SavingAccountNumber+"'";
			Rslt = Stmt.executeQuery(SQL_Command);

			if (Rslt.next()) {
				balance = Rslt.getFloat(1);
				Balance = balance;
			} else {
				lastError = "Account not found";
			}
		}
		catch(SQLException e) {
			lastError = "Database error while fetching balance: " + e.getMessage();
			logSQLException(e);
		}
		catch (Exception e) {
			lastError = "Unexpected error while fetching balance: " + e.getMessage();
			System.err.println("Exception: " + e);
			e.printStackTrace();
		}
		finally {
			DBConnection.closeQuietly(Rslt);
			DBConnection.closeQuietly(Stmt);
			if (ToDB != null) {
				ToDB.closeConn();
			}
		}
		return balance;
	}

	public float getBalance(String SaveAcctNumber) {
		if (SaveAcctNumber == null || SaveAcctNumber.equals("")) {
			lastError = "Account number is required";
			return -1;
		}

		DBConnection ToDB = null;
		Statement Stmt = null;
		ResultSet Rslt = null;
		float balance = -1;

		try {
			ToDB = new DBConnection();
			Connection DBConn = ToDB.openConn();
			if (DBConn == null) {
				lastError = "Unable to connect to database. Please try again later.";
				return -1;
			}

			Stmt = DBConn.createStatement();
			String SQL_Command = "SELECT Balance FROM SavingAccount WHERE SavingAccountNumber ='"+SaveAcctNumber+"'";
			Rslt = Stmt.executeQuery(SQL_Command);

			if (Rslt.next()) {
				balance = Rslt.getFloat(1);
				Balance = balance;
			} else {
				lastError = "Account not found";
			}
		}
		catch(SQLException e) {
			lastError = "Database error while fetching balance: " + e.getMessage();
			logSQLException(e);
		}
		catch (Exception e) {
			lastError = "Unexpected error while fetching balance: " + e.getMessage();
			System.err.println("Exception: " + e);
			e.printStackTrace();
		}
		finally {
			DBConnection.closeQuietly(Rslt);
			DBConnection.closeQuietly(Stmt);
			if (ToDB != null) {
				ToDB.closeConn();
			}
		}
		return balance;
	}

	public boolean deposit(String C_ID) {
		if (SavingAccountNumber == null || SavingAccountNumber.equals("")) {
			lastError = "Account number is required";
			return false;
		}
		if (C_ID == null || C_ID.equals("")) {
			lastError = "Customer ID is required";
			return false;
		}
		if (Amount <= 0) {
			lastError = "Deposit amount must be greater than zero";
			return false;
		}

		DBConnection DBconn = null;
		Statement stat = null;
		ResultSet reslt = null;
		boolean done = false;

		try {
			DBconn = new DBConnection();
			Connection conn = DBconn.openConn();
			if (conn == null) {
				lastError = "Unable to connect to database. Please try again later.";
				return false;
			}

			stat = conn.createStatement();
			String SQL_Command = "SELECT Balance FROM SavingAccount WHERE SavingAccountNumber = '"+SavingAccountNumber+"' AND CustomerID ='"+C_ID+"'";
			reslt = stat.executeQuery(SQL_Command);

			if (reslt.next()) {
				Balance = reslt.getFloat(1);
				Balance = Balance + Amount;
				SQL_Command = "UPDATE SavingAccount SET Balance = " + Balance + " WHERE SavingAccountNumber = '"+SavingAccountNumber+"'";
				stat.executeUpdate(SQL_Command);
				done = true;
			} else {
				lastError = "Account not found or customer ID mismatch";
			}
		}
		catch (SQLException e) {
			done = false;
			lastError = "Database error during deposit: " + e.getMessage();
			logSQLException(e);
		}
		catch (Exception e) {
			done = false;
			lastError = "Unexpected error during deposit: " + e.getMessage();
			System.err.println("Exception: " + e);
			e.printStackTrace();
		}
		finally {
			DBConnection.closeQuietly(reslt);
			DBConnection.closeQuietly(stat);
			if (DBconn != null) {
				DBconn.closeConn();
			}
		}
		return done;
	}

	public boolean Withdraw(String C_ID) {
		if (SavingAccountNumber == null || SavingAccountNumber.equals("")) {
			lastError = "Account number is required";
			return false;
		}
		if (C_ID == null || C_ID.equals("")) {
			lastError = "Customer ID is required";
			return false;
		}
		if (Amount <= 0) {
			lastError = "Withdrawal amount must be greater than zero";
			return false;
		}

		DBConnection DBconn = null;
		Statement Stat = null;
		ResultSet rslt = null;
		boolean done = false;

		try {
			DBconn = new DBConnection();
			Connection Conn = DBconn.openConn();
			if (Conn == null) {
				lastError = "Unable to connect to database. Please try again later.";
				return false;
			}

			Stat = Conn.createStatement();
			String SQL_Command = "SELECT Balance FROM SavingAccount WHERE SavingAccountNumber = '"+SavingAccountNumber+"' AND CustomerID= '"+C_ID+"'";
			rslt = Stat.executeQuery(SQL_Command);
			
			if (rslt.next()) {
				Balance = rslt.getFloat(1);
				if (Balance >= Amount) {
					Balance = Balance - Amount;
					SQL_Command = "UPDATE SavingAccount SET Balance = "+Balance+" WHERE SavingAccountNumber = '"+SavingAccountNumber+"'";
					Stat.executeUpdate(SQL_Command);
					done = true;
				} else {
					lastError = "Insufficient funds. Available balance: " + Balance;
					done = false;
				}
			} else {
				lastError = "Account not found or customer ID mismatch";
			}
		}
		catch (SQLException e) {
			done = false;
			lastError = "Database error during withdrawal: " + e.getMessage();
			logSQLException(e);
		}
		catch (Exception e) {
			done = false;
			lastError = "Unexpected error during withdrawal: " + e.getMessage();
			System.err.println("Exception: " + e);
			e.printStackTrace();
		}
		finally {
			DBConnection.closeQuietly(rslt);
			DBConnection.closeQuietly(Stat);
			if (DBconn != null) {
				DBconn.closeConn();
			}
		}
		return done;
	}

	private void logSQLException(SQLException e) {
		System.err.println("SQLException: " + e);
		while (e != null) {
			System.err.println("SQLState: " + e.getSQLState());
			System.err.println("Message: " + e.getMessage());
			System.err.println("Vendor: " + e.getErrorCode());
			e = e.getNextException();
		}
	}
}
