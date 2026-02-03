/******************************************************************************
*	Program Author: Dr. Yongming Tang for CSCI 6810 Java and the Internet	  *
*	Date: September, 2012													  *
*   Updated: Performance improvements - Thread-safe servlet, StringBuilder    *
*******************************************************************************/

import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;
import com.mishra.*;

public class SignUpServlet extends HttpServlet {

   @Override
   public void init(ServletConfig config) throws ServletException {
      super.init(config);
   }

   @Override
   protected void doGet(HttpServletRequest req, HttpServletResponse res)
         throws ServletException, IOException {
      doPost(req, res);
   }

   @Override
   protected void doPost(HttpServletRequest req, HttpServletResponse res)
         throws ServletException, IOException {

      res.setContentType("text/html");

      String username = req.getParameter("UsernameField");
      String password = req.getParameter("PasswordField");
      String reEnterPassword = req.getParameter("RePasswordField");
      String customerName = req.getParameter("NameField");

      Account acct = new Account(username, password, reEnterPassword, customerName);

      try (PrintWriter output = res.getWriter()) {
         if (acct.signUp()) {
            showSuccess(output, username);
         } else {
            output.println("Account creation failed because of existing username or invalid username. Please try again!");
         }
      }
   }

   private void showSuccess(PrintWriter output, String username) {
      StringBuilder buf = new StringBuilder();
      buf.append("<HTML><HEAD></HEAD>\n")
         .append("<BODY bgcolor='#F1F1FD'>\n")
         .append("<h4 ALIGN='center'>Congratulations! You have an account with us. Thank you! You can login now.</h4>\n")
         .append("<FORM NAME=\"LoginPage\" ACTION=\"/LoginSrvlet\" METHOD =\"POST\">\n")
         .append("<TABLE cellPadding='3' ALIGN='center'>\n")
         .append("<TR bgcolor='#ECFAEB'>\n")
         .append("<TD>USERNAME:</TD>\n")
         .append("<TD>\n")
         .append("<INPUT TYPE='text' NAME='UserName' Value=\"").append(escapeHtml(username)).append("\" SIZE='15' focused>\n")
         .append("</TD>\n")
         .append("</TR>\n")
         .append("<TR bgcolor='#ECFAEB'>\n")
         .append("<TD>PASSWORD:</TD>\n")
         .append("<TD>\n")
         .append("<INPUT TYPE='password' NAME='PassWord' Value='' SIZE='15'>\n")
         .append("<INPUT TYPE='button' NAME='submitBTN' VALUE='Login' onClick=\"checkInputs()\">\n")
         .append("</TD>\n")
         .append("</TR>\n")
         .append("</TABLE>\n")
         .append("</FORM>\n")
         .append("</BODY>\n")
         .append("<SCRIPT LANGUAGE=\"JavaScript\">\n")
         .append("function checkInputs()\n")
         .append("{\n")
         .append("var Prompts = \"\";\n")
         .append("Username = window.document.LoginPage.UserName.value;\n")
         .append("Password = window.document.LoginPage.PassWord.value;\n")
         .append("if (Username == \"\" || Password == \"\") {\n")
         .append("if (Username == \"\")\n")
         .append("Prompts +=\"Please enter your username!\\n\";\n")
         .append("if (Password == \"\")\n")
         .append("Prompts +=\"Please enter your password!\\n\";\n")
         .append("if (Prompts != \"\")\n")
         .append("window.alert(Prompts);\n")
         .append("} else {\n")
         .append("document.LoginPage.submit();\n")
         .append("}\n")
         .append("}\n")
         .append("</SCRIPT>\n")
         .append("</HTML>\n");

      output.println(buf.toString());
   }

   private String escapeHtml(String input) {
      if (input == null) {
         return "";
      }
      return input.replace("&", "&amp;")
                  .replace("<", "&lt;")
                  .replace(">", "&gt;")
                  .replace("\"", "&quot;")
                  .replace("'", "&#39;");
   }

   @Override
   public void destroy() {
   }
}
