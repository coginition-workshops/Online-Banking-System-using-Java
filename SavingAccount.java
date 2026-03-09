/******************************************************************************
*	Program Author: Kavita Mishra for CSCI 6810 Java and the Internet	  *
*	Date: September, 2018													      *
*******************************************************************************/
package com.mishra;

import java.lang.*; //including Java packages used by this program
import java.sql.*;
import com.mishra.*;

/**
 * Represents a savings account in the online banking system.
 * <p>
 * This entity class manages all operations related to savings accounts, including
 * opening new accounts, depositing and withdrawing funds, and retrieving account
 * information. It mirrors the structure of {@link CheckingAccount} but operates
 * on the {@code SavingAccount} table in the database.
 * </p>
 *
 * <h3>Database Table: SavingAccount</h3>
 * <ul>
 *   <li>{@code SavingAccountNumber} (VARCHAR(50), Primary Key) - Unique account identifier</li>
 *   <li>{@code CustomerName} (VARCHAR(50)) - Account holder's full name</li>
 *   <li>{@code Balance} (FLOAT) - Current account balance</li>
 *   <li>{@code CustomerID} (VARCHAR(50), Foreign Key) - References {@code Account.Username}</li>
 * </ul>
 *
 * @see Account
 * @see CheckingAccount
 * @see Transaction
 * @see DBConnection
 */
public class SavingAccount
{   //Instance Variables

	/** The unique identifier for this savings account. */
	private String SavingAccountNumber;

	/** The full name of the account holder. */
	private String CustomerName;

	/** The customer ID (username) linking this account to the Account table. */
	private String CustomerID;

	/** The current balance of the savings account. Defaults to -1 (uninitialized). */
	private float Balance = -1;

	/** The amount for the current transaction (deposit, withdrawal, or opening deposit). Defaults to -1 (uninitialized). */
	private float Amount = -1;

	/**
	 * Constructs a SavingAccount for opening a new account or performing transactions.
	 * <p>
	 * Used when creating a new savings account or performing deposit/withdrawal operations
	 * that require the account number, customer details, and a monetary amount.
	 * </p>
	 *
	 * @param SA_Num    the savings account number
	 * @param Cust_Name the customer's full name
	 * @param Cust_ID   the customer ID (username from Account table)
	 * @param Amt       the monetary amount as a string (parsed to float)
	 */
	public SavingAccount(String SA_Num, String Cust_Name, String Cust_ID, String Amt) { //Constructor One with three parameters
		SavingAccountNumber = SA_Num;
		CustomerName = Cust_Name;
		CustomerID = Cust_ID;
		Amount = Float.parseFloat(Amt);
	}

	/**
	 * Constructs a SavingAccount with only the account number.
	 * <p>
	 * Used for retrieving account information such as the balance when only
	 * the account number is known.
	 * </p>
	 *
	 * @param SA_Num the savings account number
	 */
	public SavingAccount(String SA_Num) { //Constructor Two with one parameter
		SavingAccountNumber = SA_Num;
	}

	/**
	 * Constructs a SavingAccount with no parameters.
	 * <p>
	 * Used when the account number needs to be fetched from the database
	 * (e.g., via {@link #getAccno(String)}).
	 * </p>
	 */
	public SavingAccount(){
	}

	/**
	 * Opens a new savings account by inserting a record into the database.
	 * <p>
	 * First checks if an account with the same account number already exists.
	 * If not, inserts a new row with the account number, customer name, initial
	 * balance (from the Amount field), and customer ID.
	 * </p>
	 *
	 * @return {@code true} if the account was successfully created;
	 *         {@code false} if the account number already exists or a database error occurred
	 */
    public boolean openAcct() {
	     boolean done = false;
				try {
				    if (!done) {
				        DBConnection ToDB = new DBConnection(); //Have a connection to the DB
				        Connection DBConn = ToDB.openConn();
				        Statement Stmt = DBConn.createStatement();
				        String SQL_Command = "SELECT SavingAccountNumber FROM SavingAccount WHERE SavingAccountNumber ='"+SavingAccountNumber+"'"; //SQL query command
				        ResultSet Rslt = Stmt.executeQuery(SQL_Command); //Inquire if the username exsits.
				        done = !Rslt.next();
				        if (done) {
						    SQL_Command = "INSERT INTO SavingAccount(SavingAccountNumber, CustomerName, Balance, CustomerID)"+
						                  " VALUES ('"+SavingAccountNumber+"','"+CustomerName+"','"+Amount+"', '"+CustomerID+"')"; //Save the username, password and Name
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
	 * Retrieves the savings account number associated with a given customer ID.
	 * <p>
	 * Queries the {@code SavingAccount} table for the account number matching
	 * the provided customer ID.
	 * </p>
	 *
	 * @param C_ID the customer ID (username) to look up
	 * @return the savings account number, or {@code null} if not found
	 */
	public String getAccno(String C_ID) {  //Method to return a SavingAccount No.
				try {
				        DBConnection ToDB = new DBConnection(); //Have a connection to the DB
				        Connection DBConn = ToDB.openConn();
				        Statement Stmt = DBConn.createStatement();
				        String SQL_Command = "SELECT SavingAccountNumber FROM SavingAccount WHERE CustomerID ='"+C_ID+"'";
				        ResultSet Rslt = Stmt.executeQuery(SQL_Command);

				        while (Rslt.next()) {
						SavingAccountNumber = Rslt.getString("SavingAccountNumber");

					    }
					    Stmt.close();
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
			    return SavingAccountNumber;
	}
	/**
	 * Retrieves the current balance of this savings account.
	 * <p>
	 * Uses the internally stored {@code SavingAccountNumber} to query the database
	 * for the current balance.
	 * </p>
	 *
	 * @return the current balance, or {@code -1.0} if the account was not found
	 *         or an error occurred
	 */
    public float getBalance() {  //Method to return a SavingAccount balance
		try {
		        DBConnection ToDB = new DBConnection(); //Have a connection to the DB
		        Connection DBConn = ToDB.openConn();
		        Statement Stmt = DBConn.createStatement();
		        String SQL_Command = "SELECT Balance FROM SavingAccount WHERE SavingAccountNumber ='"+SavingAccountNumber+"'"; //SQL query command for Balance
		        ResultSet Rslt = Stmt.executeQuery(SQL_Command);

		        while (Rslt.next()) {
					Balance = Rslt.getFloat(1);
			    }
			    Stmt.close();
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

	/**
	 * Retrieves the current balance for a specified savings account number.
	 * <p>
	 * An overloaded version of {@link #getBalance()} that accepts an explicit
	 * account number parameter, useful when querying a different account.
	 * </p>
	 *
	 * @param SaveAcctNumber the savings account number to look up
	 * @return the current balance, or {@code -1.0} if the account was not found
	 *         or an error occurred
	 */
    public float getBalance(String SaveAcctNumber) {  //Method to return a SavingAccount balance
		try {
		        DBConnection ToDB = new DBConnection(); //Have a connection to the DB
		        Connection DBConn = ToDB.openConn();
		        Statement Stmt = DBConn.createStatement();
		        String SQL_Command = "SELECT Balance FROM SavingAccount WHERE SavingAccountNumber ='"+SaveAcctNumber+"'"; //SQL query command for Balance
		        ResultSet Rslt = Stmt.executeQuery(SQL_Command);

		        while (Rslt.next()) {
					Balance = Rslt.getFloat(1);
			    }
			    Stmt.close();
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
	/**
	 * Deposits funds into this savings account.
	 * <p>
	 * Retrieves the current balance for the account matching both the stored
	 * account number and the provided customer ID, adds the deposit amount,
	 * and updates the balance in the database.
	 * </p>
	 *
	 * @param C_ID the customer ID used to verify account ownership
	 * @return {@code true} if the deposit was successful;
	 *         {@code false} if account/customer validation failed or a database error occurred
	 */
	public boolean deposit(String C_ID){

				boolean done= !SavingAccountNumber.equals("") && !CustomerID.equals("");

				try{
					if(done){
						DBConnection DBconn = new DBConnection();
						Connection conn = DBconn.openConn();
						Statement stat = conn.createStatement();
						String SQL_Command = "SELECT Balance FROM SavingAccount WHERE SavingAccountNumber = '"+SavingAccountNumber+"' AND CustomerID ='"+C_ID+"'";
						System.out.println(SQL_Command);
						ResultSet reslt = stat.executeQuery(SQL_Command);

						while (reslt.next()) {
						 Balance = reslt.getFloat(1);
						}
						Balance = Balance + Amount;

						SQL_Command = "UPDATE SavingAccount SET Balance = '" + Balance + "' WHERE SavingAccountNumber = '"+SavingAccountNumber+"'";
						System.out.println(SQL_Command);
						stat.executeUpdate(SQL_Command);
						stat.close();
						DBconn.closeConn();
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
		/**
		 * Withdraws funds from this savings account.
		 * <p>
		 * Retrieves the current balance for the account matching both the stored
		 * account number and the provided customer ID. If the balance is sufficient
		 * (greater than or equal to the withdrawal amount), deducts the amount and
		 * updates the database.
		 * </p>
		 *
		 * @param C_ID the customer ID used to verify account ownership
		 * @return {@code true} if validation passed (account number, customer ID non-empty, and balance non-zero);
		 *         note that insufficient funds do not change the return value but prevent the withdrawal
		 */
		public boolean Withdraw(String C_ID){

				boolean done = !SavingAccountNumber.equals("") && !CustomerID.equals("") && !(Balance == 0);

				try{
					if(done){
						DBConnection DBconn = new DBConnection();
						Connection Conn = DBconn.openConn();
						Statement Stat = Conn.createStatement();

						String SQL_Command = "SELECT Balance FROM SavingAccount WHERE SavingAccountNumber = '"+SavingAccountNumber+"' AND CustomerID= '"+C_ID+"' ";
						System.out.println(SQL_Command);
						ResultSet rslt = Stat.executeQuery(SQL_Command);
						while (rslt.next())
						{
							 Balance = rslt.getFloat(1);
						}
						if (Balance>=Amount) {
							Balance = Balance - Amount;
							SQL_Command = "UPDATE SavingAccount SET Balance = '"+Balance+"' WHERE  SavingAccountNumber = '"+SavingAccountNumber+"'";
							System.out.println(SQL_Command);
							Stat.executeUpdate(SQL_Command);
							Stat.close();
							DBconn.closeConn();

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
