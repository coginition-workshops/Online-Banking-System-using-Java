package com.mishra;

import java.util.*;
import java.sql.*;
import com.mishra.*;

/**
 * Handles querying and fetching transaction records from the database.
 * <p>
 * This class provides functionality to retrieve transaction history for a specific
 * customer within a given date range. It returns both column metadata and row data
 * suitable for display in JSP pages. Uses {@link DBConnection} for database access
 * and its {@link DBConnection#getNextRow(java.sql.ResultSet, java.sql.ResultSetMetaData)}
 * helper method for row extraction.
 * </p>
 *
 * @see Transaction
 * @see DBConnection
 */
public class EnquireTransaction {

	/** The username (customer ID) for filtering transactions. */
	private String UName;

	/** The start date for the transaction search range. */
	private String StartDate;

	/** The end date for the transaction search range. */
	private String EndDate;

	/** Vector to store column name metadata. */
	private Vector C_Names;

	/** Vector to store transaction row data. */
	private Vector Rows;

	/**
	 * Fetches transactions for a customer within a specified date range.
	 * <p>
	 * Queries the {@code Transactions} table filtering by {@code CustomerID}
	 * and date range using SQL BETWEEN. Returns an array of two Vectors:
	 * index 0 contains column names, index 1 contains row data.
	 * </p>
	 *
	 * @param Uname     the customer ID (username) whose transactions to retrieve
	 * @param StartDate the start date of the search range
	 * @param EndDate   the end date of the search range
	 * @return a {@code Vector[]} array where index 0 holds column names and
	 *         index 1 holds row data (each row as a Vector); may contain
	 *         {@code null} elements if an error occurs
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



