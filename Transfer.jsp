<%--
/******************************************************************************
 * Transfer.jsp - Fund Transfer Interface
 *
 * Program Author: Dr. Yongming Tang for CSCI 6810 Java and the Internet
 * Date: September, 2012
 *
 * This JSP page provides a form for transferring funds between checking and
 * savings accounts. It is a self-posting form that submits back to itself
 * for processing the transfer transaction.
 *
 * Functionality:
 * - Displays two dropdowns: source account ("Transfer From") and destination
 *   account ("Transfer To"), each offering Checking or Savings
 * - Accepts the transfer amount via a text input field
 * - On form submission, withdraws from the source account and deposits into
 *   the destination account, then records the transaction
 *
 * URL Parameters:
 * - UserID: The logged-in user's username (preserved as a hidden field)
 *
 * Form Fields:
 * - FromCheckingOrSavings: Dropdown to select the source account
 * - ToCheckingOrSavings: Dropdown to select the destination account
 * - AmountField: Text input for the transfer amount
 *
 * @see CheckingAccount - Source/destination for checking account operations
 * @see SavingAccount - Source/destination for savings account operations
 * @see Transaction#recordTransaction() - Records the transfer transaction
 ******************************************************************************/
--%>

<HTML><HEAD></HEAD>
<BODY>
    <!-- Transfer form - submits back to itself for server-side processing -->
    <FORM NAME="TransferForm" ACTION="/CSCI6810/Transfer.jsp" METHOD ="POST">
        <!-- Hidden field to preserve the UserID across form submissions -->
        <INPUT TYPE='hidden' NAME='UserID' VALUE='<%=request.getParameter("UserID")%>'>

        <TABLE cellPadding=3 ALIGN='center'>

            <!-- Source account selection dropdown -->
            <TR bgcolor='#ECFAEB'>
                <TD>Transfer From:</TD>
                <TD>
                    <select size="1" name="FromCheckingOrSavings">
		    	<option selected value="Checking">Checking</option>
		    	<option value="Savings">Savings</option>
  	            </select>
                </TD>
            </TR>
            <TR bgcolor='#ECFAEB'>
                <TD>Transfer To:</TD>
                <TD>
                    <select size="1" name="ToCheckingOrSavings">
		    	<option value="Checking">Checking</option>
		    	<option selected value="Savings">Savings</option>
  	            </select>
                </TD>
            </TR>
            <TR bgcolor='#F1F1FD'>
                <TD>Amount to Transfer:</TD>
                <TD>
                   <INPUT TYPE='text' NAME='AmountField' Value='' SIZE='15'>
                </TD>
            </TR>
          </TABLE><BR>
<CENTER><INPUT TYPE="SUBMIT" NAME='submitBNTN' VALUE='Make Transfer'></CENTER><BR>
</FORM>

</BODY>
</HTML>
<SCRIPT LANGUAGE='JavaScript'>
</SCRIPT>
