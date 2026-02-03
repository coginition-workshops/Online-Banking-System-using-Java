package com.mishra.telemetry;

import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.SpanKind;
import io.opentelemetry.api.trace.StatusCode;
import io.opentelemetry.api.trace.Tracer;
import io.opentelemetry.context.Context;
import io.opentelemetry.context.Scope;
import io.opentelemetry.semconv.SemanticAttributes;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

public class TracingFilter implements Filter {

    private Tracer tracer;

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        OpenTelemetryConfig.initialize();
        this.tracer = OpenTelemetryConfig.getTracer("http-filter");
        System.out.println("TracingFilter initialized. Tracing enabled: " + OpenTelemetryConfig.isTracingEnabled());
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        
        if (!OpenTelemetryConfig.isTracingEnabled()) {
            chain.doFilter(request, response);
            return;
        }

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        String spanName = httpRequest.getMethod() + " " + httpRequest.getRequestURI();
        
        Span span = tracer.spanBuilder(spanName)
            .setSpanKind(SpanKind.SERVER)
            .startSpan();

        span.setAttribute(SemanticAttributes.HTTP_REQUEST_METHOD, httpRequest.getMethod());
        span.setAttribute(SemanticAttributes.URL_PATH, httpRequest.getRequestURI());
        span.setAttribute(SemanticAttributes.URL_SCHEME, httpRequest.getScheme());
        span.setAttribute(SemanticAttributes.SERVER_ADDRESS, httpRequest.getServerName());
        span.setAttribute(SemanticAttributes.SERVER_PORT, httpRequest.getServerPort());
        
        String queryString = httpRequest.getQueryString();
        if (queryString != null) {
            span.setAttribute(SemanticAttributes.URL_QUERY, queryString);
        }

        String userAgent = httpRequest.getHeader("User-Agent");
        if (userAgent != null) {
            span.setAttribute(SemanticAttributes.USER_AGENT_ORIGINAL, userAgent);
        }

        String clientIp = httpRequest.getRemoteAddr();
        if (clientIp != null) {
            span.setAttribute(SemanticAttributes.CLIENT_ADDRESS, clientIp);
        }

        try (Scope scope = span.makeCurrent()) {
            chain.doFilter(request, response);
            
            span.setAttribute(SemanticAttributes.HTTP_RESPONSE_STATUS_CODE, httpResponse.getStatus());
            
            if (httpResponse.getStatus() >= 400) {
                span.setStatus(StatusCode.ERROR, "HTTP " + httpResponse.getStatus());
            } else {
                span.setStatus(StatusCode.OK);
            }
        } catch (Exception e) {
            span.setStatus(StatusCode.ERROR, e.getMessage());
            span.recordException(e);
            throw e;
        } finally {
            span.end();
        }
    }

    @Override
    public void destroy() {
        System.out.println("TracingFilter destroyed");
    }
}
