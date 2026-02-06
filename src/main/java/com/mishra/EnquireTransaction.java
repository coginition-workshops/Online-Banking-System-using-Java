/******************************************************************************
*   Modernized for Java 17 with generics, PreparedStatement and try-with-resources *
*******************************************************************************/
package com.mishra;

import java.util.ArrayList;
import java.util.List;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;

public class EnquireTransaction {
    
    @SuppressWarnings("unchecked")
    public List<Object>[] FetchTransaction(String Uname, String StartDate, String EndDate) {
        List<String> columnNames = new ArrayList<>();
        List<List<Object>> rows = new ArrayList<>();
        
        if (StartDate == null || EndDate == null || StartDate.equals("") || EndDate.equals("")) {
            List<Object>[] transInfo = new List[2];
            transInfo[0] = new ArrayList<>(columnNames);
            transInfo[1] = new ArrayList<>(rows);
            return transInfo;
        }
        
        columnNames.add("Trans_Number");
        columnNames.add("Trans_Amount");
        columnNames.add("Trans_Time");
        columnNames.add("Trans_Date");
        columnNames.add("From_Acc");
        columnNames.add("To_Acc");
        columnNames.add("Trans_Type");
        
        try (DBConnection ToDB = new DBConnection();
             Connection DBConn = ToDB.openConn()) {
            
            String SQL_Command = "SELECT * FROM Transactions WHERE CustomerID = ? AND TransactionDate BETWEEN ? AND ?";
            try (PreparedStatement pstmt = DBConn.prepareStatement(SQL_Command)) {
                pstmt.setString(1, Uname);
                pstmt.setString(2, StartDate);
                pstmt.setString(3, EndDate);
                
                try (ResultSet rslt = pstmt.executeQuery()) {
                    ResultSetMetaData rsmd = rslt.getMetaData();
                    
                    while (rslt.next()) {
                        DBConnection DC = new DBConnection();
                        List<Object> row = DC.getNextRow(rslt, rsmd);
                        rows.add(row);
                    }
                }
            }
            
        } catch (SQLException e) {
            System.out.println("SQLException: " + e);
            SQLException nextException = e;
            while (nextException != null) {
                System.out.println("SQLState: " + nextException.getSQLState());
                System.out.println("Message: " + nextException.getMessage());
                System.out.println("Vendor: " + nextException.getErrorCode());
                nextException = nextException.getNextException();
                System.out.println("");
            }
        } catch (Exception e) {
            System.out.println("Exception: " + e);
            e.printStackTrace();
        }
        
        List<Object>[] transInfo = new List[2];
        transInfo[0] = new ArrayList<>(columnNames);
        transInfo[1] = new ArrayList<>(rows);
        return transInfo;
    }
}



