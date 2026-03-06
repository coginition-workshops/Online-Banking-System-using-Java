/******************************************************************************
*	Program Author: Dr. Yongming Tang for CSCI 6810 Java and the Internet	  *
*	Date: September, 2012													  *
*******************************************************************************/

import java.io.*;
import javax.servlet.*;  //package for GenericServlet
import javax.servlet.http.*;  //package for HttpServlet
import java.util.*;
import com.mishra.*;

/**
 * Servlet controller that handles user login (authentication) requests.
 * <p>
 * This servlet is mapped to the {@code /OnlineLoginServlet} URL and processes
 * login form submissions from {@code login.html}. It delegates credential validation
 * to the {@link Account#signIn()} method and, upon successful authentication,
 * forwards the request to {@code afterlogin.jsp} with the username and customer
 * name as request attributes.
 * </p>
 *
 * <h3>Request Parameters</h3>
 * <ul>
 *   <li>{@code UserName} - The username entered in the login form</li>
 *   <li>{@code PassWord} - The password entered in the login form</li>
 * </ul>
 *
 * <h3>Authentication Flow</h3>
 * <ol>
 *   <li>Receives POST request from the login form</li>
 *   <li>Extracts username and password parameters</li>
 *   <li>Creates an {@link Account} instance and calls {@link Account#signIn()}</li>
 *   <li>On success: forwards to {@code afterlogin.jsp} with user context attributes</li>
 *   <li>On failure: outputs "login failed" message to the client</li>
 * </ol>
 *
 * @see Account
 * @see SignUpServlet
 */
public class LoginServlet extends HttpServlet {
   /** The username submitted via the login form. */
   private String Username, Password;

   /** The output writer for sending responses to the client. */
   private PrintWriter output;

   /**
    * Initializes the servlet and sets default empty values for username and password.
    * <p>
    * Called automatically by the servlet container when the servlet is first loaded.
    * </p>
    *
    * @param config the servlet configuration object
    * @throws ServletException if initialization fails
    */
   public void init( ServletConfig config ) throws ServletException
   {
      super.init( config );
      Username = new String("");
      Password = new String("");
   }

   /**
    * Handles HTTP GET requests by delegating to {@link #doPost(HttpServletRequest, HttpServletResponse)}.
    * <p>
    * This ensures that both GET and POST requests are processed identically.
    * </p>
    *
    * @param req the HTTP request object
    * @param res the HTTP response object
    * @throws ServletException if the request processing fails
    * @throws IOException      if an I/O error occurs
    */
   public void doGet ( HttpServletRequest req, HttpServletResponse res )
      throws ServletException, IOException
   {	doPost(req, res);
   }

   /**
    * Handles HTTP POST requests for user authentication.
    * <p>
    * Extracts the username and password from the request parameters, validates
    * them against the database via {@link Account#signIn()}, and either forwards
    * to the post-login navigation page or displays a failure message.
    * </p>
    *
    * @param req the HTTP request object containing login form parameters
    * @param res the HTTP response object for sending the result to the client
    * @throws ServletException if the request processing fails
    * @throws IOException      if an I/O error occurs
    */
   public void doPost ( HttpServletRequest req, HttpServletResponse res )
      throws ServletException, IOException
   {
      //obtains a character-based output stream that enables
      //text data to be sent to the client
      output = res.getWriter();

      //specifies the MIME type of the response to the browser
      res.setContentType( "text/html" );

      //returns the value associated with a parameter sent to
      //the servlet as part of a post request
      Username = req.getParameter( "UserName" );
      Password = req.getParameter( "PassWord" );
      Account Acct = new Account(Username, Password);
      String CustomerName = Acct.signIn();
      if (!CustomerName.equals("")){
		  System.out.println("login username=" + Username);
          //showSuccess();
          req.setAttribute("Username", Username);
		  req.setAttribute("CustomerName", CustomerName);
		  req.getRequestDispatcher("/CSCI6810/afterlogin.jsp").forward(req, res);
      }else
           output.println("login failed");
   }


   /**
    * Cleans up resources when the servlet is being taken out of service.
    * <p>
    * Closes the output writer to release system resources.
    * Called by the servlet container when the servlet is being destroyed.
    * </p>
    */
   public void destroy() {
       output.close();
   }
}
