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

public class LoginServlet extends HttpServlet {

    private static final Logger logger = LoggerFactory.getLogger(LoginServlet.class);

    private String username;
    private String password;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        username = "";
        password = "";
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

        res.setContentType("text/html");

        username = req.getParameter("UserName");
        password = req.getParameter("PassWord");

        logger.debug("Login attempt for username: {}", username);

        Account acct = new Account(username, password);
        String customerName = acct.signIn();

        if (customerName != null && !customerName.equals("")) {
            logger.info("Login successful for username: {}", username);
            req.setAttribute("Username", username);
            req.setAttribute("CustomerName", customerName);
            req.getRequestDispatcher("/CSCI6810/afterlogin.jsp").forward(req, res);
        } else {
            logger.warn("Login failed for username: {}", username);
            try (PrintWriter output = res.getWriter()) {
                output.println("login failed");
            }
        }
    }

    @Override
    public void destroy() {
        logger.info("LoginServlet destroyed");
    }
}
