/******************************************************************************
*	Program Author: Kavita Mishra for CSCI 6810 Java and the Internet	  *
*	Date: September, 2018													  *
*******************************************************************************/

package com.mishra;

import java.lang.*; //including Java packages used by this program
import java.sql.*;
import com.mishra.*;

/**
 * Represents a user account in the online banking system.
 * <p>
 * This entity class handles user authentication (sign-in) and registration (sign-up)
 * operations. It interacts directly with the {@code Account} table in the database,
 * which stores user credentials (Username, Password) and the customer's full name.
 * </p>
 *
 * <h3>Database Table: Account</h3>
 * <ul>
 *   <li>{@code Username} (VARCHAR(50), Primary Key) - Unique identifier for the user</li>
 *   <li>{@code Password} (VARCHAR(50)) - User's password (stored as plaintext)</li>
 *   <li>{@code Name} (VARCHAR(50)) - Customer's full name</li>
 * </ul>
 *
 * @see DBConnection
 * @see LoginServlet
 * @see SignUpServlet
 */
public class Account
{
	/** The unique username used as the primary key in the Account table. */
	private String Username, Password, Password1, Name;

	/**
	 * Constructs an Account for user registration (sign-up).
	 * <p>
	 * This constructor is used when a new user registers. It accepts the password
	 * twice ({@code PassW} and {@code PassW1}) so that the sign-up process can
	 * verify the user entered matching passwords.
	 * </p>
	 *
	 * @param UN    the desired username for the new account
	 * @param PassW the desired password
	 * @param PassW1 the re-entered password (must match {@code PassW} for sign-up to succeed)
	 * @param NM    the customer's full name
	 */
	public Account(String UN, String PassW, String PassW1, String NM) {
		Username = UN;
		Password = PassW;
		Password1 = PassW1;
		Name = NM;
	}

	/**
	 * Constructs an Account for user authentication (sign-in).
	 * <p>
	 * This constructor is used during login when only the username and password
	 * are required.
	 * </p>
	 *
	 * @param UN    the username to authenticate
	 * @param PassW the password to authenticate
	 */
	public Account(String UN, String PassW) {
		Username = UN;
		Password = PassW;
	}

	/**
	 * Registers a new user account in the database.
	 * <p>
	 * Validates that all fields are non-empty and that the two password entries match.
	 * Then checks whether the username already exists in the database. If the username
	 * is unique, it inserts a new record into the Account table.
	 * </p>
	 *
	 * @return {@code true} if the account was created successfully;
	 *         {@code false} if validation failed, the username already exists,
	 *         or a database error occurred
	 */
    public boolean signUp() {
		boolean done = !Username.equals("") && !Password.equals("") && !Password1.equals("") && Password.equals(Password1);
		try {
		    if (done) {
		        DBConnection ToDB = new DBConnection(); //Have a connection to the DB
		        Connection DBConn = ToDB.openConn();
		        Statement Stmt = DBConn.createStatement();
		        String SQL_Command = "SELECT Username FROM Account WHERE Username ='"+Username+"'"; //SQL query command
		        ResultSet Rslt = Stmt.executeQuery(SQL_Command); //Inquire if the username exsits.
		        done = done && !Rslt.next();
		        if (done) {
				    SQL_Command = "INSERT INTO Account(Username, Password, Name) VALUES ('"+Username+ "','"+Password+"','"+Name+"')"; //Save the username, password and Name
				    Stmt.executeUpdate(SQL_Command);
			    }
			    Stmt.close();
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

	/**
	 * Authenticates a user by validating the username and password against the database.
	 * <p>
	 * Queries the Account table for a record matching both the username and password.
	 * If a match is found, the customer's name is retrieved and returned.
	 * </p>
	 *
	 * @return the customer's full name if authentication succeeds;
	 *         {@code null} or an empty string if authentication fails
	 */
  public String signIn()
  {
		boolean done = !Username.equals("") && !Password.equals("");
		try
		{
		    if (done)
		    {
		        DBConnection ToDB = new DBConnection(); //Have a connection to the DB
		        Connection DBConn = ToDB.openConn();
		        Statement Stmt = DBConn.createStatement();
		        String SQL_Command = "SELECT Name FROM Account WHERE Username ='"+Username+ "'AND Password ='"+Password+"'"; //SQL query command
		        ResultSet Rslt = Stmt.executeQuery(SQL_Command); //Inquire if the username and password exsits.
		        done = done && Rslt.next();
		        if (done)
		        {
				     Name=Rslt.getString(1);
			    }
			    Stmt.close();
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

	/**
	 * Changes the password for the current user account.
	 * <p>
	 * First verifies the user's identity by checking the current username and password
	 * against the database. If the credentials match, the password is updated to
	 * {@code NewPassword}.
	 * </p>
	 *
	 * @param NewPassword the new password to set for this account
	 * @return {@code true} if the password was updated successfully;
	 *         {@code false} if the current credentials are invalid or a database error occurred
	 */
	public boolean changePassword(String NewPassword) {	//5
		boolean done = false;
		try {		//20
		        DBConnection ToDB = new DBConnection(); //Have a connection to the DB
		        Connection DBConn = ToDB.openConn();
		        Statement Stmt = DBConn.createStatement();
		        String SQL_Command = "SELECT * FROM Account WHERE Username ='"+Username+ "'AND Password ='"+Password+"'"; //SQL query command
		        ResultSet Rslt = Stmt.executeQuery(SQL_Command); //Inquire if the username exsits.
		        if (Rslt.next()) {
				    SQL_Command = "UPDATE Account SET Password='"+NewPassword+"' WHERE Username ='"+Username+"'"; //Save the username, password and Name
				    Stmt.executeUpdate(SQL_Command);
			        Stmt.close();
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
