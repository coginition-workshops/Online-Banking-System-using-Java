package com.mishra;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("LoginServlet Tests")
class LoginServletTest {
    
    @Mock
    private HttpServletRequest request;
    
    @Mock
    private HttpServletResponse response;
    
    @Mock
    private ServletConfig servletConfig;
    
    @Mock
    private RequestDispatcher requestDispatcher;
    
    private LoginServlet loginServlet;
    private StringWriter stringWriter;
    private PrintWriter printWriter;
    
    @BeforeEach
    void setUp() throws ServletException, SQLException {
        TestDatabaseSetup.initializeDatabase();
        TestDatabaseSetup.resetDatabase();
        
        loginServlet = new LoginServlet();
        loginServlet.init(servletConfig);
        
        stringWriter = new StringWriter();
        printWriter = new PrintWriter(stringWriter);
    }
    
    @Test
    @DisplayName("doPost should forward to afterlogin.jsp on successful login")
    void doPost_withValidCredentials_shouldForwardToAfterLogin() throws ServletException, IOException, SQLException {
        try (Connection conn = TestDatabaseSetup.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 "INSERT INTO Account(Username, Password, Name) VALUES (?, ?, ?)")) {
            pstmt.setString(1, "testuser");
            pstmt.setString(2, "password123");
            pstmt.setString(3, "Test User");
            pstmt.executeUpdate();
        }
        
        when(request.getParameter("UserName")).thenReturn("testuser");
        when(request.getParameter("PassWord")).thenReturn("password123");
        when(response.getWriter()).thenReturn(printWriter);
        when(request.getRequestDispatcher("/CSCI6810/afterlogin.jsp")).thenReturn(requestDispatcher);
        
        loginServlet.doPost(request, response);
        
        verify(request).setAttribute("Username", "testuser");
        verify(request).setAttribute("CustomerName", "Test User");
        verify(requestDispatcher).forward(request, response);
    }
    
    @Test
    @DisplayName("doPost should output login failed on invalid credentials")
    void doPost_withInvalidCredentials_shouldOutputLoginFailed() throws ServletException, IOException {
        when(request.getParameter("UserName")).thenReturn("wronguser");
        when(request.getParameter("PassWord")).thenReturn("wrongpassword");
        when(response.getWriter()).thenReturn(printWriter);
        
        loginServlet.doPost(request, response);
        
        printWriter.flush();
        assertThat(stringWriter.toString()).contains("login failed");
    }
    
    @Test
    @DisplayName("doGet should delegate to doPost")
    void doGet_shouldDelegateToDoPost() throws ServletException, IOException {
        when(request.getParameter("UserName")).thenReturn("testuser");
        when(request.getParameter("PassWord")).thenReturn("testpass");
        when(response.getWriter()).thenReturn(printWriter);
        
        loginServlet.doGet(request, response);
        
        verify(response).getWriter();
    }
}
