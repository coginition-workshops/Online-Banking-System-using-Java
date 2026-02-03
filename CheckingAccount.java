/******************************************************************************
*	Program Author: Dr. Yongming Tang for CSCI 6810 Java and the Internet	  *
*	Date: October, 2013													      *
*	Security fixes applied: SQL Injection prevention, Input validation        *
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
		boolean done = false;
		
		if (!isValidAccountNumber(CheckingAccountNumber) || !isValidInput(CustomerName) || !isValidInput(CustomerID)) {
			return false;
		}
		if (Amount < 0) {
			return false;
		}
		
		Connection DBConn = null;
		PreparedStatement checkStmt = null;
		PreparedStatement insertStmt = null;
		ResultSet Rslt = null;
		
		try {
			DBConnection ToDB = new DBConnection();
			DBConn = ToDB.openConn();
			
			String checkSQL = "SELECT CheckingAccountNumber FROM CheckingAccount WHERE CheckingAccountNumber = ?";
			checkStmt = DBConn.prepareStatement(checkSQL);
			checkStmt.setString(1, CheckingAccountNumber);
			Rslt = checkStmt.executeQuery();
			done = !Rslt.next();
			
			if (done) {
				String insertSQL = "INSERT INTO CheckingAccount(CheckingAccountNumber, CustomerName, Balance, CustomerID) VALUES (?, ?, ?, ?)";
				insertStmt = DBConn.prepareStatement(insertSQL);
				insertStmt.setString(1, CheckingAccountNumber);
				insertStmt.setString(2, CustomerName);
				insertStmt.setFloat(3, Amount);
				insertStmt.setString(4, CustomerID);
				insertStmt.executeUpdate();
			}
		}
		catch(java.sql.SQLException e) {
			done = false;
			System.err.println("Database error during account opening");
		}
		catch (java.lang.Exception e) {
			done = false;
			System.err.println("Error during account opening");
		}
		finally {
			closeQuietly(Rslt);
			closeQuietly(checkStmt);
			closeQuietly(insertStmt);
			closeQuietly(DBConn);
		}
		return done;
	}

	public String getAccno(String C_ID) {
		if (!isValidInput(C_ID)) {
			return CheckingAccountNumber;
		}
		
		Connection DBConn = null;
		PreparedStatement stmt = null;
		ResultSet Rslt = null;
		
		try {
			DBConnection ToDB = new DBConnection();
			DBConn = ToDB.openConn();
			
			String SQL = "SELECT CheckingAccountNumber FROM CheckingAccount WHERE CustomerID = ?";
			stmt = DBConn.prepareStatement(SQL);
			stmt.setString(1, C_ID);
			Rslt = stmt.executeQuery();
			
			if (Rslt.next()) {
				CheckingAccountNumber = Rslt.getString("CheckingAccountNumber");
			}
		}
		catch(java.sql.SQLException e) {
			System.err.println("Database error during account number retrieval");
		}
		finally {
			closeQuietly(Rslt);
			closeQuietly(stmt);
			closeQuietly(DBConn);
		}
		return CheckingAccountNumber;
	}

	public float getBalance() {
		if (!isValidAccountNumber(CheckingAccountNumber)) {
			return Balance;
		}
		
		Connection DBConn = null;
		PreparedStatement stmt = null;
		ResultSet Rslt = null;
		
		try {
			DBConnection ToDB = new DBConnection();
			DBConn = ToDB.openConn();
			
			String SQL = "SELECT Balance FROM CheckingAccount WHERE CheckingAccountNumber = ?";
			stmt = DBConn.prepareStatement(SQL);
			stmt.setString(1, CheckingAccountNumber);
			Rslt = stmt.executeQuery();
			
			if (Rslt.next()) {
				Balance = Rslt.getFloat(1);
			}
		}
		catch(java.sql.SQLException e) {
			System.err.println("Database error during balance retrieval");
		}
		catch (java.lang.Exception e) {
			System.err.println("Error during balance retrieval");
		}
		finally {
			closeQuietly(Rslt);
			closeQuietly(stmt);
			closeQuietly(DBConn);
		}
		return Balance;
	}

	public float getBalance(String ChkAcctNumber) {
		if (!isValidAccountNumber(ChkAcctNumber)) {
			return Balance;
		}
		
		Connection DBConn = null;
		PreparedStatement stmt = null;
		ResultSet Rslt = null;
		
		try {
			DBConnection ToDB = new DBConnection();
			DBConn = ToDB.openConn();
			
			String SQL = "SELECT Balance FROM CheckingAccount WHERE CheckingAccountNumber = ?";
			stmt = DBConn.prepareStatement(SQL);
			stmt.setString(1, ChkAcctNumber);
			Rslt = stmt.executeQuery();
			
			if (Rslt.next()) {
				Balance = Rslt.getFloat(1);
			}
		}
		catch(java.sql.SQLException e) {
			System.err.println("Database error during balance retrieval");
		}
		catch (java.lang.Exception e) {
			System.err.println("Error during balance retrieval");
		}
		finally {
			closeQuietly(Rslt);
			closeQuietly(stmt);
			closeQuietly(DBConn);
		}
		return Balance;
	}

	public boolean deposit(String C_ID) {
		boolean done = !CheckingAccountNumber.equals("") && !CustomerID.equals("");
		
		if (!isValidInput(C_ID) || !isValidAccountNumber(CheckingAccountNumber)) {
			return false;
		}
		if (Amount <= 0) {
			return false;
		}
		
		Connection conn = null;
		PreparedStatement selectStmt = null;
		PreparedStatement updateStmt = null;
		ResultSet reslt = null;
		
		try {
			if (done) {
				DBConnection DBconn = new DBConnection();
				conn = DBconn.openConn();
				
				String selectSQL = "SELECT Balance FROM CheckingAccount WHERE CheckingAccountNumber = ? AND CustomerID = ?";
				selectStmt = conn.prepareStatement(selectSQL);
				selectStmt.setString(1, CheckingAccountNumber);
				selectStmt.setString(2, C_ID);
				reslt = selectStmt.executeQuery();
				
				if (reslt.next()) {
					Balance = reslt.getFloat(1);
					Balance = Balance + Amount;
					
					String updateSQL = "UPDATE CheckingAccount SET Balance = ? WHERE CheckingAccountNumber = ?";
					updateStmt = conn.prepareStatement(updateSQL);
					updateStmt.setFloat(1, Balance);
					updateStmt.setString(2, CheckingAccountNumber);
					updateStmt.executeUpdate();
				}
			}
		}
		catch (SQLException e) {
			done = false;
			System.err.println("Database error during deposit");
		}
		catch (java.lang.Exception e) {
			done = false;
			System.err.println("Error during deposit");
		}
		finally {
			closeQuietly(reslt);
			closeQuietly(selectStmt);
			closeQuietly(updateStmt);
			closeQuietly(conn);
		}
		return done;
	}

	public boolean Withdraw(String C_ID) {
		boolean done = !CheckingAccountNumber.equals("") && !CustomerID.equals("");
		
		if (!isValidInput(C_ID) || !isValidAccountNumber(CheckingAccountNumber)) {
			return false;
		}
		if (Amount <= 0) {
			return false;
		}
		
		Connection Conn = null;
		PreparedStatement selectStmt = null;
		PreparedStatement updateStmt = null;
		ResultSet rslt = null;
		
		try {
			if (done) {
				DBConnection DBconn = new DBConnection();
				Conn = DBconn.openConn();
				
				String selectSQL = "SELECT Balance FROM CheckingAccount WHERE CheckingAccountNumber = ? AND CustomerID = ?";
				selectStmt = Conn.prepareStatement(selectSQL);
				selectStmt.setString(1, CheckingAccountNumber);
				selectStmt.setString(2, C_ID);
				rslt = selectStmt.executeQuery();
				
				if (rslt.next()) {
					Balance = rslt.getFloat(1);
					if (Balance >= Amount) {
						Balance = Balance - Amount;
						
						String updateSQL = "UPDATE CheckingAccount SET Balance = ? WHERE CheckingAccountNumber = ?";
						updateStmt = Conn.prepareStatement(updateSQL);
						updateStmt.setFloat(1, Balance);
						updateStmt.setString(2, CheckingAccountNumber);
						updateStmt.executeUpdate();
					}
				}
			}
		}
		catch (java.sql.SQLException e) {
			done = false;
			System.err.println("Database error during withdrawal");
		}
		catch (java.lang.Exception e) {
			done = false;
			System.err.println("Error during withdrawal");
		}
		finally {
			closeQuietly(rslt);
			closeQuietly(selectStmt);
			closeQuietly(updateStmt);
			closeQuietly(Conn);
		}
		return done;
	}
	
	private static boolean isValidInput(String input) {
		if (input == null || input.trim().isEmpty()) {
			return false;
		}
		if (input.length() > 50) {
			return false;
		}
		return true;
	}
	
	private static boolean isValidAccountNumber(String accountNumber) {
		if (accountNumber == null || accountNumber.trim().isEmpty()) {
			return false;
		}
		if (accountNumber.length() > 50) {
			return false;
		}
		return true;
	}
	
	private static void closeQuietly(AutoCloseable resource) {
		if (resource != null) {
			try {
				resource.close();
			} catch (Exception e) {
				System.err.println("Error closing resource");
			}
		}
	}
}
