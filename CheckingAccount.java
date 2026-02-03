/******************************************************************************
*	Program Author: Dr. Yongming Tang for CSCI 6810 Java and the Internet	  *
*	Date: October, 2013													      *
*******************************************************************************/
package com.mishra;

import java.lang.*;
import java.sql.*;
import com.mishra.*;

public class CheckingAccount
{
	private static final BankLogger logger = new BankLogger(CheckingAccount.class);
	private String CheckingAccountNumber, CustomerName, CustomerID;
	private float Balance = -1, Amount = -1;

		public CheckingAccount(String CA_Num, String Cust_Name, String Cust_ID, String Amt) { //Constructor One with three parameters
		CheckingAccountNumber = CA_Num;
		CustomerName = Cust_Name;
		CustomerID = Cust_ID;
		//Balance = Float.parseFloat(Bal);
		Amount = Float.parseFloat(Amt);
	}



	public CheckingAccount(String CA_Num) { //Constructor Two with one parameter
		CheckingAccountNumber = CA_Num;
	}
	public CheckingAccount() { //Constructor with no parameters for fetching the account no.
		}


    public boolean openAcct() {
		logger.logOperationStart("openAcct", CustomerID);
		boolean done = false;
		try {
			if (!done) {
				DBConnection ToDB = new DBConnection();
				Connection DBConn = ToDB.openConn();
				Statement Stmt = DBConn.createStatement();
				String SQL_Command = "SELECT CheckingAccountNumber FROM CheckingAccount WHERE CheckingAccountNumber ='"+CheckingAccountNumber+"'";
				ResultSet Rslt = Stmt.executeQuery(SQL_Command);
				done = !Rslt.next();
				if (done) {
					SQL_Command = "INSERT INTO CheckingAccount(CheckingAccountNumber, CustomerName, Balance, CustomerID)"+
					              " VALUES ('"+CheckingAccountNumber+"','"+CustomerName+"',"+Amount+", '"+CustomerID+"')";
					Stmt.executeUpdate(SQL_Command);
					logger.logAudit(CustomerID, "CHECKING_ACCOUNT_OPENED", "Account " + BankLogger.maskAccountNumber(CheckingAccountNumber) + " opened with initial deposit " + BankLogger.maskAmount(Amount));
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
		logger.debug("Fetching checking account number for customer: " + C_ID);
		try {
			DBConnection ToDB = new DBConnection();
			Connection DBConn = ToDB.openConn();
			Statement Stmt = DBConn.createStatement();
			String SQL_Command = "SELECT CheckingAccountNumber FROM CheckingAccount WHERE CustomerID ='"+C_ID+"'";
			ResultSet Rslt = Stmt.executeQuery(SQL_Command);

			while (Rslt.next()) {
				CheckingAccountNumber = Rslt.getString("CheckingAccountNumber");
			}
			Stmt.close();
			ToDB.closeConn();
			logger.debug("Found checking account: " + BankLogger.maskAccountNumber(CheckingAccountNumber));
		}
		catch(java.sql.SQLException e)
		{
			logger.logSQLException("getAccno", e);
		}
		return CheckingAccountNumber;
	}
    public float getBalance() {
		logger.debug("Fetching balance for checking account: " + BankLogger.maskAccountNumber(CheckingAccountNumber));
		try {
			DBConnection ToDB = new DBConnection();
			Connection DBConn = ToDB.openConn();
			Statement Stmt = DBConn.createStatement();
			String SQL_Command = "SELECT Balance FROM CheckingAccount WHERE CheckingAccountNumber ='"+CheckingAccountNumber+"'";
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

    public float getBalance(String ChkAcctNumber) {
		logger.debug("Fetching balance for checking account: " + BankLogger.maskAccountNumber(ChkAcctNumber));
		try {
			DBConnection ToDB = new DBConnection();
			Connection DBConn = ToDB.openConn();
			Statement Stmt = DBConn.createStatement();
			String SQL_Command = "SELECT Balance FROM CheckingAccount WHERE CheckingAccountNumber ='"+ChkAcctNumber+"'";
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
		boolean done= !CheckingAccountNumber.equals("") && !CustomerID.equals("");

		if (!done) {
			logger.logOperationFailure("deposit", C_ID, "Invalid account number or customer ID");
			return done;
		}

		try{
			if(done){
				DBConnection DBconn = new DBConnection();
				Connection conn = DBconn.openConn();
				Statement stat = conn.createStatement();
				String SQL_Command = "SELECT Balance FROM CheckingAccount WHERE CheckingAccountNumber = '"+CheckingAccountNumber+"' AND CustomerID ='"+C_ID+"'";
				logger.debug("Executing deposit query for account: " + BankLogger.maskAccountNumber(CheckingAccountNumber));
				ResultSet reslt = stat.executeQuery(SQL_Command);

				while (reslt.next()) {
					Balance = reslt.getFloat(1);
				}
				Balance = Balance + Amount;
				SQL_Command = "UPDATE CheckingAccount SET Balance = '" + Balance + "' WHERE CheckingAccountNumber = '"+CheckingAccountNumber+"'";
				stat.executeUpdate(SQL_Command);
				stat.close();
				DBconn.closeConn();
				logger.logAudit(C_ID, "DEPOSIT_CHECKING", "Deposited " + BankLogger.maskAmount(Amount) + " to account " + BankLogger.maskAccountNumber(CheckingAccountNumber));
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
		boolean done = !CheckingAccountNumber.equals("") && !CustomerID.equals("");

		if (!done) {
			logger.logOperationFailure("Withdraw", C_ID, "Invalid account number or customer ID");
			return done;
		}

		try{
			if(done){
				DBConnection DBconn = new DBConnection();
				Connection Conn = DBconn.openConn();
				Statement Stat = Conn.createStatement();
				String SQL_Command = "SELECT Balance FROM CheckingAccount WHERE CheckingAccountNumber = '"+CheckingAccountNumber+"' AND CustomerID= '"+C_ID+"' ";
				logger.debug("Executing withdrawal query for account: " + BankLogger.maskAccountNumber(CheckingAccountNumber));
				ResultSet rslt = Stat.executeQuery(SQL_Command);
				while (rslt.next()) {
					Balance = rslt.getFloat(1);
				}
				if (Balance>=Amount) {
					Balance = Balance - Amount;
					SQL_Command = "UPDATE CheckingAccount SET Balance = '"+Balance+"' WHERE  CheckingAccountNumber = '"+CheckingAccountNumber+"'";
					Stat.executeUpdate(SQL_Command);
					Stat.close();
					DBconn.closeConn();
					logger.logAudit(C_ID, "WITHDRAW_CHECKING", "Withdrew " + BankLogger.maskAmount(Amount) + " from account " + BankLogger.maskAccountNumber(CheckingAccountNumber));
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
