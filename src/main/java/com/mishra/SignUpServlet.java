package com.mishra;

import java.io.IOException;
import java.io.PrintWriter;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * SignUpServlet handles new user registration.
 * Security improvements:
 * - Input validation
 * - Password hashing via Account class
 * - No credentials in URL
 */
@WebServlet("/signup")
public class SignUpServlet extends HttpServlet {

    private static final Logger logger = LoggerFactory.getLogger(SignUpServlet.class);

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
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
        
        res.setContentType("text/html;charset=UTF-8");

        String username = InputValidator.sanitize(req.getParameter("UsernameField"));
        String password = req.getParameter("PasswordField");
        String rePassword = req.getParameter("RePasswordField");
        String customerName = InputValidator.sanitize(req.getParameter("NameField"));

        if (username.isEmpty() || password == null || password.isEmpty() ||
            rePassword == null || rePassword.isEmpty() || customerName.isEmpty()) {
            logger.warn("Sign-up attempt with missing fields");
            try (PrintWriter output = res.getWriter()) {
                output.println("Please fill in all required fields.");
            }
            return;
        }

        if (!password.equals(rePassword)) {
            logger.warn("Sign-up attempt with mismatched passwords");
            try (PrintWriter output = res.getWriter()) {
                output.println("Passwords do not match. Please try again.");
            }
            return;
        }

        Account acct = new Account(username, password, rePassword, customerName);
        
        if (acct.signUp()) {
            logger.info("New user registered: {}", username);
            showSuccess(res, username);
        } else {
            logger.warn("Sign-up failed for user: {}", username);
            try (PrintWriter output = res.getWriter()) {
                output.println("Account creation failed. Username may already exist or is invalid. Please try again!");
            }
        }
    }

    private void showSuccess(HttpServletResponse res, String username) throws IOException {
        try (PrintWriter output = res.getWriter()) {
            String html = """
                <!DOCTYPE html>
                <html>
                <head>
                    <meta charset="UTF-8">
                    <title>Registration Successful</title>
                </head>
                <body style="background-color: #F1F1FD;">
                    <h4 style="text-align: center;">Congratulations! Your account has been created. You can login now.</h4>
                    <form name="LoginPage" action="login" method="POST">
                        <table cellpadding="3" style="margin: 0 auto;">
                            <tr style="background-color: #ECFAEB;">
                                <td>USERNAME:</td>
                                <td>
                                    <input type="text" name="UserName" value="%s" size="15" autofocus>
                                </td>
                            </tr>
                            <tr style="background-color: #ECFAEB;">
                                <td>PASSWORD:</td>
                                <td>
                                    <input type="password" name="PassWord" size="15">
                                    <input type="submit" value="Login">
                                </td>
                            </tr>
                        </table>
                    </form>
                </body>
                </html>
                """.formatted(username);
            output.println(html);
        }
    }

    @Override
    public void destroy() {
        logger.info("SignUpServlet destroyed");
    }
}
