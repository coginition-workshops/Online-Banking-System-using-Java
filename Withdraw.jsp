<!--
/******************************************************************************
*	Program Author: Dr. Yongming Tang for CSCI 6810 Java and the Internet	  *
*	Date: September, 2012													  *
*******************************************************************************/
-->
<%@ page import="com.mishra.*" %>
<%@ page errorPage="error.jsp" %>

<%
String UName = request.getParameter("UserID");
String errorMessage = "";

if (UName == null || UName.trim().isEmpty()) {
    errorMessage = "User session expired. Please log in again.";
}
%>

<!DOCTYPE html>
<html>
<head><title>Withdraw</title></head>
<body bgcolor='#F1F1FD'>
    <% if (!errorMessage.isEmpty()) { %>
        <p align='center' style='color: #cc0000;'><%= errorMessage %></p>
    <% } %>
    
    <form name="WithdrawForm" action="/WithdrawServlet" method="POST" onsubmit="return validateForm()">
        <input type='hidden' name='UserID' value='<%= UName != null ? UName : "" %>'>

        <table cellPadding='3' align='center'>
            <tr bgcolor='#ECFAEB'>
                <td>Withdraw From:</td>
                <td>
                    <select size="1" name="CheckingOrSavings">
                        <option selected value="Checking">Checking</option>
                        <option value="Savings">Savings</option>
                    </select>
                </td>
            </tr>
            <tr bgcolor='#F1F1FD'>
                <td>Amount to Withdraw:</td>
                <td>
                    <input type='text' name='AmountField' value='' size='15'>
                </td>
            </tr>
        </table>
        <br>
        <center><input type="submit" name='submitBNTN' value='Make Withdrawal'></center>
        <br>
    </form>
</body>
</html>
<script type='text/javascript'>
function validateForm() {
    var amount = document.forms["WithdrawForm"]["AmountField"].value;
    if (amount == null || amount.trim() === "") {
        alert("Please enter an amount to withdraw.");
        return false;
    }
    var amountNum = parseFloat(amount);
    if (isNaN(amountNum) || amountNum <= 0) {
        alert("Please enter a valid positive amount.");
        return false;
    }
    return true;
}
</script>
