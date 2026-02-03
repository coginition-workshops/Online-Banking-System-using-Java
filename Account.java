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
		        DBConnection ToDB = new DBConnection(); //Have a connection to the DB
		        Connection DBConn = ToDB.openConn();
		        PreparedStatement pstmt = DBConn.prepareStatement("SELECT Username FROM Account WHERE Username = ?");
		        pstmt.setString(1, Username);
		        ResultSet Rslt = pstmt.executeQuery(); //Inquire if the username exsits.
		        done = done && !Rslt.next();
		        pstmt.close();
		        if (done) {
				    PreparedStatement insertStmt = DBConn.prepareStatement("INSERT INTO Account(Username, Password, Name) VALUES (?, ?, ?)");
				    insertStmt.setString(1, Username);
				    insertStmt.setString(2, Password);
				    insertStmt.setString(3, Name);
				    insertStmt.executeUpdate();
				    insertStmt.close();
			    }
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
		        DBConnection ToDB = new DBConnection(); //Have a connection to the DB
		        Connection DBConn = ToDB.openConn();
		        PreparedStatement pstmt = DBConn.prepareStatement("SELECT Name FROM Account WHERE Username = ? AND Password = ?");
		        pstmt.setString(1, Username);
		        pstmt.setString(2, Password);
		        ResultSet Rslt = pstmt.executeQuery(); //Inquire if the username and password exsits.
		        done = done && Rslt.next();
		        if (done)
		        {
				     Name=Rslt.getString(1);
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

	public boolean changePassword(String NewPassword) {	//5
		boolean done = false;
		try {		//20
		        DBConnection ToDB = new DBConnection(); //Have a connection to the DB
		        Connection DBConn = ToDB.openConn();
		        PreparedStatement pstmt = DBConn.prepareStatement("SELECT * FROM Account WHERE Username = ? AND Password = ?");
		        pstmt.setString(1, Username);
		        pstmt.setString(2, Password);
		        ResultSet Rslt = pstmt.executeQuery(); //Inquire if the username exsits.
		        if (Rslt.next()) {
				    pstmt.close();
				    PreparedStatement updateStmt = DBConn.prepareStatement("UPDATE Account SET Password = ? WHERE Username = ?");
				    updateStmt.setString(1, NewPassword);
				    updateStmt.setString(2, Username);
				    updateStmt.executeUpdate();
				    updateStmt.close();
			        ToDB.closeConn();
                    done=true;
				}
		}
	    catch(java.sql.SQLException e)		//5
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
