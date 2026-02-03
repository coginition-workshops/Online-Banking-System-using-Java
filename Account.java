/******************************************************************************
*	Program Author: Kavita Mishra for CSCI 6810 Java and the Internet	  *
*	Date: September, 2018													  *
*	Security fixes applied: SQL Injection prevention, Password hashing       *
*******************************************************************************/

package com.mishra;

import java.lang.*;
import java.sql.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import com.mishra.*;

public class Account
{
	private String Username, Password, Password1, Name;

	public Account(String UN, String PassW, String PassW1, String NM) {
		Username = UN;
		Password = PassW;
		Password1 = PassW1;
		Name = NM;
	}

	public Account(String UN, String PassW) {
		Username = UN;
		Password = PassW;
	}

	private static String hashPassword(String password, String salt) {
		try {
			MessageDigest md = MessageDigest.getInstance("SHA-256");
			md.update(salt.getBytes());
			byte[] hashedPassword = md.digest(password.getBytes());
			return Base64.getEncoder().encodeToString(hashedPassword);
		} catch (NoSuchAlgorithmException e) {
			throw new RuntimeException("SHA-256 algorithm not available", e);
		}
	}

	private static String generateSalt() {
		SecureRandom random = new SecureRandom();
		byte[] salt = new byte[16];
		random.nextBytes(salt);
		return Base64.getEncoder().encodeToString(salt);
	}

    public boolean signUp() {
		boolean done = !Username.equals("") && !Password.equals("") && !Password1.equals("") && Password.equals(Password1);
		
		if (!isValidInput(Username) || !isValidInput(Name)) {
			return false;
		}
		
		Connection DBConn = null;
		PreparedStatement checkStmt = null;
		PreparedStatement insertStmt = null;
		ResultSet Rslt = null;
		
		try {
		    if (done) {
		        DBConnection ToDB = new DBConnection();
		        DBConn = ToDB.openConn();
		        
		        String checkSQL = "SELECT Username FROM Account WHERE Username = ?";
		        checkStmt = DBConn.prepareStatement(checkSQL);
		        checkStmt.setString(1, Username);
		        Rslt = checkStmt.executeQuery();
		        done = done && !Rslt.next();
		        
		        if (done) {
		        	String salt = generateSalt();
		        	String hashedPassword = hashPassword(Password, salt);
		        	String insertSQL = "INSERT INTO Account(Username, Password, Salt, Name) VALUES (?, ?, ?, ?)";
		        	insertStmt = DBConn.prepareStatement(insertSQL);
		        	insertStmt.setString(1, Username);
		        	insertStmt.setString(2, hashedPassword);
		        	insertStmt.setString(3, salt);
		        	insertStmt.setString(4, Name);
		        	insertStmt.executeUpdate();
			    }
			}
		}
	    catch(java.sql.SQLException e)
	    {
	    	done = false;
			System.err.println("Database error during signup");
	    }
	    catch (java.lang.Exception e)
	    {
	    	done = false;
			System.err.println("Error during signup");
	    }
	    finally {
	    	closeQuietly(Rslt);
	    	closeQuietly(checkStmt);
	    	closeQuietly(insertStmt);
	    	closeQuietly(DBConn);
	    }
	    return done;
	}

	public String signIn()
	{
		boolean done = !Username.equals("") && !Password.equals("");
		Connection DBConn = null;
		PreparedStatement stmt = null;
		ResultSet Rslt = null;
		
		try
		{
		    if (done)
		    {
		        DBConnection ToDB = new DBConnection();
		        DBConn = ToDB.openConn();
		        
		        String SQL = "SELECT Name, Password, Salt FROM Account WHERE Username = ?";
		        stmt = DBConn.prepareStatement(SQL);
		        stmt.setString(1, Username);
		        Rslt = stmt.executeQuery();
		        
		        if (Rslt.next())
		        {
		        	String storedHash = Rslt.getString("Password");
		        	String salt = Rslt.getString("Salt");
		        	String inputHash = hashPassword(Password, salt);
		        	
		        	if (storedHash.equals(inputHash)) {
		        		Name = Rslt.getString("Name");
		        	} else {
		        		Name = "";
		        	}
			    } else {
			    	Name = "";
			    }
			}

	    }
	    catch(java.sql.SQLException e)
	    {
	    	done = false;
			System.err.println("Database error during signin");
	    }
	    catch (java.lang.Exception e)
	    {
	    	done = false;
			System.err.println("Error during signin");
	    }
	    finally {
	    	closeQuietly(Rslt);
	    	closeQuietly(stmt);
	    	closeQuietly(DBConn);
	    }
	    return Name;
	}

	public boolean changePassword(String NewPassword) {
		boolean done = false;
		
		if (!isValidInput(NewPassword)) {
			return false;
		}
		
		Connection DBConn = null;
		PreparedStatement checkStmt = null;
		PreparedStatement updateStmt = null;
		ResultSet Rslt = null;
		
		try {
		        DBConnection ToDB = new DBConnection();
		        DBConn = ToDB.openConn();
		        
		        String checkSQL = "SELECT Password, Salt FROM Account WHERE Username = ?";
		        checkStmt = DBConn.prepareStatement(checkSQL);
		        checkStmt.setString(1, Username);
		        Rslt = checkStmt.executeQuery();
		        
		        if (Rslt.next()) {
		        	String storedHash = Rslt.getString("Password");
		        	String oldSalt = Rslt.getString("Salt");
		        	String inputHash = hashPassword(Password, oldSalt);
		        	
		        	if (storedHash.equals(inputHash)) {
		        		String newSalt = generateSalt();
		        		String newHashedPassword = hashPassword(NewPassword, newSalt);
		        		
		        		String updateSQL = "UPDATE Account SET Password = ?, Salt = ? WHERE Username = ?";
		        		updateStmt = DBConn.prepareStatement(updateSQL);
		        		updateStmt.setString(1, newHashedPassword);
		        		updateStmt.setString(2, newSalt);
		        		updateStmt.setString(3, Username);
		        		updateStmt.executeUpdate();
		        		done = true;
		        	}
				}
		}
	    catch(java.sql.SQLException e)
	    {
	    	done = false;
			System.err.println("Database error during password change");
	    }
	    catch (java.lang.Exception e)
	    {
	    	done = false;
			System.err.println("Error during password change");
	    }
	    finally {
	    	closeQuietly(Rslt);
	    	closeQuietly(checkStmt);
	    	closeQuietly(updateStmt);
	    	closeQuietly(DBConn);
	    }
	    return done;
	}
	
	private static boolean isValidInput(String input) {
		if (input == null || input.trim().isEmpty()) {
			return false;
		}
		if (input.length() > 50) {
			return false;
		}
		return true;
	}
	
	private static void closeQuietly(AutoCloseable resource) {
		if (resource != null) {
			try {
				resource.close();
			} catch (Exception e) {
				System.err.println("Error closing resource");
			}
		}
	}
}
