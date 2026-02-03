/******************************************************************************
*   Datadog Tracing Utility for Online Banking System
*   Provides distributed tracing capabilities for request tracking
*******************************************************************************/

package com.mishra;

import java.util.UUID;
import java.util.Stack;
import java.util.Map;
import java.util.HashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.time.Instant;

public class DatadogTracer {
    
    private static final ThreadLocal<Stack<Span>> activeSpans = ThreadLocal.withInitial(Stack::new);
    private static final ThreadLocal<String> traceId = ThreadLocal.withInitial(() -> generateId());
    private static final ConcurrentHashMap<String, SpanContext> spanContexts = new ConcurrentHashMap<>();
    
    private static final String SERVICE_NAME = System.getenv("DD_SERVICE") != null 
        ? System.getenv("DD_SERVICE") : "online-banking";
    private static final String ENV = System.getenv("DD_ENV") != null 
        ? System.getenv("DD_ENV") : "development";
    private static final String VERSION = System.getenv("DD_VERSION") != null 
        ? System.getenv("DD_VERSION") : "1.0.0";
    
    private static String generateId() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 16);
    }
    
    public static class Span {
        private final String spanId;
        private final String parentSpanId;
        private final String traceId;
        private final String operationName;
        private final String resourceName;
        private final String spanType;
        private final long startTime;
        private long endTime;
        private final Map<String, String> tags;
        private final Map<String, Object> metrics;
        private String status;
        private String errorMessage;
        private String errorType;
        
        public Span(String operationName, String resourceName, String spanType, String parentSpanId, String traceId) {
            this.spanId = generateId();
            this.parentSpanId = parentSpanId;
            this.traceId = traceId;
            this.operationName = operationName;
            this.resourceName = resourceName;
            this.spanType = spanType;
            this.startTime = System.currentTimeMillis();
            this.tags = new HashMap<>();
            this.metrics = new HashMap<>();
            this.status = "ok";
            
            this.tags.put("service", SERVICE_NAME);
            this.tags.put("env", ENV);
            this.tags.put("version", VERSION);
        }
        
        public String getSpanId() {
            return spanId;
        }
        
        public String getTraceId() {
            return traceId;
        }
        
        public void setTag(String key, String value) {
            tags.put(key, value);
        }
        
        public void setMetric(String key, double value) {
            metrics.put(key, value);
        }
        
        public void setError(String errorType, String errorMessage) {
            this.status = "error";
            this.errorType = errorType;
            this.errorMessage = errorMessage;
            this.tags.put("error", "true");
            this.tags.put("error.type", errorType);
            this.tags.put("error.msg", errorMessage);
        }
        
        public void finish() {
            this.endTime = System.currentTimeMillis();
            long duration = endTime - startTime;
            this.metrics.put("duration_ms", (double) duration);
            
            logSpan();
        }
        
        private void logSpan() {
            StringBuilder sb = new StringBuilder();
            sb.append("[TRACE] ");
            sb.append("trace_id=").append(traceId).append(" ");
            sb.append("span_id=").append(spanId).append(" ");
            if (parentSpanId != null) {
                sb.append("parent_id=").append(parentSpanId).append(" ");
            }
            sb.append("operation=").append(operationName).append(" ");
            sb.append("resource=").append(resourceName).append(" ");
            sb.append("type=").append(spanType).append(" ");
            sb.append("duration_ms=").append(endTime - startTime).append(" ");
            sb.append("status=").append(status).append(" ");
            
            for (Map.Entry<String, String> tag : tags.entrySet()) {
                sb.append(tag.getKey()).append("=").append(tag.getValue()).append(" ");
            }
            
            if (errorMessage != null) {
                sb.append("error_message=\"").append(errorMessage).append("\" ");
            }
            
            System.out.println(sb.toString().trim());
        }
        
        public long getDuration() {
            if (endTime > 0) {
                return endTime - startTime;
            }
            return System.currentTimeMillis() - startTime;
        }
    }
    
    public static class SpanContext {
        private final String traceId;
        private final String spanId;
        private final Map<String, String> baggage;
        
        public SpanContext(String traceId, String spanId) {
            this.traceId = traceId;
            this.spanId = spanId;
            this.baggage = new HashMap<>();
        }
        
        public String getTraceId() {
            return traceId;
        }
        
        public String getSpanId() {
            return spanId;
        }
        
        public void setBaggageItem(String key, String value) {
            baggage.put(key, value);
        }
        
        public String getBaggageItem(String key) {
            return baggage.get(key);
        }
    }
    
    public static void startNewTrace() {
        traceId.set(generateId());
        activeSpans.get().clear();
    }
    
    public static String getCurrentTraceId() {
        return traceId.get();
    }
    
    public static Span startSpan(String operationName, String resourceName, String spanType) {
        Stack<Span> spans = activeSpans.get();
        String parentId = spans.isEmpty() ? null : spans.peek().getSpanId();
        Span span = new Span(operationName, resourceName, spanType, parentId, traceId.get());
        spans.push(span);
        return span;
    }
    
    public static void finishSpan() {
        Stack<Span> spans = activeSpans.get();
        if (!spans.isEmpty()) {
            Span span = spans.pop();
            span.finish();
        }
    }
    
    public static Span getCurrentSpan() {
        Stack<Span> spans = activeSpans.get();
        return spans.isEmpty() ? null : spans.peek();
    }
    
    public static Span startHttpSpan(String method, String url) {
        Span span = startSpan("http.request", url, "web");
        span.setTag("http.method", method);
        span.setTag("http.url", url);
        span.setTag("span.kind", "server");
        return span;
    }
    
    public static void finishHttpSpan(int statusCode) {
        Span span = getCurrentSpan();
        if (span != null) {
            span.setTag("http.status_code", String.valueOf(statusCode));
            if (statusCode >= 400) {
                span.setError("http_error", "HTTP " + statusCode);
            }
        }
        finishSpan();
    }
    
    public static Span startDatabaseSpan(String operation, String query) {
        Span span = startSpan("sql.query", operation, "sql");
        span.setTag("db.type", "sqlserver");
        span.setTag("db.operation", operation);
        span.setTag("span.kind", "client");
        return span;
    }
    
    public static void finishDatabaseSpan(boolean success, int rowsAffected) {
        Span span = getCurrentSpan();
        if (span != null) {
            span.setMetric("db.rows_affected", rowsAffected);
            if (!success) {
                span.setError("database_error", "Database operation failed");
            }
        }
        finishSpan();
    }
    
    public static Span startAuthSpan(String operation, String username) {
        Span span = startSpan("auth." + operation, operation, "auth");
        span.setTag("auth.operation", operation);
        span.setTag("user.name", maskUsername(username));
        span.setTag("span.kind", "internal");
        return span;
    }
    
    public static void finishAuthSpan(boolean success) {
        Span span = getCurrentSpan();
        if (span != null) {
            span.setTag("auth.success", String.valueOf(success));
            if (!success) {
                span.setError("auth_failure", "Authentication failed");
            }
        }
        finishSpan();
    }
    
    public static Span startTransactionSpan(String transactionType, String accountType) {
        Span span = startSpan("banking.transaction", transactionType, "banking");
        span.setTag("transaction.type", transactionType);
        span.setTag("account.type", accountType);
        span.setTag("span.kind", "internal");
        return span;
    }
    
    public static void finishTransactionSpan(boolean success, float amount) {
        Span span = getCurrentSpan();
        if (span != null) {
            span.setMetric("transaction.amount", amount);
            span.setTag("transaction.success", String.valueOf(success));
            if (!success) {
                span.setError("transaction_failure", "Transaction failed");
            }
        }
        finishSpan();
    }
    
    public static Span startAccountSpan(String operation, String accountType) {
        Span span = startSpan("banking.account", operation, "banking");
        span.setTag("account.operation", operation);
        span.setTag("account.type", accountType);
        span.setTag("span.kind", "internal");
        return span;
    }
    
    public static void finishAccountSpan(boolean success) {
        Span span = getCurrentSpan();
        if (span != null) {
            span.setTag("account.operation.success", String.valueOf(success));
            if (!success) {
                span.setError("account_operation_failure", "Account operation failed");
            }
        }
        finishSpan();
    }
    
    public static void setSpanTag(String key, String value) {
        Span span = getCurrentSpan();
        if (span != null) {
            span.setTag(key, value);
        }
    }
    
    public static void setSpanMetric(String key, double value) {
        Span span = getCurrentSpan();
        if (span != null) {
            span.setMetric(key, value);
        }
    }
    
    public static void setSpanError(String errorType, String errorMessage) {
        Span span = getCurrentSpan();
        if (span != null) {
            span.setError(errorType, errorMessage);
        }
    }
    
    public static void addSpanLog(String event, String message) {
        Span span = getCurrentSpan();
        if (span != null) {
            System.out.println(String.format("[SPAN_LOG] trace_id=%s span_id=%s event=%s message=\"%s\"",
                span.getTraceId(), span.getSpanId(), event, message));
        }
    }
    
    private static String maskUsername(String username) {
        if (username == null || username.length() <= 2) {
            return "***";
        }
        return username.charAt(0) + "***" + username.charAt(username.length() - 1);
    }
    
    public static String injectTraceContext() {
        Span span = getCurrentSpan();
        if (span != null) {
            return String.format("dd-trace-id=%s;dd-span-id=%s", span.getTraceId(), span.getSpanId());
        }
        return "";
    }
    
    public static void extractTraceContext(String traceContext) {
        if (traceContext != null && !traceContext.isEmpty()) {
            String[] parts = traceContext.split(";");
            for (String part : parts) {
                if (part.startsWith("dd-trace-id=")) {
                    traceId.set(part.substring("dd-trace-id=".length()));
                }
            }
        }
    }
    
    public static void cleanup() {
        activeSpans.get().clear();
        traceId.remove();
    }
}
