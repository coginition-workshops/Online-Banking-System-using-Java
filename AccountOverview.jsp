<%--
/******************************************************************************
 * AccountOverview.jsp - Account Balance Summary Page
 *
 * Program Author: Kavita for CSCI 6810 Java and the Internet
 * Date: November, 2018
 *
 * This JSP page displays the default post-login view showing an overview of
 * the customer's checking and savings account balances. It is loaded into the
 * "display" frame when the user clicks the "Account Overview" tab.
 *
 * Functionality:
 * - Retrieves UserID and CustomerName from URL query parameters
 * - Creates CheckingAccount and SavingsAccount instances to fetch account info
 * - Displays account type, last 4 digits of account number, and current balance
 * - Provides a "Refresh" button to reload the current balances
 *
 * URL Parameters:
 * - UserID: The logged-in user's username (passed from afterlogin.jsp)
 * - CustomerName: The logged-in user's full name
 *
 * @see afterlogin.jsp (navigation hub that links to this page)
 * @see CheckingAccount, SavingsAccount (entity classes for account data)
 ******************************************************************************/
--%>

<%@ page import="java.io.*" %>
<%@ page import="java.util.*" %>
<%@ page import="java.lang.*" %>
<%@ page import="Com.Gandhi.*;" %>

<%
// Retrieve the authenticated user's ID and name from URL parameters
String UName = new String("");
	UName = request.getParameter( "UserID" );
	//out.println("Your username is " + UName);
			
	String Name = new String("");
	Name = request.getParameter("CustomerName");
	//out.println("Your customername is " + Name);
	
	// Create account instances and fetch account information for the current user
	CheckingAccount ca;
	SavingsAccount sa;
	ca = new CheckingAccount();
	ca.getAccountInfo(UName);
	sa = new SavingsAccount();
        sa.getAccountInfo(UName);
	
%>

<HTML><HEAD></HEAD>
<BODY>
    <!-- Account overview form - displays checking and savings account details -->
    <FORM NAME="AccountOverviewForm" ACTION="" METHOD ="POST">
        <!-- Hidden field to preserve the UserID across form submissions -->
        <INPUT TYPE='hidden' NAME='UserID' VALUE='<%=request.getParameter("UserID")%>'>

        <!-- Account summary table with headers for type, number, and balance -->
        <TABLE cellPadding=3 ALIGN='center'>

            <TR bgcolor='#F1F1FD'>
                <td> Account Type</td>
		<td> Account Number</td>
          	<td> Balance</td>
            </TR>
            <TR bgcolor='#F1F1FD'>
	        <td><%= "Checking Account" %></td> 
		<td><%= ca.getAccountNumber().substring(ca.getAccountNumber().length()-4) %></td>
		<td><%= ca.getBalanceValue() %></td>
            </TR>
            <TR bgcolor='#F1F1FD'>
	    	<td><%= "Saving Account" %></td> 
		<td><%= sa.getSavingsAccountNumber().substring(sa.getSavingsAccountNumber().length()-4) %></td>
		<td><%= sa.getBalanceValue() %></td>
            </TR>
            </TABLE><BR>
		<CENTER><INPUT TYPE="SUBMIT" NAME='submitBNTN' VALUE='Refresh'></CENTER><BR>
		
	</FORM>

	</BODY>
	</HTML>
<SCRIPT LANGUAGE='JavaScript'>
</SCRIPT>
