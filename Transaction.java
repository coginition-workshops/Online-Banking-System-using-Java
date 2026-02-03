/******************************************************************************
*	Program Author: Kavita Mishra for CSCI 6810 Java and the Internet	  *
*	Date: September, 2018													      *
*******************************************************************************/
package com.mishra;

import java.sql.*;
import java.util.Random;
import java.time.format.DateTimeFormatter;
import java.time.LocalTime;
import java.time.LocalDate;
import java.util.*;

public class Transaction
{
	private String TransactionNumber, TransactionType, TransactionTime, TransactionDate, FromAccount, ToAccount, CustomerID;
	private float Amount = -1;
	private String Startdate, Enddate;
	private Vector TransStore = new Vector();
	private String lastError;
	private static final int MAX_TRANSACTION_NUMBER_ATTEMPTS = 10;
	private static final Random RANDOM = new Random();

	public Transaction(String AccountType, String Cust_ID, String Amt) {
		ToAccount = AccountType != null ? AccountType : "";
		CustomerID = Cust_ID != null ? Cust_ID : "";
		FromAccount = "";
		TransactionType = "Deposit";
		lastError = "";
		try {
			Amount = Float.parseFloat(Amt);
		} catch (NumberFormatException e) {
			Amount = 0;
			lastError = "Invalid amount format";
		}
	}

	public Transaction(String ToAcc, String FromAcc, String Cust_ID, String Amt, String Trans_type) {
		ToAccount = ToAcc != null ? ToAcc : "";
		FromAccount = FromAcc != null ? FromAcc : "";
		CustomerID = Cust_ID != null ? Cust_ID : "";
		TransactionType = Trans_type != null ? Trans_type : "";
		lastError = "";
		try {
			Amount = Float.parseFloat(Amt);
		} catch (NumberFormatException e) {
			Amount = 0;
			lastError = "Invalid amount format";
		}
	}

	public Transaction(String SD, String ED) {
		Startdate = SD != null ? SD : "";
		Enddate = ED != null ? ED : "";
		lastError = "";
	}

	public String getLastError() {
		return lastError;
	}

	public String recordTransaction() {
		if (CustomerID == null || CustomerID.equals("")) {
			lastError = "Customer ID is required";
			return null;
		}

		DBConnection ToDB = null;
		PreparedStatement checkStmt = null;
		PreparedStatement insertStmt = null;
		ResultSet Rslt = null;

		try {
			ToDB = new DBConnection();
			Connection DBConn = ToDB.openConn();
			if (DBConn == null) {
				lastError = "Unable to connect to database. Please try again later.";
				return null;
			}

			checkStmt = DBConn.prepareStatement("SELECT TransactionNumber FROM Transactions WHERE TransactionNumber = ?");
			
			int attempts = 0;
			boolean transactionNumberExists = true;
			while (transactionNumberExists && attempts < MAX_TRANSACTION_NUMBER_ATTEMPTS) {
				int n = RANDOM.nextInt(9999) + 1000;
				TransactionNumber = Integer.toString(n);
				checkStmt.setString(1, TransactionNumber);
				Rslt = checkStmt.executeQuery();
				transactionNumberExists = Rslt.next();
				DBConnection.closeQuietly(Rslt);
				Rslt = null;
				attempts++;
			}

			if (transactionNumberExists) {
				lastError = "Unable to generate unique transaction number after " + MAX_TRANSACTION_NUMBER_ATTEMPTS + " attempts";
				return null;
			}

			LocalTime nowTime = LocalTime.now();
			LocalDate nowDate = LocalDate.now();
			DateTimeFormatter formatterTime = DateTimeFormatter.ofPattern("HH:mm:ss");
			DateTimeFormatter formatterDate = DateTimeFormatter.ofPattern("yyyy-MM-dd");
			TransactionTime = nowTime.format(formatterTime);
			TransactionDate = nowDate.format(formatterDate);

			insertStmt = DBConn.prepareStatement("INSERT INTO Transactions(TransactionNumber, TransactionType, TransactionAmount, TransactionTime, TransactionDate, FromAccount, ToAccount, CustomerID) VALUES (?, ?, ?, ?, ?, ?, ?, ?)");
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
		catch(SQLException e) {
			lastError = "Database error while recording transaction: " + e.getMessage();
			logSQLException(e);
			TransactionNumber = null;
		}
		catch (Exception e) {
			lastError = "Unexpected error while recording transaction: " + e.getMessage();
			System.err.println("Exception: " + e);
			e.printStackTrace();
			TransactionNumber = null;
		}
		finally {
			DBConnection.closeQuietly(Rslt);
			DBConnection.closeQuietly(checkStmt);
			DBConnection.closeQuietly(insertStmt);
			if (ToDB != null) {
				ToDB.closeConn();
			}
		}
		return TransactionNumber;
	}

	public Vector searchTransaction(String UName) {
		if (Startdate == null || Startdate.equals("") || Enddate == null || Enddate.equals("")) {
			lastError = "Start date and end date are required";
			return TransStore;
		}

		DBConnection ToDB = null;
		PreparedStatement pstmt = null;
		ResultSet Rslt = null;

		try {
			ToDB = new DBConnection();
			Connection DBConn = ToDB.openConn();
			if (DBConn == null) {
				lastError = "Unable to connect to database. Please try again later.";
				return TransStore;
			}

			pstmt = DBConn.prepareStatement("SELECT * FROM Transactions WHERE TransactionDate BETWEEN ? AND ?");
			pstmt.setString(1, Startdate);
			pstmt.setString(2, Enddate);
			Rslt = pstmt.executeQuery();
			
			while (Rslt.next()) {
				Vector Column_Names = new Vector();
				String TransNumber = Rslt.getString("TransactionNumber");
				String TransAmount = Rslt.getString("TransactionAmount");
				String TransType = Rslt.getString("TransactionType");
				String TransTime = Rslt.getString("TransactionTime");
				String TransDate = Rslt.getString("TransactionDate");
				String FromAcc = Rslt.getString("FromAccount");
				String ToAcc = Rslt.getString("ToAccount");
				
				Column_Names.add(0, TransNumber != null ? TransNumber : "");
				Column_Names.add(1, TransAmount != null ? TransAmount : "0");
				Column_Names.add(2, TransType != null ? TransType : "");
				Column_Names.add(3, TransTime != null ? TransTime : "");
				Column_Names.add(4, TransDate != null ? TransDate : "");
				Column_Names.add(5, FromAcc != null ? FromAcc : "");
				Column_Names.add(6, ToAcc != null ? ToAcc : "");
				TransStore.add(Column_Names);
			}
		}
		catch(SQLException e) {
			lastError = "Database error while searching transactions: " + e.getMessage();
			logSQLException(e);
		}
		catch (Exception e) {
			lastError = "Unexpected error while searching transactions: " + e.getMessage();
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
		return TransStore;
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
