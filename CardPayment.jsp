<!--
/******************************************************************************
*	Program Author: Devin for CSCI 6810 Java and the Internet	              *
*	Date: February, 2026													  *
*******************************************************************************/
-->

<%@ page import="java.io.*" %>
<%@ page import="java.util.*" %>
<%@ page import="java.lang.*" %>
<%@ page import="com.mishra.*" %>

<%
    String UserID = request.getParameter("UserID");
    String CustomerName = request.getParameter("CustomerName");
    String message = "";
    String messageType = "";
    
    if (request.getMethod().equals("POST")) {
        String cardNumber = request.getParameter("CardNumber");
        String cardHolderName = request.getParameter("CardHolderName");
        String expiryDate = request.getParameter("ExpiryDate");
        String cvv = request.getParameter("CVV");
        String amount = request.getParameter("AmountField");
        
        if (cardNumber != null && !cardNumber.isEmpty() && 
            cardHolderName != null && !cardHolderName.isEmpty() &&
            expiryDate != null && !expiryDate.isEmpty() &&
            cvv != null && !cvv.isEmpty() &&
            amount != null && !amount.isEmpty()) {
            
            CardPayment payment = new CardPayment(cardNumber, cardHolderName, expiryDate, cvv, UserID, amount);
            String transactionNumber = payment.processPayment();
            
            if (payment.getPaymentStatus().equals("SUCCESS")) {
                message = "Payment Successful! Transaction Number: " + transactionNumber + " Amount: $" + payment.getAmount();
                messageType = "success";
            } else {
                message = "Payment Failed: " + payment.getPaymentStatus();
                messageType = "error";
            }
        } else {
            message = "Please fill in all required fields.";
            messageType = "error";
        }
    }
%>

<HTML>
<HEAD>
<TITLE>Card Payment</TITLE>
<STYLE>
    body {
        font-family: Arial, sans-serif;
        margin: 20px;
    }
    .form-container {
        max-width: 450px;
        margin: 0 auto;
        padding: 20px;
        border: 1px solid #ccc;
        border-radius: 5px;
        background-color: #f9f9f9;
    }
    .form-title {
        text-align: center;
        color: #333;
        margin-bottom: 20px;
    }
    .message-success {
        background-color: #d4edda;
        color: #155724;
        padding: 10px;
        border-radius: 5px;
        margin-bottom: 15px;
        text-align: center;
    }
    .message-error {
        background-color: #f8d7da;
        color: #721c24;
        padding: 10px;
        border-radius: 5px;
        margin-bottom: 15px;
        text-align: center;
    }
    table {
        width: 100%;
    }
    td {
        padding: 8px;
    }
    input[type="text"], input[type="password"] {
        width: 100%;
        padding: 8px;
        border: 1px solid #ccc;
        border-radius: 4px;
        box-sizing: border-box;
    }
    input[type="submit"] {
        background-color: #4CAF50;
        color: white;
        padding: 10px 20px;
        border: none;
        border-radius: 4px;
        cursor: pointer;
        font-size: 16px;
    }
    input[type="submit"]:hover {
        background-color: #45a049;
    }
    .card-icon {
        font-size: 24px;
        text-align: center;
        margin-bottom: 10px;
    }
</STYLE>
</HEAD>
<BODY>
    <div class="form-container">
        <h2 class="form-title">Card Payment</h2>
        
        <% if (!message.isEmpty()) { %>
            <div class="message-<%= messageType %>">
                <%= message %>
            </div>
        <% } %>
        
        <FORM NAME="CardPaymentForm" ACTION="/CSCI6810/CardPayment.jsp" METHOD="POST">
            <INPUT TYPE="hidden" NAME="UserID" VALUE="<%= UserID %>">
            <INPUT TYPE="hidden" NAME="CustomerName" VALUE="<%= CustomerName %>">
            
            <TABLE cellPadding="3">
                <TR bgcolor="#ECFAEB">
                    <TD>Card Number:</TD>
                    <TD>
                        <INPUT TYPE="text" NAME="CardNumber" VALUE="" SIZE="20" maxlength="19" placeholder="1234 5678 9012 3456">
                    </TD>
                </TR>
                
                <TR bgcolor="#F1F1FD">
                    <TD>Cardholder Name:</TD>
                    <TD>
                        <INPUT TYPE="text" NAME="CardHolderName" VALUE="" SIZE="20" placeholder="John Doe">
                    </TD>
                </TR>
                
                <TR bgcolor="#ECFAEB">
                    <TD>Expiry Date:</TD>
                    <TD>
                        <INPUT TYPE="text" NAME="ExpiryDate" VALUE="" SIZE="5" maxlength="5" placeholder="MM/YY">
                    </TD>
                </TR>
                
                <TR bgcolor="#F1F1FD">
                    <TD>CVV:</TD>
                    <TD>
                        <INPUT TYPE="password" NAME="CVV" VALUE="" SIZE="4" maxlength="4" placeholder="123">
                    </TD>
                </TR>
                
                <TR bgcolor="#ECFAEB">
                    <TD>Amount ($):</TD>
                    <TD>
                        <INPUT TYPE="text" NAME="AmountField" VALUE="" SIZE="15" placeholder="0.00">
                    </TD>
                </TR>
            </TABLE>
            <BR>
            <CENTER>
                <INPUT TYPE="SUBMIT" NAME="submitBTN" VALUE="Make Payment" onclick="return checkInputs()">
            </CENTER>
            <BR>
        </FORM>
    </div>
</BODY>
</HTML>

<SCRIPT LANGUAGE="JavaScript">
function checkInputs() {
    var Prompts = "";
    var cardNumber = document.CardPaymentForm.CardNumber.value;
    var cardHolderName = document.CardPaymentForm.CardHolderName.value;
    var expiryDate = document.CardPaymentForm.ExpiryDate.value;
    var cvv = document.CardPaymentForm.CVV.value;
    var amount = document.CardPaymentForm.AmountField.value;
    
    if (cardNumber == "") {
        Prompts += "Please enter your card number!\n";
    } else if (cardNumber.replace(/\s/g, '').length < 13 || cardNumber.replace(/\s/g, '').length > 19) {
        Prompts += "Card number must be between 13 and 19 digits!\n";
    }
    
    if (cardHolderName == "") {
        Prompts += "Please enter the cardholder name!\n";
    }
    
    if (expiryDate == "") {
        Prompts += "Please enter the expiry date!\n";
    } else if (!/^\d{2}\/\d{2}$/.test(expiryDate)) {
        Prompts += "Expiry date must be in MM/YY format!\n";
    }
    
    if (cvv == "") {
        Prompts += "Please enter the CVV!\n";
    } else if (cvv.length < 3 || cvv.length > 4) {
        Prompts += "CVV must be 3 or 4 digits!\n";
    }
    
    if (amount == "") {
        Prompts += "Please enter the amount!\n";
    } else if (isNaN(amount) || parseFloat(amount) <= 0) {
        Prompts += "Please enter a valid amount greater than 0!\n";
    }
    
    if (Prompts != "") {
        window.alert(Prompts);
        return false;
    }
    return true;
}
</SCRIPT>
