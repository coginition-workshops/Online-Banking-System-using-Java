<%--
/******************************************************************************
 * Deposit.jsp - Fund Deposit Interface
 *
 * Program Author: Dr. Yongming Tang for CSCI 6810 Java and the Internet
 * Date: September, 2012
 *
 * This JSP page provides a form for depositing funds into either a checking
 * or savings account. It is a self-posting form that submits back to itself
 * for processing the deposit transaction.
 *
 * Functionality:
 * - Displays a dropdown to select account type (Checking or Savings)
 * - Accepts the deposit amount via a text input field
 * - On form submission, processes the deposit by updating the account balance
 *   and recording the transaction
 *
 * URL Parameters:
 * - UserID: The logged-in user's username (preserved as a hidden field)
 *
 * Form Fields:
 * - CheckingOrSavings: Dropdown to select the target account type
 * - AmountField: Text input for the deposit amount
 *
 * @see CheckingAccount#deposit(String) - Handles checking account deposits
 * @see SavingAccount#deposit(String) - Handles savings account deposits
 * @see Transaction#recordTransaction() - Records the deposit transaction
 ******************************************************************************/
--%>

<HTML><HEAD></HEAD>
<BODY>
    <!-- Deposit form - submits back to itself for server-side processing -->
    <FORM NAME="DepositForm" ACTION="/CSCI6810/Deposit.jsp" METHOD ="POST">
        <!-- Hidden field to preserve the UserID across form submissions -->
        <INPUT TYPE='hidden' NAME='UserID' VALUE='<%=request.getParameter("UserID")%>'>

        <TABLE cellPadding=3 ALIGN='center'>

            <!-- Account type selection dropdown -->
            <TR bgcolor='#ECFAEB'>
                <TD>Deposit From:</TD>
                <TD>
                    <select size="1" name="CheckingOrSavings">
		    	<option selected value="Checking">Checking</option>
		    	<option value="Savings">Savings</option>    
  	            </select>
                </TD>
            </TR>

            <TR bgcolor='#F1F1FD'>
                <TD>Amount to Deposit:</TD>
                <TD>
                   <INPUT TYPE='text' NAME='AmountField' Value='' SIZE='15'>
                </TD>
            </TR>
          </TABLE><BR>
<CENTER><INPUT TYPE="SUBMIT" NAME='submitBNTN' VALUE='Deposit'></CENTER><BR>
</FORM>

</BODY>
</HTML>
<SCRIPT LANGUAGE='JavaScript'>
</SCRIPT>
