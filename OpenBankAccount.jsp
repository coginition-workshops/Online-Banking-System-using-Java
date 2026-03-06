<%--
/******************************************************************************
 * OpenBankAccount.jsp - New Account Creation Interface
 *
 * Program Author: Dr. Yongming Tang for CSCI 6810 Java and the Internet
 * Date: September, 2012
 *
 * This JSP page provides a form for opening a new checking or savings account.
 * It is a self-posting form that submits back to itself for processing the
 * account creation and initial deposit.
 *
 * Functionality:
 * - Allows selection of account type (Checking or Savings) via dropdown
 * - Collects required information: username, customer name, account number,
 *   and opening deposit amount
 * - On form submission, creates the new account in the database and records
 *   the opening deposit as a transaction
 *
 * URL Parameters:
 * - UserID: The logged-in user's username (preserved as a hidden field)
 *
 * Form Fields:
 * - CheckingOrSavings: Dropdown to select account type to open
 * - UserNameField: The username associated with the account
 * - CustomerNameField: The customer's full name
 * - AccountNumberField: The desired account number
 * - OpeningDepositField: The initial deposit amount
 *
 * @see CheckingAccount#openAcct() - Creates new checking accounts
 * @see SavingAccount#openAcct() - Creates new savings accounts
 * @see Transaction#recordTransaction() - Records the opening deposit transaction
 ******************************************************************************/
--%>

<HTML><HEAD></HEAD>
<BODY>
    <!-- Account creation form - submits back to itself for processing -->
    <FORM NAME="OpenBankAccountForm" ACTION="/CSCI6810/OpenBankAccount.jsp" METHOD ="POST">
        <!-- Hidden field to preserve the UserID across form submissions -->
        <INPUT TYPE='hidden' NAME='UserID' VALUE='<%=request.getParameter("UserID")%>'>

        <TABLE cellPadding=3 ALIGN='center'>

            <!-- Account type selection dropdown -->
            <TR bgcolor='#ECFAEB'>
                <TD>Open Bank Account:</TD>
                <TD>
                    <select size="1" name="CheckingOrSavings">
		    	<option selected value="Checking">Checking</option>
		    	<option value="Savings">Savings</option>    
  	            </select>
                </TD>
            </TR>

            <TR bgcolor='#F1F1FD'>
                <TD>User Name:</TD>
                <TD>
                   <INPUT TYPE='text' NAME='UserNameField' Value='' SIZE='15'>
                </TD>
            </TR>
            <TR bgcolor='#F1F1FD'>
	        <TD>Customer Name:</TD>
	        <TD>
	           <INPUT TYPE='text' NAME='CustomerNameField' Value='' SIZE='15'>
	        </TD>
            </TR>
            <TR bgcolor='#F1F1FD'>
	    	<TD>Account Number:</TD>
	    	<TD>
	    	   <INPUT TYPE='text' NAME='AccountNumberField' Value='' SIZE='15'>
	    	</TD>
            </TR>
            <TR bgcolor='#F1F1FD'>
	        <TD>Opening Deposit:</TD>
	    	<TD>
	    	   <INPUT TYPE='text' NAME='OpeningDepositField' Value='' SIZE='15'>
	        </TD>
            </TR>
          </TABLE><BR>
<CENTER><INPUT TYPE="SUBMIT" NAME='submitBNTN' VALUE='Open'></CENTER><BR>
</FORM>

</BODY>
</HTML>
<SCRIPT LANGUAGE='JavaScript'>
</SCRIPT>
