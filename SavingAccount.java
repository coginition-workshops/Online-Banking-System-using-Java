/******************************************************************************
*	Program Author: Kavita Mishra for CSCI 6810 Java and the Internet	  *
*	Date: September, 2018													      *
*******************************************************************************/
package com.mishra;

import java.lang.*;
import java.sql.*;
import com.mishra.*;

public class SavingAccount
{
	private static final BankLogger logger = new BankLogger(SavingAccount.class);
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
		logger.logOperationStart("openAcct", CustomerID);
		boolean done = false;
		try {
			if (!done) {
				DBConnection ToDB = new DBConnection();
				Connection DBConn = ToDB.openConn();
				Statement Stmt = DBConn.createStatement();
				String SQL_Command = "SELECT SavingAccountNumber FROM SavingAccount WHERE SavingAccountNumber ='"+SavingAccountNumber+"'";
				ResultSet Rslt = Stmt.executeQuery(SQL_Command);
				done = !Rslt.next();
				if (done) {
					SQL_Command = "INSERT INTO SavingAccount(SavingAccountNumber, CustomerName, Balance, CustomerID)"+
					              " VALUES ('"+SavingAccountNumber+"','"+CustomerName+"','"+Amount+"', '"+CustomerID+"')";
					Stmt.executeUpdate(SQL_Command);
					logger.logAudit(CustomerID, "SAVING_ACCOUNT_OPENED", "Account " + BankLogger.maskAccountNumber(SavingAccountNumber) + " opened with initial deposit " + BankLogger.maskAmount(Amount));
					logger.logOperationSuccess("openAcct", CustomerID);
				} else {
					logger.logOperationFailure("openAcct", CustomerID, "Account number already exists");
				}
				Stmt.close();
				ToDB.closeConn();
			}
		}
		catch(java.sql.SQLException e)
		{
			done = false;
			logger.logSQLException("openAcct", e);
		}
		catch (java.lang.Exception e)
		{
			done = false;
			logger.logException("openAcct", e);
		}
		return done;
	}
	public String getAccno(String C_ID) {
		logger.debug("Fetching saving account number for customer: " + C_ID);
		try {
			DBConnection ToDB = new DBConnection();
			Connection DBConn = ToDB.openConn();
			Statement Stmt = DBConn.createStatement();
			String SQL_Command = "SELECT SavingAccountNumber FROM SavingAccount WHERE CustomerID ='"+C_ID+"'";
			ResultSet Rslt = Stmt.executeQuery(SQL_Command);

			while (Rslt.next()) {
				SavingAccountNumber = Rslt.getString("SavingAccountNumber");
			}
			Stmt.close();
			ToDB.closeConn();
			logger.debug("Found saving account: " + BankLogger.maskAccountNumber(SavingAccountNumber));
		}
		catch(java.sql.SQLException e)
		{
			logger.logSQLException("getAccno", e);
		}
		return SavingAccountNumber;
	}
    public float getBalance() {
		logger.debug("Fetching balance for saving account: " + BankLogger.maskAccountNumber(SavingAccountNumber));
		try {
			DBConnection ToDB = new DBConnection();
			Connection DBConn = ToDB.openConn();
			Statement Stmt = DBConn.createStatement();
			String SQL_Command = "SELECT Balance FROM SavingAccount WHERE SavingAccountNumber ='"+SavingAccountNumber+"'";
			ResultSet Rslt = Stmt.executeQuery(SQL_Command);

			while (Rslt.next()) {
				Balance = Rslt.getFloat(1);
			}
			Stmt.close();
			ToDB.closeConn();
		}
		catch(java.sql.SQLException e)
		{
			logger.logSQLException("getBalance", e);
		}
		catch (java.lang.Exception e)
		{
			logger.logException("getBalance", e);
		}
		return Balance;
	}

    public float getBalance(String SaveAcctNumber) {
		logger.debug("Fetching balance for saving account: " + BankLogger.maskAccountNumber(SaveAcctNumber));
		try {
			DBConnection ToDB = new DBConnection();
			Connection DBConn = ToDB.openConn();
			Statement Stmt = DBConn.createStatement();
			String SQL_Command = "SELECT Balance FROM SavingAccount WHERE SavingAccountNumber ='"+SaveAcctNumber+"'";
			ResultSet Rslt = Stmt.executeQuery(SQL_Command);

			while (Rslt.next()) {
				Balance = Rslt.getFloat(1);
			}
			Stmt.close();
			ToDB.closeConn();
		}
		catch(java.sql.SQLException e)
		{
			logger.logSQLException("getBalance", e);
		}
		catch (java.lang.Exception e)
		{
			logger.logException("getBalance", e);
		}
		return Balance;
	}
	public boolean deposit(String C_ID){
		logger.logOperationStart("deposit", C_ID);
		boolean done= !SavingAccountNumber.equals("") && !CustomerID.equals("");

		if (!done) {
			logger.logOperationFailure("deposit", C_ID, "Invalid account number or customer ID");
			return done;
		}

		try{
			if(done){
				DBConnection DBconn = new DBConnection();
				Connection conn = DBconn.openConn();
				Statement stat = conn.createStatement();
				String SQL_Command = "SELECT Balance FROM SavingAccount WHERE SavingAccountNumber = '"+SavingAccountNumber+"' AND CustomerID ='"+C_ID+"'";
				logger.debug("Executing deposit query for account: " + BankLogger.maskAccountNumber(SavingAccountNumber));
				ResultSet reslt = stat.executeQuery(SQL_Command);

				while (reslt.next()) {
					Balance = reslt.getFloat(1);
				}
				Balance = Balance + Amount;

				SQL_Command = "UPDATE SavingAccount SET Balance = '" + Balance + "' WHERE SavingAccountNumber = '"+SavingAccountNumber+"'";
				stat.executeUpdate(SQL_Command);
				stat.close();
				DBconn.closeConn();
				logger.logAudit(C_ID, "DEPOSIT_SAVING", "Deposited " + BankLogger.maskAmount(Amount) + " to account " + BankLogger.maskAccountNumber(SavingAccountNumber));
				logger.logOperationSuccess("deposit", C_ID);
			}
		}
		catch (SQLException e){
			done= false;
			logger.logSQLException("deposit", e);
		}
		catch (java.lang.Exception e){
			done = false;
			logger.logException("deposit", e);
		}

		return done;
	}
	public boolean Withdraw(String C_ID){
		logger.logOperationStart("Withdraw", C_ID);
		boolean done = !SavingAccountNumber.equals("") && !CustomerID.equals("") && !(Balance == 0);

		if (!done) {
			logger.logOperationFailure("Withdraw", C_ID, "Invalid account number, customer ID, or zero balance");
			return done;
		}

		try{
			if(done){
				DBConnection DBconn = new DBConnection();
				Connection Conn = DBconn.openConn();
				Statement Stat = Conn.createStatement();

				String SQL_Command = "SELECT Balance FROM SavingAccount WHERE SavingAccountNumber = '"+SavingAccountNumber+"' AND CustomerID= '"+C_ID+"' ";
				logger.debug("Executing withdrawal query for account: " + BankLogger.maskAccountNumber(SavingAccountNumber));
				ResultSet rslt = Stat.executeQuery(SQL_Command);
				while (rslt.next())
				{
					Balance = rslt.getFloat(1);
				}
				if (Balance>=Amount) {
					Balance = Balance - Amount;
					SQL_Command = "UPDATE SavingAccount SET Balance = '"+Balance+"' WHERE  SavingAccountNumber = '"+SavingAccountNumber+"'";
					Stat.executeUpdate(SQL_Command);
					Stat.close();
					DBconn.closeConn();
					logger.logAudit(C_ID, "WITHDRAW_SAVING", "Withdrew " + BankLogger.maskAmount(Amount) + " from account " + BankLogger.maskAccountNumber(SavingAccountNumber));
					logger.logOperationSuccess("Withdraw", C_ID);
				} else {
					logger.warn("Insufficient balance for withdrawal. Requested: " + BankLogger.maskAmount(Amount) + ", Available: " + BankLogger.maskAmount(Balance));
					logger.logOperationFailure("Withdraw", C_ID, "Insufficient balance");
				}
			}
		}
		catch (java.sql.SQLException e){
			done = false;
			logger.logSQLException("Withdraw", e);
		}
		catch (java.lang.Exception e){
			done = false;
			logger.logException("Withdraw", e);
		}
		return done;
	}
}
