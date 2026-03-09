<!--
/******************************************************************************
*	Program Author: Dr. Yongming Tang for CSCI 6810 Java and the Internet	  *
*	Date: September, 2012													  *
*******************************************************************************/
-->

<%-- 
  Withdraw.jsp - Withdraw Funds Form
  
  Provides a form for withdrawing money from either a Checking or Savings account.
  The withdrawal will only succeed if the account has sufficient balance.
  The form posts to the WithdrawServlet for processing.
  
  Form Fields:
    - CheckingOrSavings: dropdown to select source account type
    - AmountField: text input for the withdrawal amount
    - UserID: hidden field containing the authenticated user's ID
--%>

<HTML><HEAD></HEAD>
<BODY>
    <!-- Withdrawal form - posts to WithdrawServlet for server-side processing -->
    <FORM NAME="WithdrawForm" ACTION="/WithdrawServlet" METHOD ="POST">
        <INPUT TYPE='hidden' NAME='UserID' VALUE='<%=request.getParameter("UserID")%>'>

        <TABLE cellPadding=3 ALIGN='center'>

            <TR bgcolor='#ECFAEB'>
                <TD>Withdraw From:</TD>
                <TD>
                    <select size="1" name="CheckingOrSavings">
		    	<option selected value="Checking">Checking</option>
		    	<option value="Savings">Savings</option>    
  	            </select>
                </TD>
            </TR>

            <TR bgcolor='#F1F1FD'>
                <TD>Amount to Withdraw:</TD>
                <TD>
                   <INPUT TYPE='text' NAME='AmountField' Value='' SIZE='15'>
                </TD>
            </TR>
          </TABLE><BR>
<CENTER><INPUT TYPE="SUBMIT" NAME='submitBNTN' VALUE='Make Withdrawal'></CENTER><BR>
</FORM>

</BODY>
</HTML>
<SCRIPT LANGUAGE='JavaScript'>
</SCRIPT>
