/******************************************************************************
*	Program Author: Dr. Yongming Tang for CSCI 6810 Java and the Internet	  *
*	Date: October, 2013													      *
*******************************************************************************/
package com.mishra;

import java.sql.*;

public class CheckingAccount
{
	private String CheckingAccountNumber, CustomerName, CustomerID;
	private float Balance = -1, Amount = -1;
	private String lastError;

	public CheckingAccount(String CA_Num, String Cust_Name, String Cust_ID, String Amt) {
		CheckingAccountNumber = CA_Num != null ? CA_Num : "";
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

	public CheckingAccount(String CA_Num) {
		CheckingAccountNumber = CA_Num != null ? CA_Num : "";
		CustomerName = "";
		CustomerID = "";
		lastError = "";
	}

	public CheckingAccount() {
		CheckingAccountNumber = "";
		CustomerName = "";
		CustomerID = "";
		lastError = "";
	}

	public String getLastError() {
		return lastError;
	}

	public boolean openAcct() {
		if (CheckingAccountNumber == null || CheckingAccountNumber.equals("")) {
			lastError = "Account number is required";
			return false;
		}

		DBConnection ToDB = null;
		PreparedStatement checkStmt = null;
		PreparedStatement insertStmt = null;
		ResultSet Rslt = null;
		boolean done = false;

		try {
			ToDB = new DBConnection();
			Connection DBConn = ToDB.openConn();
			if (DBConn == null) {
				lastError = "Unable to connect to database. Please try again later.";
				return false;
			}

			checkStmt = DBConn.prepareStatement("SELECT CheckingAccountNumber FROM CheckingAccount WHERE CheckingAccountNumber = ?");
			checkStmt.setString(1, CheckingAccountNumber);
			Rslt = checkStmt.executeQuery();
			
			if (Rslt.next()) {
				lastError = "Account number already exists";
				done = false;
			} else {
				insertStmt = DBConn.prepareStatement("INSERT INTO CheckingAccount(CheckingAccountNumber, CustomerName, Balance, CustomerID) VALUES (?, ?, ?, ?)");
				insertStmt.setString(1, CheckingAccountNumber);
				insertStmt.setString(2, CustomerName);
				insertStmt.setFloat(3, Amount);
				insertStmt.setString(4, CustomerID);
				insertStmt.executeUpdate();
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
			DBConnection.closeQuietly(checkStmt);
			DBConnection.closeQuietly(insertStmt);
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
		PreparedStatement pstmt = null;
		ResultSet Rslt = null;
		String accountNumber = "";

		try {
			ToDB = new DBConnection();
			Connection DBConn = ToDB.openConn();
			if (DBConn == null) {
				lastError = "Unable to connect to database. Please try again later.";
				return "";
			}

			pstmt = DBConn.prepareStatement("SELECT CheckingAccountNumber FROM CheckingAccount WHERE CustomerID = ?");
			pstmt.setString(1, C_ID);
			Rslt = pstmt.executeQuery();

			if (Rslt.next()) {
				accountNumber = Rslt.getString("CheckingAccountNumber");
				if (accountNumber == null) {
					accountNumber = "";
				}
				CheckingAccountNumber = accountNumber;
			} else {
				lastError = "No checking account found for customer";
			}
		}
		catch(SQLException e) {
			lastError = "Database error while fetching account number: " + e.getMessage();
			logSQLException(e);
		}
		finally {
			DBConnection.closeQuietly(Rslt);
			DBConnection.closeQuietly(pstmt);
			if (ToDB != null) {
				ToDB.closeConn();
			}
		}
		return accountNumber;
	}

	public float getBalance() {
		if (CheckingAccountNumber == null || CheckingAccountNumber.equals("")) {
			lastError = "Account number is required";
			return -1;
		}

		DBConnection ToDB = null;
		PreparedStatement pstmt = null;
		ResultSet Rslt = null;
		float balance = -1;

		try {
			ToDB = new DBConnection();
			Connection DBConn = ToDB.openConn();
			if (DBConn == null) {
				lastError = "Unable to connect to database. Please try again later.";
				return -1;
			}

			pstmt = DBConn.prepareStatement("SELECT Balance FROM CheckingAccount WHERE CheckingAccountNumber = ?");
			pstmt.setString(1, CheckingAccountNumber);
			Rslt = pstmt.executeQuery();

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
			DBConnection.closeQuietly(pstmt);
			if (ToDB != null) {
				ToDB.closeConn();
			}
		}
		return balance;
	}

	public float getBalance(String ChkAcctNumber) {
		if (ChkAcctNumber == null || ChkAcctNumber.equals("")) {
			lastError = "Account number is required";
			return -1;
		}

		DBConnection ToDB = null;
		PreparedStatement pstmt = null;
		ResultSet Rslt = null;
		float balance = -1;

		try {
			ToDB = new DBConnection();
			Connection DBConn = ToDB.openConn();
			if (DBConn == null) {
				lastError = "Unable to connect to database. Please try again later.";
				return -1;
			}

			pstmt = DBConn.prepareStatement("SELECT Balance FROM CheckingAccount WHERE CheckingAccountNumber = ?");
			pstmt.setString(1, ChkAcctNumber);
			Rslt = pstmt.executeQuery();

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
			DBConnection.closeQuietly(pstmt);
			if (ToDB != null) {
				ToDB.closeConn();
			}
		}
		return balance;
	}

	public boolean deposit(String C_ID) {
		if (CheckingAccountNumber == null || CheckingAccountNumber.equals("")) {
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
		PreparedStatement selectStmt = null;
		PreparedStatement updateStmt = null;
		ResultSet reslt = null;
		boolean done = false;

		try {
			DBconn = new DBConnection();
			Connection conn = DBconn.openConn();
			if (conn == null) {
				lastError = "Unable to connect to database. Please try again later.";
				return false;
			}

			selectStmt = conn.prepareStatement("SELECT Balance FROM CheckingAccount WHERE CheckingAccountNumber = ? AND CustomerID = ?");
			selectStmt.setString(1, CheckingAccountNumber);
			selectStmt.setString(2, C_ID);
			reslt = selectStmt.executeQuery();

			if (reslt.next()) {
				Balance = reslt.getFloat(1);
				Balance = Balance + Amount;
				updateStmt = conn.prepareStatement("UPDATE CheckingAccount SET Balance = ? WHERE CheckingAccountNumber = ?");
				updateStmt.setFloat(1, Balance);
				updateStmt.setString(2, CheckingAccountNumber);
				updateStmt.executeUpdate();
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
			DBConnection.closeQuietly(selectStmt);
			DBConnection.closeQuietly(updateStmt);
			if (DBconn != null) {
				DBconn.closeConn();
			}
		}
		return done;
	}

	public boolean Withdraw(String C_ID) {
		if (CheckingAccountNumber == null || CheckingAccountNumber.equals("")) {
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
		PreparedStatement selectStmt = null;
		PreparedStatement updateStmt = null;
		ResultSet rslt = null;
		boolean done = false;

		try {
			DBconn = new DBConnection();
			Connection Conn = DBconn.openConn();
			if (Conn == null) {
				lastError = "Unable to connect to database. Please try again later.";
				return false;
			}

			selectStmt = Conn.prepareStatement("SELECT Balance FROM CheckingAccount WHERE CheckingAccountNumber = ? AND CustomerID = ?");
			selectStmt.setString(1, CheckingAccountNumber);
			selectStmt.setString(2, C_ID);
			rslt = selectStmt.executeQuery();
			
			if (rslt.next()) {
				Balance = rslt.getFloat(1);
				if (Balance >= Amount) {
					Balance = Balance - Amount;
					updateStmt = Conn.prepareStatement("UPDATE CheckingAccount SET Balance = ? WHERE CheckingAccountNumber = ?");
					updateStmt.setFloat(1, Balance);
					updateStmt.setString(2, CheckingAccountNumber);
					updateStmt.executeUpdate();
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
			DBConnection.closeQuietly(selectStmt);
			DBConnection.closeQuietly(updateStmt);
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
