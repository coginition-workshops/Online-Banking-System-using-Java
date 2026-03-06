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
 * opening new accounts, depositing funds, withdrawing funds, and retrieving account
 * information (balance and account number). Each savings account is linked to a
 * customer via {@code CustomerID} (which maps to the {@code Username} in the Account table).
 * </p>
 *
 * <h3>Database Table: SavingAccount</h3>
 * <ul>
 *   <li>{@code SavingAccountNumber} (VARCHAR(50), Primary Key) - Unique account identifier</li>
 *   <li>{@code CustomerName} (VARCHAR(50)) - Name of the account holder</li>
 *   <li>{@code Balance} (FLOAT) - Current account balance</li>
 *   <li>{@code CustomerID} (VARCHAR(50), Foreign Key) - References Account.Username</li>
 * </ul>
 *
 * @see CheckingAccount
 * @see Transaction
 * @see DBConnection
 */
public class SavingAccount
{   //Instance Variables
	/** The unique savings account number (primary key in the database). */
	private String SavingAccountNumber, CustomerName, CustomerID;

	/** Current balance and transaction amount. Initialized to -1 to indicate unset state. */
	private float Balance = -1, Amount = -1;

	/**
	 * Constructs a SavingAccount for creating a new account or performing transactions.
	 * <p>
	 * Used when opening a new savings account or performing deposit/withdraw operations
	 * where the account number, customer details, and transaction amount are all known.
	 * </p>
	 *
	 * @param SA_Num    the savings account number
	 * @param Cust_Name the customer's full name
	 * @param Cust_ID   the customer ID (maps to Account.Username)
	 * @param Amt       the transaction amount as a string (parsed to float)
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
	 * Used when retrieving account details (e.g., balance) for a known account number.
	 * </p>
	 *
	 * @param SA_Num the savings account number to look up
	 */
	public SavingAccount(String SA_Num) { //Constructor Two with one parameter
		SavingAccountNumber = SA_Num;
	}

	/**
	 * Constructs an empty SavingAccount.
	 * <p>
	 * Used when the account number is not yet known, for example when fetching
	 * the account number by customer ID via {@link #getAccno(String)}.
	 * </p>
	 */
	public SavingAccount(){
	}

	/**
	 * Opens a new savings account in the database.
	 * <p>
	 * Checks whether the account number already exists. If not, inserts a new record
	 * into the SavingAccount table with the provided account number, customer name,
	 * initial balance (from the Amount field), and customer ID.
	 * </p>
	 *
	 * @return {@code true} if the account was created successfully;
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
	 * Retrieves the savings account number for a given customer ID.
	 * <p>
	 * Queries the SavingAccount table to find the account number associated
	 * with the specified customer ID. If multiple accounts exist for the customer,
	 * the last one found is returned.
	 * </p>
	 *
	 * @param C_ID the customer ID (Username) to look up
	 * @return the savings account number, or {@code null} if no account is found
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
	 * Queries the database using the account number stored in this instance.
	 * </p>
	 *
	 * @return the current balance; {@code -1} if the account is not found or an error occurs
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
	 * Retrieves the current balance of a savings account by its account number.
	 * <p>
	 * Overloaded version that accepts an explicit account number parameter,
	 * useful when the account number is not stored in this instance.
	 * </p>
	 *
	 * @param SaveAcctNumber the savings account number to look up
	 * @return the current balance; {@code -1} if the account is not found or an error occurs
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
	 * Retrieves the current balance from the database, adds the deposit amount,
	 * and updates the balance. The deposit amount is set during construction.
	 * </p>
	 *
	 * @param C_ID the customer ID to verify account ownership
	 * @return {@code true} if the deposit was successful;
	 *         {@code false} if validation failed or a database error occurred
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
		 * Retrieves the current balance from the database and checks whether
		 * sufficient funds are available. If the balance is greater than or equal
		 * to the withdrawal amount, the balance is reduced and updated in the database.
		 * Also validates that the current balance is not zero before attempting withdrawal.
		 * </p>
		 *
		 * @param C_ID the customer ID to verify account ownership
		 * @return {@code true} if the withdrawal was successful;
		 *         {@code false} if insufficient funds, validation failed, or a database error occurred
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
