/******************************************************************************
*	Program Author: Kavita Mishra for CSCI 6810 Java and the Internet	  *
*	Date: September, 2018													  *
*******************************************************************************/

package com.mishra;

import java.sql.*;

public class Account
{
	private String Username, Password, Password1, Name;

	public Account(String UN, String PassW, String PassW1, String NM) {
		Username = UN;
		Password = PassW;
		Password1 = PassW1;
		Name = NM;
	}

	public Account(String UN, String PassW) {
		Username = UN;
		Password = PassW;
	}

    public boolean signUp() {
		boolean done = !Username.equals("") && !Password.equals("") && !Password1.equals("") && Password.equals(Password1);
		try {
		    if (done) {
		        try (DBConnection ToDB = new DBConnection()) {
		            Connection DBConn = ToDB.openConn();
		            String checkSQL = "SELECT Username FROM Account WHERE Username = ?";
		            try (PreparedStatement checkStmt = DBConn.prepareStatement(checkSQL)) {
		                checkStmt.setString(1, Username);
		                try (ResultSet Rslt = checkStmt.executeQuery()) {
		                    done = done && !Rslt.next();
		                }
		            }
		            if (done) {
		                String insertSQL = "INSERT INTO Account(Username, Password, Name) VALUES (?, ?, ?)";
		                try (PreparedStatement insertStmt = DBConn.prepareStatement(insertSQL)) {
		                    insertStmt.setString(1, Username);
		                    insertStmt.setString(2, Password);
		                    insertStmt.setString(3, Name);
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

  public String signIn()
  {
		boolean done = !Username.equals("") && !Password.equals("");
		try
		{
		    if (done)
		    {
		        try (DBConnection ToDB = new DBConnection()) {
		            Connection DBConn = ToDB.openConn();
		            String sql = "SELECT Name FROM Account WHERE Username = ? AND Password = ?";
		            try (PreparedStatement pstmt = DBConn.prepareStatement(sql)) {
		                pstmt.setString(1, Username);
		                pstmt.setString(2, Password);
		                try (ResultSet Rslt = pstmt.executeQuery()) {
		                    done = done && Rslt.next();
		                    if (done) {
		                        Name = Rslt.getString(1);
		                    }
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
	    return Name;
	}

	public boolean changePassword(String NewPassword) {
		boolean done = false;
		try {
		    try (DBConnection ToDB = new DBConnection()) {
		        Connection DBConn = ToDB.openConn();
		        String checkSQL = "SELECT * FROM Account WHERE Username = ? AND Password = ?";
		        try (PreparedStatement checkStmt = DBConn.prepareStatement(checkSQL)) {
		            checkStmt.setString(1, Username);
		            checkStmt.setString(2, Password);
		            try (ResultSet Rslt = checkStmt.executeQuery()) {
		                if (Rslt.next()) {
		                    String updateSQL = "UPDATE Account SET Password = ? WHERE Username = ?";
		                    try (PreparedStatement updateStmt = DBConn.prepareStatement(updateSQL)) {
		                        updateStmt.setString(1, NewPassword);
		                        updateStmt.setString(2, Username);
		                        updateStmt.executeUpdate();
		                        done = true;
		                    }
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
}
