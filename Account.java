/******************************************************************************
*	Program Author: Kavita Mishra for CSCI 6810 Java and the Internet	  *
*	Date: September, 2018													  *
*******************************************************************************/

package com.mishra;

import java.sql.*;

public class Account
{
	private String Username, Password, Password1, Name;
	private String lastError;

	public Account(String UN, String PassW, String PassW1, String NM) {
		Username = UN != null ? UN : "";
		Password = PassW != null ? PassW : "";
		Password1 = PassW1 != null ? PassW1 : "";
		Name = NM != null ? NM : "";
		lastError = "";
	}

	public Account(String UN, String PassW) {
		Username = UN != null ? UN : "";
		Password = PassW != null ? PassW : "";
		Name = "";
		lastError = "";
	}

	public String getLastError() {
		return lastError;
	}

    public boolean signUp() {
		boolean done = !Username.equals("") && !Password.equals("") && !Password1.equals("") && Password.equals(Password1);
		if (!done) {
			lastError = "Invalid input: Username, password required, and passwords must match";
			return false;
		}

	DBConnection ToDB = null;
		PreparedStatement checkStmt = null;
		PreparedStatement insertStmt = null;
		ResultSet Rslt = null;

		try {
			ToDB = new DBConnection();
			Connection DBConn = ToDB.openConn();
			if (DBConn == null) {
				lastError = "Unable to connect to database. Please try again later.";
				return false;
			}

			checkStmt = DBConn.prepareStatement("SELECT Username FROM Account WHERE Username = ?");
			checkStmt.setString(1, Username);
			Rslt = checkStmt.executeQuery();
			
			if (Rslt.next()) {
				lastError = "Username already exists";
				done = false;
			} else {
				insertStmt = DBConn.prepareStatement("INSERT INTO Account(Username, Password, Name) VALUES (?, ?, ?)");
				insertStmt.setString(1, Username);
				insertStmt.setString(2, Password);
				insertStmt.setString(3, Name);
				insertStmt.executeUpdate();
				done = true;
			}
		}
		catch(SQLException e) {
			done = false;
			lastError = "Database error during sign up: " + e.getMessage();
			logSQLException(e);
		}
		catch (Exception e) {
			done = false;
			lastError = "Unexpected error during sign up: " + e.getMessage();
			System.err.println("Exception: " + e);
			e.printStackTrace();
		}
		finally {
			DBConnection.closeQuietly(Rslt);
			DBConnection.closeQuietly(checkStmt);
			DBConnection.closeQuietly(insertStmt);
			if (ToDB != null) {
				ToDB.closeConn();
			}
		}
		return done;
	}

	public String signIn() {
		if (Username == null || Username.equals("") || Password == null || Password.equals("")) {
			lastError = "Username and password are required";
			return "";
		}

		DBConnection ToDB = null;
		PreparedStatement pstmt = null;
		ResultSet Rslt = null;
		String resultName = "";

		try {
			ToDB = new DBConnection();
			Connection DBConn = ToDB.openConn();
			if (DBConn == null) {
				lastError = "Unable to connect to database. Please try again later.";
				return "";
			}

			pstmt = DBConn.prepareStatement("SELECT Name FROM Account WHERE Username = ? AND Password = ?");
			pstmt.setString(1, Username);
			pstmt.setString(2, Password);
			Rslt = pstmt.executeQuery();
			
			if (Rslt.next()) {
				resultName = Rslt.getString(1);
				if (resultName == null) {
					resultName = "";
				}
			} else {
				lastError = "Invalid username or password";
			}
		}
		catch(SQLException e) {
			lastError = "Database error during sign in: " + e.getMessage();
			logSQLException(e);
			resultName = "";
		}
		catch (Exception e) {
			lastError = "Unexpected error during sign in: " + e.getMessage();
			System.err.println("Exception: " + e);
			e.printStackTrace();
			resultName = "";
		}
		finally {
			DBConnection.closeQuietly(Rslt);
			DBConnection.closeQuietly(pstmt);
			if (ToDB != null) {
				ToDB.closeConn();
			}
		}
		return resultName;
	}

	public boolean changePassword(String NewPassword) {
		if (NewPassword == null || NewPassword.equals("")) {
			lastError = "New password cannot be empty";
			return false;
		}

		DBConnection ToDB = null;
		PreparedStatement checkStmt = null;
		PreparedStatement updateStmt = null;
		ResultSet Rslt = null;
		boolean done = false;

		try {
			ToDB = new DBConnection();
			Connection DBConn = ToDB.openConn();
			if (DBConn == null) {
				lastError = "Unable to connect to database. Please try again later.";
				return false;
			}

			checkStmt = DBConn.prepareStatement("SELECT * FROM Account WHERE Username = ? AND Password = ?");
			checkStmt.setString(1, Username);
			checkStmt.setString(2, Password);
			Rslt = checkStmt.executeQuery();
			
			if (Rslt.next()) {
				updateStmt = DBConn.prepareStatement("UPDATE Account SET Password = ? WHERE Username = ?");
				updateStmt.setString(1, NewPassword);
				updateStmt.setString(2, Username);
				updateStmt.executeUpdate();
				done = true;
			} else {
				lastError = "Current password is incorrect";
			}
		}
		catch(SQLException e) {
			done = false;
			lastError = "Database error during password change: " + e.getMessage();
			logSQLException(e);
		}
		catch (Exception e) {
			done = false;
			lastError = "Unexpected error during password change: " + e.getMessage();
			System.err.println("Exception: " + e);
			e.printStackTrace();
		}
		finally {
			DBConnection.closeQuietly(Rslt);
			DBConnection.closeQuietly(checkStmt);
			DBConnection.closeQuietly(updateStmt);
			if (ToDB != null) {
				ToDB.closeConn();
			}
		}
		return done;
	}

	private void logSQLException(SQLException e) {
		System.err.println("SQLException: " + e);
		while (e != null) {
			System.err.println("SQLState: " + e.getSQLState());
			System.err.println("Message: " + e.getMessage());
			System.err.println("Vendor: " + e.getErrorCode());
			e = e.getNextException();
		}
	}
}
