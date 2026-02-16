/******************************************************************************
*	Program Author: Dr. Yongming Tang for CSCI 6810 Java and the Internet	  *
*	Date: October, 2013													      *
*******************************************************************************/
package com.mishra;

import java.lang.*; //including Java packages used by this program
import java.sql.*;
import com.mishra.*;

public class CheckingAccount
{   //Instance Variables
	private String CheckingAccountNumber, CustomerName, CustomerID;
	private float Balance = -1, Amount = -1;

		public CheckingAccount(String CA_Num, String Cust_Name, String Cust_ID, String Amt) { //Constructor One with three parameters
		CheckingAccountNumber = CA_Num;
		CustomerName = Cust_Name;
		CustomerID = Cust_ID;
		//Balance = Float.parseFloat(Bal);
		Amount = Float.parseFloat(Amt);
	}



	public CheckingAccount(String CA_Num) { //Constructor Two with one parameter
		CheckingAccountNumber = CA_Num;
	}
	public CheckingAccount() { //Constructor with no parameters for fetching the account no.
		}


    public boolean openAcct() {
	     boolean done = false;
				try {
				    if (!done) {
				        DBConnection ToDB = new DBConnection();
				        Connection DBConn = ToDB.openConn();
				        PreparedStatement checkStmt = DBConn.prepareStatement("SELECT CheckingAccountNumber FROM CheckingAccount WHERE CheckingAccountNumber = ?");
				        checkStmt.setString(1, CheckingAccountNumber);
				        ResultSet Rslt = checkStmt.executeQuery();
				        done = !Rslt.next();
				        if (done) {
						    PreparedStatement insertStmt = DBConn.prepareStatement("INSERT INTO CheckingAccount(CheckingAccountNumber, CustomerName, Balance, CustomerID) VALUES (?, ?, ?, ?)");
						    insertStmt.setString(1, CheckingAccountNumber);
						    insertStmt.setString(2, CustomerName);
						    insertStmt.setFloat(3, Amount);
						    insertStmt.setString(4, CustomerID);
						    insertStmt.executeUpdate();
						    insertStmt.close();
					    }
					    checkStmt.close();
					    ToDB.closeConn();
					}
				}
			    catch(java.sql.SQLException e)
			    {         done = false;
						 System.out.println("SQLException: " + e);
						 while (e != null)
						 {   System.out.println("SQLState: " + e.getSQLState());
							 System.out.println("Message: " + e.getMessage());
							 System.out.println("Vendor: " + e.getErrorCode());
							 e = e.getNextException();
							 System.out.println("");
						 }
			    }
			    catch (java.lang.Exception e)
			    {         done = false;
						 System.out.println("Exception: " + e);
						 e.printStackTrace ();
			    }
	    return done;
	}
	public String getAccno(String C_ID) {  //Method to return a CheckingAccount No.
			try {
			        DBConnection ToDB = new DBConnection();
			        Connection DBConn = ToDB.openConn();
			        PreparedStatement pstmt = DBConn.prepareStatement("SELECT CheckingAccountNumber FROM CheckingAccount WHERE CustomerID = ?");
			        pstmt.setString(1, C_ID);
			        ResultSet Rslt = pstmt.executeQuery();

			        while (Rslt.next()) {
					CheckingAccountNumber = Rslt.getString("CheckingAccountNumber");

				    }
				    pstmt.close();
				    ToDB.closeConn();
			}
		    catch(java.sql.SQLException e)
		    {
					 System.out.println("SQLException: " + e);
					 while (e != null)
					 {   System.out.println("SQLState: " + e.getSQLState());
						 System.out.println("Message: " + e.getMessage());
						 System.out.println("Vendor: " + e.getErrorCode());
						 e = e.getNextException();
						 System.out.println("");
					 }
		    }
		    return CheckingAccountNumber;
	}
    public float getBalance() {  //Method to return a CheckingAccount balance
		try {
		        DBConnection ToDB = new DBConnection();
		        Connection DBConn = ToDB.openConn();
		        PreparedStatement pstmt = DBConn.prepareStatement("SELECT Balance FROM CheckingAccount WHERE CheckingAccountNumber = ?");
		        pstmt.setString(1, CheckingAccountNumber);
		        ResultSet Rslt = pstmt.executeQuery();

		        while (Rslt.next()) {
					Balance = Rslt.getFloat(1);
			    }
			    pstmt.close();
			    ToDB.closeConn();
		}
	    catch(java.sql.SQLException e)
	    {
				 System.out.println("SQLException: " + e);
				 while (e != null)
				 {   System.out.println("SQLState: " + e.getSQLState());
					 System.out.println("Message: " + e.getMessage());
					 System.out.println("Vendor: " + e.getErrorCode());
					 e = e.getNextException();
					 System.out.println("");
				 }
	    }
	    catch (java.lang.Exception e)
	    {
				 System.out.println("Exception: " + e);
				 e.printStackTrace ();
	    }
	    return Balance;
	}

    public float getBalance(String ChkAcctNumber) {  //Method to return a CheckingAccount balance
		try {
		        DBConnection ToDB = new DBConnection();
		        Connection DBConn = ToDB.openConn();
		        PreparedStatement pstmt = DBConn.prepareStatement("SELECT Balance FROM CheckingAccount WHERE CheckingAccountNumber = ?");
		        pstmt.setString(1, ChkAcctNumber);
		        ResultSet Rslt = pstmt.executeQuery();

		        while (Rslt.next()) {
					Balance = Rslt.getFloat(1);
			    }
			    pstmt.close();
			    ToDB.closeConn();
		}
	    catch(java.sql.SQLException e)
	    {
				 System.out.println("SQLException: " + e);
				 while (e != null)
				 {   System.out.println("SQLState: " + e.getSQLState());
					 System.out.println("Message: " + e.getMessage());
					 System.out.println("Vendor: " + e.getErrorCode());
					 e = e.getNextException();
					 System.out.println("");
				 }
	    }
	    catch (java.lang.Exception e)
	    {
				 System.out.println("Exception: " + e);
				 e.printStackTrace ();
	    }
	    return Balance;
	}

	public boolean deposit(String C_ID){

			boolean done= !CheckingAccountNumber.equals("") && !CustomerID.equals("");
			Connection conn = null;
			DBConnection DBconn = null;

			try{
				if(done){
					DBconn = new DBConnection();
					conn = DBconn.openConn();
					conn.setAutoCommit(false);
					conn.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
					PreparedStatement selectStmt = conn.prepareStatement("SELECT Balance FROM CheckingAccount WHERE CheckingAccountNumber = ? AND CustomerID = ?");
					selectStmt.setString(1, CheckingAccountNumber);
					selectStmt.setString(2, C_ID);
					ResultSet reslt = selectStmt.executeQuery();

					while (reslt.next()) {
						 Balance = reslt.getFloat(1);
						}
					Balance = Balance + Amount;
					PreparedStatement updateStmt = conn.prepareStatement("UPDATE CheckingAccount SET Balance = ? WHERE CheckingAccountNumber = ?");
					updateStmt.setFloat(1, Balance);
					updateStmt.setString(2, CheckingAccountNumber);
					updateStmt.executeUpdate();
					updateStmt.close();
					selectStmt.close();
					conn.commit();
					DBconn.closeConn();
					}
				}

			catch (SQLException e){
				System.out.println("SQLException" + e);
				done= false;
				if (conn != null) {
				    try { conn.rollback(); } catch (SQLException re) { re.printStackTrace(); }
				}
				System.out.println("SQLExceptionState" + e.getSQLState());
				System.out.println("message" + e.getMessage());
				System.out.println("vendor" + e.getErrorCode());
				e.getNextException();
				System.out.println("");
			}

			catch (java.lang.Exception e){
				done = false;
				if (conn != null) {
				    try { conn.rollback(); } catch (SQLException re) { re.printStackTrace(); }
				}
				System.out.println("Exception" + e);
				e.printStackTrace();
			}

			finally {
			    if (conn != null) {
			        try { conn.setAutoCommit(true); } catch (SQLException e) { e.printStackTrace(); }
			    }
			}

			return done;
	}
	public boolean Withdraw(String C_ID){

			boolean done = !CheckingAccountNumber.equals("") && !CustomerID.equals("");
			Connection Conn = null;
			DBConnection DBconn = null;

			try{
				if(done){
					DBconn = new DBConnection();
					Conn = DBconn.openConn();
					Conn.setAutoCommit(false);
					Conn.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
					PreparedStatement selectStmt = Conn.prepareStatement("SELECT Balance FROM CheckingAccount WHERE CheckingAccountNumber = ? AND CustomerID = ?");
					selectStmt.setString(1, CheckingAccountNumber);
					selectStmt.setString(2, C_ID);
					ResultSet rslt = selectStmt.executeQuery();
					while (rslt.next()) {
						 Balance = rslt.getFloat(1);
					}
					if (Balance>=Amount) {
						Balance = Balance - Amount;
						PreparedStatement updateStmt = Conn.prepareStatement("UPDATE CheckingAccount SET Balance = ? WHERE CheckingAccountNumber = ?");
						updateStmt.setFloat(1, Balance);
						updateStmt.setString(2, CheckingAccountNumber);
						updateStmt.executeUpdate();
						updateStmt.close();
					}
					selectStmt.close();
					Conn.commit();
					DBconn.closeConn();
				}
			}
			catch (java.sql.SQLException e){

				System.out.println("SQLException" + e);
				done = false;
				if (Conn != null) {
				    try { Conn.rollback(); } catch (SQLException re) { re.printStackTrace(); }
				}
				while (e != null){
					System.out.println("SqlExceptionState" + e.getSQLState());
					System.out.println("Message"+ e.getMessage());
					System.out.println("Vendor"+ e.getErrorCode());

					e = e.getNextException();
					System.out.println("");

				}
			}
			catch (java.lang.Exception e){
				done = false;
				if (Conn != null) {
				    try { Conn.rollback(); } catch (SQLException re) { re.printStackTrace(); }
				}
				System.out.println("Exception" + e);

				e.printStackTrace();

			}
			finally {
			    if (Conn != null) {
			        try { Conn.setAutoCommit(true); } catch (SQLException e) { e.printStackTrace(); }
			    }
			}
	       return done;
	   }
}
