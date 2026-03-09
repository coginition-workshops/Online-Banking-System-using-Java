/******************************************************************************
*	Program Author: Kavita Mishra for CSCI 6810 Java and the Internet	  *
*	Date: September, 2018													      *
*******************************************************************************/
package com.mishra;

import java.lang.*; //including Java packages used by this program
import java.sql.*;
import java.util.Random;
import java.time.format.DateTimeFormatter;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.LocalDate;
import java.util.*;
import com.mishra.*;

/**
 * Represents a financial transaction in the online banking system.
 * <p>
 * This entity class handles recording new transactions (deposits, withdrawals, transfers)
 * and searching for existing transactions within a date range. Each transaction is stored
 * in the {@code Transactions} table with a unique, randomly generated transaction number.
 * </p>
 *
 * <h3>Database Table: Transactions</h3>
 * <ul>
 *   <li>{@code TransactionNumber} (VARCHAR(50), Primary Key) - Unique random identifier</li>
 *   <li>{@code TransactionAmount} (FLOAT) - Monetary value of the transaction</li>
 *   <li>{@code TransactionType} (VARCHAR(50)) - Type of transaction (e.g., Deposit, Withdraw, Transfer)</li>
 *   <li>{@code TransactionTime} (VARCHAR(50)) - Time of transaction in HH:mm:ss format</li>
 *   <li>{@code TransactionDate} (VARCHAR(50)) - Date of transaction in yyyy-MM-dd format</li>
 *   <li>{@code FromAccount} (VARCHAR(50)) - Source account for transfers</li>
 *   <li>{@code ToAccount} (VARCHAR(50)) - Destination account</li>
 *   <li>{@code CustomerID} (VARCHAR(50), Foreign Key) - References {@code Account.Username}</li>
 * </ul>
 *
 * @see Account
 * @see CheckingAccount
 * @see SavingAccount
 * @see DBConnection
 */
public class Transaction
{   //Instance Variables

	/** The unique, randomly generated transaction identifier. */
	private String TransactionNumber;

	/** The type of transaction (e.g., "Deposit", "Withdraw", "Transfer"). */
	private String TransactionType;

	/** The time the transaction was recorded, in HH:mm:ss format. */
	private String TransactionTime;

	/** The date the transaction was recorded, in yyyy-MM-dd format. */
	private String TransactionDate;

	/** The source account number (used in transfers). */
	private String FromAccount;

	/** The destination account number (or account type for deposits/withdrawals). */
	private String ToAccount;

	/** The customer ID (username) who owns this transaction. */
	private String CustomerID;

	/** The monetary amount of the transaction. Defaults to -1 (uninitialized). */
	private float Amount = -1;

	/** The start date for transaction search queries. */
	private String Startdate;

	/** The end date for transaction search queries. */
	private String Enddate;

	/** Storage vector for search results containing transaction row data. */
	private Vector TransStore = new Vector();



	/**
	 * Constructs a Transaction for recording a simple deposit or withdrawal.
	 *
	 * @param AccountType the target account type (stored as ToAccount)
	 * @param Cust_ID     the customer ID (username)
	 * @param Amt         the transaction amount as a string (parsed to float)
	 */
	public Transaction(String AccountType, String Cust_ID, String Amt){
		ToAccount = AccountType;
		CustomerID = Cust_ID;
		Amount = Float.parseFloat(Amt);
}

	/**
	 * Constructs a Transaction for recording a transfer between accounts.
	 *
	 * @param ToAcc      the destination account
	 * @param FromAcc    the source account
	 * @param Cust_ID    the customer ID (username)
	 * @param Amt        the transaction amount as a string (parsed to float)
	 * @param Trans_type the type of transaction (e.g., "Transfer")
	 */
	public Transaction(String ToAcc, String FromAcc, String Cust_ID, String Amt, String Trans_type) { //Constructor One with four parameters
		ToAccount = ToAcc;
		FromAccount = FromAcc;
		CustomerID = Cust_ID;
		TransactionType = Trans_type;
		Amount = Float.parseFloat(Amt);
	}
	/**
	 * Constructs a Transaction for searching transactions within a date range.
	 *
	 * @param SD the start date for the search range (yyyy-MM-dd format)
	 * @param ED the end date for the search range (yyyy-MM-dd format)
	 */
	public Transaction(String SD, String ED){

			Startdate = SD;
			Enddate = ED;
		}


	/**
	 * Records the transaction in the database with a unique transaction number.
	 * <p>
	 * Generates a random transaction number (1000-10998), ensuring uniqueness by
	 * checking against existing records. Captures the current date and time, then
	 * inserts the full transaction record into the {@code Transactions} table.
	 * </p>
	 *
	 * @return the generated unique transaction number as a String,
	 *         or {@code null} if an error occurred
	 */
	public String recordTransaction() {
			     boolean done = true;
						try {
						    if (done) {
						        DBConnection ToDB = new DBConnection(); //Have a connection to the DB
						        Connection DBConn = ToDB.openConn();
						        Statement Stmt = DBConn.createStatement();
						        String SQL_Command;
						        while(done) {
									Random rand = new Random();
									int n = rand.nextInt(9999) + 1000;
									TransactionNumber = Integer.toString(n);
						        	SQL_Command = "SELECT TransactionNumber FROM Transactions WHERE TransactionNumber ='"+TransactionNumber+"'"; //SQL query command
						        	ResultSet Rslt = Stmt.executeQuery(SQL_Command); //Inquire if the username exsits.
						        	done = Rslt.next();
								}
						        if (!done) {
									LocalTime nowTime = java.time.LocalTime.now();
									LocalDate nowDate = java.time.LocalDate.now();
									DateTimeFormatter formatterTime = DateTimeFormatter.ofPattern("HH:mm:ss");
									DateTimeFormatter formatterDate = DateTimeFormatter.ofPattern("yyyy-MM-dd");
									TransactionTime = nowTime.format(formatterTime);
									TransactionDate = nowDate.format(formatterDate);
									//TransactionType = "Deposit";
								    SQL_Command = "INSERT INTO Transactions(TransactionNumber, TransactionType, TransactionAmount, TransactionTime, TransactionDate, FromAccount, ToAccount, CustomerID)"+
								                  " VALUES ('"+TransactionNumber+"','"+TransactionType+"','"+Amount+"','"+TransactionTime+"', '"+TransactionDate+"', '"+FromAccount+"', '"+ToAccount+"', '"+CustomerID+"')"; //Save the username, password and Name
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
			    return TransactionNumber;
		}
		/**
		 * Searches for transactions within the configured date range.
		 * <p>
		 * Queries the {@code Transactions} table for all records where the
		 * {@code TransactionDate} falls between the start date and end date
		 * (set via the two-argument constructor). Results are returned as a
		 * Vector of Vectors, where each inner Vector represents one transaction row.
		 * </p>
		 *
		 * @param UName the username (customer ID) to filter transactions by
		 *              (note: currently not used in the WHERE clause)
		 * @return a {@link Vector} of {@link Vector} objects, each containing
		 *         transaction fields: TransactionNumber, TransactionAmount,
		 *         TransactionType, TransactionTime, TransactionDate, FromAccount, ToAccount
		 */
		public Vector searchTransaction(String UName){
						boolean done;

						try {
							done = !Startdate.equals("") && !Enddate.equals("");
					        DBConnection ToDB = new DBConnection(); //Have a connection to the DB
					        Connection DBConn = ToDB.openConn();
					        Statement Stmt = DBConn.createStatement();
					        String SQL_Command = "SELECT * FROM Transactions WHERE TransactionDate BETWEEN '"+Startdate+ "' AND '"+Enddate+ "'"; //SQL query command
					        ResultSet Rslt = Stmt.executeQuery(SQL_Command);
					        while (Rslt.next()) {
								Vector Column_Names = new Vector();

									String TransNumber = Rslt.getString("TransactionNumber");
									String TransAmount = Rslt.getString("TransactionAmount");
									String TransType = Rslt.getString("TransactionType");
									String TransTime = Rslt.getString("TransactionTime");
									String TransDate = Rslt.getString("TransactionDate");
									String FromAcc = Rslt.getString("FromAccount");
									String ToAcc = Rslt.getString("ToAccount");
									Column_Names.add(0, TransNumber);
									Column_Names.add(1, TransAmount);
									Column_Names.add(2, TransType);
									Column_Names.add(3, TransTime);
									Column_Names.add(4, TransDate);
									Column_Names.add(5, FromAcc);
									Column_Names.add(6, ToAcc);
									TransStore.add(Column_Names);
							}
						}
					    catch(SQLException e)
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
					    catch (Exception e)
					    {
								 System.out.println("Exception: " + e);
								 e.printStackTrace ();
					    }
					    return TransStore;
				}


}
