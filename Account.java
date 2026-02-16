/******************************************************************************
*	Program Author: Kavita Mishra for CSCI 6810 Java and the Internet	  *
*	Date: September, 2018													  *
*******************************************************************************/

package com.mishra;

import java.lang.*; //including Java packages used by this program
import java.sql.*;
import com.mishra.*;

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
		        DBConnection ToDB = new DBConnection();
		        Connection DBConn = ToDB.openConn();
		        PreparedStatement checkStmt = DBConn.prepareStatement("SELECT Username FROM Account WHERE Username = ?");
		        checkStmt.setString(1, Username);
		        ResultSet Rslt = checkStmt.executeQuery();
		        done = done && !Rslt.next();
		        if (done) {
				    String hashedPassword = PasswordUtil.hashPassword(Password);
				    PreparedStatement insertStmt = DBConn.prepareStatement("INSERT INTO Account(Username, Password, Name) VALUES (?, ?, ?)");
				    insertStmt.setString(1, Username);
				    insertStmt.setString(2, hashedPassword);
				    insertStmt.setString(3, Name);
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
  public String signIn()
  {
		boolean done = !Username.equals("") && !Password.equals("");
		try
		{
		    if (done)
		    {
		        DBConnection ToDB = new DBConnection();
		        Connection DBConn = ToDB.openConn();
		        PreparedStatement pstmt = DBConn.prepareStatement("SELECT Password, Name FROM Account WHERE Username = ?");
		        pstmt.setString(1, Username);
		        ResultSet Rslt = pstmt.executeQuery();
		        done = done && Rslt.next();
		        if (done)
		        {
				     String storedHash = Rslt.getString("Password");
				     Name = Rslt.getString("Name");
				     if (!PasswordUtil.verifyPassword(Password, storedHash)) {
				         Name = "";
				         done = false;
				     }
			    }
			    pstmt.close();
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
	    return Name;
	}

	public boolean changePassword(String NewPassword) {
		boolean done = false;
		Connection DBConn = null;
		DBConnection ToDB = null;
		try {
		        ToDB = new DBConnection();
		        DBConn = ToDB.openConn();
		        DBConn.setAutoCommit(false);
		        DBConn.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
		        PreparedStatement selectStmt = DBConn.prepareStatement("SELECT Password FROM Account WHERE Username = ?");
		        selectStmt.setString(1, Username);
		        ResultSet Rslt = selectStmt.executeQuery();
		        if (Rslt.next()) {
				    String storedHash = Rslt.getString("Password");
				    if (PasswordUtil.verifyPassword(Password, storedHash)) {
				        String newHashedPassword = PasswordUtil.hashPassword(NewPassword);
				        PreparedStatement updateStmt = DBConn.prepareStatement("UPDATE Account SET Password = ? WHERE Username = ?");
				        updateStmt.setString(1, newHashedPassword);
				        updateStmt.setString(2, Username);
				        updateStmt.executeUpdate();
				        updateStmt.close();
				        done = true;
				    }
				}
				selectStmt.close();
				DBConn.commit();
				ToDB.closeConn();
		}
	    catch(java.sql.SQLException e)
	    {         done = false;
	              if (DBConn != null) {
	                  try { DBConn.rollback(); } catch (SQLException re) { re.printStackTrace(); }
	              }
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
	              if (DBConn != null) {
	                  try { DBConn.rollback(); } catch (SQLException re) { re.printStackTrace(); }
	              }
				 System.out.println("Exception: " + e);
				 e.printStackTrace ();
	    }
	    finally {
	        if (DBConn != null) {
	            try { DBConn.setAutoCommit(true); } catch (SQLException e) { e.printStackTrace(); }
	        }
	    }
	    return done;
	}
}
