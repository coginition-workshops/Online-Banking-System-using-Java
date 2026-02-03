/******************************************************************************
*	Program Author: Kavita Mishra for CSCI 6810 Java and the Internet	  *
*	Date: September, 2018													  *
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

public class Account {
    private String Username, Password, Password1, Name;
    private static final String COMPONENT = "Account";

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

    public boolean signUp() {
        if (!OpenTelemetryConfig.isTracingEnabled()) {
            return signUpInternal();
        }

        Tracer tracer = OpenTelemetryConfig.getTracer(COMPONENT);
        Span span = tracer.spanBuilder("Account.signUp")
            .setSpanKind(SpanKind.INTERNAL)
            .startSpan();

        span.setAttribute("component", COMPONENT);
        span.setAttribute("operation", "signUp");
        span.setAttribute("username", Username);

        try (Scope scope = span.makeCurrent()) {
            boolean result = signUpInternal();
            if (result) {
                span.setStatus(StatusCode.OK);
                span.addEvent("Account created successfully");
            } else {
                span.setStatus(StatusCode.ERROR, "Account creation failed");
                span.addEvent("Account creation failed - username exists or validation failed");
            }
            span.setAttribute("result.success", result);
            return result;
        } catch (Exception e) {
            span.setStatus(StatusCode.ERROR, e.getMessage());
            span.recordException(e);
            throw e;
        } finally {
            span.end();
        }
    }

    private boolean signUpInternal() {
        boolean done = !Username.equals("") && !Password.equals("") && !Password1.equals("") && Password.equals(Password1);
        try {
            if (done) {
                DBConnection ToDB = new DBConnection();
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
        if (!OpenTelemetryConfig.isTracingEnabled()) {
            return signInInternal();
        }

        Tracer tracer = OpenTelemetryConfig.getTracer(COMPONENT);
        Span span = tracer.spanBuilder("Account.signIn")
            .setSpanKind(SpanKind.INTERNAL)
            .startSpan();

        span.setAttribute("component", COMPONENT);
        span.setAttribute("operation", "signIn");
        span.setAttribute("username", Username);

        try (Scope scope = span.makeCurrent()) {
            String result = signInInternal();
            if (result != null && !result.isEmpty()) {
                span.setStatus(StatusCode.OK);
                span.addEvent("Sign in successful");
                span.setAttribute("result.success", true);
            } else {
                span.setStatus(StatusCode.ERROR, "Sign in failed");
                span.addEvent("Sign in failed - invalid credentials");
                span.setAttribute("result.success", false);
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

    private String signInInternal() {
        boolean done = !Username.equals("") && !Password.equals("");
        try {
            if (done) {
                DBConnection ToDB = new DBConnection();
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
        if (!OpenTelemetryConfig.isTracingEnabled()) {
            return changePasswordInternal(NewPassword);
        }

        Tracer tracer = OpenTelemetryConfig.getTracer(COMPONENT);
        Span span = tracer.spanBuilder("Account.changePassword")
            .setSpanKind(SpanKind.INTERNAL)
            .startSpan();

        span.setAttribute("component", COMPONENT);
        span.setAttribute("operation", "changePassword");
        span.setAttribute("username", Username);

        try (Scope scope = span.makeCurrent()) {
            boolean result = changePasswordInternal(NewPassword);
            if (result) {
                span.setStatus(StatusCode.OK);
                span.addEvent("Password changed successfully");
            } else {
                span.setStatus(StatusCode.ERROR, "Password change failed");
            }
            span.setAttribute("result.success", result);
            return result;
        } catch (Exception e) {
            span.setStatus(StatusCode.ERROR, e.getMessage());
            span.recordException(e);
            throw e;
        } finally {
            span.end();
        }
    }

    private boolean changePasswordInternal(String NewPassword) {
        boolean done = false;
        try {
            DBConnection ToDB = new DBConnection();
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
