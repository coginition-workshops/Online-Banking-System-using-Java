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
 * Processes registration form submissions from {@code SignUp.html}, creates a new
 * user account via {@link Account#signUp()}, and either displays a success page
 * with a login form or shows an error message.
 * </p>
 *
 * <h3>Servlet Mapping</h3>
 * <ul>
 *   <li><b>URL Pattern:</b> {@code /SignUpServlet}</li>
 *   <li><b>Method:</b> POST (GET delegates to POST)</li>
 * </ul>
 *
 * <h3>Request Parameters</h3>
 * <ul>
 *   <li>{@code UsernameField} - The desired username</li>
 *   <li>{@code PasswordField} - The desired password</li>
 *   <li>{@code RePasswordField} - Password confirmation</li>
 *   <li>{@code NameField} - The user's full name</li>
 * </ul>
 *
 * <h3>Request Flow</h3>
 * <ol>
 *   <li>Receives POST from registration form</li>
 *   <li>Creates {@link Account} instance with all form fields</li>
 *   <li>Calls {@link Account#signUp()} to register</li>
 *   <li>On success: displays congratulations page with embedded login form via {@link #showSuccess()}</li>
 *   <li>On failure: outputs error message about existing/invalid username</li>
 * </ol>
 *
 * @see Account
 * @see LoginServlet
 */
public class SignUpServlet extends HttpServlet {

   /** The desired username from the registration form. */
   private String Username;

   /** The desired password from the registration form. */
   private String Password;

   /** The re-entered password for confirmation. */
   private String Re_enterPassword;

   /** The user's full name from the registration form. */
   private String CustomerName;

   /** The output writer for sending responses to the client. */
   private PrintWriter output;

   /**
    * Initializes the servlet with default empty values for all form fields.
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
    * Processes registration form submissions.
    * <p>
    * Extracts form fields from the request, creates a new {@link Account},
    * and either displays the success page or an error message.
    * </p>
    *
    * @param req the HTTP request containing registration form parameters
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
    * Generates and displays the registration success HTML page.
    * <p>
    * Builds an HTML page with a congratulations message and an embedded
    * login form pre-filled with the newly created username. Includes
    * client-side JavaScript validation for the login fields.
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
    * Cleans up resources when the servlet is terminated by the server.
    * Closes the output writer.
    */
   public void destroy() {
       output.close();
   }
}
