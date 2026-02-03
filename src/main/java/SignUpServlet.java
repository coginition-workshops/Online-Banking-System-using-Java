/******************************************************************************
*   Program Author: Dr. Yongming Tang for CSCI 6810 Java and the Internet     *
*   Date: September, 2012                                                     *
*   Updated: February 2026 - Migrated to Java 21                              *
*******************************************************************************/

import java.io.IOException;
import java.io.PrintWriter;
import javax.servlet.ServletConfig;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.mishra.Account;

public class SignUpServlet extends HttpServlet {

    private String username = "";
    private String password = "";
    private String reEnterPassword = "";
    private String customerName = "";
    private PrintWriter output;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
    }

    @Override
    public void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        doPost(req, res);
    }

    @Override
    public void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        output = res.getWriter();
        res.setContentType("text/html");

        username = req.getParameter("UsernameField");
        password = req.getParameter("PasswordField");
        reEnterPassword = req.getParameter("RePasswordField");
        customerName = req.getParameter("NameField");

        var account = new Account(username, password, reEnterPassword, customerName);
        if (account.signUp()) {
            showSuccess();
        } else {
            output.println("Account creation failed because of existing username or invalid username. Please try again!");
        }
    }

    public void showSuccess() {
        String html = """
            <HTML><HEAD></HEAD>
            <BODY bgcolor='#F1F1FD'>
            <h4 ALIGN='center'>Congratulations! You have an account with us. Thank you! You can login now.</h4>
            <FORM NAME="LoginPage" ACTION="/LoginSrvlet" METHOD="POST">
                <TABLE cellPadding='3' ALIGN='center'>
                    <TR bgcolor='#ECFAEB'>
                        <TD>USERNAME:</TD>
                        <TD>
                            <INPUT TYPE='text' NAME='UserName' Value="%s" SIZE='15' focused>
                        </TD>
                    </TR>
                    <TR bgcolor='#ECFAEB'>
                        <TD>PASSWORD:</TD>
                        <TD>
                            <INPUT TYPE='password' NAME='PassWord' Value='' SIZE='15'>
                            <INPUT TYPE='button' NAME='submitBTN' VALUE='Login' onClick="checkInputs()">
                        </TD>
                    </TR>
                </TABLE>
            </FORM>
            </BODY>
            <SCRIPT LANGUAGE="JavaScript">
            function checkInputs() {
                var Prompts = "";
                Username = window.document.LoginPage.UserName.value;
                Password = window.document.LoginPage.PassWord.value;
                if (Username == "" || Password == "") {
                    if (Username == "")
                        Prompts += "Please enter your username!\\n";
                    if (Password == "")
                        Prompts += "Please enter your password!\\n";
                    if (Prompts != "")
                        window.alert(Prompts);
                } else {
                    document.LoginPage.submit();
                }
            }
            </SCRIPT>
            </HTML>
            """.formatted(username);

        output.println(html);
    }

    @Override
    public void destroy() {
        if (output != null) {
            output.close();
        }
    }
}
