<!--
/******************************************************************************
*	Program Author: Kavita for CSCI 6810 Java and the Internet	  *
*	Date: November, 2018													  *
*******************************************************************************/
-->
<%@ page import="java.io.*" %>
<%@ page import="java.util.*" %>
<%@ page import="com.mishra.*" %>
<%@ page errorPage="error.jsp" %>

<%
String UName = request.getParameter("UserID");
String Name = request.getParameter("CustomerName");
String errorMessage = "";
String checkingAcctNum = "N/A";
String savingAcctNum = "N/A";
float checkingBalance = 0;
float savingBalance = 0;

try {
    if (UName == null || UName.trim().isEmpty()) {
        errorMessage = "User ID is required. Please log in again.";
    } else {
        CheckingAccount ca = new CheckingAccount();
        String caNum = ca.getAccno(UName);
        if (caNum != null && !caNum.isEmpty() && caNum.length() >= 4) {
            checkingAcctNum = caNum.substring(caNum.length() - 4);
            checkingBalance = ca.getBalance();
            if (checkingBalance < 0) {
                checkingBalance = 0;
            }
        } else if (ca.getLastError() != null && !ca.getLastError().isEmpty()) {
            errorMessage = ca.getLastError();
        }
        
        SavingAccount sa = new SavingAccount();
        String saNum = sa.getAccno(UName);
        if (saNum != null && !saNum.isEmpty() && saNum.length() >= 4) {
            savingAcctNum = saNum.substring(saNum.length() - 4);
            savingBalance = sa.getBalance();
            if (savingBalance < 0) {
                savingBalance = 0;
            }
        } else if (sa.getLastError() != null && !sa.getLastError().isEmpty() && errorMessage.isEmpty()) {
            errorMessage = sa.getLastError();
        }
    }
} catch (Exception e) {
    errorMessage = "An error occurred while loading account information. Please try again.";
    System.err.println("AccountOverview error: " + e.getMessage());
    e.printStackTrace();
}
%>

<!DOCTYPE html>
<html>
<head><title>Account Overview</title></head>
<body bgcolor='#F1F1FD'>
    <% if (!errorMessage.isEmpty()) { %>
        <p align='center' style='color: #cc0000;'><%= errorMessage %></p>
    <% } %>
    
    <form name="AccountOverviewForm" action="" method="POST">
        <input type='hidden' name='UserID' value='<%= UName != null ? UName : "" %>'>
        <input type='hidden' name='CustomerName' value='<%= Name != null ? Name : "" %>'>

        <table cellPadding='3' align='center'>
            <tr bgcolor='#F1F1FD'>
                <td>Account Type</td>
                <td>Account Number</td>
                <td>Balance</td>
            </tr>
            <tr bgcolor='#F1F1FD'>
                <td>Checking Account</td>
                <td>****<%= checkingAcctNum %></td>
                <td>$<%= String.format("%.2f", checkingBalance) %></td>
            </tr>
            <tr bgcolor='#F1F1FD'>
                <td>Saving Account</td>
                <td>****<%= savingAcctNum %></td>
                <td>$<%= String.format("%.2f", savingBalance) %></td>
            </tr>
        </table>
        <br>
        <center><input type="submit" name='submitBNTN' value='Refresh'></center>
        <br>
    </form>
</body>
</html>
