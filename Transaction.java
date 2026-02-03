/******************************************************************************
*	Program Author: Kavita Mishra for CSCI 6810 Java and the Internet	  *
*	Date: September, 2018													      *
*	Security fixes applied: SQL Injection prevention, Input validation        *
*******************************************************************************/
package com.mishra;

import java.lang.*;
import java.sql.*;
import java.security.SecureRandom;
import java.time.format.DateTimeFormatter;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.LocalDate;
import java.util.*;
import com.mishra.*;

public class Transaction
{
	private String TransactionNumber, TransactionType, TransactionTime, TransactionDate, FromAccount, ToAccount, CustomerID;
	private float Amount = -1;
	private String Startdate, Enddate;
	private Vector TransStore = new Vector();

	public Transaction(String AccountType, String Cust_ID, String Amt) {
		ToAccount = AccountType;
		CustomerID = Cust_ID;
		Amount = Float.parseFloat(Amt);
	}

	public Transaction(String ToAcc, String FromAcc, String Cust_ID, String Amt, String Trans_type) {
		ToAccount = ToAcc;
		FromAccount = FromAcc;
		CustomerID = Cust_ID;
		TransactionType = Trans_type;
		Amount = Float.parseFloat(Amt);
	}

	public Transaction(String SD, String ED) {
		Startdate = SD;
		Enddate = ED;
	}

	public String recordTransaction() {
		boolean done = true;
		
		if (!isValidInput(CustomerID) || !isValidInput(TransactionType)) {
			return null;
		}
		if (Amount < 0) {
			return null;
		}
		
		Connection DBConn = null;
		PreparedStatement checkStmt = null;
		PreparedStatement insertStmt = null;
		ResultSet Rslt = null;
		
		try {
			if (done) {
				DBConnection ToDB = new DBConnection();
				DBConn = ToDB.openConn();
				
				String checkSQL = "SELECT TransactionNumber FROM Transactions WHERE TransactionNumber = ?";
				checkStmt = DBConn.prepareStatement(checkSQL);
				
				SecureRandom rand = new SecureRandom();
				while (done) {
					int n = rand.nextInt(9999) + 1000;
					TransactionNumber = Integer.toString(n);
					checkStmt.setString(1, TransactionNumber);
					Rslt = checkStmt.executeQuery();
					done = Rslt.next();
				}
				
				if (!done) {
					LocalTime nowTime = java.time.LocalTime.now();
					LocalDate nowDate = java.time.LocalDate.now();
					DateTimeFormatter formatterTime = DateTimeFormatter.ofPattern("HH:mm:ss");
					DateTimeFormatter formatterDate = DateTimeFormatter.ofPattern("yyyy-MM-dd");
					TransactionTime = nowTime.format(formatterTime);
					TransactionDate = nowDate.format(formatterDate);
					
					String insertSQL = "INSERT INTO Transactions(TransactionNumber, TransactionType, TransactionAmount, TransactionTime, TransactionDate, FromAccount, ToAccount, CustomerID) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
					insertStmt = DBConn.prepareStatement(insertSQL);
					insertStmt.setString(1, TransactionNumber);
					insertStmt.setString(2, TransactionType);
					insertStmt.setFloat(3, Amount);
					insertStmt.setString(4, TransactionTime);
					insertStmt.setString(5, TransactionDate);
					insertStmt.setString(6, FromAccount);
					insertStmt.setString(7, ToAccount);
					insertStmt.setString(8, CustomerID);
					insertStmt.executeUpdate();
				}
			}
		}
		catch(java.sql.SQLException e) {
			done = false;
			System.err.println("Database error during transaction recording");
		}
		catch (java.lang.Exception e) {
			done = false;
			System.err.println("Error during transaction recording");
		}
		finally {
			closeQuietly(Rslt);
			closeQuietly(checkStmt);
			closeQuietly(insertStmt);
			closeQuietly(DBConn);
		}
		return TransactionNumber;
	}

	public Vector searchTransaction(String UName) {
		if (!isValidInput(UName) || !isValidDate(Startdate) || !isValidDate(Enddate)) {
			return TransStore;
		}
		
		Connection DBConn = null;
		PreparedStatement stmt = null;
		ResultSet Rslt = null;
		
		try {
			boolean done = !Startdate.equals("") && !Enddate.equals("");
			if (done) {
				DBConnection ToDB = new DBConnection();
				DBConn = ToDB.openConn();
				
				String SQL = "SELECT * FROM Transactions WHERE CustomerID = ? AND TransactionDate BETWEEN ? AND ?";
				stmt = DBConn.prepareStatement(SQL);
				stmt.setString(1, UName);
				stmt.setString(2, Startdate);
				stmt.setString(3, Enddate);
				Rslt = stmt.executeQuery();
				
				while (Rslt.next()) {
					Vector Column_Names = new Vector();
					String TransNumber = Rslt.getString("TransactionNumber");
					String TransAmount = Rslt.getString("TransactionAmount");
					String TransType = Rslt.getString("TransactionType");
					String TransTime = Rslt.getString("TransactionTime");
					String TransDate = Rslt.getString("TransactionDate");
					String FromAcc = Rslt.getString("FromAccount");
					String ToAcc = Rslt.getString("ToAccount");
					Column_Names.add(0, TransNumber);
					Column_Names.add(1, TransAmount);
					Column_Names.add(2, TransType);
					Column_Names.add(3, TransTime);
					Column_Names.add(4, TransDate);
					Column_Names.add(5, FromAcc);
					Column_Names.add(6, ToAcc);
					TransStore.add(Column_Names);
				}
			}
		}
		catch(SQLException e) {
			System.err.println("Database error during transaction search");
		}
		catch (Exception e) {
			System.err.println("Error during transaction search");
		}
		finally {
			closeQuietly(Rslt);
			closeQuietly(stmt);
			closeQuietly(DBConn);
		}
		return TransStore;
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
	
	private static boolean isValidDate(String date) {
		if (date == null || date.trim().isEmpty()) {
			return false;
		}
		if (!date.matches("\\d{4}-\\d{2}-\\d{2}")) {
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
