/******************************************************************************
*	Program Author: Kavita Mishra for CSCI 6810 Java and the Internet	      *
*	Date: September, 2018													  *
*	Updated: February, 2026 - Upgraded to Java 17                             *
*******************************************************************************/
package com.mishra;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;
import java.util.Vector;

public class Transaction {
	private String TransactionNumber;
	private final String TransactionType;
	private String TransactionTime;
	private String TransactionDate;
	private final String FromAccount;
	private final String ToAccount;
	private final String CustomerID;
	private final float Amount;
	private final String Startdate;
	private final String Enddate;
	private final Vector<Vector<String>> TransStore = new Vector<>();

	public Transaction(String AccountType, String Cust_ID, String Amt) {
		ToAccount = AccountType;
		CustomerID = Cust_ID;
		Amount = Float.parseFloat(Amt);
		FromAccount = null;
		TransactionType = null;
		Startdate = null;
		Enddate = null;
	}

	public Transaction(String ToAcc, String FromAcc, String Cust_ID, String Amt, String Trans_type) {
		ToAccount = ToAcc;
		FromAccount = FromAcc;
		CustomerID = Cust_ID;
		TransactionType = Trans_type;
		Amount = Float.parseFloat(Amt);
		Startdate = null;
		Enddate = null;
	}

	public Transaction(String SD, String ED) {
		Startdate = SD;
		Enddate = ED;
		ToAccount = null;
		FromAccount = null;
		CustomerID = null;
		TransactionType = null;
		Amount = -1;
	}

	public String recordTransaction() {
		boolean done = true;
		try {
			if (done) {
				DBConnection ToDB = new DBConnection();
				Connection DBConn = ToDB.openConn();
				Statement Stmt = DBConn.createStatement();
				String SQL_Command;
				while (done) {
					Random rand = new Random();
					int n = rand.nextInt(9999) + 1000;
					TransactionNumber = Integer.toString(n);
					SQL_Command = "SELECT TransactionNumber FROM Transactions WHERE TransactionNumber ='" + TransactionNumber + "'";
					ResultSet Rslt = Stmt.executeQuery(SQL_Command);
					done = Rslt.next();
				}
				if (!done) {
					LocalTime nowTime = LocalTime.now();
					LocalDate nowDate = LocalDate.now();
					DateTimeFormatter formatterTime = DateTimeFormatter.ofPattern("HH:mm:ss");
					DateTimeFormatter formatterDate = DateTimeFormatter.ofPattern("yyyy-MM-dd");
					TransactionTime = nowTime.format(formatterTime);
					TransactionDate = nowDate.format(formatterDate);
					SQL_Command = "INSERT INTO Transactions(TransactionNumber, TransactionType, TransactionAmount, TransactionTime, TransactionDate, FromAccount, ToAccount, CustomerID)" +
							" VALUES ('" + TransactionNumber + "','" + TransactionType + "','" + Amount + "','" + TransactionTime + "', '" + TransactionDate + "', '" + FromAccount + "', '" + ToAccount + "', '" + CustomerID + "')";
					Stmt.executeUpdate(SQL_Command);
				}
				Stmt.close();
				ToDB.closeConn();
			}
		} catch (SQLException e) {
			System.out.println("SQLException: " + e);
			while (e != null) {
				System.out.println("SQLState: " + e.getSQLState());
				System.out.println("Message: " + e.getMessage());
				System.out.println("Vendor: " + e.getErrorCode());
				e = e.getNextException();
				System.out.println("");
			}
		} catch (Exception e) {
			System.out.println("Exception: " + e);
			e.printStackTrace();
		}
		return TransactionNumber;
	}

	public Vector<Vector<String>> searchTransaction(String UName) {
		try {
			boolean done = !Startdate.isEmpty() && !Enddate.isEmpty();
			if (done) {
				DBConnection ToDB = new DBConnection();
				Connection DBConn = ToDB.openConn();
				Statement Stmt = DBConn.createStatement();
				String SQL_Command = "SELECT * FROM Transactions WHERE TransactionDate BETWEEN '" + Startdate + "' AND '" + Enddate + "'";
				ResultSet Rslt = Stmt.executeQuery(SQL_Command);
				while (Rslt.next()) {
					Vector<String> Column_Names = new Vector<>();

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
				Stmt.close();
				ToDB.closeConn();
			}
		} catch (SQLException e) {
			System.out.println("SQLException: " + e);
			while (e != null) {
				System.out.println("SQLState: " + e.getSQLState());
				System.out.println("Message: " + e.getMessage());
				System.out.println("Vendor: " + e.getErrorCode());
				e = e.getNextException();
				System.out.println("");
			}
		} catch (Exception e) {
			System.out.println("Exception: " + e);
			e.printStackTrace();
		}
		return TransStore;
	}
}
