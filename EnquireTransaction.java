package com.mishra;

import java.util.*;
import java.sql.*;
import com.mishra.*;

/**
 * Handles transaction inquiry operations for the online banking system.
 * <p>
 * This class provides functionality to fetch transaction history for a specific
 * customer within a given date range. It queries the Transactions table and returns
 * both column metadata and row data for display in the UI.
 * </p>
 *
 * <h3>Data Flow</h3>
 * <ol>
 *   <li>User enters a date range on the InquireTransactions.jsp page</li>
 *   <li>This class queries the Transactions table filtered by CustomerID and date range</li>
 *   <li>Results are returned as a two-element Vector array: [column names, row data]</li>
 * </ol>
 *
 * @see Transaction
 * @see DBConnection
 */
public class EnquireTransaction {
	/** The username (customer ID) for the transaction inquiry. */
	private String UName, StartDate, EndDate;

	/** Vectors to hold column names and row data from the query results. */
	private Vector C_Names, Rows;

	/**
	 * Fetches transaction records for a customer within a specified date range.
	 * <p>
	 * Queries the Transactions table for all records matching the given customer ID
	 * (Username) where the transaction date falls between {@code StartDate} and
	 * {@code EndDate}. Results are returned as an array of two Vectors:
	 * </p>
	 * <ul>
	 *   <li><b>Index 0 (C_Names):</b> Column header names for display</li>
	 *   <li><b>Index 1 (Rows):</b> Row data, where each element is a Vector of column values</li>
	 * </ul>
	 *
	 * @param Uname     the customer ID (Username) to filter transactions by
	 * @param StartDate the start date of the search range (inclusive)
	 * @param EndDate   the end date of the search range (inclusive)
	 * @return a two-element Vector array containing column names and row data;
	 *         arrays may contain {@code null} elements if an error occurs
	 */
	public Vector[] FetchTransaction(String Uname,String StartDate,String EndDate) {
		boolean done = !StartDate.equals("") && !EndDate.equals("");
		try {
			Vector C_Names = new Vector();
			Vector Rows = new Vector();
			if (done)
			{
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
			  String SQL_Command = " SELECT * FROM Transactions WHERE CustomerID = '"+UName+"' AND TransactionDate BETWEEN '"+StartDate+"' AND '"+EndDate+"'";
	          ResultSet rslt = stmt.executeQuery(SQL_Command);
	          ResultSetMetaData rsmd = rslt.getMetaData();
	          while(rslt.next())
	          {
				  DBConnection DC = new DBConnection();
				  Rows.addElement(DC.getNextRow(rslt,rsmd));
				  int CN = rsmd.getColumnCount();
				  for (int i = 0; i<=CN; i++)
				  {
					  C_Names.addElement(rsmd.getColumnName(CN));
				  }
		  	  }
		  	  stmt.close();
		   	  ToDB.closeConn();
			}
		}

	 	 	catch(java.sql.SQLException e)
		 	{done = false;
		 	 System.out.println("SQLException: " + e);
		 	 while (e != null)
		 	 {System.out.println("SQLState: " + e.getSQLState());
		 		System.out.println("Message: " + e.getMessage());
		 		System.out.println("Vendor: " + e.getErrorCode());
		 		e = e.getNextException();
		 		System.out.println("");
		 	 }
		   	}
		 	catch (java.lang.Exception e)
		 	{done = false;
		 	 System.out.println("Exception: " + e);
		 	 e.printStackTrace ();
			}
		Vector[] TransInfo = new Vector[2];
		TransInfo[0] = C_Names;
		TransInfo[1] = Rows;
		return TransInfo;
}
}



