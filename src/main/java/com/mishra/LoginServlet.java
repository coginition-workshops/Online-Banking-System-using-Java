/******************************************************************************
*	Program Author: Dr. Yongming Tang for CSCI 6810 Java and the Internet	  *
*	Date: September, 2012													  *
*   Modernized for Java 17 with Jakarta Servlet API                            *
*******************************************************************************/

package com.mishra;

import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class LoginServlet extends HttpServlet {
   private String Username;
   private String Password;
   private PrintWriter output;

   //a method called automatically to initialize the servlet
   @Override
   public void init(ServletConfig config) throws ServletException {
      super.init(config);
      Username = "";
      Password = "";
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

      Username = req.getParameter("UserName");
      Password = req.getParameter("PassWord");
      Account Acct = new Account(Username, Password);
      String CustomerName = Acct.signIn();
      
      if (CustomerName != null && !CustomerName.equals("")) {
         System.out.println("login username=" + Username);
         req.setAttribute("Username", Username);
         req.setAttribute("CustomerName", CustomerName);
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
