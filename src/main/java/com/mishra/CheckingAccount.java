/******************************************************************************
*	Program Author: Dr. Yongming Tang for CSCI 6810 Java and the Internet	  *
*	Date: October, 2013													      *
*******************************************************************************/
package com.mishra;

import java.sql.*;

public class CheckingAccount
{
	private String CheckingAccountNumber, CustomerName, CustomerID;
	private float Balance = -1, Amount = -1;

	public CheckingAccount(String CA_Num, String Cust_Name, String Cust_ID, String Amt) {
		CheckingAccountNumber = CA_Num;
		CustomerName = Cust_Name;
		CustomerID = Cust_ID;
		Amount = Float.parseFloat(Amt);
	}

	public CheckingAccount(String CA_Num) {
		CheckingAccountNumber = CA_Num;
	}

	public CheckingAccount() {
	}

    public boolean openAcct() {
	     boolean done = false;
				try {
				    if (!done) {
				        try (DBConnection ToDB = new DBConnection()) {
				            Connection DBConn = ToDB.openConn();
				            String checkSQL = "SELECT CheckingAccountNumber FROM CheckingAccount WHERE CheckingAccountNumber = ?";
				            try (PreparedStatement checkStmt = DBConn.prepareStatement(checkSQL)) {
				                checkStmt.setString(1, CheckingAccountNumber);
				                try (ResultSet Rslt = checkStmt.executeQuery()) {
				                    done = !Rslt.next();
				                }
				            }
				            if (done) {
				                String insertSQL = "INSERT INTO CheckingAccount(CheckingAccountNumber, CustomerName, Balance, CustomerID) VALUES (?, ?, ?, ?)";
				                try (PreparedStatement insertStmt = DBConn.prepareStatement(insertSQL)) {
				                    insertStmt.setString(1, CheckingAccountNumber);
				                    insertStmt.setString(2, CustomerName);
				                    insertStmt.setFloat(3, Amount);
				                    insertStmt.setString(4, CustomerID);
				                    insertStmt.executeUpdate();
				                }
				            }
				        }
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

	public String getAccno(String C_ID) {
			try {
			    try (DBConnection ToDB = new DBConnection()) {
			        Connection DBConn = ToDB.openConn();
			        String sql = "SELECT CheckingAccountNumber FROM CheckingAccount WHERE CustomerID = ?";
			        try (PreparedStatement pstmt = DBConn.prepareStatement(sql)) {
			            pstmt.setString(1, C_ID);
			            try (ResultSet Rslt = pstmt.executeQuery()) {
			                while (Rslt.next()) {
			                    CheckingAccountNumber = Rslt.getString("CheckingAccountNumber");
			                }
			            }
			        }
			    }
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

    public float getBalance() {
		try {
		    try (DBConnection ToDB = new DBConnection()) {
		        Connection DBConn = ToDB.openConn();
		        String sql = "SELECT Balance FROM CheckingAccount WHERE CheckingAccountNumber = ?";
		        try (PreparedStatement pstmt = DBConn.prepareStatement(sql)) {
		            pstmt.setString(1, CheckingAccountNumber);
		            try (ResultSet Rslt = pstmt.executeQuery()) {
		                while (Rslt.next()) {
		                    Balance = Rslt.getFloat(1);
		                }
		            }
		        }
		    }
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

    public float getBalance(String ChkAcctNumber) {
		try {
		    try (DBConnection ToDB = new DBConnection()) {
		        Connection DBConn = ToDB.openConn();
		        String sql = "SELECT Balance FROM CheckingAccount WHERE CheckingAccountNumber = ?";
		        try (PreparedStatement pstmt = DBConn.prepareStatement(sql)) {
		            pstmt.setString(1, ChkAcctNumber);
		            try (ResultSet Rslt = pstmt.executeQuery()) {
		                while (Rslt.next()) {
		                    Balance = Rslt.getFloat(1);
		                }
		            }
		        }
		    }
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

			try{
				if(done){
				    try (DBConnection DBconn = new DBConnection()) {
				        Connection conn = DBconn.openConn();
				        String selectSQL = "SELECT Balance FROM CheckingAccount WHERE CheckingAccountNumber = ? AND CustomerID = ?";
				        try (PreparedStatement selectStmt = conn.prepareStatement(selectSQL)) {
				            selectStmt.setString(1, CheckingAccountNumber);
				            selectStmt.setString(2, C_ID);
				            try (ResultSet reslt = selectStmt.executeQuery()) {
				                while (reslt.next()) {
				                    Balance = reslt.getFloat(1);
				                }
				            }
				        }
				        Balance = Balance + Amount;
				        String updateSQL = "UPDATE CheckingAccount SET Balance = ? WHERE CheckingAccountNumber = ?";
				        try (PreparedStatement updateStmt = conn.prepareStatement(updateSQL)) {
				            updateStmt.setFloat(1, Balance);
				            updateStmt.setString(2, CheckingAccountNumber);
				            updateStmt.executeUpdate();
				        }
				    }
				}
			}

			catch (SQLException e){
				System.out.println("SQLException" + e);
				done= false;
				System.out.println("SQLExceptionState" + e.getSQLState());
				System.out.println("message" + e.getMessage());
				System.out.println("vendor" + e.getErrorCode());
				e.getNextException();
				System.out.println("");
			}

			catch (java.lang.Exception e){

				System.out.println("Exception" + e);
				e.printStackTrace();
			}

			return done;
	}

	public boolean Withdraw(String C_ID){

			boolean done = !CheckingAccountNumber.equals("") && !CustomerID.equals("");

			try{
				if(done){
				    try (DBConnection DBconn = new DBConnection()) {
				        Connection Conn = DBconn.openConn();
				        String selectSQL = "SELECT Balance FROM CheckingAccount WHERE CheckingAccountNumber = ? AND CustomerID = ?";
				        try (PreparedStatement selectStmt = Conn.prepareStatement(selectSQL)) {
				            selectStmt.setString(1, CheckingAccountNumber);
				            selectStmt.setString(2, C_ID);
				            try (ResultSet rslt = selectStmt.executeQuery()) {
				                while (rslt.next()) {
				                    Balance = rslt.getFloat(1);
				                }
				            }
				        }
				        if (Balance >= Amount) {
				            Balance = Balance - Amount;
				            String updateSQL = "UPDATE CheckingAccount SET Balance = ? WHERE CheckingAccountNumber = ?";
				            try (PreparedStatement updateStmt = Conn.prepareStatement(updateSQL)) {
				                updateStmt.setFloat(1, Balance);
				                updateStmt.setString(2, CheckingAccountNumber);
				                updateStmt.executeUpdate();
				            }
				        }
				    }
				}
			}
			catch (java.sql.SQLException e){

				System.out.println("SQLException" + e);
				while (e != null){
					System.out.println("SqlExceptionState" + e.getSQLState());
					System.out.println("Message"+ e.getMessage());
					System.out.println("Vendor"+ e.getErrorCode());

					e = e.getNextException();
					System.out.println("");

				}
			}
			catch (java.lang.Exception e){

				System.out.println("Exception" + e);

				e.printStackTrace();

			}
	       return done;
	   }
}
