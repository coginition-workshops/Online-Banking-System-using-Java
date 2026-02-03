package com.mishra;

import org.junit.jupiter.api.*;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import javax.servlet.ServletConfig;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.sql.Connection;
import java.sql.Statement;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class SignUpServletTest {

    private static final String TEST_DB_URL = "jdbc:h2:mem:testdb_signupservlet;DB_CLOSE_DELAY=-1";

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private ServletConfig servletConfig;

    private SignUpServlet signUpServlet;
    private StringWriter stringWriter;
    private PrintWriter printWriter;

    @BeforeAll
    void setupDatabase() {
        DBConnection.setTestMode(TEST_DB_URL);
    }

    @BeforeEach
    void setUp() throws ServletException {
        MockitoAnnotations.openMocks(this);
        signUpServlet = new SignUpServlet();
        signUpServlet.init(servletConfig);
        
        stringWriter = new StringWriter();
        printWriter = new PrintWriter(stringWriter);
        
        cleanDatabase();
    }

    private void cleanDatabase() {
        try {
            DBConnection db = new DBConnection();
            Connection conn = db.openConn();
            Statement stmt = conn.createStatement();
            stmt.executeUpdate("DELETE FROM Account");
            stmt.close();
            db.closeConn();
        } catch (Exception e) {
            fail("Failed to clean database: " + e.getMessage());
        }
    }

    @AfterAll
    void tearDown() {
        DBConnection.resetTestMode();
    }

    @Test
    @DisplayName("doPost with valid credentials should show success page")
    void testDoPostWithValidCredentials() throws ServletException, IOException {
        when(request.getParameter("UsernameField")).thenReturn("newuser");
        when(request.getParameter("PasswordField")).thenReturn("password123");
        when(request.getParameter("RePasswordField")).thenReturn("password123");
        when(request.getParameter("NameField")).thenReturn("New User");
        when(response.getWriter()).thenReturn(printWriter);

        signUpServlet.doPost(request, response);

        printWriter.flush();
        String output = stringWriter.toString();
        assertTrue(output.contains("Congratulations"), "Should show success message");
        assertTrue(output.contains("You have an account with us"), "Should confirm account creation");
    }

    @Test
    @DisplayName("doPost with mismatched passwords should show failure")
    void testDoPostWithMismatchedPasswords() throws ServletException, IOException {
        when(request.getParameter("UsernameField")).thenReturn("newuser");
        when(request.getParameter("PasswordField")).thenReturn("password123");
        when(request.getParameter("RePasswordField")).thenReturn("differentpassword");
        when(request.getParameter("NameField")).thenReturn("New User");
        when(response.getWriter()).thenReturn(printWriter);

        signUpServlet.doPost(request, response);

        printWriter.flush();
        String output = stringWriter.toString();
        assertTrue(output.contains("Account creation failed"), "Should show failure message");
    }

    @Test
    @DisplayName("doPost with duplicate username should show failure")
    void testDoPostWithDuplicateUsername() throws ServletException, IOException {
        Account existingAccount = new Account("existinguser", "pass123", "pass123", "Existing User");
        existingAccount.signUp();

        when(request.getParameter("UsernameField")).thenReturn("existinguser");
        when(request.getParameter("PasswordField")).thenReturn("password123");
        when(request.getParameter("RePasswordField")).thenReturn("password123");
        when(request.getParameter("NameField")).thenReturn("New User");
        when(response.getWriter()).thenReturn(printWriter);

        signUpServlet.doPost(request, response);

        printWriter.flush();
        String output = stringWriter.toString();
        assertTrue(output.contains("Account creation failed"), "Should show failure message for duplicate username");
    }

    @Test
    @DisplayName("doPost with empty username should show failure")
    void testDoPostWithEmptyUsername() throws ServletException, IOException {
        when(request.getParameter("UsernameField")).thenReturn("");
        when(request.getParameter("PasswordField")).thenReturn("password123");
        when(request.getParameter("RePasswordField")).thenReturn("password123");
        when(request.getParameter("NameField")).thenReturn("New User");
        when(response.getWriter()).thenReturn(printWriter);

        signUpServlet.doPost(request, response);

        printWriter.flush();
        String output = stringWriter.toString();
        assertTrue(output.contains("Account creation failed"), "Should show failure message for empty username");
    }

    @Test
    @DisplayName("doGet should delegate to doPost")
    void testDoGetDelegatesToDoPost() throws ServletException, IOException {
        when(request.getParameter("UsernameField")).thenReturn("newuser");
        when(request.getParameter("PasswordField")).thenReturn("password123");
        when(request.getParameter("RePasswordField")).thenReturn("password123");
        when(request.getParameter("NameField")).thenReturn("New User");
        when(response.getWriter()).thenReturn(printWriter);

        signUpServlet.doGet(request, response);

        printWriter.flush();
        String output = stringWriter.toString();
        assertTrue(output.contains("Congratulations"), "doGet should delegate to doPost and show success");
    }

    @Test
    @DisplayName("init should initialize servlet without errors")
    void testInit() throws ServletException {
        SignUpServlet servlet = new SignUpServlet();
        assertDoesNotThrow(() -> servlet.init(servletConfig));
    }

    @Test
    @DisplayName("destroy should close output without errors")
    void testDestroy() throws ServletException, IOException {
        when(request.getParameter("UsernameField")).thenReturn("test");
        when(request.getParameter("PasswordField")).thenReturn("test");
        when(request.getParameter("RePasswordField")).thenReturn("test");
        when(request.getParameter("NameField")).thenReturn("Test");
        when(response.getWriter()).thenReturn(printWriter);
        
        signUpServlet.doPost(request, response);
        assertDoesNotThrow(() -> signUpServlet.destroy());
    }

    @Test
    @DisplayName("showSuccess should generate proper HTML with login form")
    void testShowSuccessGeneratesProperHtml() throws ServletException, IOException {
        when(request.getParameter("UsernameField")).thenReturn("htmltestuser");
        when(request.getParameter("PasswordField")).thenReturn("password123");
        when(request.getParameter("RePasswordField")).thenReturn("password123");
        when(request.getParameter("NameField")).thenReturn("HTML Test User");
        when(response.getWriter()).thenReturn(printWriter);

        signUpServlet.doPost(request, response);

        printWriter.flush();
        String output = stringWriter.toString();
        assertTrue(output.contains("<HTML>"), "Should contain HTML tag");
        assertTrue(output.contains("</HTML>"), "Should contain closing HTML tag");
        assertTrue(output.contains("LoginPage"), "Should contain login form");
        assertTrue(output.contains("UserName"), "Should contain username field");
        assertTrue(output.contains("PassWord"), "Should contain password field");
        assertTrue(output.contains("htmltestuser"), "Should pre-fill username");
    }
}
