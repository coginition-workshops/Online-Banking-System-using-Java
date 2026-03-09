<!--
/******************************************************************************
*	Program Author: Dr. Yongming Tang for CSCI 6810 Java and the Internet	  *
*	Date: September, 2012													  *
*******************************************************************************/
-->

<%-- 
  OpenBankAccount.jsp - Open New Bank Account Form
  
  Provides a form for opening a new Checking or Savings account.
  The user must specify account details including a unique account number
  and an opening deposit amount. The form posts back to itself for processing.
  
  Form Fields:
    - CheckingOrSavings: dropdown to select account type to open
    - UserNameField: the user's login username
    - CustomerNameField: the user's full name
    - AccountNumberField: the desired account number (must be unique)
    - OpeningDepositField: the initial deposit amount
    - UserID: hidden field containing the authenticated user's ID
--%>

<HTML><HEAD></HEAD>
<BODY>
    <!-- Open Bank Account form - posts back to itself for server-side processing -->
    <FORM NAME="OpenBankAccountForm" ACTION="/CSCI6810/OpenBankAccount.jsp" METHOD ="POST">
        <INPUT TYPE='hidden' NAME='UserID' VALUE='<%=request.getParameter("UserID")%>'>

        <TABLE cellPadding=3 ALIGN='center'>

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
