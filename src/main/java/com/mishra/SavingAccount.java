/******************************************************************************
*	Program Author: Kavita Mishra for CSCI 6810 Java and the Internet	  *
*	Date: September, 2018													      *
*   Modified: Added OpenTelemetry tracing support                             *
*******************************************************************************/
package com.mishra;

import java.sql.*;
import com.mishra.telemetry.OpenTelemetryConfig;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.SpanKind;
import io.opentelemetry.api.trace.StatusCode;
import io.opentelemetry.api.trace.Tracer;
import io.opentelemetry.context.Scope;

public class SavingAccount {
    private String SavingAccountNumber, CustomerName, CustomerID;
    private float Balance = -1, Amount = -1;
    private static final String COMPONENT = "SavingAccount";

    public SavingAccount(String SA_Num, String Cust_Name, String Cust_ID, String Amt) {
        SavingAccountNumber = SA_Num;
        CustomerName = Cust_Name;
        CustomerID = Cust_ID;
        Amount = Float.parseFloat(Amt);
    }

    public SavingAccount(String SA_Num) {
        SavingAccountNumber = SA_Num;
    }

    public SavingAccount() {
    }

    public boolean openAcct() {
        if (!OpenTelemetryConfig.isTracingEnabled()) {
            return openAcctInternal();
        }

        Tracer tracer = OpenTelemetryConfig.getTracer(COMPONENT);
        Span span = tracer.spanBuilder("SavingAccount.openAcct")
            .setSpanKind(SpanKind.INTERNAL)
            .startSpan();

        span.setAttribute("component", COMPONENT);
        span.setAttribute("operation", "openAcct");
        span.setAttribute("account.number", SavingAccountNumber);
        span.setAttribute("customer.id", CustomerID);

        try (Scope scope = span.makeCurrent()) {
            boolean result = openAcctInternal();
            span.setAttribute("result.success", result);
            if (result) {
                span.setStatus(StatusCode.OK);
                span.addEvent("Saving account opened successfully");
            } else {
                span.setStatus(StatusCode.ERROR, "Account creation failed");
            }
            return result;
        } catch (Exception e) {
            span.setStatus(StatusCode.ERROR, e.getMessage());
            span.recordException(e);
            throw e;
        } finally {
            span.end();
        }
    }

    private boolean openAcctInternal() {
        boolean done = false;
        try {
            if (!done) {
                DBConnection ToDB = new DBConnection();
                Connection DBConn = ToDB.openConn();
                Statement Stmt = DBConn.createStatement();
                String SQL_Command = "SELECT SavingAccountNumber FROM SavingAccount WHERE SavingAccountNumber ='" + SavingAccountNumber + "'";
                ResultSet Rslt = Stmt.executeQuery(SQL_Command);
                done = !Rslt.next();
                if (done) {
                    SQL_Command = "INSERT INTO SavingAccount(SavingAccountNumber, CustomerName, Balance, CustomerID)" +
                        " VALUES ('" + SavingAccountNumber + "','" + CustomerName + "','" + Amount + "', '" + CustomerID + "')";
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
            }
        } catch (java.lang.Exception e) {
            done = false;
            System.out.println("Exception: " + e);
            e.printStackTrace();
        }
        return done;
    }

    public String getAccno(String C_ID) {
        if (!OpenTelemetryConfig.isTracingEnabled()) {
            return getAccnoInternal(C_ID);
        }

        Tracer tracer = OpenTelemetryConfig.getTracer(COMPONENT);
        Span span = tracer.spanBuilder("SavingAccount.getAccno")
            .setSpanKind(SpanKind.INTERNAL)
            .startSpan();

        span.setAttribute("component", COMPONENT);
        span.setAttribute("operation", "getAccno");
        span.setAttribute("customer.id", C_ID);

        try (Scope scope = span.makeCurrent()) {
            String result = getAccnoInternal(C_ID);
            span.setStatus(StatusCode.OK);
            return result;
        } catch (Exception e) {
            span.setStatus(StatusCode.ERROR, e.getMessage());
            span.recordException(e);
            throw e;
        } finally {
            span.end();
        }
    }

    private String getAccnoInternal(String C_ID) {
        try {
            DBConnection ToDB = new DBConnection();
            Connection DBConn = ToDB.openConn();
            Statement Stmt = DBConn.createStatement();
            String SQL_Command = "SELECT SavingAccountNumber FROM SavingAccount WHERE CustomerID ='" + C_ID + "'";
            ResultSet Rslt = Stmt.executeQuery(SQL_Command);
            while (Rslt.next()) {
                SavingAccountNumber = Rslt.getString("SavingAccountNumber");
            }
            Stmt.close();
            ToDB.closeConn();
        } catch (java.sql.SQLException e) {
            System.out.println("SQLException: " + e);
            while (e != null) {
                System.out.println("SQLState: " + e.getSQLState());
                System.out.println("Message: " + e.getMessage());
                System.out.println("Vendor: " + e.getErrorCode());
                e = e.getNextException();
            }
        }
        return SavingAccountNumber;
    }

    public float getBalance() {
        if (!OpenTelemetryConfig.isTracingEnabled()) {
            return getBalanceInternal();
        }

        Tracer tracer = OpenTelemetryConfig.getTracer(COMPONENT);
        Span span = tracer.spanBuilder("SavingAccount.getBalance")
            .setSpanKind(SpanKind.INTERNAL)
            .startSpan();

        span.setAttribute("component", COMPONENT);
        span.setAttribute("operation", "getBalance");
        span.setAttribute("account.number", SavingAccountNumber);

        try (Scope scope = span.makeCurrent()) {
            float result = getBalanceInternal();
            span.setAttribute("balance", result);
            span.setStatus(StatusCode.OK);
            return result;
        } catch (Exception e) {
            span.setStatus(StatusCode.ERROR, e.getMessage());
            span.recordException(e);
            throw e;
        } finally {
            span.end();
        }
    }

    private float getBalanceInternal() {
        try {
            DBConnection ToDB = new DBConnection();
            Connection DBConn = ToDB.openConn();
            Statement Stmt = DBConn.createStatement();
            String SQL_Command = "SELECT Balance FROM SavingAccount WHERE SavingAccountNumber ='" + SavingAccountNumber + "'";
            ResultSet Rslt = Stmt.executeQuery(SQL_Command);
            while (Rslt.next()) {
                Balance = Rslt.getFloat(1);
            }
            Stmt.close();
            ToDB.closeConn();
        } catch (java.sql.SQLException e) {
            System.out.println("SQLException: " + e);
            while (e != null) {
                System.out.println("SQLState: " + e.getSQLState());
                System.out.println("Message: " + e.getMessage());
                System.out.println("Vendor: " + e.getErrorCode());
                e = e.getNextException();
            }
        } catch (java.lang.Exception e) {
            System.out.println("Exception: " + e);
            e.printStackTrace();
        }
        return Balance;
    }

    public float getBalance(String SaveAcctNumber) {
        if (!OpenTelemetryConfig.isTracingEnabled()) {
            return getBalanceInternal(SaveAcctNumber);
        }

        Tracer tracer = OpenTelemetryConfig.getTracer(COMPONENT);
        Span span = tracer.spanBuilder("SavingAccount.getBalance")
            .setSpanKind(SpanKind.INTERNAL)
            .startSpan();

        span.setAttribute("component", COMPONENT);
        span.setAttribute("operation", "getBalance");
        span.setAttribute("account.number", SaveAcctNumber);

        try (Scope scope = span.makeCurrent()) {
            float result = getBalanceInternal(SaveAcctNumber);
            span.setAttribute("balance", result);
            span.setStatus(StatusCode.OK);
            return result;
        } catch (Exception e) {
            span.setStatus(StatusCode.ERROR, e.getMessage());
            span.recordException(e);
            throw e;
        } finally {
            span.end();
        }
    }

    private float getBalanceInternal(String SaveAcctNumber) {
        try {
            DBConnection ToDB = new DBConnection();
            Connection DBConn = ToDB.openConn();
            Statement Stmt = DBConn.createStatement();
            String SQL_Command = "SELECT Balance FROM SavingAccount WHERE SavingAccountNumber ='" + SaveAcctNumber + "'";
            ResultSet Rslt = Stmt.executeQuery(SQL_Command);
            while (Rslt.next()) {
                Balance = Rslt.getFloat(1);
            }
            Stmt.close();
            ToDB.closeConn();
        } catch (java.sql.SQLException e) {
            System.out.println("SQLException: " + e);
            while (e != null) {
                System.out.println("SQLState: " + e.getSQLState());
                System.out.println("Message: " + e.getMessage());
                System.out.println("Vendor: " + e.getErrorCode());
                e = e.getNextException();
            }
        } catch (java.lang.Exception e) {
            System.out.println("Exception: " + e);
            e.printStackTrace();
        }
        return Balance;
    }

    public boolean deposit(String C_ID) {
        if (!OpenTelemetryConfig.isTracingEnabled()) {
            return depositInternal(C_ID);
        }

        Tracer tracer = OpenTelemetryConfig.getTracer(COMPONENT);
        Span span = tracer.spanBuilder("SavingAccount.deposit")
            .setSpanKind(SpanKind.INTERNAL)
            .startSpan();

        span.setAttribute("component", COMPONENT);
        span.setAttribute("operation", "deposit");
        span.setAttribute("account.number", SavingAccountNumber);
        span.setAttribute("customer.id", C_ID);
        span.setAttribute("amount", Amount);

        try (Scope scope = span.makeCurrent()) {
            boolean result = depositInternal(C_ID);
            span.setAttribute("result.success", result);
            if (result) {
                span.setStatus(StatusCode.OK);
                span.addEvent("Deposit completed successfully");
            } else {
                span.setStatus(StatusCode.ERROR, "Deposit failed");
            }
            return result;
        } catch (Exception e) {
            span.setStatus(StatusCode.ERROR, e.getMessage());
            span.recordException(e);
            throw e;
        } finally {
            span.end();
        }
    }

    private boolean depositInternal(String C_ID) {
        boolean done = !SavingAccountNumber.equals("") && !CustomerID.equals("");
        try {
            if (done) {
                DBConnection DBconn = new DBConnection();
                Connection conn = DBconn.openConn();
                Statement stat = conn.createStatement();
                String SQL_Command = "SELECT Balance FROM SavingAccount WHERE SavingAccountNumber = '" + SavingAccountNumber + "' AND CustomerID ='" + C_ID + "'";
                System.out.println(SQL_Command);
                ResultSet reslt = stat.executeQuery(SQL_Command);
                while (reslt.next()) {
                    Balance = reslt.getFloat(1);
                }
                Balance = Balance + Amount;
                SQL_Command = "UPDATE SavingAccount SET Balance = '" + Balance + "' WHERE SavingAccountNumber = '" + SavingAccountNumber + "'";
                System.out.println(SQL_Command);
                stat.executeUpdate(SQL_Command);
                stat.close();
                DBconn.closeConn();
            }
        } catch (SQLException e) {
            System.out.println("SQLException" + e);
            done = false;
            System.out.println("SQLExceptionState" + e.getSQLState());
            System.out.println("message" + e.getMessage());
            System.out.println("vendor" + e.getErrorCode());
            e.getNextException();
        } catch (java.lang.Exception e) {
            System.out.println("Exception" + e);
            e.printStackTrace();
        }
        return done;
    }

    public boolean withdraw(String C_ID) {
        if (!OpenTelemetryConfig.isTracingEnabled()) {
            return withdrawInternal(C_ID);
        }

        Tracer tracer = OpenTelemetryConfig.getTracer(COMPONENT);
        Span span = tracer.spanBuilder("SavingAccount.withdraw")
            .setSpanKind(SpanKind.INTERNAL)
            .startSpan();

        span.setAttribute("component", COMPONENT);
        span.setAttribute("operation", "withdraw");
        span.setAttribute("account.number", SavingAccountNumber);
        span.setAttribute("customer.id", C_ID);
        span.setAttribute("amount", Amount);

        try (Scope scope = span.makeCurrent()) {
            boolean result = withdrawInternal(C_ID);
            span.setAttribute("result.success", result);
            if (result) {
                span.setStatus(StatusCode.OK);
                span.addEvent("Withdrawal completed successfully");
            } else {
                span.setStatus(StatusCode.ERROR, "Withdrawal failed - insufficient funds or invalid account");
            }
            return result;
        } catch (Exception e) {
            span.setStatus(StatusCode.ERROR, e.getMessage());
            span.recordException(e);
            throw e;
        } finally {
            span.end();
        }
    }

    @Deprecated
    public boolean Withdraw(String C_ID) {
        return withdraw(C_ID);
    }

    private boolean withdrawInternal(String C_ID) {
        boolean done = !SavingAccountNumber.equals("") && !CustomerID.equals("") && !(Balance == 0);
        try {
            if (done) {
                DBConnection DBconn = new DBConnection();
                Connection Conn = DBconn.openConn();
                Statement Stat = Conn.createStatement();
                String SQL_Command = "SELECT Balance FROM SavingAccount WHERE SavingAccountNumber = '" + SavingAccountNumber + "' AND CustomerID= '" + C_ID + "' ";
                System.out.println(SQL_Command);
                ResultSet rslt = Stat.executeQuery(SQL_Command);
                while (rslt.next()) {
                    Balance = rslt.getFloat(1);
                }
                if (Balance >= Amount) {
                    Balance = Balance - Amount;
                    SQL_Command = "UPDATE SavingAccount SET Balance = '" + Balance + "' WHERE  SavingAccountNumber = '" + SavingAccountNumber + "'";
                    System.out.println(SQL_Command);
                    Stat.executeUpdate(SQL_Command);
                    Stat.close();
                    DBconn.closeConn();
                }
            }
        } catch (java.sql.SQLException e) {
            System.out.println("SQLException" + e);
            while (e != null) {
                System.out.println("SqlExceptionState" + e.getSQLState());
                System.out.println("Message" + e.getMessage());
                System.out.println("Vendor" + e.getErrorCode());
                e = e.getNextException();
            }
        } catch (java.lang.Exception e) {
            System.out.println("Exception" + e);
            e.printStackTrace();
        }
        return done;
    }
}
