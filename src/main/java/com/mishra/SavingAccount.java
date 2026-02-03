/******************************************************************************
*	Program Author: Kavita Mishra for CSCI 6810 Java and the Internet	  *
*	Date: September, 2018													      *
*******************************************************************************/
package com.mishra;

import java.lang.*; //including Java packages used by this program
import java.sql.*;
import com.mishra.*;

public class SavingAccount
{   //Instance Variables
	private String SavingAccountNumber, CustomerName, CustomerID;
	private float Balance = -1, Amount = -1;

	public SavingAccount(String SA_Num, String Cust_Name, String Cust_ID, String Amt) { //Constructor One with three parameters
		SavingAccountNumber = SA_Num;
		CustomerName = Cust_Name;
		CustomerID = Cust_ID;
		Amount = Float.parseFloat(Amt);
	}

	public SavingAccount(String SA_Num) { //Constructor Two with one parameter
		SavingAccountNumber = SA_Num;
	}
	public SavingAccount(){
	}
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

	// ==================== Interest Calculation Methods (TDD Stubs) ====================
	// These methods are defined as stubs for TDD. They will throw UnsupportedOperationException
	// until properly implemented. A separate Devin session should implement these methods
	// to make the tests pass.

	private float InterestRate = 0.0f; // Interest rate for the savings account

	/**
	 * Calculate simple interest using the formula: Interest = Principal * Rate * Time
	 * @param principal The principal amount (current balance)
	 * @param annualRate The annual interest rate (e.g., 0.05 for 5%)
	 * @param timeInYears The time period in years
	 * @return The calculated simple interest amount
	 * @throws UnsupportedOperationException This method needs to be implemented
	 */
	public float calculateSimpleInterest(float principal, float annualRate, float timeInYears) {
		// TODO: Implement simple interest calculation
		// Formula: Interest = Principal * Rate * Time
		throw new UnsupportedOperationException("calculateSimpleInterest() not yet implemented - TDD stub");
	}

	/**
	 * Calculate compound interest using the formula: A = P(1 + r/n)^(nt), Interest = A - P
	 * @param principal The principal amount (current balance)
	 * @param annualRate The annual interest rate (e.g., 0.05 for 5%)
	 * @param timeInYears The time period in years
	 * @param compoundingFrequency Number of times interest is compounded per year (e.g., 12 for monthly)
	 * @return The calculated compound interest amount
	 * @throws IllegalArgumentException If compounding frequency is invalid (zero or negative)
	 * @throws UnsupportedOperationException This method needs to be implemented
	 */
	public float calculateCompoundInterest(float principal, float annualRate, float timeInYears, int compoundingFrequency) {
		if (compoundingFrequency <= 0) {
			throw new IllegalArgumentException("Compounding frequency must be positive");
		}
		// TODO: Implement compound interest calculation
		// Formula: A = P(1 + r/n)^(nt), Interest = A - P
		throw new UnsupportedOperationException("calculateCompoundInterest() not yet implemented - TDD stub");
	}

	/**
	 * Get the interest rate for this savings account
	 * @return The annual interest rate
	 * @throws UnsupportedOperationException This method needs to be implemented
	 */
	public float getInterestRate() {
		// TODO: Implement to retrieve interest rate from database or instance variable
		throw new UnsupportedOperationException("getInterestRate() not yet implemented - TDD stub");
	}

	/**
	 * Set the interest rate for this savings account
	 * @param rate The annual interest rate (must be non-negative)
	 * @throws IllegalArgumentException If rate is negative
	 * @throws UnsupportedOperationException This method needs to be implemented
	 */
	public void setInterestRate(float rate) {
		if (rate < 0) {
			throw new IllegalArgumentException("Interest rate cannot be negative");
		}
		// TODO: Implement to store interest rate in database or instance variable
		throw new UnsupportedOperationException("setInterestRate() not yet implemented - TDD stub");
	}

	/**
	 * Calculate and apply interest to the savings account balance.
	 * This method should:
	 * 1. Get the current balance
	 * 2. Get the interest rate
	 * 3. Calculate interest (simple or compound based on implementation choice)
	 * 4. Add interest to the balance
	 * 5. Record the interest as a transaction
	 * @return true if interest was successfully calculated and applied, false otherwise
	 * @throws UnsupportedOperationException This method needs to be implemented
	 */
	public boolean calculateInterests() {
		// TODO: Implement interest calculation and application
		// This is the main method mentioned in the README
		throw new UnsupportedOperationException("calculateInterests() not yet implemented - TDD stub");
	}
}
