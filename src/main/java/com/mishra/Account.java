/******************************************************************************
*	Program Author: Kavita Mishra for CSCI 6810 Java and the Internet	  *
*	Date: September, 2018													  *
*******************************************************************************/

package com.mishra;

import java.sql.*;

public class Account {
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

    public String getUsername() {
        return Username;
    }

    public String getPassword() {
        return Password;
    }

    public String getName() {
        return Name;
    }

    protected DBConnection createDBConnection() {
        return DBConnectionFactory.createConnection();
    }

    public boolean signUp() {
        boolean done = !Username.equals("") && !Password.equals("") && !Password1.equals("") && Password.equals(Password1);
        try {
            if (done) {
                DBConnection ToDB = createDBConnection();
                Connection DBConn = ToDB.openConn();
                Statement Stmt = DBConn.createStatement();
                String SQL_Command = "SELECT Username FROM Account WHERE Username ='" + Username + "'";
                ResultSet Rslt = Stmt.executeQuery(SQL_Command);
                done = done && !Rslt.next();
                if (done) {
                    SQL_Command = "INSERT INTO Account(Username, Password, Name) VALUES ('" + Username + "','" + Password + "','" + Name + "')";
                    Stmt.executeUpdate(SQL_Command);
                }
                Stmt.close();
                ToDB.closeConn();
            }
        } catch (java.sql.SQLException e) {
            done = false;
            System.out.println("SQLException: " + e);
            while (e != null) {
                System.out.println("SQLState: " + e.getSQLState());
                System.out.println("Message: " + e.getMessage());
                System.out.println("Vendor: " + e.getErrorCode());
                e = e.getNextException();
                System.out.println("");
            }
        } catch (java.lang.Exception e) {
            done = false;
            System.out.println("Exception: " + e);
            e.printStackTrace();
        }
        return done;
    }

    public String signIn() {
        boolean done = !Username.equals("") && !Password.equals("");
        try {
            if (done) {
                DBConnection ToDB = createDBConnection();
                Connection DBConn = ToDB.openConn();
                Statement Stmt = DBConn.createStatement();
                String SQL_Command = "SELECT Name FROM Account WHERE Username ='" + Username + "'AND Password ='" + Password + "'";
                ResultSet Rslt = Stmt.executeQuery(SQL_Command);
                done = done && Rslt.next();
                if (done) {
                    Name = Rslt.getString(1);
                }
                Stmt.close();
                ToDB.closeConn();
            }
        } catch (java.sql.SQLException e) {
            done = false;
            System.out.println("SQLException: " + e);
            while (e != null) {
                System.out.println("SQLState: " + e.getSQLState());
                System.out.println("Message: " + e.getMessage());
                System.out.println("Vendor: " + e.getErrorCode());
                e = e.getNextException();
                System.out.println("");
            }
        } catch (java.lang.Exception e) {
            done = false;
            System.out.println("Exception: " + e);
            e.printStackTrace();
        }
        return Name;
    }

    public boolean changePassword(String NewPassword) {
        boolean done = false;
        try {
            DBConnection ToDB = createDBConnection();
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
        } catch (java.sql.SQLException e) {
            done = false;
            System.out.println("SQLException: " + e);
            while (e != null) {
                System.out.println("SQLState: " + e.getSQLState());
                System.out.println("Message: " + e.getMessage());
                System.out.println("Vendor: " + e.getErrorCode());
                e = e.getNextException();
                System.out.println("");
            }
        } catch (java.lang.Exception e) {
            done = false;
            System.out.println("Exception: " + e);
            e.printStackTrace();
        }
        return done;
    }
}
