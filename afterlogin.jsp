<%--
/******************************************************************************
 * afterlogin.jsp - Post-Authentication Navigation Hub
 *
 * This JSP page serves as the central navigation hub displayed after a user
 * successfully logs in. It is loaded into the "menu" frame of the frameset
 * (index.html) and replaces the login form (login.html).
 *
 * Functionality:
 * - Receives the Username and CustomerName as request attributes from LoginServlet
 * - Displays a horizontal navigation bar with links to all banking operations
 * - Passes UserID and CustomerName as URL parameters to each banking operation page
 *
 * Navigation Links:
 * - Account Overview (default view) - Shows checking/savings balances
 * - Open Bank Account - Create new checking/savings accounts
 * - Withdraw - Withdraw funds from an account
 * - Deposit - Deposit funds into an account
 * - Transfer - Transfer funds between accounts
 * - Inquire Transaction - Search transaction history by date range
 * - Logout - Returns to the main page
 *
 * @see LoginServlet (forwards to this page on successful authentication)
 * @see AccountOverview.jsp, Deposit.jsp, Withdraw.jsp, Transfer.jsp
 ******************************************************************************/
--%>

<%@ page import="java.io.*" %>
<%@ page import="java.util.*" %>
<%@ page import="java.lang.*" %>
<%@ page import="com.mishra.*;" %>

<%
	// Retrieve authenticated user's credentials from the request attributes
	// set by LoginServlet after successful sign-in
	String Username = new String("");
	Username = String.valueOf(request.getAttribute("Username"));
	//out.println("Your username is " + Username);
	
	String Name = new String("");
	Name = String.valueOf(request.getAttribute("CustomerName"));
	//out.println("Your customername is " + Name);
%>

<HTML>
<HEAD>
<!-- Inline CSS to style the navigation links as a horizontal tab bar -->
<STYLE> 
	ul{list-style-type: none; padding: 2%;} 
	li{display: inline; padding: 2%;}
</STYLE>
</HEAD>
<BODY>
<h4 ALIGN='center'>Welcome to your link page</h4>
<FORM NAME=\"LoginPage\" ACTION=\"/OnlineLoginServlet\" METHOD =\"POST\">
<TR bgcolor='#ECFAEB'>
<div id='navigation'>
<ul>
<li><A HREF='/CSCI6810/AccountOverview.jsp?UserID=<%=Username%>&CustomerName=<%=Name%>' TARGET='display'>Account Overview</A></li>
<li><A HREF='/CSCI6810/PreOpenBankAccount.jsp?UserID=<%=Username%>&CustomerName=<%=Name%>' TARGET='display'>Open Bank Account</A></li>
<li><A HREF='/CSCI6810/PreWithdraw.jsp?UserID=<%=Username%>&CustomerName=<%=Name%>' TARGET='display'>Withdraw</A></li>
<li><A HREF='/CSCI6810/PreDeposit.jsp?UserID=<%=Username%>&CustomerName=<%=Name%>' TARGET='display'>Deposit</A></li>
<li><A HREF='/CSCI6810/PreTransfer.jsp?UserID=<%=Username%>&CustomerName=<%=Name%>' TARGET='display'>Transfer</A></li>
<li><A HREF='/CSCI6810/InquireTransactions.jsp?UserID=<%=Username%>&CustomerName=<%=Name%>' TARGET='display'>Inquire Transaction</A></li>
<li><A HREF='/CSCI6810/' TARGET='display'>Logout</A></li>
</ul>
</div>
</TR>
</FORM>
</BODY>
<SCRIPT LANGUAGE=\"JavaScript\">
function checkInputs()
{
	var Prompts = \"\";
	Username = window.document.LoginPage.UserName.value;
	Password = window.document.LoginPage.PassWord.value;
	if (Username == \"\" || Password == \"\") 
	{
		if (Username == "")
		Prompts +=\"Please enter your username!\n";
		if (Password == "")
		Prompts +=\"Please enter your password!\n";
		if (Prompts != "")
		window.alert(Prompts);
	}
	else 
	{	
		document.LoginPage.submit();
	}
}
</SCRIPT>
</HTML>
