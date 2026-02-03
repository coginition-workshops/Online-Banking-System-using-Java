package com.mishra.telemetry;

import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.SpanKind;
import io.opentelemetry.api.trace.StatusCode;
import io.opentelemetry.api.trace.Tracer;
import io.opentelemetry.context.Context;
import io.opentelemetry.context.Scope;
import io.opentelemetry.semconv.SemanticAttributes;

import java.util.function.Supplier;

public class TracingUtils {

    private static final String DB_SYSTEM = "mssql";
    private static final String DB_NAME = "JavaClass";

    private TracingUtils() {
    }

    public static <T> T traceDbOperation(String operationName, String sqlStatement, Supplier<T> operation) {
        if (!OpenTelemetryConfig.isTracingEnabled()) {
            return operation.get();
        }

        Tracer tracer = OpenTelemetryConfig.getTracer("database");
        Span span = tracer.spanBuilder(operationName)
            .setSpanKind(SpanKind.CLIENT)
            .startSpan();

        span.setAttribute(SemanticAttributes.DB_SYSTEM, DB_SYSTEM);
        span.setAttribute(SemanticAttributes.DB_NAME, DB_NAME);
        span.setAttribute(SemanticAttributes.DB_OPERATION, extractOperation(sqlStatement));
        if (sqlStatement != null && !sqlStatement.isEmpty()) {
            span.setAttribute(SemanticAttributes.DB_STATEMENT, sanitizeSql(sqlStatement));
        }

        try (Scope scope = span.makeCurrent()) {
            T result = operation.get();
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

    public static void traceDbOperationVoid(String operationName, String sqlStatement, Runnable operation) {
        if (!OpenTelemetryConfig.isTracingEnabled()) {
            operation.run();
            return;
        }

        Tracer tracer = OpenTelemetryConfig.getTracer("database");
        Span span = tracer.spanBuilder(operationName)
            .setSpanKind(SpanKind.CLIENT)
            .startSpan();

        span.setAttribute(SemanticAttributes.DB_SYSTEM, DB_SYSTEM);
        span.setAttribute(SemanticAttributes.DB_NAME, DB_NAME);
        span.setAttribute(SemanticAttributes.DB_OPERATION, extractOperation(sqlStatement));
        if (sqlStatement != null && !sqlStatement.isEmpty()) {
            span.setAttribute(SemanticAttributes.DB_STATEMENT, sanitizeSql(sqlStatement));
        }

        try (Scope scope = span.makeCurrent()) {
            operation.run();
            span.setStatus(StatusCode.OK);
        } catch (Exception e) {
            span.setStatus(StatusCode.ERROR, e.getMessage());
            span.recordException(e);
            throw e;
        } finally {
            span.end();
        }
    }

    public static <T> T traceBusinessOperation(String operationName, String component, Supplier<T> operation) {
        if (!OpenTelemetryConfig.isTracingEnabled()) {
            return operation.get();
        }

        Tracer tracer = OpenTelemetryConfig.getTracer(component);
        Span span = tracer.spanBuilder(operationName)
            .setSpanKind(SpanKind.INTERNAL)
            .startSpan();

        span.setAttribute("component", component);
        span.setAttribute("operation", operationName);

        try (Scope scope = span.makeCurrent()) {
            T result = operation.get();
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

    public static void traceBusinessOperationVoid(String operationName, String component, Runnable operation) {
        if (!OpenTelemetryConfig.isTracingEnabled()) {
            operation.run();
            return;
        }

        Tracer tracer = OpenTelemetryConfig.getTracer(component);
        Span span = tracer.spanBuilder(operationName)
            .setSpanKind(SpanKind.INTERNAL)
            .startSpan();

        span.setAttribute("component", component);
        span.setAttribute("operation", operationName);

        try (Scope scope = span.makeCurrent()) {
            operation.run();
            span.setStatus(StatusCode.OK);
        } catch (Exception e) {
            span.setStatus(StatusCode.ERROR, e.getMessage());
            span.recordException(e);
            throw e;
        } finally {
            span.end();
        }
    }

    public static Span startSpan(String spanName, SpanKind kind) {
        if (!OpenTelemetryConfig.isTracingEnabled()) {
            return Span.getInvalid();
        }
        return OpenTelemetryConfig.getTracer().spanBuilder(spanName)
            .setSpanKind(kind)
            .startSpan();
    }

    public static void addEvent(String eventName) {
        if (!OpenTelemetryConfig.isTracingEnabled()) {
            return;
        }
        Span.current().addEvent(eventName);
    }

    public static void setAttribute(String key, String value) {
        if (!OpenTelemetryConfig.isTracingEnabled()) {
            return;
        }
        Span.current().setAttribute(key, value);
    }

    public static void setAttribute(String key, long value) {
        if (!OpenTelemetryConfig.isTracingEnabled()) {
            return;
        }
        Span.current().setAttribute(key, value);
    }

    public static void setAttribute(String key, boolean value) {
        if (!OpenTelemetryConfig.isTracingEnabled()) {
            return;
        }
        Span.current().setAttribute(key, value);
    }

    public static void recordException(Throwable throwable) {
        if (!OpenTelemetryConfig.isTracingEnabled()) {
            return;
        }
        Span.current().recordException(throwable);
        Span.current().setStatus(StatusCode.ERROR, throwable.getMessage());
    }

    private static String extractOperation(String sql) {
        if (sql == null || sql.isEmpty()) {
            return "UNKNOWN";
        }
        String trimmed = sql.trim().toUpperCase();
        if (trimmed.startsWith("SELECT")) return "SELECT";
        if (trimmed.startsWith("INSERT")) return "INSERT";
        if (trimmed.startsWith("UPDATE")) return "UPDATE";
        if (trimmed.startsWith("DELETE")) return "DELETE";
        return "UNKNOWN";
    }

    private static String sanitizeSql(String sql) {
        return sql.replaceAll("'[^']*'", "'?'");
    }
}
