package com.mishra;

import java.util.*;
import java.sql.*;
import com.mishra.*;

public class EnquireTransaction {
	private String UName, StartDate, EndDate;
	private Vector C_Names, Rows;

	public Vector[] FetchTransaction(String Uname, String StartDate, String EndDate) {
		DatadogTracer.Span span = DatadogTracer.startSpan("banking.fetch_transaction", "fetch_transaction", "banking");
		span.setTag("search.start_date", StartDate);
		span.setTag("search.end_date", EndDate);
		span.setTag("user.id", Uname);
		
		long startTime = System.currentTimeMillis();
		boolean done = !StartDate.equals("") && !EndDate.equals("");
		int rowCount = 0;
		
		Vector C_Names = new Vector();
		Vector Rows = new Vector();
		
		if (!done) {
			DatadogTracer.setSpanError("validation_error", "Invalid date range provided");
			DatadogTracer.finishSpan();
			Vector[] TransInfo = new Vector[2];
			TransInfo[0] = C_Names;
			TransInfo[1] = Rows;
			return TransInfo;
		}
		
		try {
			C_Names.addElement("Trans_Number");
			C_Names.addElement("Trans_Amount");
			C_Names.addElement("Trans_Time");
			C_Names.addElement("Trans_Date");
			C_Names.addElement("From_Acc");
			C_Names.addElement("To_Acc");
			C_Names.addElement("Trans_Type");

			DBConnection ToDB = new DBConnection();
			Connection DBConn = ToDB.openConn();
			Statement stmt = DBConn.createStatement();
			
			DatadogTracer.Span dbSpan = DatadogTracer.startDatabaseSpan("SELECT", "fetch_transactions_by_customer_date");
			String SQL_Command = " SELECT * FROM Transactions WHERE CustomerID = '"+Uname+"' AND TransactionDate BETWEEN '"+StartDate+"' AND '"+EndDate+"'";
			ResultSet rslt = stmt.executeQuery(SQL_Command);
			ResultSetMetaData rsmd = rslt.getMetaData();
			
			while (rslt.next()) {
				DBConnection DC = new DBConnection();
				Rows.addElement(DC.getNextRow(rslt, rsmd));
				int CN = rsmd.getColumnCount();
				for (int i = 0; i <= CN; i++) {
					C_Names.addElement(rsmd.getColumnName(CN));
				}
				rowCount++;
			}
			DatadogTracer.finishDatabaseSpan(true, rowCount);
			
			stmt.close();
			ToDB.closeConn();
			
			long durationMs = System.currentTimeMillis() - startTime;
			DatadogMetrics.recordTransactionSearch(Uname, rowCount, durationMs);
			span.setTag("search.result_count", String.valueOf(rowCount));
		}
		catch (java.sql.SQLException e) {
			done = false;
			DatadogMetrics.recordSQLException("fetch_transaction", e.getSQLState());
			DatadogMetrics.recordError("SQLException", "fetch_transaction");
			DatadogTracer.setSpanError("SQLException", e.getMessage());
			System.err.println("SQLException during FetchTransaction: " + e.getMessage());
		}
		catch (java.lang.Exception e) {
			done = false;
			DatadogMetrics.recordError("Exception", "fetch_transaction");
			DatadogTracer.setSpanError("Exception", e.getMessage());
			System.err.println("Exception during FetchTransaction: " + e.getMessage());
		}
		
		DatadogTracer.finishSpan();
		
		Vector[] TransInfo = new Vector[2];
		TransInfo[0] = C_Names;
		TransInfo[1] = Rows;
		return TransInfo;
	}
}



