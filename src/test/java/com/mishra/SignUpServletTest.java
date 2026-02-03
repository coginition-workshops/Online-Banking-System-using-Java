package com.mishra;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.PrintWriter;
import java.io.StringWriter;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("SignUpServlet Test Suite")
class SignUpServletTest extends BaseTest {
    
    private SignUpServlet signUpServlet;
    
    @Mock
    private HttpServletRequest request;
    
    @Mock
    private HttpServletResponse response;
    
    @Mock
    private ServletConfig servletConfig;
    
    private StringWriter stringWriter;
    private PrintWriter printWriter;
    
    @BeforeEach
    void setUp() throws Exception {
        clearAllTables();
        signUpServlet = new SignUpServlet();
        signUpServlet.init(servletConfig);
        
        stringWriter = new StringWriter();
        printWriter = new PrintWriter(stringWriter);
    }
    
    @Test
    @DisplayName("init should initialize servlet without error")
    void testInit() throws ServletException {
        SignUpServlet servlet = new SignUpServlet();
        assertDoesNotThrow(() -> servlet.init(servletConfig));
    }
    
    @Test
    @DisplayName("doPost should create account successfully with valid data")
    void testDoPostSuccessfulSignUp() throws Exception {
        when(request.getParameter("UsernameField")).thenReturn("newuser");
        when(request.getParameter("PasswordField")).thenReturn("password123");
        when(request.getParameter("RePasswordField")).thenReturn("password123");
        when(request.getParameter("NameField")).thenReturn("New User");
        when(response.getWriter()).thenReturn(printWriter);
        
        signUpServlet.doPost(request, response);
        
        printWriter.flush();
        String output = stringWriter.toString();
        assertTrue(output.contains("Congratulations"), 
                "Should display success message");
    }
    
    @Test
    @DisplayName("doPost should fail with mismatched passwords")
    void testDoPostMismatchedPasswords() throws Exception {
        when(request.getParameter("UsernameField")).thenReturn("testuser");
        when(request.getParameter("PasswordField")).thenReturn("password1");
        when(request.getParameter("RePasswordField")).thenReturn("password2");
        when(request.getParameter("NameField")).thenReturn("Test User");
        when(response.getWriter()).thenReturn(printWriter);
        
        signUpServlet.doPost(request, response);
        
        printWriter.flush();
        assertTrue(stringWriter.toString().contains("Account creation failed"), 
                "Should display failure message for mismatched passwords");
    }
    
    @Test
    @DisplayName("doPost should fail with empty username")
    void testDoPostEmptyUsername() throws Exception {
        when(request.getParameter("UsernameField")).thenReturn("");
        when(request.getParameter("PasswordField")).thenReturn("password");
        when(request.getParameter("RePasswordField")).thenReturn("password");
        when(request.getParameter("NameField")).thenReturn("Test User");
        when(response.getWriter()).thenReturn(printWriter);
        
        signUpServlet.doPost(request, response);
        
        printWriter.flush();
        assertTrue(stringWriter.toString().contains("Account creation failed"), 
                "Should fail with empty username");
    }
    
    @Test
    @DisplayName("doPost should fail with empty password")
    void testDoPostEmptyPassword() throws Exception {
        when(request.getParameter("UsernameField")).thenReturn("testuser");
        when(request.getParameter("PasswordField")).thenReturn("");
        when(request.getParameter("RePasswordField")).thenReturn("");
        when(request.getParameter("NameField")).thenReturn("Test User");
        when(response.getWriter()).thenReturn(printWriter);
        
        signUpServlet.doPost(request, response);
        
        printWriter.flush();
        assertTrue(stringWriter.toString().contains("Account creation failed"), 
                "Should fail with empty password");
    }
    
    @Test
    @DisplayName("doPost should fail for duplicate username")
    void testDoPostDuplicateUsername() throws Exception {
        Account existingAccount = new Account("existinguser", "pass", "pass", "Existing User");
        assertTrue(existingAccount.signUp(), "First account should be created");
        
        when(request.getParameter("UsernameField")).thenReturn("existinguser");
        when(request.getParameter("PasswordField")).thenReturn("newpass");
        when(request.getParameter("RePasswordField")).thenReturn("newpass");
        when(request.getParameter("NameField")).thenReturn("New User");
        when(response.getWriter()).thenReturn(printWriter);
        
        signUpServlet.doPost(request, response);
        
        printWriter.flush();
        assertTrue(stringWriter.toString().contains("Account creation failed"), 
                "Should fail for duplicate username");
    }
    
    @Test
    @DisplayName("doGet should delegate to doPost")
    void testDoGetDelegatesToDoPost() throws Exception {
        when(request.getParameter("UsernameField")).thenReturn("");
        when(request.getParameter("PasswordField")).thenReturn("");
        when(request.getParameter("RePasswordField")).thenReturn("");
        when(request.getParameter("NameField")).thenReturn("");
        when(response.getWriter()).thenReturn(printWriter);
        
        signUpServlet.doGet(request, response);
        
        printWriter.flush();
        assertTrue(stringWriter.toString().contains("Account creation failed"), 
                "doGet should delegate to doPost");
    }
    
    @Test
    @DisplayName("doPost should set content type to text/html")
    void testDoPostSetsContentType() throws Exception {
        when(request.getParameter("UsernameField")).thenReturn("user");
        when(request.getParameter("PasswordField")).thenReturn("pass");
        when(request.getParameter("RePasswordField")).thenReturn("pass");
        when(request.getParameter("NameField")).thenReturn("User");
        when(response.getWriter()).thenReturn(printWriter);
        
        signUpServlet.doPost(request, response);
        
        verify(response).setContentType("text/html");
    }
    
    @Test
    @DisplayName("showSuccess should generate HTML with login form")
    void testShowSuccessGeneratesLoginForm() throws Exception {
        when(request.getParameter("UsernameField")).thenReturn("successuser");
        when(request.getParameter("PasswordField")).thenReturn("password");
        when(request.getParameter("RePasswordField")).thenReturn("password");
        when(request.getParameter("NameField")).thenReturn("Success User");
        when(response.getWriter()).thenReturn(printWriter);
        
        signUpServlet.doPost(request, response);
        
        printWriter.flush();
        String output = stringWriter.toString();
        assertTrue(output.contains("USERNAME"), "Should contain username field");
        assertTrue(output.contains("PASSWORD"), "Should contain password field");
        assertTrue(output.contains("Login"), "Should contain login button");
    }
    
    @Test
    @DisplayName("destroy should be callable")
    void testDestroy() throws Exception {
        when(request.getParameter("UsernameField")).thenReturn("user");
        when(request.getParameter("PasswordField")).thenReturn("pass");
        when(request.getParameter("RePasswordField")).thenReturn("pass");
        when(request.getParameter("NameField")).thenReturn("User");
        when(response.getWriter()).thenReturn(printWriter);
        
        signUpServlet.doPost(request, response);
        
        assertDoesNotThrow(() -> signUpServlet.destroy());
    }
    
    @Test
    @DisplayName("Success page should contain JavaScript validation")
    void testSuccessPageContainsJavaScript() throws Exception {
        when(request.getParameter("UsernameField")).thenReturn("jsuser");
        when(request.getParameter("PasswordField")).thenReturn("password");
        when(request.getParameter("RePasswordField")).thenReturn("password");
        when(request.getParameter("NameField")).thenReturn("JS User");
        when(response.getWriter()).thenReturn(printWriter);
        
        signUpServlet.doPost(request, response);
        
        printWriter.flush();
        String output = stringWriter.toString();
        assertTrue(output.contains("checkInputs"), "Should contain JavaScript validation function");
        assertTrue(output.contains("SCRIPT"), "Should contain script tag");
    }
}
