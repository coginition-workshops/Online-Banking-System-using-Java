package com.mishra;

import java.util.*;
import java.sql.*;
import com.mishra.*;

public class EnquireTransaction {
	private String UName, StartDate, EndDate;
	private Vector C_Names, Rows;

	public Vector[] FetchTransaction(String Uname, String StartDate, String EndDate) {
		Vector C_Names = new Vector();
		Vector Rows = new Vector();
		
		if (!isValidInput(Uname) || !isValidDate(StartDate) || !isValidDate(EndDate)) {
			Vector[] TransInfo = new Vector[2];
			TransInfo[0] = C_Names;
			TransInfo[1] = Rows;
			return TransInfo;
		}
		
		boolean done = !StartDate.equals("") && !EndDate.equals("");
		Connection DBConn = null;
		PreparedStatement stmt = null;
		ResultSet rslt = null;
		
		try {
			if (done) {
				C_Names.addElement("Trans_Number");
				C_Names.addElement("Trans_Amount");
				C_Names.addElement("Trans_Time");
				C_Names.addElement("Trans_Date");
				C_Names.addElement("From_Acc");
				C_Names.addElement("To_Acc");
				C_Names.addElement("Trans_Type");

				DBConnection ToDB = new DBConnection();
				DBConn = ToDB.openConn();
				
				String SQL = "SELECT * FROM Transactions WHERE CustomerID = ? AND TransactionDate BETWEEN ? AND ?";
				stmt = DBConn.prepareStatement(SQL);
				stmt.setString(1, Uname);
				stmt.setString(2, StartDate);
				stmt.setString(3, EndDate);
				rslt = stmt.executeQuery();
				ResultSetMetaData rsmd = rslt.getMetaData();
				
				while (rslt.next()) {
					DBConnection DC = new DBConnection();
					Rows.addElement(DC.getNextRow(rslt, rsmd));
					int CN = rsmd.getColumnCount();
					for (int i = 0; i <= CN; i++) {
						C_Names.addElement(rsmd.getColumnName(CN));
					}
				}
			}
		}
		catch(java.sql.SQLException e) {
			done = false;
			System.err.println("Database error during transaction fetch");
		}
		catch (java.lang.Exception e) {
			done = false;
			System.err.println("Error during transaction fetch");
		}
		finally {
			closeQuietly(rslt);
			closeQuietly(stmt);
			closeQuietly(DBConn);
		}
		
		Vector[] TransInfo = new Vector[2];
		TransInfo[0] = C_Names;
		TransInfo[1] = Rows;
		return TransInfo;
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



