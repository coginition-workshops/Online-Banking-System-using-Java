package com.mishra;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.ServletConfig;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;

public class SignUpServlet extends HttpServlet {

    private static final Logger logger = LoggerFactory.getLogger(SignUpServlet.class);

    private String username;
    private String password;
    private String reEnterPassword;
    private String customerName;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        username = "";
        password = "";
        reEnterPassword = "";
        customerName = "";
        logger.info("SignUpServlet initialized");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        doPost(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        res.setContentType("text/html");

        username = req.getParameter("UsernameField");
        password = req.getParameter("PasswordField");
        reEnterPassword = req.getParameter("RePasswordField");
        customerName = req.getParameter("NameField");

        logger.debug("Sign up attempt for username: {}", username);

        Account acct = new Account(username, password, reEnterPassword, customerName);

        try (PrintWriter output = res.getWriter()) {
            if (acct.signUp()) {
                logger.info("Account created successfully for username: {}", username);
                showSuccess(output);
            } else {
                logger.warn("Account creation failed for username: {}", username);
                output.println("Account creation failed because of existing username or invalid username. Please try again!");
            }
        }
    }

    private void showSuccess(PrintWriter output) {
        StringBuilder buf = new StringBuilder();
        buf.append("<HTML><HEAD></HEAD>\n");
        buf.append("<BODY bgcolor='#F1F1FD'>\n");
        buf.append("<h4 ALIGN='center'>Congratulations! You have an account with us. Thank you! You can login now.</h4>\n");
        buf.append("<FORM NAME=\"LoginPage\" ACTION=\"/LoginSrvlet\" METHOD =\"POST\">\n");

        buf.append("<TABLE cellPadding='3' ALIGN='center'>\n");
        buf.append("<TR bgcolor='#ECFAEB'>\n");
        buf.append("<TD>USERNAME:</TD>\n");
        buf.append("<TD>\n");
        buf.append("<INPUT TYPE='text' NAME='UserName' Value=\"").append(username).append("\" SIZE='15' focused>\n");
        buf.append("</TD>\n");
        buf.append("</TR>\n");

        buf.append("<TR bgcolor='#ECFAEB'>\n");
        buf.append("<TD>PASSWORD:</TD>\n");
        buf.append("<TD>\n");
        buf.append("<INPUT TYPE='password' NAME='PassWord' Value='' SIZE='15'>\n");
        buf.append("<INPUT TYPE='button' NAME='submitBTN' VALUE='Login' onClick=\"checkInputs()\">\n");
        buf.append("</TD>\n");
        buf.append("</TR>\n");
        buf.append("</TABLE>\n");

        buf.append("</FORM>\n");
        buf.append("</BODY>\n");

        buf.append("<SCRIPT LANGUAGE=\"JavaScript\">\n");
        buf.append("function checkInputs()\n");
        buf.append("{\n");
        buf.append("var Prompts = \"\";\n");
        buf.append("Username = window.document.LoginPage.UserName.value;\n");
        buf.append("Password = window.document.LoginPage.PassWord.value;\n");
        buf.append("if (Username == \"\" || Password == \"\") {\n");
        buf.append("if (Username == \"\")\n");
        buf.append("Prompts +=\"Please enter your username!\\n\";\n");
        buf.append("if (Password == \"\")\n");
        buf.append("Prompts +=\"Please enter your password!\\n\";\n");
        buf.append("if (Prompts != \"\")\n");
        buf.append("window.alert(Prompts);\n");
        buf.append("} else {\n");
        buf.append("document.LoginPage.submit();\n");
        buf.append("}\n");
        buf.append("}\n");

        buf.append("</SCRIPT>\n");
        buf.append("</HTML>\n");
        output.println(buf.toString());
    }

    @Override
    public void destroy() {
        logger.info("SignUpServlet destroyed");
    }
}
