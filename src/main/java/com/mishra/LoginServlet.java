/******************************************************************************
*	Program Author: Dr. Yongming Tang for CSCI 6810 Java and the Internet	  *
*	Date: September, 2012													  *
*   Modified: Added OpenTelemetry tracing support                             *
*******************************************************************************/
package com.mishra;

import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;
import com.mishra.telemetry.OpenTelemetryConfig;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.SpanKind;
import io.opentelemetry.api.trace.StatusCode;
import io.opentelemetry.api.trace.Tracer;
import io.opentelemetry.context.Scope;

public class LoginServlet extends HttpServlet {
    private String Username, Password;
    private PrintWriter output;
    private static final String COMPONENT = "LoginServlet";

    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        Username = new String("");
        Password = new String("");
    }

    public void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        doPost(req, res);
    }

    public void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        if (!OpenTelemetryConfig.isTracingEnabled()) {
            doPostInternal(req, res);
            return;
        }

        Tracer tracer = OpenTelemetryConfig.getTracer(COMPONENT);
        Span span = tracer.spanBuilder("LoginServlet.doPost")
            .setSpanKind(SpanKind.SERVER)
            .startSpan();

        span.setAttribute("component", COMPONENT);
        span.setAttribute("operation", "login");

        try (Scope scope = span.makeCurrent()) {
            doPostInternal(req, res);
            span.setStatus(StatusCode.OK);
        } catch (Exception e) {
            span.setStatus(StatusCode.ERROR, e.getMessage());
            span.recordException(e);
            throw e;
        } finally {
            span.end();
        }
    }

    private void doPostInternal(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        output = res.getWriter();
        res.setContentType("text/html");

        Username = req.getParameter("UserName");
        Password = req.getParameter("PassWord");

        if (OpenTelemetryConfig.isTracingEnabled()) {
            Span currentSpan = Span.current();
            currentSpan.setAttribute("username", Username);
        }

        Account Acct = new Account(Username, Password);
        String CustomerName = Acct.signIn();

        if (!CustomerName.equals("")) {
            System.out.println("login username=" + Username);
            req.setAttribute("Username", Username);
            req.setAttribute("CustomerName", CustomerName);

            if (OpenTelemetryConfig.isTracingEnabled()) {
                Span currentSpan = Span.current();
                currentSpan.setAttribute("login.success", true);
                currentSpan.addEvent("Login successful");
            }

            req.getRequestDispatcher("/CSCI6810/afterlogin.jsp").forward(req, res);
        } else {
            if (OpenTelemetryConfig.isTracingEnabled()) {
                Span currentSpan = Span.current();
                currentSpan.setAttribute("login.success", false);
                currentSpan.addEvent("Login failed");
            }
            output.println("login failed");
        }
    }

    public void destroy() {
        if (output != null) {
            output.close();
        }
    }
}
