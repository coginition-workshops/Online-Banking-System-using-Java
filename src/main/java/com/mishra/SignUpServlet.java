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

public class SignUpServlet extends HttpServlet {
    private String Username, Password, Re_enterPassword, CustomerName;
    private PrintWriter output;
    private static final String COMPONENT = "SignUpServlet";

    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        Username = new String("");
        Password = new String("");
        Re_enterPassword = new String("");
        CustomerName = new String("");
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
        Span span = tracer.spanBuilder("SignUpServlet.doPost")
            .setSpanKind(SpanKind.SERVER)
            .startSpan();

        span.setAttribute("component", COMPONENT);
        span.setAttribute("operation", "signup");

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

        Username = req.getParameter("UsernameField");
        Password = req.getParameter("PasswordField");
        Re_enterPassword = req.getParameter("RePasswordField");
        CustomerName = req.getParameter("NameField");

        if (OpenTelemetryConfig.isTracingEnabled()) {
            Span currentSpan = Span.current();
            currentSpan.setAttribute("username", Username);
        }

        Account Acct = new Account(Username, Password, Re_enterPassword, CustomerName);
        if (Acct.signUp()) {
            if (OpenTelemetryConfig.isTracingEnabled()) {
                Span currentSpan = Span.current();
                currentSpan.setAttribute("signup.success", true);
                currentSpan.addEvent("Account created successfully");
            }
            showSuccess();
        } else {
            if (OpenTelemetryConfig.isTracingEnabled()) {
                Span currentSpan = Span.current();
                currentSpan.setAttribute("signup.success", false);
                currentSpan.addEvent("Account creation failed");
            }
            output.println("Account creation failed because of existing username or invalid username. Please try again!");
        }
    }

    public void showSuccess() {
        StringBuffer Buf = new StringBuffer();
        Buf.append("<HTML><HEAD></HEAD>\n");
        Buf.append("<BODY bgcolor='#F1F1FD'>\n");
        Buf.append("<h4 ALIGN='center'>Congratulations! You have an account with us. Thank you! You can login now.</h4>\n");
        Buf.append("<FORM NAME=\"LoginPage\" ACTION=\"/LoginSrvlet\" METHOD =\"POST\">\n");
        Buf.append("<TABLE cellPadding='3' ALIGN='center'>\n");
        Buf.append("<TR bgcolor='#ECFAEB'>\n");
        Buf.append("<TD>USERNAME:</TD>\n");
        Buf.append("<TD>\n");
        Buf.append("<INPUT TYPE='text' NAME='UserName' Value=\"" + Username + "\" SIZE='15' focused>\n");
        Buf.append("</TD>\n");
        Buf.append("</TR>\n");
        Buf.append("<TR bgcolor='#ECFAEB'>\n");
        Buf.append("<TD>PASSWORD:</TD>\n");
        Buf.append("<TD>\n");
        Buf.append("<INPUT TYPE='password' NAME='PassWord' Value='' SIZE='15'>\n");
        Buf.append("<INPUT TYPE='button' NAME='submitBTN' VALUE='Login' onClick=\"checkInputs()\">\n");
        Buf.append("</TD>\n");
        Buf.append("</TR>\n");
        Buf.append("</TABLE>\n");
        Buf.append("</FORM>\n");
        Buf.append("</BODY>\n");
        Buf.append("<SCRIPT LANGUAGE=\"JavaScript\">\n");
        Buf.append("function checkInputs()\n");
        Buf.append("{\n");
        Buf.append("var Prompts = \"\";\n");
        Buf.append("Username = window.document.LoginPage.UserName.value;\n");
        Buf.append("Password = window.document.LoginPage.PassWord.value;\n");
        Buf.append("if (Username == \"\" || Password == \"\") {\n");
        Buf.append("if (Username == \"\")\n");
        Buf.append("Prompts +=\"Please enter your username!\\n\";\n");
        Buf.append("if (Password == \"\")\n");
        Buf.append("Prompts +=\"Please enter your password!\\n\";\n");
        Buf.append("if (Prompts != \"\")\n");
        Buf.append("window.alert(Prompts);\n");
        Buf.append("} else {\n");
        Buf.append("document.LoginPage.submit();\n");
        Buf.append("}\n");
        Buf.append("}\n");
        Buf.append("</SCRIPT>\n");
        Buf.append("</HTML>\n");
        output.println(Buf.toString());
    }

    public void destroy() {
        if (output != null) {
            output.close();
        }
    }
}
