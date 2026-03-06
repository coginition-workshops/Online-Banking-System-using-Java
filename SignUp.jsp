<%--
/******************************************************************************
 * SignUp.jsp - User Registration Processing Page
 *
 * Program Author: Dr. Yongming Tang for CSCI 6810 Java and the Internet
 * Date: September, 2012
 *
 * This JSP page processes user registration form submissions from SignUp.html.
 * It creates a new user account in the database and, upon success, displays a
 * confirmation page with an embedded login form.
 *
 * Processing Flow:
 * 1. Extracts registration fields from the form submission (UsernameField,
 *    PasswordField, RePasswordField, NameField)
 * 2. Creates an Account instance with the provided credentials
 * 3. Calls Account.signUp() to register the user in the database
 * 4. On success: renders a congratulations page with a login form
 * 5. On failure: displays an error message about existing/invalid username
 *
 * Form Parameters (from SignUp.html):
 * - UsernameField: The desired username
 * - PasswordField: The desired password
 * - RePasswordField: Password confirmation (must match PasswordField)
 * - NameField: The customer's full name
 *
 * @see SignUp.html (the registration form that posts to this page)
 * @see Account#signUp() (handles the database registration logic)
 * @see LoginServlet (handles login after successful registration)
 ******************************************************************************/
--%>

<%@ page import="java.io.*" %>
<%@ page import="java.util.*" %>
<%@ page import="java.lang.*" %>
<%@ page import="com.mishra.*;" %>

<%
	// Extract registration form fields from the HTTP request
	String Username = new String("");
	String Password = new String("");
	String Re_enterPassword = new String("");
	String FullName = new String("");
	
	Username = request.getParameter( "UsernameField" );
	Password = request.getParameter( "PasswordField" );
        Re_enterPassword = request.getParameter( "RePasswordField" );
        FullName = request.getParameter( "NameField" );
        
        // Create an Account object and attempt registration
        Account Acct = new Account(Username, Password, Re_enterPassword, FullName);
%>
<%
	// Attempt sign-up; display error on failure or login form on success
	if (!Acct.signUp())
            out.println("Account creation failed because of existing username or invalid username. Please try again!");
        else { 
%>

		<HTML><HEAD></HEAD>
		<BODY bgcolor='#F1F1FD'>
		<h4 ALIGN='center'>Congratulations! You have an account with us. Thank you! You can login now.</h4>
		<FORM NAME="LoginPage" ACTION="/OnlineLoginServlet" METHOD ="POST">
		<TABLE cellPadding='3' ALIGN='center'>
		<TR bgcolor='#ECFAEB'>
		<TD>USERNAME:</TD>
		<TD>
		<INPUT TYPE='text' NAME='UserName' Value='<%= Username %>' SIZE='15' focused>
		</TD>
		</TR>
		<TR bgcolor='#ECFAEB'>
		<TD>PASSWORD:</TD>
		<TD>
		<INPUT TYPE='password' NAME='PassWord' Value='' SIZE='15'>
		<INPUT TYPE='button' NAME='submitBTN' VALUE='Login' onClick="checkInputs()">
		</TD>
		</TR>
		</TABLE>
		</FORM>
		</BODY>
		<SCRIPT LANGUAGE="JavaScript"> 
		function checkInputs()
		{
		var Prompts = "";
		Username = window.document.LoginPage.UserName.value;
		Password = window.document.LoginPage.PassWord.value;
		if (Username == "" || Password == "") {
		if (Username == "")
		Prompts +="Please enter your username!\n";
		if (Password == "")
		Prompts +="Please enter your password!\n";
		if (Prompts != "")
		window.alert(Prompts);
		} else {
		document.LoginPage.submit();
		}
		}
		</SCRIPT>
		</HTML>

<%		}
%>
 
