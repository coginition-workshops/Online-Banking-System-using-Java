<!--
/******************************************************************************
*	Program Author: Dr. Yongming Tang for CSCI 6810 Java and the Internet	  *
*	Date: September, 2012													  *
*******************************************************************************/
-->

<%-- 
  Deposit.jsp - Deposit Funds Form
  
  Provides a form for depositing money into either a Checking or Savings account.
  The form posts back to itself for processing. The UserID is passed as a hidden
  field to maintain the authenticated session context.
  
  Form Fields:
    - CheckingOrSavings: dropdown to select target account type
    - AmountField: text input for the deposit amount
    - UserID: hidden field containing the authenticated user's ID
--%>

<HTML><HEAD></HEAD>
<BODY>
    <!-- Deposit form - posts back to itself for server-side processing -->
    <FORM NAME="DepositForm" ACTION="/CSCI6810/Deposit.jsp" METHOD ="POST">
        <INPUT TYPE='hidden' NAME='UserID' VALUE='<%=request.getParameter("UserID")%>'>

        <TABLE cellPadding=3 ALIGN='center'>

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
