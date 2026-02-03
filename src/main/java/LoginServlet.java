/******************************************************************************
*   Program Author: Dr. Yongming Tang for CSCI 6810 Java and the Internet     *
*   Date: September, 2012                                                     *
*   Updated: February 2026 - Migrated to Java 21                              *
*******************************************************************************/

import java.io.IOException;
import java.io.PrintWriter;
import javax.servlet.ServletConfig;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.mishra.Account;

public class LoginServlet extends HttpServlet {

    private String username = "";
    private String password = "";
    private PrintWriter output;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
    }

    @Override
    public void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        doPost(req, res);
    }

    @Override
    public void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        output = res.getWriter();
        res.setContentType("text/html");

        username = req.getParameter("UserName");
        password = req.getParameter("PassWord");

        var account = new Account(username, password);
        String customerName = account.signIn();

        if (customerName != null && !customerName.isEmpty()) {
            System.out.println("login username=" + username);
            req.setAttribute("Username", username);
            req.setAttribute("CustomerName", customerName);
            req.getRequestDispatcher("/CSCI6810/afterlogin.jsp").forward(req, res);
        } else {
            output.println("login failed");
        }
    }

    @Override
    public void destroy() {
        if (output != null) {
            output.close();
        }
    }
}
