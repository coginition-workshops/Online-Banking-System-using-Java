package com.mishra;

import java.util.*;
import java.sql.*;

public class EnquireTransaction {
	private String lastError;

	public EnquireTransaction() {
		lastError = "";
	}

	public String getLastError() {
		return lastError;
	}

	public Vector[] FetchTransaction(String Uname, String StartDate, String EndDate) {
		Vector C_Names = new Vector();
		Vector Rows = new Vector();
		Vector[] TransInfo = new Vector[2];
		TransInfo[0] = C_Names;
		TransInfo[1] = Rows;

		if (StartDate == null || StartDate.equals("") || EndDate == null || EndDate.equals("")) {
			lastError = "Start date and end date are required";
			return TransInfo;
		}

		if (Uname == null || Uname.equals("")) {
			lastError = "Username is required";
			return TransInfo;
		}

		DBConnection ToDB = null;
		PreparedStatement pstmt = null;
		ResultSet rslt = null;

		try {
			C_Names.addElement("Trans_Number");
			C_Names.addElement("Trans_Amount");
			C_Names.addElement("Trans_Time");
			C_Names.addElement("Trans_Date");
			C_Names.addElement("From_Acc");
			C_Names.addElement("To_Acc");
			C_Names.addElement("Trans_Type");

			ToDB = new DBConnection();
			Connection DBConn = ToDB.openConn();
			if (DBConn == null) {
				lastError = "Unable to connect to database. Please try again later.";
				return TransInfo;
			}

			pstmt = DBConn.prepareStatement("SELECT * FROM Transactions WHERE CustomerID = ? AND TransactionDate BETWEEN ? AND ?");
			pstmt.setString(1, Uname);
			pstmt.setString(2, StartDate);
			pstmt.setString(3, EndDate);
			rslt = pstmt.executeQuery();
			ResultSetMetaData rsmd = rslt.getMetaData();
			
			while (rslt.next()) {
				Rows.addElement(ToDB.getNextRow(rslt, rsmd));
			}
		}
		catch(SQLException e) {
			lastError = "Database error while fetching transactions: " + e.getMessage();
			logSQLException(e);
		}
		catch (Exception e) {
			lastError = "Unexpected error while fetching transactions: " + e.getMessage();
			System.err.println("Exception: " + e);
			e.printStackTrace();
		}
		finally {
			DBConnection.closeQuietly(rslt);
			DBConnection.closeQuietly(pstmt);
			if (ToDB != null) {
				ToDB.closeConn();
			}
		}

		TransInfo[0] = C_Names;
		TransInfo[1] = Rows;
		return TransInfo;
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



