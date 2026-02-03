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

public class Account {
	private final String Username;
	private final String Password;
	private final String Password1;
	private String Name;

	public Account(String UN, String PassW, String PassW1, String NM) {
		Username = UN;
		Password = PassW;
		Password1 = PassW1;
		Name = NM;
	}

	public Account(String UN, String PassW) {
		Username = UN;
		Password = PassW;
		Password1 = null;
		Name = null;
	}

	public boolean signUp() {
		boolean done = !Username.isEmpty() && !Password.isEmpty() && !Password1.isEmpty() && Password.equals(Password1);
		try {
			if (done) {
				DBConnection ToDB = new DBConnection();
				Connection DBConn = ToDB.openConn();
				Statement Stmt = DBConn.createStatement();
				String SQL_Command = "SELECT Username FROM Account WHERE Username ='" + Username + "'";
				ResultSet Rslt = Stmt.executeQuery(SQL_Command);
				done = !Rslt.next();
				if (done) {
					SQL_Command = "INSERT INTO Account(Username, Password, Name) VALUES ('" + Username + "','" + Password + "','" + Name + "')";
					Stmt.executeUpdate(SQL_Command);
				}
				Stmt.close();
				ToDB.closeConn();
			}
		} catch (SQLException e) {
			done = false;
			System.out.println("SQLException: " + e);
			while (e != null) {
				System.out.println("SQLState: " + e.getSQLState());
				System.out.println("Message: " + e.getMessage());
				System.out.println("Vendor: " + e.getErrorCode());
				e = e.getNextException();
				System.out.println("");
			}
		} catch (Exception e) {
			done = false;
			System.out.println("Exception: " + e);
			e.printStackTrace();
		}
		return done;
	}

	public String signIn() {
		boolean done = !Username.isEmpty() && !Password.isEmpty();
		try {
			if (done) {
				DBConnection ToDB = new DBConnection();
				Connection DBConn = ToDB.openConn();
				Statement Stmt = DBConn.createStatement();
				String SQL_Command = "SELECT Name FROM Account WHERE Username ='" + Username + "'AND Password ='" + Password + "'";
				ResultSet Rslt = Stmt.executeQuery(SQL_Command);
				done = Rslt.next();
				if (done) {
					Name = Rslt.getString(1);
				}
				Stmt.close();
				ToDB.closeConn();
			}
		} catch (SQLException e) {
			done = false;
			System.out.println("SQLException: " + e);
			while (e != null) {
				System.out.println("SQLState: " + e.getSQLState());
				System.out.println("Message: " + e.getMessage());
				System.out.println("Vendor: " + e.getErrorCode());
				e = e.getNextException();
				System.out.println("");
			}
		} catch (Exception e) {
			done = false;
			System.out.println("Exception: " + e);
			e.printStackTrace();
		}
		return Name;
	}

	public boolean changePassword(String NewPassword) {
		boolean done = false;
		try {
			DBConnection ToDB = new DBConnection();
			Connection DBConn = ToDB.openConn();
			Statement Stmt = DBConn.createStatement();
			String SQL_Command = "SELECT * FROM Account WHERE Username ='" + Username + "'AND Password ='" + Password + "'";
			ResultSet Rslt = Stmt.executeQuery(SQL_Command);
			if (Rslt.next()) {
				SQL_Command = "UPDATE Account SET Password='" + NewPassword + "' WHERE Username ='" + Username + "'";
				Stmt.executeUpdate(SQL_Command);
				Stmt.close();
				ToDB.closeConn();
				done = true;
			}
		} catch (SQLException e) {
			done = false;
			System.out.println("SQLException: " + e);
			while (e != null) {
				System.out.println("SQLState: " + e.getSQLState());
				System.out.println("Message: " + e.getMessage());
				System.out.println("Vendor: " + e.getErrorCode());
				e = e.getNextException();
				System.out.println("");
			}
		} catch (Exception e) {
			done = false;
			System.out.println("Exception: " + e);
			e.printStackTrace();
		}
		return done;
	}
}
