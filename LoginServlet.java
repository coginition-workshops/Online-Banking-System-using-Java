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
 * Servlet controller that handles user authentication (login) requests.
 * <p>
 * Processes login form submissions from {@code login.html}, validates the
 * user's credentials against the {@code Account} table via {@link Account#signIn()},
 * and forwards authenticated users to the post-login navigation page
 * ({@code afterlogin.jsp}). Displays a failure message for invalid credentials.
 * </p>
 *
 * <h3>Servlet Mapping</h3>
 * <ul>
 *   <li><b>URL Pattern:</b> {@code /OnlineLoginServlet}</li>
 *   <li><b>Method:</b> POST (GET delegates to POST)</li>
 * </ul>
 *
 * <h3>Request Parameters</h3>
 * <ul>
 *   <li>{@code UserName} - The username entered in the login form</li>
 *   <li>{@code PassWord} - The password entered in the login form</li>
 * </ul>
 *
 * <h3>Request Flow</h3>
 * <ol>
 *   <li>Receives POST from login form</li>
 *   <li>Creates {@link Account} instance with credentials</li>
 *   <li>Calls {@link Account#signIn()} to validate</li>
 *   <li>On success: forwards to {@code /CSCI6810/afterlogin.jsp} with Username and CustomerName attributes</li>
 *   <li>On failure: outputs "login failed" message</li>
 * </ol>
 *
 * @see Account
 * @see SignUpServlet
 */
public class LoginServlet extends HttpServlet {

   /** The username received from the login form. */
   private String Username;

   /** The password received from the login form. */
   private String Password;

   /** The output writer for sending responses to the client. */
   private PrintWriter output;

   /**
    * Initializes the servlet with default empty values for Username and Password.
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
    * Handles GET requests by delegating to {@link #doPost(HttpServletRequest, HttpServletResponse)}.
    *
    * @param req the HTTP request
    * @param res the HTTP response
    * @throws ServletException if a servlet error occurs
    * @throws IOException      if an I/O error occurs
    */
   public void doGet ( HttpServletRequest req, HttpServletResponse res )
      throws ServletException, IOException
   {	doPost(req, res);
   }

   /**
    * Processes login form submissions.
    * <p>
    * Extracts username and password from the request, authenticates via
    * {@link Account#signIn()}, and either forwards to the post-login page
    * or displays a failure message.
    * </p>
    *
    * @param req the HTTP request containing UserName and PassWord parameters
    * @param res the HTTP response
    * @throws ServletException if a servlet error occurs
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
    * Cleans up resources when the servlet is terminated by the server.
    * Closes the output writer.
    */
   public void destroy() {
       output.close();
   }
}
