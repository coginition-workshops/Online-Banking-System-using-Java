<%--
/******************************************************************************
 * Withdraw.jsp - Fund Withdrawal Interface
 *
 * Program Author: Dr. Yongming Tang for CSCI 6810 Java and the Internet
 * Date: September, 2012
 *
 * This JSP page provides a form for withdrawing funds from either a checking
 * or savings account. The form submits to the WithdrawServlet for processing.
 *
 * Functionality:
 * - Displays a dropdown to select account type (Checking or Savings)
 * - Accepts the withdrawal amount via a text input field
 * - On form submission, validates sufficient funds and processes the withdrawal
 *
 * URL Parameters:
 * - UserID: The logged-in user's username (preserved as a hidden field)
 *
 * Form Fields:
 * - CheckingOrSavings: Dropdown to select the source account type
 * - AmountField: Text input for the withdrawal amount
 *
 * @see CheckingAccount#Withdraw(String) - Handles checking account withdrawals
 * @see SavingAccount#Withdraw(String) - Handles savings account withdrawals
 * @see Transaction#recordTransaction() - Records the withdrawal transaction
 ******************************************************************************/
--%>

<HTML><HEAD></HEAD>
<BODY>
    <!-- Withdrawal form - submits to the WithdrawServlet for processing -->
    <FORM NAME="WithdrawForm" ACTION="/WithdrawServlet" METHOD ="POST">
        <!-- Hidden field to preserve the UserID across form submissions -->
        <INPUT TYPE='hidden' NAME='UserID' VALUE='<%=request.getParameter("UserID")%>'>

        <TABLE cellPadding=3 ALIGN='center'>

            <!-- Account type selection dropdown -->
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
