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

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.sql.SQLException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("SignUpServlet Tests")
class SignUpServletTest {
    
    @Mock
    private HttpServletRequest request;
    
    @Mock
    private HttpServletResponse response;
    
    @Mock
    private ServletConfig servletConfig;
    
    private SignUpServlet signUpServlet;
    private StringWriter stringWriter;
    private PrintWriter printWriter;
    
    @BeforeEach
    void setUp() throws ServletException, SQLException {
        TestDatabaseSetup.initializeDatabase();
        TestDatabaseSetup.resetDatabase();
        
        signUpServlet = new SignUpServlet();
        signUpServlet.init(servletConfig);
        
        stringWriter = new StringWriter();
        printWriter = new PrintWriter(stringWriter);
    }
    
    @Test
    @DisplayName("doPost should show success page on valid signup")
    void doPost_withValidData_shouldShowSuccessPage() throws ServletException, IOException {
        when(request.getParameter("UsernameField")).thenReturn("newuser");
        when(request.getParameter("PasswordField")).thenReturn("password123");
        when(request.getParameter("RePasswordField")).thenReturn("password123");
        when(request.getParameter("NameField")).thenReturn("New User");
        when(response.getWriter()).thenReturn(printWriter);
        
        signUpServlet.doPost(request, response);
        
        printWriter.flush();
        assertThat(stringWriter.toString()).contains("Congratulations");
    }
    
    @Test
    @DisplayName("doPost should show error on password mismatch")
    void doPost_withPasswordMismatch_shouldShowError() throws ServletException, IOException {
        when(request.getParameter("UsernameField")).thenReturn("newuser");
        when(request.getParameter("PasswordField")).thenReturn("password123");
        when(request.getParameter("RePasswordField")).thenReturn("differentpassword");
        when(request.getParameter("NameField")).thenReturn("New User");
        when(response.getWriter()).thenReturn(printWriter);
        
        signUpServlet.doPost(request, response);
        
        printWriter.flush();
        assertThat(stringWriter.toString()).contains("Account creation failed");
    }
    
    @Test
    @DisplayName("doPost should show error on empty username")
    void doPost_withEmptyUsername_shouldShowError() throws ServletException, IOException {
        when(request.getParameter("UsernameField")).thenReturn("");
        when(request.getParameter("PasswordField")).thenReturn("password123");
        when(request.getParameter("RePasswordField")).thenReturn("password123");
        when(request.getParameter("NameField")).thenReturn("New User");
        when(response.getWriter()).thenReturn(printWriter);
        
        signUpServlet.doPost(request, response);
        
        printWriter.flush();
        assertThat(stringWriter.toString()).contains("Account creation failed");
    }
    
    @Test
    @DisplayName("doGet should delegate to doPost")
    void doGet_shouldDelegateToDoPost() throws ServletException, IOException {
        when(request.getParameter("UsernameField")).thenReturn("testuser");
        when(request.getParameter("PasswordField")).thenReturn("testpass");
        when(request.getParameter("RePasswordField")).thenReturn("testpass");
        when(request.getParameter("NameField")).thenReturn("Test User");
        when(response.getWriter()).thenReturn(printWriter);
        
        signUpServlet.doGet(request, response);
        
        verify(response).getWriter();
    }
}
