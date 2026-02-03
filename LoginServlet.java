/******************************************************************************
*	Program Author: Dr. Yongming Tang for CSCI 6810 Java and the Internet	  *
*	Date: September, 2012													  *
*   Updated: Performance improvements - Thread-safe servlet implementation    *
*******************************************************************************/

import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;
import com.mishra.*;

public class LoginServlet extends HttpServlet {

   @Override
   public void init(ServletConfig config) throws ServletException {
      super.init(config);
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

      String username = req.getParameter("UserName");
      String password = req.getParameter("PassWord");

      if (username == null || username.isEmpty() || password == null || password.isEmpty()) {
         try (PrintWriter output = res.getWriter()) {
            output.println("Username and password are required");
         }
         return;
      }

      Account acct = new Account(username, password);
      String customerName = acct.signIn();

      if (customerName != null && !customerName.isEmpty()) {
         System.out.println("login username=" + username);
         req.setAttribute("Username", username);
         req.setAttribute("CustomerName", customerName);
         req.getRequestDispatcher("/CSCI6810/afterlogin.jsp").forward(req, res);
      } else {
         try (PrintWriter output = res.getWriter()) {
            output.println("login failed");
         }
      }
   }

   @Override
   public void destroy() {
   }
}
