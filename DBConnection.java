/******************************************************************************
*	Program Author: Dr. Yongming Tang for CSCI 6810 Java and the Internet	  *
*	Date: September, 2012													  *
*******************************************************************************/

package com.mishra;

import java.util.*;
import java.sql.*;

/**
 * Utility class for managing JDBC database connections to Microsoft SQL Server.
 * <p>
 * Provides methods to open and close connections to the {@code JavaClass} database,
 * and a helper method to extract row data from a {@link ResultSet} into a {@link Vector}.
 * Each instance manages a single connection; a new instance should be created per
 * database operation (connection-per-operation pattern).
 * </p>
 *
 * <h3>Connection Details</h3>
 * <ul>
 *   <li><b>Driver:</b> {@code com.microsoft.sqlserver.jdbc.SQLServerDriver}</li>
 *   <li><b>URL:</b> {@code jdbc:sqlserver://127.0.0.1:1433;databaseName=JavaClass;integratedSecurity=true}</li>
 * </ul>
 *
 * <h3>Usage Example</h3>
 * <pre>{@code
 * DBConnection ToDB = new DBConnection();
 * Connection conn = ToDB.openConn();
 * Statement stmt = conn.createStatement();
 * ResultSet rs = stmt.executeQuery("SELECT * FROM Account");
 * // ... process results ...
 * stmt.close();
 * ToDB.closeConn();
 * }</pre>
 *
 * @see Account
 * @see CheckingAccount
 * @see SavingAccount
 * @see Transaction
 */
public class DBConnection {

    /** The active JDBC connection to the database. */
    private Connection connection;

    /** The JDBC URL specifying the database server, name, and authentication mode. */
    private String URL;

    /**
     * Constructs a new DBConnection instance with the default SQL Server URL.
     * <p>
     * The connection URL points to a local SQL Server instance at {@code 127.0.0.1:1433}
     * using the {@code JavaClass} database with Windows integrated security.
     * The connection is not opened until {@link #openConn()} is called.
     * </p>
     */
    public DBConnection() {
        //URL = "jdbc:odbc:JavaClass";
        URL ="jdbc:sqlserver://127.0.0.1:1433;databaseName=JavaClass;integratedSecurity=true;";//"user=tang;password=;
        connection = null;

    }

    /**
     * Opens a JDBC connection to the SQL Server database.
     * <p>
     * Loads the Microsoft SQL Server JDBC driver and establishes a connection
     * using the configured URL. If the connection fails, the connection field
     * is set to {@code null}.
     * </p>
     *
     * @return the established {@link Connection} object, or {@code null} if the
     *         connection could not be established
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
     * Closes the active database connection.
     * <p>
     * Releases the JDBC connection resources. Should be called after all
     * database operations are complete.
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
     * Iterates through each column of the current row using the provided
     * {@link ResultSetMetaData} to determine the column type, and adds
     * the appropriately-typed value to the returned Vector.
     * </p>
     *
     * <h4>Supported Column Types</h4>
     * <ul>
     *   <li>{@code VARCHAR} and {@code LONGVARCHAR} - stored as {@link String}</li>
     *   <li>{@code INTEGER} - stored as {@link Long}</li>
     *   <li>{@code DOUBLE} - stored as {@link Double}</li>
     *   <li>{@code FLOAT} - stored as {@link Float}</li>
     * </ul>
     *
     * @param rs   the {@link ResultSet} positioned at the current row to extract
     * @param rsmd the {@link ResultSetMetaData} describing the columns of the ResultSet
     * @return a {@link Vector} containing the values of the current row, one element per column
     * @throws SQLException if a database access error occurs while reading column values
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
