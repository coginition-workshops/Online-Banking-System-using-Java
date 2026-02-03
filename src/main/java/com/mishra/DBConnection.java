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
    private static String defaultURL = "jdbc:sqlserver://127.0.0.1:1433;databaseName=JavaClass;integratedSecurity=true;";
    private static String driverClass = "com.microsoft.sqlserver.jdbc.SQLServerDriver";

    public DBConnection() {
        URL = defaultURL;
        connection = null;
    }

    public DBConnection(String customURL) {
        URL = customURL;
        connection = null;
    }

    public DBConnection(Connection conn) {
        this.connection = conn;
        this.URL = null;
    }

    public static void setDefaultURL(String url) {
        defaultURL = url;
    }

    public static void setDriverClass(String driver) {
        driverClass = driver;
    }

    public static String getDefaultURL() {
        return defaultURL;
    }

    public Connection openConn() {
        if (connection != null) {
            return connection;
        }
        try {
            Class.forName(driverClass);
            connection = DriverManager.getConnection(URL);
        }
        catch ( Exception e ) {
            e.printStackTrace();
            connection = null;
        }
        return connection;
    }

    public void closeConn() {
        try {
            if (connection != null) {
                connection.close();
            }
        }
        catch( Exception e ) {
           System.err.println ("Can't close the database connection.");
        }
    }

    public Vector getNextRow(ResultSet rs, ResultSetMetaData rsmd) throws SQLException {
        Vector currentRow = new Vector();

        for(int i = 1; i <= rsmd.getColumnCount(); i++) {
            switch(rsmd.getColumnType(i)) {
                case Types.VARCHAR:
                case Types.LONGVARCHAR:
                    currentRow.addElement(rs.getString(i));
                    break;
                case Types.INTEGER:
                    currentRow.addElement(Long.valueOf(rs.getLong(i)));
                    break;
                case Types.DOUBLE:
                    currentRow.addElement(Double.valueOf(rs.getDouble(i)));
                    break;
                case Types.FLOAT:
                    currentRow.addElement(Float.valueOf(rs.getFloat(i)));
                    break;
                default:
                    System.out.println("Type was: " + rsmd.getColumnTypeName(i));
            }
        }

        return currentRow;
    }
}
