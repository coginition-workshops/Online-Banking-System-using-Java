/******************************************************************************
*	Program Author: Dr. Yongming Tang for CSCI 6810 Java and the Internet	  *
*	Date: September, 2012													  *
*******************************************************************************/

package com.mishra;

import java.util.*;
import java.sql.*;

public class DBConnection {

    private Connection connection;
    private String URL;
    private String username;
    private String password;
    
    private static String testUrl = null;
    private static String testUsername = null;
    private static String testPassword = null;

    public DBConnection() {
        if (testUrl != null) {
            URL = testUrl;
            username = testUsername;
            password = testPassword;
        } else {
            URL = "jdbc:sqlserver://127.0.0.1:1433;databaseName=JavaClass;integratedSecurity=true;";
            username = null;
            password = null;
        }
        connection = null;
    }
    
    public static void setTestConnection(String url, String user, String pass) {
        testUrl = url;
        testUsername = user;
        testPassword = pass;
    }
    
    public static void clearTestConnection() {
        testUrl = null;
        testUsername = null;
        testPassword = null;
    }

    public Connection openConn() {
        try {
            if (testUrl != null) {
                Class.forName("org.h2.Driver");
                connection = DriverManager.getConnection(URL, username, password);
            } else {
                Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
                connection = DriverManager.getConnection(URL);
            }
        }
        catch ( Exception e ) {
            e.printStackTrace();
            connection = null;
        }
        return connection;
    }

    public void closeConn() {
        try {
            connection.close();
        }
        catch( Exception e ) {
           System.err.println ("Can't close the database connection.");
        }
    }

     public Vector getNextRow(ResultSet rs,ResultSetMetaData rsmd) throws SQLException
	 {
	     Vector currentRow = new Vector();

	     for(int i=1;i<=rsmd.getColumnCount();i++)
	         switch(rsmd.getColumnType(i))
	         {
	              case Types.VARCHAR:
	              case Types.LONGVARCHAR:
	                   currentRow.addElement(rs.getString(i));
	                   break;
	              case Types.INTEGER:
	                   currentRow.addElement(new Long(rs.getLong(i)));
	                   break;
	              case Types.DOUBLE:
	              	   currentRow.addElement(new Double(rs.getDouble(i)));
	                   break;
	              case Types.FLOAT:
	              	   currentRow.addElement(new Float(rs.getFloat(i)));
	                   break;
	              default:
	                   System.out.println("Type was: "+ rsmd.getColumnTypeName(i));
	          }

	          return currentRow;
    }
}
