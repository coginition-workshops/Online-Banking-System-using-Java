/******************************************************************************
*	Program Author: Dr. Yongming Tang for CSCI 6810 Java and the Internet	  *
*	Date: September, 2012													  *
*******************************************************************************/

import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;
import com.mishra.*;

public class LoginServlet extends HttpServlet {
   private static final long serialVersionUID = 1L;

   public void init(ServletConfig config) throws ServletException {
      super.init(config);
   }

   public void doGet(HttpServletRequest req, HttpServletResponse res)
      throws ServletException, IOException {
      doPost(req, res);
   }

   public void doPost(HttpServletRequest req, HttpServletResponse res)
      throws ServletException, IOException {
      
      res.setContentType("text/html");
      PrintWriter output = res.getWriter();

      try {
         String Username = req.getParameter("UserName");
         String Password = req.getParameter("PassWord");

         if (Username == null || Username.trim().isEmpty()) {
            showErrorPage(output, "Username is required", "Please enter your username.");
            return;
         }

         if (Password == null || Password.trim().isEmpty()) {
            showErrorPage(output, "Password is required", "Please enter your password.");
            return;
         }

         Account Acct = new Account(Username.trim(), Password);
         String CustomerName = Acct.signIn();
         
         if (CustomerName != null && !CustomerName.equals("")) {
            System.out.println("login username=" + Username);
            req.setAttribute("Username", Username.trim());
            req.setAttribute("CustomerName", CustomerName);
            req.getRequestDispatcher("/CSCI6810/afterlogin.jsp").forward(req, res);
         } else {
            String errorMsg = Acct.getLastError();
            if (errorMsg == null || errorMsg.isEmpty()) {
               errorMsg = "Invalid username or password";
            }
            showErrorPage(output, "Login Failed", errorMsg);
         }
      } catch (Exception e) {
         System.err.println("Error during login: " + e.getMessage());
         e.printStackTrace();
         showErrorPage(output, "System Error", "An unexpected error occurred. Please try again later.");
      }
   }

   private void showErrorPage(PrintWriter output, String title, String message) {
      StringBuilder html = new StringBuilder();
      html.append("<!DOCTYPE html>\n");
      html.append("<html><head><title>").append(title).append("</title></head>\n");
      html.append("<body bgcolor='#F1F1FD'>\n");
      html.append("<h3 align='center' style='color: #cc0000;'>").append(title).append("</h3>\n");
      html.append("<p align='center'>").append(message).append("</p>\n");
      html.append("<p align='center'><a href='login.html'>Back to Login</a></p>\n");
      html.append("</body></html>");
      output.println(html.toString());
   }

   public void destroy() {
   }
}
