import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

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
@DisplayName("SignUpServlet Class Tests")
class SignUpServletTest {

    private SignUpServlet signUpServlet;

    @Mock
    private HttpServletRequest mockRequest;

    @Mock
    private HttpServletResponse mockResponse;

    @Mock
    private ServletConfig mockConfig;

    private StringWriter stringWriter;
    private PrintWriter printWriter;

    @BeforeEach
    void setUp() throws ServletException {
        signUpServlet = new SignUpServlet();
        stringWriter = new StringWriter();
        printWriter = new PrintWriter(stringWriter);
    }

    @Test
    @DisplayName("init should initialize servlet without exception")
    void testInit() {
        assertDoesNotThrow(() -> signUpServlet.init(mockConfig));
    }

    @Test
    @DisplayName("doGet should delegate to doPost")
    void testDoGetDelegatesToDoPost() throws ServletException, IOException {
        when(mockResponse.getWriter()).thenReturn(printWriter);
        when(mockRequest.getParameter("UsernameField")).thenReturn("");
        when(mockRequest.getParameter("PasswordField")).thenReturn("");
        when(mockRequest.getParameter("RePasswordField")).thenReturn("");
        when(mockRequest.getParameter("NameField")).thenReturn("");
        
        signUpServlet.init(mockConfig);
        signUpServlet.doGet(mockRequest, mockResponse);
        
        verify(mockResponse).getWriter();
    }

    @Test
    @DisplayName("doPost should output failure message for empty fields")
    void testDoPostWithEmptyFields() throws ServletException, IOException {
        when(mockResponse.getWriter()).thenReturn(printWriter);
        when(mockRequest.getParameter("UsernameField")).thenReturn("");
        when(mockRequest.getParameter("PasswordField")).thenReturn("");
        when(mockRequest.getParameter("RePasswordField")).thenReturn("");
        when(mockRequest.getParameter("NameField")).thenReturn("");
        
        signUpServlet.init(mockConfig);
        signUpServlet.doPost(mockRequest, mockResponse);
        
        assertTrue(stringWriter.toString().contains("Account creation failed"));
    }

    @Test
    @DisplayName("doPost should set content type to text/html")
    void testDoPostSetsContentType() throws ServletException, IOException {
        when(mockResponse.getWriter()).thenReturn(printWriter);
        when(mockRequest.getParameter("UsernameField")).thenReturn("testUser");
        when(mockRequest.getParameter("PasswordField")).thenReturn("testPass");
        when(mockRequest.getParameter("RePasswordField")).thenReturn("testPass");
        when(mockRequest.getParameter("NameField")).thenReturn("Test User");
        
        signUpServlet.init(mockConfig);
        signUpServlet.doPost(mockRequest, mockResponse);
        
        verify(mockResponse).setContentType("text/html");
    }

    @Test
    @DisplayName("doPost should get all required parameters")
    void testDoPostGetsAllParameters() throws ServletException, IOException {
        when(mockResponse.getWriter()).thenReturn(printWriter);
        when(mockRequest.getParameter("UsernameField")).thenReturn("testUser");
        when(mockRequest.getParameter("PasswordField")).thenReturn("testPass");
        when(mockRequest.getParameter("RePasswordField")).thenReturn("testPass");
        when(mockRequest.getParameter("NameField")).thenReturn("Test User");
        
        signUpServlet.init(mockConfig);
        signUpServlet.doPost(mockRequest, mockResponse);
        
        verify(mockRequest).getParameter("UsernameField");
        verify(mockRequest).getParameter("PasswordField");
        verify(mockRequest).getParameter("RePasswordField");
        verify(mockRequest).getParameter("NameField");
    }

    @Test
    @DisplayName("doPost should fail when passwords do not match")
    void testDoPostWithMismatchedPasswords() throws ServletException, IOException {
        when(mockResponse.getWriter()).thenReturn(printWriter);
        when(mockRequest.getParameter("UsernameField")).thenReturn("testUser");
        when(mockRequest.getParameter("PasswordField")).thenReturn("password1");
        when(mockRequest.getParameter("RePasswordField")).thenReturn("password2");
        when(mockRequest.getParameter("NameField")).thenReturn("Test User");
        
        signUpServlet.init(mockConfig);
        signUpServlet.doPost(mockRequest, mockResponse);
        
        assertTrue(stringWriter.toString().contains("Account creation failed"));
    }

    @Test
    @DisplayName("doPost should fail when username is empty")
    void testDoPostWithEmptyUsername() throws ServletException, IOException {
        when(mockResponse.getWriter()).thenReturn(printWriter);
        when(mockRequest.getParameter("UsernameField")).thenReturn("");
        when(mockRequest.getParameter("PasswordField")).thenReturn("password");
        when(mockRequest.getParameter("RePasswordField")).thenReturn("password");
        when(mockRequest.getParameter("NameField")).thenReturn("Test User");
        
        signUpServlet.init(mockConfig);
        signUpServlet.doPost(mockRequest, mockResponse);
        
        assertTrue(stringWriter.toString().contains("Account creation failed"));
    }

    @Test
    @DisplayName("destroy should not throw exception")
    void testDestroy() throws ServletException, IOException {
        when(mockResponse.getWriter()).thenReturn(printWriter);
        when(mockRequest.getParameter("UsernameField")).thenReturn("");
        when(mockRequest.getParameter("PasswordField")).thenReturn("");
        when(mockRequest.getParameter("RePasswordField")).thenReturn("");
        when(mockRequest.getParameter("NameField")).thenReturn("");
        
        signUpServlet.init(mockConfig);
        signUpServlet.doPost(mockRequest, mockResponse);
        
        assertDoesNotThrow(() -> signUpServlet.destroy());
    }

    @Test
    @DisplayName("Multiple signup requests should be handled independently")
    void testMultipleRequests() throws ServletException, IOException {
        when(mockResponse.getWriter()).thenReturn(printWriter);
        when(mockRequest.getParameter("UsernameField")).thenReturn("user1", "user2");
        when(mockRequest.getParameter("PasswordField")).thenReturn("pass1", "pass2");
        when(mockRequest.getParameter("RePasswordField")).thenReturn("pass1", "pass2");
        when(mockRequest.getParameter("NameField")).thenReturn("User One", "User Two");
        
        signUpServlet.init(mockConfig);
        signUpServlet.doPost(mockRequest, mockResponse);
        
        StringWriter stringWriter2 = new StringWriter();
        PrintWriter printWriter2 = new PrintWriter(stringWriter2);
        when(mockResponse.getWriter()).thenReturn(printWriter2);
        
        signUpServlet.doPost(mockRequest, mockResponse);
        
        verify(mockRequest, times(2)).getParameter("UsernameField");
    }

    @Test
    @DisplayName("doPost should fail when password is empty")
    void testDoPostWithEmptyPassword() throws ServletException, IOException {
        when(mockResponse.getWriter()).thenReturn(printWriter);
        when(mockRequest.getParameter("UsernameField")).thenReturn("testUser");
        when(mockRequest.getParameter("PasswordField")).thenReturn("");
        when(mockRequest.getParameter("RePasswordField")).thenReturn("");
        when(mockRequest.getParameter("NameField")).thenReturn("Test User");
        
        signUpServlet.init(mockConfig);
        signUpServlet.doPost(mockRequest, mockResponse);
        
        assertTrue(stringWriter.toString().contains("Account creation failed"));
    }
}
