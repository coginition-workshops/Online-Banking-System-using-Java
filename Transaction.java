/******************************************************************************
*	Program Author: Kavita Mishra for CSCI 6810 Java and the Internet	  *
*	Date: September, 2018													      *
*******************************************************************************/
package com.mishra;

import java.lang.*;
import java.sql.*;
import java.util.Random;
import java.time.format.DateTimeFormatter;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.LocalDate;
import java.util.*;
import com.mishra.*;

public class Transaction
{
	private static final BankLogger logger = new BankLogger(Transaction.class);
	private String TransactionNumber, TransactionType, TransactionTime, TransactionDate, FromAccount, ToAccount, CustomerID;
	private float Amount = -1;
	private String Startdate, Enddate;
	private Vector TransStore = new Vector();



	public Transaction(String AccountType, String Cust_ID, String Amt){
		ToAccount = AccountType;
		CustomerID = Cust_ID;
		Amount = Float.parseFloat(Amt);
}

	public Transaction(String ToAcc, String FromAcc, String Cust_ID, String Amt, String Trans_type) { //Constructor One with four parameters
		ToAccount = ToAcc;
		FromAccount = FromAcc;
		CustomerID = Cust_ID;
		TransactionType = Trans_type;
		Amount = Float.parseFloat(Amt);
	}
	public Transaction(String SD, String ED){

			Startdate = SD;
			Enddate = ED;
		}


	public String recordTransaction() {
		logger.logOperationStart("recordTransaction", CustomerID);
		boolean done = true;
		try {
			if (done) {
				DBConnection ToDB = new DBConnection();
				Connection DBConn = ToDB.openConn();
				Statement Stmt = DBConn.createStatement();
				String SQL_Command;
				while(done) {
					Random rand = new Random();
					int n = rand.nextInt(9999) + 1000;
					TransactionNumber = Integer.toString(n);
					SQL_Command = "SELECT TransactionNumber FROM Transactions WHERE TransactionNumber ='"+TransactionNumber+"'";
					ResultSet Rslt = Stmt.executeQuery(SQL_Command);
					done = Rslt.next();
				}
				if (!done) {
					LocalTime nowTime = java.time.LocalTime.now();
					LocalDate nowDate = java.time.LocalDate.now();
					DateTimeFormatter formatterTime = DateTimeFormatter.ofPattern("HH:mm:ss");
					DateTimeFormatter formatterDate = DateTimeFormatter.ofPattern("yyyy-MM-dd");
					TransactionTime = nowTime.format(formatterTime);
					TransactionDate = nowDate.format(formatterDate);
					SQL_Command = "INSERT INTO Transactions(TransactionNumber, TransactionType, TransactionAmount, TransactionTime, TransactionDate, FromAccount, ToAccount, CustomerID)"+
					              " VALUES ('"+TransactionNumber+"','"+TransactionType+"','"+Amount+"','"+TransactionTime+"', '"+TransactionDate+"', '"+FromAccount+"', '"+ToAccount+"', '"+CustomerID+"')";
					Stmt.executeUpdate(SQL_Command);
					logger.logAudit(CustomerID, "TRANSACTION_RECORDED", "Transaction " + TransactionNumber + " recorded: Type=" + TransactionType + ", Amount=" + BankLogger.maskAmount(Amount));
					logger.logOperationSuccess("recordTransaction", CustomerID);
				}
				Stmt.close();
				ToDB.closeConn();
			}
		}
		catch(java.sql.SQLException e)
		{
			done = false;
			logger.logSQLException("recordTransaction", e);
		}
		catch (java.lang.Exception e)
		{
			done = false;
			logger.logException("recordTransaction", e);
		}
		return TransactionNumber;
	}
	public Vector searchTransaction(String UName){
		logger.logOperationStart("searchTransaction", UName);
		logger.debug("Searching transactions from " + Startdate + " to " + Enddate);
		boolean done;

		try {
			done = !Startdate.equals("") && !Enddate.equals("");
			DBConnection ToDB = new DBConnection();
			Connection DBConn = ToDB.openConn();
			Statement Stmt = DBConn.createStatement();
			String SQL_Command = "SELECT * FROM Transactions WHERE TransactionDate BETWEEN '"+Startdate+ "' AND '"+Enddate+ "'";
			ResultSet Rslt = Stmt.executeQuery(SQL_Command);
			int count = 0;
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
				count++;
			}
			logger.info("Transaction search completed. Found " + count + " transactions for date range " + Startdate + " to " + Enddate);
			logger.logOperationSuccess("searchTransaction", UName);
		}
		catch(SQLException e)
		{
			logger.logSQLException("searchTransaction", e);
		}
		catch (Exception e)
		{
			logger.logException("searchTransaction", e);
		}
		return TransStore;
	}
}
