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
String amountStr = request.getParameter("AmountField");
String accountType = request.getParameter("CheckingOrSavings");
String message = "";
String messageColor = "#cc0000";

if (amountStr != null && !amountStr.trim().isEmpty() && accountType != null) {
    try {
        float amount = Float.parseFloat(amountStr.trim());
        if (amount <= 0) {
            message = "Deposit amount must be greater than zero.";
        } else if (UName == null || UName.trim().isEmpty()) {
            message = "User session expired. Please log in again.";
        } else {
            boolean success = false;
            String lastError = "";
            
            if ("Checking".equals(accountType)) {
                CheckingAccount ca = new CheckingAccount();
                String accNo = ca.getAccno(UName);
                if (accNo != null && !accNo.isEmpty()) {
                    CheckingAccount caDeposit = new CheckingAccount(accNo, "", UName, amountStr);
                    success = caDeposit.deposit(UName);
                    lastError = caDeposit.getLastError();
                } else {
                    lastError = ca.getLastError();
                    if (lastError == null || lastError.isEmpty()) {
                        lastError = "Checking account not found.";
                    }
                }
            } else {
                SavingAccount sa = new SavingAccount();
                String accNo = sa.getAccno(UName);
                if (accNo != null && !accNo.isEmpty()) {
                    SavingAccount saDeposit = new SavingAccount(accNo, "", UName, amountStr);
                    success = saDeposit.deposit(UName);
                    lastError = saDeposit.getLastError();
                } else {
                    lastError = sa.getLastError();
                    if (lastError == null || lastError.isEmpty()) {
                        lastError = "Saving account not found.";
                    }
                }
            }
            
            if (success) {
                message = "Deposit of $" + String.format("%.2f", amount) + " to " + accountType + " account was successful!";
                messageColor = "#006600";
            } else {
                message = lastError != null && !lastError.isEmpty() ? lastError : "Deposit failed. Please try again.";
            }
        }
    } catch (NumberFormatException e) {
        message = "Invalid amount format. Please enter a valid number.";
    } catch (Exception e) {
        message = "An error occurred during deposit. Please try again.";
        System.err.println("Deposit error: " + e.getMessage());
        e.printStackTrace();
    }
}
%>

<!DOCTYPE html>
<html>
<head><title>Deposit</title></head>
<body bgcolor='#F1F1FD'>
    <% if (!message.isEmpty()) { %>
        <p align='center' style='color: <%= messageColor %>;'><%= message %></p>
    <% } %>
    
    <form name="DepositForm" action="/CSCI6810/Deposit.jsp" method="POST" onsubmit="return validateForm()">
        <input type='hidden' name='UserID' value='<%= UName != null ? UName : "" %>'>

        <table cellPadding='3' align='center'>
            <tr bgcolor='#ECFAEB'>
                <td>Deposit To:</td>
                <td>
                    <select size="1" name="CheckingOrSavings">
                        <option selected value="Checking">Checking</option>
                        <option value="Savings">Savings</option>
                    </select>
                </td>
            </tr>
            <tr bgcolor='#F1F1FD'>
                <td>Amount to Deposit:</td>
                <td>
                    <input type='text' name='AmountField' value='' size='15'>
                </td>
            </tr>
        </table>
        <br>
        <center><input type="submit" name='submitBNTN' value='Deposit'></center>
        <br>
    </form>
</body>
</html>
<script type='text/javascript'>
function validateForm() {
    var amount = document.forms["DepositForm"]["AmountField"].value;
    if (amount == null || amount.trim() === "") {
        alert("Please enter an amount to deposit.");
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
