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
   private static final BankLogger logger = new BankLogger(LoginServlet.class);
   private String Username, Password;
   private PrintWriter output;

   public void init( ServletConfig config ) throws ServletException
   {
      super.init( config );
      Username = new String("");
      Password = new String("");
      logger.info("LoginServlet initialized");
   }

   public void doGet ( HttpServletRequest req, HttpServletResponse res )
      throws ServletException, IOException
   {
      doPost(req, res);
   }

   public void doPost ( HttpServletRequest req, HttpServletResponse res )
      throws ServletException, IOException
   {
      output = res.getWriter();
      res.setContentType( "text/html" );

      Username = req.getParameter( "UserName" );
      Password = req.getParameter( "PassWord" );
      
      logger.logOperationStart("login", Username);
      
      Account Acct = new Account(Username, Password);
      String CustomerName = Acct.signIn();
      
      if (!CustomerName.equals("")){
          logger.logAudit(Username, "LOGIN_SUCCESS", "User logged in from servlet");
          logger.logOperationSuccess("login", Username);
          req.setAttribute("Username", Username);
          req.setAttribute("CustomerName", CustomerName);
          req.getRequestDispatcher("/CSCI6810/afterlogin.jsp").forward(req, res);
      } else {
          logger.logAudit(Username, "LOGIN_FAILED", "Invalid credentials from servlet");
          logger.logOperationFailure("login", Username, "Invalid credentials");
          output.println("login failed");
      }
   }

   public void destroy() {
       logger.info("LoginServlet destroyed");
       output.close();
   }
}
