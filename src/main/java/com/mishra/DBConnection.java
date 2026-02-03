/******************************************************************************
*	Program Author: Dr. Yongming Tang for CSCI 6810 Java and the Internet	  *
*	Date: September, 2012													  *
*   Modified: Added OpenTelemetry tracing support                             *
*******************************************************************************/

package com.mishra;

import java.util.*;
import java.sql.*;
import com.mishra.telemetry.OpenTelemetryConfig;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.SpanKind;
import io.opentelemetry.api.trace.StatusCode;
import io.opentelemetry.api.trace.Tracer;
import io.opentelemetry.context.Scope;
import io.opentelemetry.semconv.SemanticAttributes;

public class DBConnection {

    private Connection connection;
    private String URL;
    private static final String DB_SYSTEM = "mssql";
    private static final String DB_NAME = "JavaClass";

    public DBConnection() {
        URL ="jdbc:sqlserver://127.0.0.1:1433;databaseName=JavaClass;integratedSecurity=true;";
        connection = null;
    }

    public Connection openConn() {
        if (!OpenTelemetryConfig.isTracingEnabled()) {
            return openConnInternal();
        }

        Tracer tracer = OpenTelemetryConfig.getTracer("database");
        Span span = tracer.spanBuilder("DB Connection Open")
            .setSpanKind(SpanKind.CLIENT)
            .startSpan();

        span.setAttribute(SemanticAttributes.DB_SYSTEM, DB_SYSTEM);
        span.setAttribute(SemanticAttributes.DB_NAME, DB_NAME);
        span.setAttribute("db.connection.url", URL.replaceAll("password=[^;]*", "password=***"));

        try (Scope scope = span.makeCurrent()) {
            Connection conn = openConnInternal();
            if (conn != null) {
                span.setStatus(StatusCode.OK);
                span.addEvent("Connection established successfully");
            } else {
                span.setStatus(StatusCode.ERROR, "Failed to establish connection");
            }
            return conn;
        } catch (Exception e) {
            span.setStatus(StatusCode.ERROR, e.getMessage());
            span.recordException(e);
            throw e;
        } finally {
            span.end();
        }
    }

    private Connection openConnInternal() {
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
            connection = DriverManager.getConnection(URL);
        }
        catch ( Exception e ) {
            e.printStackTrace();
            connection = null;
        }
        return connection;
    }

    public void closeConn() {
        if (!OpenTelemetryConfig.isTracingEnabled()) {
            closeConnInternal();
            return;
        }

        Tracer tracer = OpenTelemetryConfig.getTracer("database");
        Span span = tracer.spanBuilder("DB Connection Close")
            .setSpanKind(SpanKind.CLIENT)
            .startSpan();

        span.setAttribute(SemanticAttributes.DB_SYSTEM, DB_SYSTEM);
        span.setAttribute(SemanticAttributes.DB_NAME, DB_NAME);

        try (Scope scope = span.makeCurrent()) {
            closeConnInternal();
            span.setStatus(StatusCode.OK);
            span.addEvent("Connection closed successfully");
        } catch (Exception e) {
            span.setStatus(StatusCode.ERROR, e.getMessage());
            span.recordException(e);
        } finally {
            span.end();
        }
    }

    private void closeConnInternal() {
        try {
            if (connection != null) {
                connection.close();
            }
        }
        catch( Exception e ) {
           System.err.println ("Can't close the database connection.");
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    public Vector getNextRow(ResultSet rs, ResultSetMetaData rsmd) throws SQLException {
        Vector currentRow = new Vector();

        for(int i=1; i<=rsmd.getColumnCount(); i++) {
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
                    System.out.println("Type was: "+ rsmd.getColumnTypeName(i));
            }
        }

        return currentRow;
    }
}
