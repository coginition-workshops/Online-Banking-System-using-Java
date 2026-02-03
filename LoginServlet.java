/******************************************************************************
*	Program Author: Dr. Yongming Tang for CSCI 6810 Java and the Internet	  *
*	Date: September, 2012													  *
*******************************************************************************/

import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;
import java.util.*;
import com.mishra.*;

public class LoginServlet extends HttpServlet {
   private String Username, Password;
   private PrintWriter output;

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
      
      DatadogTracer.Span span = DatadogTracer.startHttpSpan("POST", "/login");
      long startTime = System.currentTimeMillis();
      
      output = res.getWriter();
      res.setContentType("text/html");

      Username = req.getParameter("UserName");
      Password = req.getParameter("PassWord");
      
      span.setTag("user.username", Username != null ? Username : "unknown");
      
      Account Acct = new Account(Username, Password);
      String CustomerName = Acct.signIn();
      
      long durationMs = System.currentTimeMillis() - startTime;
      
      if (!CustomerName.equals("")) {
          DatadogMetrics.recordLoginAttempt(Username, true);
          DatadogTracer.finishHttpSpan(200);
          
          req.setAttribute("Username", Username);
          req.setAttribute("CustomerName", CustomerName);
          req.getRequestDispatcher("/CSCI6810/afterlogin.jsp").forward(req, res);
      } else {
          DatadogMetrics.recordLoginAttempt(Username, false);
          DatadogTracer.setSpanError("authentication_failed", "Invalid credentials");
          DatadogTracer.finishHttpSpan(401);
          
          output.println("login failed");
      }
   }

   public void destroy() {
       if (output != null) {
           output.close();
       }
   }
}
