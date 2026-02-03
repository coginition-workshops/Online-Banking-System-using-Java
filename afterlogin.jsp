<%@ page import="java.io.*" %>
<%@ page import="java.util.*" %>
<%@ page import="java.lang.*" %>
<%@ page import="com.mishra.*" %>
<%@ page import="java.net.URLEncoder" %>

<%
	String Username = new String("");
	Username = String.valueOf(request.getAttribute("Username"));
	
	String Name = new String("");
	Name = String.valueOf(request.getAttribute("CustomerName"));
	
	if (Username == null || "null".equals(Username)) Username = "";
	if (Name == null || "null".equals(Name)) Name = "";
	
	String safeUsername = SecurityUtils.encodeHtml(Username);
	String safeName = SecurityUtils.encodeHtml(Name);
	String encodedUsername = URLEncoder.encode(Username, "UTF-8");
	String encodedName = URLEncoder.encode(Name, "UTF-8");
%>

<HTML>
<HEAD>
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
<li><A HREF='/CSCI6810/AccountOverview.jsp?UserID=<%=encodedUsername%>&CustomerName=<%=encodedName%>' TARGET='display'>Account Overview</A></li>
<li><A HREF='/CSCI6810/PreOpenBankAccount.jsp?UserID=<%=encodedUsername%>&CustomerName=<%=encodedName%>' TARGET='display'>Open Bank Account</A></li>
<li><A HREF='/CSCI6810/PreWithdraw.jsp?UserID=<%=encodedUsername%>&CustomerName=<%=encodedName%>' TARGET='display'>Withdraw</A></li>
<li><A HREF='/CSCI6810/PreDeposit.jsp?UserID=<%=encodedUsername%>&CustomerName=<%=encodedName%>' TARGET='display'>Deposit</A></li>
<li><A HREF='/CSCI6810/PreTransfer.jsp?UserID=<%=encodedUsername%>&CustomerName=<%=encodedName%>' TARGET='display'>Transfer</A></li>
<li><A HREF='/CSCI6810/InquireTransactions.jsp?UserID=<%=encodedUsername%>&CustomerName=<%=encodedName%>' TARGET='display'>Inquire Transaction</A></li>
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
