import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletConfig;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("LoginServlet Class Tests")
class LoginServletTest {

    private LoginServlet loginServlet;

    @Mock
    private HttpServletRequest mockRequest;

    @Mock
    private HttpServletResponse mockResponse;

    @Mock
    private ServletConfig mockConfig;

    @Mock
    private RequestDispatcher mockDispatcher;

    private StringWriter stringWriter;
    private PrintWriter printWriter;

    @BeforeEach
    void setUp() throws ServletException {
        loginServlet = new LoginServlet();
        stringWriter = new StringWriter();
        printWriter = new PrintWriter(stringWriter);
    }

    @Test
    @DisplayName("init should initialize servlet without exception")
    void testInit() {
        assertDoesNotThrow(() -> loginServlet.init(mockConfig));
    }

    @Test
    @DisplayName("doGet should delegate to doPost")
    void testDoGetDelegatesToDoPost() throws ServletException, IOException {
        when(mockResponse.getWriter()).thenReturn(printWriter);
        when(mockRequest.getParameter("UserName")).thenReturn("");
        when(mockRequest.getParameter("PassWord")).thenReturn("");
        
        loginServlet.init(mockConfig);
        loginServlet.doGet(mockRequest, mockResponse);
        
        verify(mockResponse).getWriter();
    }

    @Test
    @DisplayName("doPost should output login failed for empty credentials")
    void testDoPostWithEmptyCredentials() throws ServletException, IOException {
        when(mockResponse.getWriter()).thenReturn(printWriter);
        when(mockRequest.getParameter("UserName")).thenReturn("");
        when(mockRequest.getParameter("PassWord")).thenReturn("");
        
        loginServlet.init(mockConfig);
        loginServlet.doPost(mockRequest, mockResponse);
        
        assertTrue(stringWriter.toString().contains("login failed"));
    }

    @Test
    @DisplayName("doPost should set content type to text/html")
    void testDoPostSetsContentType() throws ServletException, IOException {
        when(mockResponse.getWriter()).thenReturn(printWriter);
        when(mockRequest.getParameter("UserName")).thenReturn("testUser");
        when(mockRequest.getParameter("PassWord")).thenReturn("testPass");
        
        loginServlet.init(mockConfig);
        loginServlet.doPost(mockRequest, mockResponse);
        
        verify(mockResponse).setContentType("text/html");
    }

    @Test
    @DisplayName("doPost should get username parameter")
    void testDoPostGetsUsernameParameter() throws ServletException, IOException {
        when(mockResponse.getWriter()).thenReturn(printWriter);
        when(mockRequest.getParameter("UserName")).thenReturn("testUser");
        when(mockRequest.getParameter("PassWord")).thenReturn("testPass");
        
        loginServlet.init(mockConfig);
        loginServlet.doPost(mockRequest, mockResponse);
        
        verify(mockRequest).getParameter("UserName");
    }

    @Test
    @DisplayName("doPost should get password parameter")
    void testDoPostGetsPasswordParameter() throws ServletException, IOException {
        when(mockResponse.getWriter()).thenReturn(printWriter);
        when(mockRequest.getParameter("UserName")).thenReturn("testUser");
        when(mockRequest.getParameter("PassWord")).thenReturn("testPass");
        
        loginServlet.init(mockConfig);
        loginServlet.doPost(mockRequest, mockResponse);
        
        verify(mockRequest).getParameter("PassWord");
    }

    @Test
    @DisplayName("doPost should output login failed for invalid credentials")
    void testDoPostWithInvalidCredentials() throws ServletException, IOException {
        when(mockResponse.getWriter()).thenReturn(printWriter);
        when(mockRequest.getParameter("UserName")).thenReturn("invalidUser");
        when(mockRequest.getParameter("PassWord")).thenReturn("invalidPass");
        
        loginServlet.init(mockConfig);
        loginServlet.doPost(mockRequest, mockResponse);
        
        assertTrue(stringWriter.toString().contains("login failed"));
    }

    @Test
    @DisplayName("destroy should not throw exception")
    void testDestroy() throws ServletException, IOException {
        when(mockResponse.getWriter()).thenReturn(printWriter);
        when(mockRequest.getParameter("UserName")).thenReturn("");
        when(mockRequest.getParameter("PassWord")).thenReturn("");
        
        loginServlet.init(mockConfig);
        loginServlet.doPost(mockRequest, mockResponse);
        
        assertDoesNotThrow(() -> loginServlet.destroy());
    }

    @Test
    @DisplayName("Multiple requests should be handled independently")
    void testMultipleRequests() throws ServletException, IOException {
        when(mockResponse.getWriter()).thenReturn(printWriter);
        when(mockRequest.getParameter("UserName")).thenReturn("user1", "user2");
        when(mockRequest.getParameter("PassWord")).thenReturn("pass1", "pass2");
        
        loginServlet.init(mockConfig);
        loginServlet.doPost(mockRequest, mockResponse);
        
        StringWriter stringWriter2 = new StringWriter();
        PrintWriter printWriter2 = new PrintWriter(stringWriter2);
        when(mockResponse.getWriter()).thenReturn(printWriter2);
        
        loginServlet.doPost(mockRequest, mockResponse);
        
        verify(mockRequest, times(2)).getParameter("UserName");
    }
}
