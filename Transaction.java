/******************************************************************************
*	Program Author: Kavita Mishra for CSCI 6810 Java and the Internet	  *
*	Date: September, 2018													      *
*******************************************************************************/
package com.mishra;

import java.lang.*;
import java.sql.*;
import java.util.Random;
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
		DatadogTracer.Span span = DatadogTracer.startSpan("banking.record_transaction", "record_transaction", "banking");
		span.setTag("transaction.type", TransactionType != null ? TransactionType : "unknown");
		span.setTag("customer.id", CustomerID);
		
		boolean done = true;
		try {
			if (done) {
				DBConnection ToDB = new DBConnection();
				Connection DBConn = ToDB.openConn();
				Statement Stmt = DBConn.createStatement();
				String SQL_Command;
				
				while (done) {
					Random rand = new Random();
					int n = rand.nextInt(9999) + 1000;
					TransactionNumber = Integer.toString(n);
					
					DatadogTracer.Span selectSpan = DatadogTracer.startDatabaseSpan("SELECT", "check_transaction_number_exists");
					SQL_Command = "SELECT TransactionNumber FROM Transactions WHERE TransactionNumber ='"+TransactionNumber+"'";
					ResultSet Rslt = Stmt.executeQuery(SQL_Command);
					done = Rslt.next();
					DatadogTracer.finishDatabaseSpan(true, done ? 1 : 0);
				}
				
				if (!done) {
					LocalTime nowTime = java.time.LocalTime.now();
					LocalDate nowDate = java.time.LocalDate.now();
					DateTimeFormatter formatterTime = DateTimeFormatter.ofPattern("HH:mm:ss");
					DateTimeFormatter formatterDate = DateTimeFormatter.ofPattern("yyyy-MM-dd");
					TransactionTime = nowTime.format(formatterTime);
					TransactionDate = nowDate.format(formatterDate);
					
					DatadogTracer.Span insertSpan = DatadogTracer.startDatabaseSpan("INSERT", "insert_transaction");
					SQL_Command = "INSERT INTO Transactions(TransactionNumber, TransactionType, TransactionAmount, TransactionTime, TransactionDate, FromAccount, ToAccount, CustomerID)"+
					              " VALUES ('"+TransactionNumber+"','"+TransactionType+"','"+Amount+"','"+TransactionTime+"', '"+TransactionDate+"', '"+FromAccount+"', '"+ToAccount+"', '"+CustomerID+"')";
					Stmt.executeUpdate(SQL_Command);
					DatadogTracer.finishDatabaseSpan(true, 1);
					
					DatadogMetrics.recordTransaction(TransactionType, Amount, true);
					DatadogMetrics.recordHighValueTransaction(TransactionType, Amount, ToAccount);
					span.setTag("transaction.number", TransactionNumber);
				}
				Stmt.close();
				ToDB.closeConn();
			}
		}
		catch(java.sql.SQLException e) {
			done = false;
			DatadogMetrics.recordTransaction(TransactionType != null ? TransactionType : "unknown", Amount, false);
			DatadogMetrics.recordSQLException("record_transaction", e.getSQLState());
			DatadogMetrics.recordError("SQLException", "record_transaction");
			DatadogTracer.setSpanError("SQLException", e.getMessage());
			System.err.println("SQLException during recordTransaction: " + e.getMessage());
		}
		catch (java.lang.Exception e) {
			done = false;
			DatadogMetrics.recordTransaction(TransactionType != null ? TransactionType : "unknown", Amount, false);
			DatadogMetrics.recordError("Exception", "record_transaction");
			DatadogTracer.setSpanError("Exception", e.getMessage());
			System.err.println("Exception during recordTransaction: " + e.getMessage());
		}
		
		DatadogTracer.finishSpan();
		return TransactionNumber;
	}

	public Vector searchTransaction(String UName) {
		long startTime = System.currentTimeMillis();
		DatadogTracer.Span span = DatadogTracer.startSpan("banking.search_transaction", "search_transaction", "banking");
		span.setTag("search.start_date", Startdate);
		span.setTag("search.end_date", Enddate);
		
		boolean done;
		int resultCount = 0;

		try {
			done = !Startdate.equals("") && !Enddate.equals("");
			
			if (!done) {
				DatadogTracer.setSpanError("validation_error", "Invalid date range");
				DatadogTracer.finishSpan();
				return TransStore;
			}
			
			DBConnection ToDB = new DBConnection();
			Connection DBConn = ToDB.openConn();
			Statement Stmt = DBConn.createStatement();
			
			DatadogTracer.Span selectSpan = DatadogTracer.startDatabaseSpan("SELECT", "search_transactions_by_date");
			String SQL_Command = "SELECT * FROM Transactions WHERE TransactionDate BETWEEN '"+Startdate+ "' AND '"+Enddate+ "'";
			ResultSet Rslt = Stmt.executeQuery(SQL_Command);
			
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
				resultCount++;
			}
			DatadogTracer.finishDatabaseSpan(true, resultCount);
			
			long durationMs = System.currentTimeMillis() - startTime;
			DatadogMetrics.recordTransactionSearch(UName, resultCount, durationMs);
			span.setTag("search.result_count", String.valueOf(resultCount));
		}
		catch(SQLException e) {
			DatadogMetrics.recordSQLException("search_transaction", e.getSQLState());
			DatadogMetrics.recordError("SQLException", "search_transaction");
			DatadogTracer.setSpanError("SQLException", e.getMessage());
			System.err.println("SQLException during searchTransaction: " + e.getMessage());
		}
		catch (Exception e) {
			DatadogMetrics.recordError("Exception", "search_transaction");
			DatadogTracer.setSpanError("Exception", e.getMessage());
			System.err.println("Exception during searchTransaction: " + e.getMessage());
		}
		
		DatadogTracer.finishSpan();
		return TransStore;
	}
}
