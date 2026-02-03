/******************************************************************************
*	Program Author: Dr. Yongming Tang for CSCI 6810 Java and the Internet	  *
*	Date: September, 2012													  *
*******************************************************************************/

import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;
import com.mishra.*;

public class SignUpServlet extends HttpServlet {
   private static final long serialVersionUID = 1L;

   public void init(ServletConfig config) throws ServletException {
      super.init(config);
   }

   public void doGet(HttpServletRequest req, HttpServletResponse res)
      throws ServletException, IOException {
      doPost(req, res);
   }

   public void doPost(HttpServletRequest req, HttpServletResponse res)
      throws ServletException, IOException {
      
      res.setContentType("text/html");
      PrintWriter output = res.getWriter();

      try {
         String Username = req.getParameter("UsernameField");
         String Password = req.getParameter("PasswordField");
         String Re_enterPassword = req.getParameter("RePasswordField");
         String CustomerName = req.getParameter("NameField");

         if (Username == null || Username.trim().isEmpty()) {
            showErrorPage(output, "Username is required", "Please enter a username.");
            return;
         }

         if (Password == null || Password.trim().isEmpty()) {
            showErrorPage(output, "Password is required", "Please enter a password.");
            return;
         }

         if (Re_enterPassword == null || Re_enterPassword.trim().isEmpty()) {
            showErrorPage(output, "Password confirmation is required", "Please re-enter your password.");
            return;
         }

         if (!Password.equals(Re_enterPassword)) {
            showErrorPage(output, "Passwords do not match", "Please ensure both passwords are the same.");
            return;
         }

         if (CustomerName == null || CustomerName.trim().isEmpty()) {
            showErrorPage(output, "Name is required", "Please enter your full name.");
            return;
         }

         Account Acct = new Account(Username.trim(), Password, Re_enterPassword, CustomerName.trim());
         if (Acct.signUp()) {
            showSuccess(output, Username.trim());
         } else {
            String errorMsg = Acct.getLastError();
            if (errorMsg == null || errorMsg.isEmpty()) {
               errorMsg = "Account creation failed. Username may already exist.";
            }
            showErrorPage(output, "Sign Up Failed", errorMsg);
         }
      } catch (Exception e) {
         System.err.println("Error during sign up: " + e.getMessage());
         e.printStackTrace();
         showErrorPage(output, "System Error", "An unexpected error occurred. Please try again later.");
      }
   }

   private void showSuccess(PrintWriter output, String Username) {
      StringBuilder Buf = new StringBuilder();
      Buf.append("<!DOCTYPE html>\n");
      Buf.append("<html><head><title>Sign Up Successful</title></head>\n");
      Buf.append("<body bgcolor='#F1F1FD'>\n");
      Buf.append("<h4 align='center'>Congratulations! You have an account with us. Thank you! You can login now.</h4>\n");
      Buf.append("<form name='LoginPage' action='/OnlineLoginServlet' method='POST'>\n");
      Buf.append("<table cellPadding='3' align='center'>\n");
      Buf.append("<tr bgcolor='#ECFAEB'>\n");
      Buf.append("<td>USERNAME:</td>\n");
      Buf.append("<td><input type='text' name='UserName' value='").append(escapeHtml(Username)).append("' size='15'></td>\n");
      Buf.append("</tr>\n");
      Buf.append("<tr bgcolor='#ECFAEB'>\n");
      Buf.append("<td>PASSWORD:</td>\n");
      Buf.append("<td>\n");
      Buf.append("<input type='password' name='PassWord' value='' size='15'>\n");
      Buf.append("<input type='button' name='submitBTN' value='Login' onclick='checkInputs()'>\n");
      Buf.append("</td>\n");
      Buf.append("</tr>\n");
      Buf.append("</table>\n");
      Buf.append("</form>\n");
      Buf.append("<script type='text/javascript'>\n");
      Buf.append("function checkInputs() {\n");
      Buf.append("  var Prompts = '';\n");
      Buf.append("  var Username = document.LoginPage.UserName.value;\n");
      Buf.append("  var Password = document.LoginPage.PassWord.value;\n");
      Buf.append("  if (Username === '' || Password === '') {\n");
      Buf.append("    if (Username === '') Prompts += 'Please enter your username!\\n';\n");
      Buf.append("    if (Password === '') Prompts += 'Please enter your password!\\n';\n");
      Buf.append("    if (Prompts !== '') window.alert(Prompts);\n");
      Buf.append("  } else {\n");
      Buf.append("    document.LoginPage.submit();\n");
      Buf.append("  }\n");
      Buf.append("}\n");
      Buf.append("</script>\n");
      Buf.append("</body></html>\n");
      output.println(Buf.toString());
   }

   private void showErrorPage(PrintWriter output, String title, String message) {
      StringBuilder html = new StringBuilder();
      html.append("<!DOCTYPE html>\n");
      html.append("<html><head><title>").append(title).append("</title></head>\n");
      html.append("<body bgcolor='#F1F1FD'>\n");
      html.append("<h3 align='center' style='color: #cc0000;'>").append(title).append("</h3>\n");
      html.append("<p align='center'>").append(message).append("</p>\n");
      html.append("<p align='center'><a href='SignUp.html'>Back to Sign Up</a></p>\n");
      html.append("</body></html>");
      output.println(html.toString());
   }

   private String escapeHtml(String input) {
      if (input == null) return "";
      return input.replace("&", "&amp;")
                  .replace("<", "&lt;")
                  .replace(">", "&gt;")
                  .replace("\"", "&quot;")
                  .replace("'", "&#39;");
   }

   public void destroy() {
   }
}
