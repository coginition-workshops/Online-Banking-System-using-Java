<!--
/******************************************************************************
*	Program Author: Kavita for CSCI 6810 Java and the Internet	  *
*	Date: November, 2018													  *
*******************************************************************************/
-->
<%@ page import="java.io.*" %>
<%@ page import="java.util.*" %>
<%@ page import="java.lang.*" %>
<%@ page import="com.mishra.*" %>

<%
String UName = new String("");
	UName = request.getParameter( "UserID" );
	//out.println("Your username is " + UName);
			
	String Name = new String("");
	Name = request.getParameter("CustomerName");
	//out.println("Your customername is " + Name);
	
	
	CheckingAccount ca;
	SavingAccount sa;
	ca = new CheckingAccount();
	String caAccNo = ca.getAccno(UName);
	float caBalance = ca.getBalance();
	sa = new SavingAccount();
        String saAccNo = sa.getAccno(UName);
	float saBalance = sa.getBalance();
	
%>

<HTML><HEAD></HEAD>
<BODY>
    <FORM NAME="AccountOverviewForm" ACTION="" METHOD ="POST">
        <INPUT TYPE='hidden' NAME='UserID' VALUE='<%=request.getParameter("UserID")%>'>

        <TABLE cellPadding=3 ALIGN='center'>

            <TR bgcolor='#F1F1FD'>
                <td> Account Type</td>
		<td> Account Number</td>
          	<td> Balance</td>
            </TR>
            <TR bgcolor='#F1F1FD'>
	        <td><%= "Checking Account" %></td> 
		<td><%= caAccNo != null && caAccNo.length() >= 4 ? caAccNo.substring(caAccNo.length()-4) : caAccNo %></td>
		<td><%= caBalance %></td>
            </TR>
            <TR bgcolor='#F1F1FD'>
	    	<td><%= "Saving Account" %></td> 
		<td><%= saAccNo != null && saAccNo.length() >= 4 ? saAccNo.substring(saAccNo.length()-4) : saAccNo %></td>
		<td><%= saBalance %></td>
            </TR>
            </TABLE><BR>
		<CENTER><INPUT TYPE="SUBMIT" NAME='submitBNTN' VALUE='Refresh'></CENTER><BR>
		
	</FORM>

	</BODY>
	</HTML>
<SCRIPT LANGUAGE='JavaScript'>
</SCRIPT>
