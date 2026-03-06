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
 * This entity class handles recording new transactions (deposits, withdrawals,
 * transfers) and searching for existing transactions by date range. Each transaction
 * is assigned a unique randomly-generated transaction number and is timestamped
 * with the current date and time.
 * </p>
 *
 * <h3>Database Table: Transactions</h3>
 * <ul>
 *   <li>{@code TransactionNumber} (VARCHAR(50), Primary Key) - Unique transaction identifier</li>
 *   <li>{@code TransactionAmount} (FLOAT) - The monetary amount of the transaction</li>
 *   <li>{@code TransactionType} (VARCHAR(50)) - Type of transaction (e.g., "Deposit", "Withdraw", "Transfer")</li>
 *   <li>{@code TransactionTime} (VARCHAR(50)) - Time of the transaction (HH:mm:ss format)</li>
 *   <li>{@code TransactionDate} (VARCHAR(50)) - Date of the transaction (yyyy-MM-dd format)</li>
 *   <li>{@code FromAccount} (VARCHAR(50)) - Source account for transfers</li>
 *   <li>{@code ToAccount} (VARCHAR(50)) - Destination account for the transaction</li>
 *   <li>{@code CustomerID} (VARCHAR(50), Foreign Key) - References Account.Username</li>
 * </ul>
 *
 * @see CheckingAccount
 * @see SavingAccount
 * @see DBConnection
 */
public class Transaction
{   //Instance Variables
	/** Transaction metadata fields stored in the database. */
	private String TransactionNumber, TransactionType, TransactionTime, TransactionDate, FromAccount, ToAccount, CustomerID;

	/** The monetary amount involved in this transaction. Initialized to -1 to indicate unset. */
	private float Amount = -1;

	/** Date range boundaries used for searching transactions. */
	private String Startdate, Enddate;

	/** Storage for transaction search results; each element is a Vector representing a row. */
	private Vector TransStore = new Vector();


	/**
	 * Constructs a Transaction for a simple deposit or withdrawal.
	 * <p>
	 * Used when recording a deposit or withdrawal where only the target account type,
	 * customer ID, and amount are needed.
	 * </p>
	 *
	 * @param AccountType the target account type (e.g., "Checking" or "Savings"), stored as ToAccount
	 * @param Cust_ID     the customer ID performing the transaction
	 * @param Amt         the transaction amount as a string (parsed to float)
	 */
	public Transaction(String AccountType, String Cust_ID, String Amt){
		ToAccount = AccountType;
		CustomerID = Cust_ID;
		Amount = Float.parseFloat(Amt);
}

	/**
	 * Constructs a Transaction for a transfer or detailed transaction record.
	 * <p>
	 * Used when recording transfers between accounts where both source and destination
	 * accounts, along with the transaction type, need to be specified.
	 * </p>
	 *
	 * @param ToAcc      the destination account identifier
	 * @param FromAcc    the source account identifier
	 * @param Cust_ID    the customer ID performing the transaction
	 * @param Amt        the transaction amount as a string (parsed to float)
	 * @param Trans_type the type of transaction (e.g., "Transfer", "Deposit", "Withdraw")
	 */
	public Transaction(String ToAcc, String FromAcc, String Cust_ID, String Amt, String Trans_type) { //Constructor One with four parameters
		ToAccount = ToAcc;
		FromAccount = FromAcc;
		CustomerID = Cust_ID;
		TransactionType = Trans_type;
		Amount = Float.parseFloat(Amt);
	}

	/**
	 * Constructs a Transaction for searching by date range.
	 * <p>
	 * Used in conjunction with {@link #searchTransaction(String)} to query
	 * transactions that fall within the specified start and end dates.
	 * </p>
	 *
	 * @param SD the start date for the search range (yyyy-MM-dd format)
	 * @param ED the end date for the search range (yyyy-MM-dd format)
	 */
	public Transaction(String SD, String ED){

			Startdate = SD;
			Enddate = ED;
		}


	/**
	 * Records a new transaction in the database.
	 * <p>
	 * Generates a unique random transaction number (4-5 digits), captures the current
	 * date and time, and inserts a new record into the Transactions table. The method
	 * ensures uniqueness by checking if the generated number already exists in the database.
	 * </p>
	 *
	 * @return the generated transaction number as a String, or {@code null} if the operation failed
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
		 * Searches for transactions within the configured date range for a given user.
		 * <p>
		 * Queries the Transactions table for all records where the {@code TransactionDate}
		 * falls between the start date and end date (set during construction). Each matching
		 * transaction is returned as a Vector of column values (TransactionNumber, Amount,
		 * Type, Time, Date, FromAccount, ToAccount).
		 * </p>
		 *
		 * @param UName the username (customer ID) to search transactions for
		 * @return a Vector of Vectors, where each inner Vector contains the column values
		 *         of a single transaction row; empty Vector if no transactions are found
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
