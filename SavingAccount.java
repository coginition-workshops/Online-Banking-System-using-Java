/******************************************************************************
*	Program Author: Kavita Mishra for CSCI 6810 Java and the Internet	  *
*	Date: September, 2018													      *
*	Security fixes applied: SQL Injection prevention, Input validation        *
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
		boolean done = false;
		
		if (!isValidAccountNumber(SavingAccountNumber) || !isValidInput(CustomerName) || !isValidInput(CustomerID)) {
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
			
			String checkSQL = "SELECT SavingAccountNumber FROM SavingAccount WHERE SavingAccountNumber = ?";
			checkStmt = DBConn.prepareStatement(checkSQL);
			checkStmt.setString(1, SavingAccountNumber);
			Rslt = checkStmt.executeQuery();
			done = !Rslt.next();
			
			if (done) {
				String insertSQL = "INSERT INTO SavingAccount(SavingAccountNumber, CustomerName, Balance, CustomerID) VALUES (?, ?, ?, ?)";
				insertStmt = DBConn.prepareStatement(insertSQL);
				insertStmt.setString(1, SavingAccountNumber);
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
			return SavingAccountNumber;
		}
		
		Connection DBConn = null;
		PreparedStatement stmt = null;
		ResultSet Rslt = null;
		
		try {
			DBConnection ToDB = new DBConnection();
			DBConn = ToDB.openConn();
			
			String SQL = "SELECT SavingAccountNumber FROM SavingAccount WHERE CustomerID = ?";
			stmt = DBConn.prepareStatement(SQL);
			stmt.setString(1, C_ID);
			Rslt = stmt.executeQuery();
			
			if (Rslt.next()) {
				SavingAccountNumber = Rslt.getString("SavingAccountNumber");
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
		return SavingAccountNumber;
	}

	public float getBalance() {
		if (!isValidAccountNumber(SavingAccountNumber)) {
			return Balance;
		}
		
		Connection DBConn = null;
		PreparedStatement stmt = null;
		ResultSet Rslt = null;
		
		try {
			DBConnection ToDB = new DBConnection();
			DBConn = ToDB.openConn();
			
			String SQL = "SELECT Balance FROM SavingAccount WHERE SavingAccountNumber = ?";
			stmt = DBConn.prepareStatement(SQL);
			stmt.setString(1, SavingAccountNumber);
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

	public float getBalance(String SaveAcctNumber) {
		if (!isValidAccountNumber(SaveAcctNumber)) {
			return Balance;
		}
		
		Connection DBConn = null;
		PreparedStatement stmt = null;
		ResultSet Rslt = null;
		
		try {
			DBConnection ToDB = new DBConnection();
			DBConn = ToDB.openConn();
			
			String SQL = "SELECT Balance FROM SavingAccount WHERE SavingAccountNumber = ?";
			stmt = DBConn.prepareStatement(SQL);
			stmt.setString(1, SaveAcctNumber);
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
		boolean done = !SavingAccountNumber.equals("") && !CustomerID.equals("");
		
		if (!isValidInput(C_ID) || !isValidAccountNumber(SavingAccountNumber)) {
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
				
				String selectSQL = "SELECT Balance FROM SavingAccount WHERE SavingAccountNumber = ? AND CustomerID = ?";
				selectStmt = conn.prepareStatement(selectSQL);
				selectStmt.setString(1, SavingAccountNumber);
				selectStmt.setString(2, C_ID);
				reslt = selectStmt.executeQuery();
				
				if (reslt.next()) {
					Balance = reslt.getFloat(1);
					Balance = Balance + Amount;
					
					String updateSQL = "UPDATE SavingAccount SET Balance = ? WHERE SavingAccountNumber = ?";
					updateStmt = conn.prepareStatement(updateSQL);
					updateStmt.setFloat(1, Balance);
					updateStmt.setString(2, SavingAccountNumber);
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
		boolean done = !SavingAccountNumber.equals("") && !CustomerID.equals("") && !(Balance == 0);
		
		if (!isValidInput(C_ID) || !isValidAccountNumber(SavingAccountNumber)) {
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
				
				String selectSQL = "SELECT Balance FROM SavingAccount WHERE SavingAccountNumber = ? AND CustomerID = ?";
				selectStmt = Conn.prepareStatement(selectSQL);
				selectStmt.setString(1, SavingAccountNumber);
				selectStmt.setString(2, C_ID);
				rslt = selectStmt.executeQuery();
				
				if (rslt.next()) {
					Balance = rslt.getFloat(1);
					if (Balance >= Amount) {
						Balance = Balance - Amount;
						
						String updateSQL = "UPDATE SavingAccount SET Balance = ? WHERE SavingAccountNumber = ?";
						updateStmt = Conn.prepareStatement(updateSQL);
						updateStmt.setFloat(1, Balance);
						updateStmt.setString(2, SavingAccountNumber);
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
