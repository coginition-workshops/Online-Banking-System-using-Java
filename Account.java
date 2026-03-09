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
 * This entity class handles user authentication (sign-in) and registration (sign-up),
 * as well as password management. It interacts directly with the {@code Account} table
 * in the database via JDBC.
 * </p>
 *
 * <h3>Database Table: Account</h3>
 * <ul>
 *   <li>{@code Username} (VARCHAR(50), Primary Key) - Unique login identifier</li>
 *   <li>{@code Password} (VARCHAR(50)) - User's plaintext password</li>
 *   <li>{@code Name} (VARCHAR(50)) - User's full display name</li>
 * </ul>
 *
 * @see DBConnection
 * @see LoginServlet
 * @see SignUpServlet
 */
public class Account
{
	/** The unique username used for login and as a primary key in the Account table. */
	private String Username;

	/** The user's password for authentication. */
	private String Password;

	/** The re-entered password used during sign-up to confirm the password matches. */
	private String Password1;

	/** The user's full name stored in the Account table. */
	private String Name;

	/**
	 * Constructs an Account for user registration (sign-up).
	 * <p>
	 * This constructor is used when creating a new account, requiring all fields
	 * including a password confirmation.
	 * </p>
	 *
	 * @param UN    the desired username for the new account
	 * @param PassW the desired password
	 * @param PassW1 the re-entered password for confirmation
	 * @param NM    the user's full name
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
	 * This constructor is used when logging in, requiring only the username
	 * and password.
	 * </p>
	 *
	 * @param UN    the username to authenticate
	 * @param PassW the password to verify
	 */
	public Account(String UN, String PassW) {
		Username = UN;
		Password = PassW;
	}

	/**
	 * Registers a new user account in the database.
	 * <p>
	 * Validates that:
	 * <ul>
	 *   <li>Username and passwords are not empty</li>
	 *   <li>Password and re-entered password match</li>
	 *   <li>Username does not already exist in the database</li>
	 * </ul>
	 * If all validations pass, inserts a new row into the {@code Account} table.
	 * </p>
	 *
	 * @return {@code true} if the account was successfully created;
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
	 * Authenticates a user by verifying their username and password against the database.
	 * <p>
	 * Queries the {@code Account} table for a matching username and password combination.
	 * If found, retrieves and returns the customer's full name.
	 * </p>
	 *
	 * @return the customer's full name ({@code Name} column) if authentication succeeds;
	 *         {@code null} or an empty string if authentication fails or an error occurs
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
	 * Changes the password for the currently authenticated user.
	 * <p>
	 * First verifies that the current username and password match an existing record
	 * in the database. If verified, updates the password to the new value.
	 * </p>
	 *
	 * @param NewPassword the new password to set for the user
	 * @return {@code true} if the password was successfully changed;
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
