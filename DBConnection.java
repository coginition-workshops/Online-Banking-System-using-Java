/******************************************************************************
*	Program Author: Dr. Yongming Tang for CSCI 6810 Java and the Internet	  *
*	Date: September, 2012													  *
*******************************************************************************/

package com.mishra;

import java.util.*;
import java.sql.*;

/**
 * Utility class for managing JDBC connections to the Microsoft SQL Server database.
 * <p>
 * Provides methods to open and close database connections, as well as a helper
 * method to extract individual rows from a {@link ResultSet}. This class is used
 * by all entity classes ({@link Account}, {@link CheckingAccount}, {@link SavingAccount},
 * {@link Transaction}) to perform database operations.
 * </p>
 *
 * <h3>Connection Details</h3>
 * <ul>
 *   <li><b>Driver:</b> {@code com.microsoft.sqlserver.jdbc.SQLServerDriver}</li>
 *   <li><b>URL:</b> {@code jdbc:sqlserver://127.0.0.1:1433;databaseName=JavaClass}</li>
 *   <li><b>Authentication:</b> Windows Integrated Security</li>
 * </ul>
 *
 * <h3>Usage Pattern</h3>
 * <pre>
 *   DBConnection ToDB = new DBConnection();
 *   Connection conn = ToDB.openConn();
 *   // ... perform SQL operations ...
 *   ToDB.closeConn();
 * </pre>
 *
 * <p><b>Note:</b> Each operation creates and destroys its own connection (no connection pooling).</p>
 *
 * @see Account
 * @see CheckingAccount
 * @see SavingAccount
 * @see Transaction
 */
public class DBConnection {

    /** The active JDBC connection instance. */
    private Connection connection;

    /** The JDBC connection URL pointing to the SQL Server database. */
    private String URL;

    /**
     * Constructs a new DBConnection with the default SQL Server connection URL.
     * <p>
     * The connection URL targets a local SQL Server instance at {@code 127.0.0.1:1433}
     * using the database named {@code JavaClass} with integrated (Windows) security.
     * </p>
     */
    public DBConnection() {
        //URL = "jdbc:odbc:JavaClass";
        URL ="jdbc:sqlserver://127.0.0.1:1433;databaseName=JavaClass;integratedSecurity=true;";//"user=tang;password=;
        connection = null;

    }

    /**
     * Opens a new JDBC connection to the SQL Server database.
     * <p>
     * Loads the SQL Server JDBC driver and establishes a connection using the
     * configured URL. If the connection fails, {@code null} is returned.
     * </p>
     *
     * @return a {@link Connection} object if successful; {@code null} if the connection fails
     */
    public Connection openConn() {
        try {
            //Class.forName("sun.jdbc.odbc.JdbcOdbcDriver");
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
            connection = DriverManager.getConnection(URL);
            //connection = DriverManager.getConnection(URL, "tang", "xxxxxx");
        }
        catch ( Exception e ) {
            e.printStackTrace();
            connection = null;
        }
        return connection;
    }

    /**
     * Closes the current database connection.
     * <p>
     * Releases the JDBC connection resources. Should be called after all database
     * operations are complete to avoid resource leaks.
     * </p>
     */
    public void closeConn() {
        try {
            connection.close();
        }
        catch( Exception e ) {
           System.err.println ("Can't close the database connection.");
        }
    }

    /**
     * Extracts the current row from a {@link ResultSet} into a {@link Vector}.
     * <p>
     * Iterates through each column of the current row and adds the value to a
     * Vector based on the column's SQL type. Supported types include:
     * </p>
     * <ul>
     *   <li>{@code VARCHAR} / {@code LONGVARCHAR} - stored as String</li>
     *   <li>{@code INTEGER} - stored as Long</li>
     *   <li>{@code DOUBLE} - stored as Double</li>
     *   <li>{@code FLOAT} - stored as Float</li>
     * </ul>
     *
     * @param rs   the ResultSet positioned at the row to extract
     * @param rsmd the ResultSetMetaData describing the columns of the ResultSet
     * @return a Vector containing the values of the current row
     * @throws SQLException if a database access error occurs
     */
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
