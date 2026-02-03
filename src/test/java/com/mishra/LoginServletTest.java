package com.mishra;

import org.junit.jupiter.api.*;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import javax.servlet.RequestDispatcher;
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
class LoginServletTest {

    private static final String TEST_DB_URL = "jdbc:h2:mem:testdb_loginservlet;DB_CLOSE_DELAY=-1";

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

    @BeforeAll
    void setupDatabase() {
        DBConnection.setTestMode(TEST_DB_URL);
        createTestUser();
    }

    private void createTestUser() {
        Account account = new Account("testuser", "password123", "password123", "Test User");
        account.signUp();
    }

    @BeforeEach
    void setUp() throws ServletException {
        MockitoAnnotations.openMocks(this);
        loginServlet = new LoginServlet();
        loginServlet.init(servletConfig);
        
        stringWriter = new StringWriter();
        printWriter = new PrintWriter(stringWriter);
    }

    @AfterAll
    void tearDown() {
        DBConnection.resetTestMode();
    }

    @Test
    @DisplayName("doPost with valid credentials should forward to afterlogin.jsp")
    void testDoPostWithValidCredentials() throws ServletException, IOException {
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
    @DisplayName("doPost with invalid credentials should print login failed")
    void testDoPostWithInvalidCredentials() throws ServletException, IOException {
        when(request.getParameter("UserName")).thenReturn("testuser");
        when(request.getParameter("PassWord")).thenReturn("wrongpassword");
        when(response.getWriter()).thenReturn(printWriter);

        loginServlet.doPost(request, response);

        printWriter.flush();
        assertTrue(stringWriter.toString().contains("login failed"), "Should print login failed message");
    }

    @Test
    @DisplayName("doPost with non-existent user should print login failed")
    void testDoPostWithNonExistentUser() throws ServletException, IOException {
        when(request.getParameter("UserName")).thenReturn("nonexistent");
        when(request.getParameter("PassWord")).thenReturn("password123");
        when(response.getWriter()).thenReturn(printWriter);

        loginServlet.doPost(request, response);

        printWriter.flush();
        assertTrue(stringWriter.toString().contains("login failed"), "Should print login failed message");
    }

    @Test
    @DisplayName("doGet should delegate to doPost")
    void testDoGetDelegatesToDoPost() throws ServletException, IOException {
        when(request.getParameter("UserName")).thenReturn("testuser");
        when(request.getParameter("PassWord")).thenReturn("wrongpassword");
        when(response.getWriter()).thenReturn(printWriter);

        loginServlet.doGet(request, response);

        printWriter.flush();
        assertTrue(stringWriter.toString().contains("login failed"), "doGet should delegate to doPost");
    }

    @Test
    @DisplayName("init should initialize servlet without errors")
    void testInit() throws ServletException {
        LoginServlet servlet = new LoginServlet();
        assertDoesNotThrow(() -> servlet.init(servletConfig));
    }

    @Test
    @DisplayName("destroy should close output without errors")
    void testDestroy() throws ServletException, IOException {
        when(request.getParameter("UserName")).thenReturn("test");
        when(request.getParameter("PassWord")).thenReturn("test");
        when(response.getWriter()).thenReturn(printWriter);
        
        loginServlet.doPost(request, response);
        assertDoesNotThrow(() -> loginServlet.destroy());
    }
}
