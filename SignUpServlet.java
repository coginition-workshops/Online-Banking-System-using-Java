/******************************************************************************
*	Program Author: Dr. Yongming Tang for CSCI 6810 Java and the Internet	  *
*	Date: September, 2012													  *
*******************************************************************************/

import java.io.*;
import javax.servlet.*;  //package for GenericServlet
import javax.servlet.http.*;  //package for HttpServlet
import java.util.*;
//import Course.Java.ProSample.*;
import com.mishra.*;

/**
 * Servlet controller that handles new user registration (sign-up) requests.
 * <p>
 * This servlet is mapped to the {@code /SignUpServlet} URL and processes
 * registration form submissions from {@code SignUp.html}. It delegates account
 * creation to the {@link Account#signUp()} method and, upon success, renders a
 * confirmation page with an embedded login form.
 * </p>
 *
 * <h3>Request Parameters</h3>
 * <ul>
 *   <li>{@code UsernameField} - The desired username for the new account</li>
 *   <li>{@code PasswordField} - The desired password</li>
 *   <li>{@code RePasswordField} - The re-entered password for confirmation</li>
 *   <li>{@code NameField} - The customer's full name</li>
 * </ul>
 *
 * <h3>Registration Flow</h3>
 * <ol>
 *   <li>Receives POST request from the sign-up form</li>
 *   <li>Extracts registration parameters from the request</li>
 *   <li>Creates an {@link Account} instance and calls {@link Account#signUp()}</li>
 *   <li>On success: displays a congratulations page with an embedded login form</li>
 *   <li>On failure: outputs an error message indicating the username is taken or invalid</li>
 * </ol>
 *
 * @see Account
 * @see LoginServlet
 */
public class SignUpServlet extends HttpServlet {
   /** Registration form field values extracted from the HTTP request. */
   private String Username, Password, Re_enterPassword, CustomerName;

   /** The output writer for sending HTML responses to the client. */
   private PrintWriter output;

   /**
    * Initializes the servlet with default empty values for all registration fields.
    * <p>
    * Called automatically by the servlet container when the servlet is first loaded.
    * </p>
    *
    * @param config the servlet configuration object
    * @throws ServletException if initialization fails
    */
   public void init( ServletConfig config )
      throws ServletException
   {
      super.init( config );
      Username = new String("");
      Password = new String("");
      Re_enterPassword = new String("");
      CustomerName = new String("");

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
    * Handles HTTP POST requests for user registration.
    * <p>
    * Extracts the registration fields (username, password, re-entered password,
    * and name) from the request parameters, creates an {@link Account} instance,
    * and attempts to register the new user. On success, displays a confirmation
    * page; on failure, shows an error message.
    * </p>
    *
    * @param req the HTTP request object containing registration form parameters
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
      Username = req.getParameter( "UsernameField" );
      Password = req.getParameter( "PasswordField" );
      Re_enterPassword = req.getParameter( "RePasswordField" );
      CustomerName = req.getParameter( "NameField" );

      Account Acct = new Account(Username, Password, Re_enterPassword, CustomerName);
      if (Acct.signUp())
           showSuccess();
      else
           output.println("Account creation failed because of existing username or invalid username. Please try again!");
   }

   /**
    * Renders a success confirmation page after successful registration.
    * <p>
    * Generates an HTML page containing a congratulations message and an embedded
    * login form pre-populated with the newly created username, allowing the user
    * to log in immediately after registration. Includes client-side JavaScript
    * validation for the login form fields.
    * </p>
    */
   public void showSuccess()
   {
        StringBuffer Buf = new StringBuffer();
		Buf.append("<HTML><HEAD></HEAD>\n");
		Buf.append("<BODY bgcolor='#F1F1FD'>\n");
		Buf.append("<h4 ALIGN='center'>Congratulations! You have an account with us. Thank you! You can login now.</h4>\n");
			Buf.append("<FORM NAME=\"LoginPage\" ACTION=\"/LoginSrvlet\" METHOD =\"POST\">\n");

			   Buf.append("<TABLE cellPadding='3' ALIGN='center'>\n");
					Buf.append("<TR bgcolor='#ECFAEB'>\n");
					   Buf.append("<TD>USERNAME:</TD>\n");
					  Buf.append("<TD>\n");
						  Buf.append("<INPUT TYPE='text' NAME='UserName' Value=\""+Username+"\" SIZE='15' focused>\n");
					  Buf.append("</TD>\n");
					Buf.append("</TR>\n");

					Buf.append("<TR bgcolor='#ECFAEB'>\n");
					  Buf.append("<TD>PASSWORD:</TD>\n");
					  Buf.append("<TD>\n");
						   Buf.append("<INPUT TYPE='password' NAME='PassWord' Value='' SIZE='15'>\n");
						   Buf.append("<INPUT TYPE='button' NAME='submitBTN' VALUE='Login' onClick=\"checkInputs()\">\n");
					  Buf.append("</TD>\n");
					Buf.append("</TR>\n");
				Buf.append("</TABLE>\n");

		   Buf.append("</FORM>\n");
		Buf.append("</BODY>\n");

		Buf.append("<SCRIPT LANGUAGE=\"JavaScript\">\n");
		   Buf.append("function checkInputs()\n");
		   Buf.append("{\n");
			   Buf.append("var Prompts = \"\";\n");
			   Buf.append("Username = window.document.LoginPage.UserName.value;\n");
			   Buf.append("Password = window.document.LoginPage.PassWord.value;\n");
			   Buf.append("if (Username == \"\" || Password == \"\") {\n");
				  Buf.append("if (Username == \"\")\n");
					 Buf.append("Prompts +=\"Please enter your username!\\n\";\n");
				  Buf.append("if (Password == \"\")\n");
					 Buf.append("Prompts +=\"Please enter your password!\\n\";\n");
				  Buf.append("if (Prompts != \"\")\n");
					 Buf.append("window.alert(Prompts);\n");
			   Buf.append("} else {\n");
				  Buf.append("document.LoginPage.submit();\n");
			   Buf.append("}\n");
		   Buf.append("}\n");

		Buf.append("</SCRIPT>\n");
		Buf.append("</HTML>\n");
		output.println(Buf.toString());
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
