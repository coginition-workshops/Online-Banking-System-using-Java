/******************************************************************************
*	Program Author: Dr. Yongming Tang for CSCI 6810 Java and the Internet	  *
*	Date: September, 2012													  *
*******************************************************************************/

package com.mishra;

import java.util.*;
import java.sql.*;

public class DBConnection {

    private static final BankLogger logger = new BankLogger(DBConnection.class);
    private Connection connection;
    private String URL;

    public DBConnection() {
        URL ="jdbc:sqlserver://127.0.0.1:1433;databaseName=JavaClass;integratedSecurity=true;";
        connection = null;
    }

    public Connection openConn() {
        long startTime = System.currentTimeMillis();
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
            connection = DriverManager.getConnection(URL);
            long duration = System.currentTimeMillis() - startTime;
            logger.debug("Database connection opened in " + duration + "ms");
        }
        catch ( Exception e ) {
            logger.error("Failed to open database connection: " + e.getMessage(), e);
            connection = null;
        }
        return connection;
    }

    public void closeConn() {
        try {
            connection.close();
            logger.debug("Database connection closed");
        }
        catch( Exception e ) {
            logger.error("Failed to close database connection: " + e.getMessage());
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
                      logger.debug("Unhandled column type: " + rsmd.getColumnTypeName(i));
             }

        return currentRow;
    }
}
