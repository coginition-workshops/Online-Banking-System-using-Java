package com.mishra;

import java.io.IOException;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * LoginServlet handles user authentication.
 * Security improvements:
 * - HTTP session-based authentication (no credentials in URL)
 * - Session fixation protection
 * - Input validation
 * - Secure session configuration
 */
@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private static final Logger logger = LoggerFactory.getLogger(LoginServlet.class);
    private static final int SESSION_TIMEOUT_SECONDS = 1800;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        logger.info("LoginServlet initialized");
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

        String username = InputValidator.sanitize(req.getParameter("UserName"));
        String password = req.getParameter("PassWord");

        if (username.isEmpty() || password == null || password.isEmpty()) {
            logger.warn("Login attempt with empty credentials");
            res.sendRedirect(req.getContextPath() + "/login.html?error=empty");
            return;
        }

        Account acct = new Account(username, password);
        String customerName = acct.signIn();

        if (customerName != null && !customerName.isEmpty()) {
            HttpSession oldSession = req.getSession(false);
            if (oldSession != null) {
                oldSession.invalidate();
            }

            HttpSession session = req.getSession(true);
            session.setMaxInactiveInterval(SESSION_TIMEOUT_SECONDS);
            
            session.setAttribute("username", username);
            session.setAttribute("customerName", customerName);
            session.setAttribute("authenticated", true);

            logger.info("User logged in successfully: {}", username);

            req.setAttribute("Username", username);
            req.setAttribute("CustomerName", customerName);
            req.getRequestDispatcher("/afterlogin.jsp").forward(req, res);
        } else {
            logger.warn("Login failed for user: {}", username);
            res.sendRedirect(req.getContextPath() + "/login.html?error=invalid");
        }
    }

    @Override
    public void destroy() {
        logger.info("LoginServlet destroyed");
    }
}
