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
import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("SignUpServlet Class Tests")
class SignUpServletTest {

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
    void setUp() throws ServletException {
        signUpServlet = new SignUpServlet();
        signUpServlet.init(servletConfig);
        stringWriter = new StringWriter();
        printWriter = new PrintWriter(stringWriter);
    }

    @Test
    @DisplayName("init should initialize all fields as empty strings")
    void testInit() throws Exception {
        SignUpServlet servlet = new SignUpServlet();
        servlet.init(servletConfig);

        assertEquals("", getPrivateField(servlet, "Username"));
        assertEquals("", getPrivateField(servlet, "Password"));
        assertEquals("", getPrivateField(servlet, "Re_enterPassword"));
        assertEquals("", getPrivateField(servlet, "CustomerName"));
    }

    @Test
    @DisplayName("doGet should delegate to doPost")
    void testDoGetDelegatesToDoPost() throws ServletException, IOException {
        when(response.getWriter()).thenReturn(printWriter);
        when(request.getParameter("UsernameField")).thenReturn("");
        when(request.getParameter("PasswordField")).thenReturn("");
        when(request.getParameter("RePasswordField")).thenReturn("");
        when(request.getParameter("NameField")).thenReturn("");

        assertDoesNotThrow(() -> signUpServlet.doGet(request, response));
    }

    @Test
    @DisplayName("doPost should get all parameters from request")
    void testDoPostGetsParameters() throws ServletException, IOException {
        when(response.getWriter()).thenReturn(printWriter);
        when(request.getParameter("UsernameField")).thenReturn("testUser");
        when(request.getParameter("PasswordField")).thenReturn("testPass");
        when(request.getParameter("RePasswordField")).thenReturn("testPass");
        when(request.getParameter("NameField")).thenReturn("Test Name");

        signUpServlet.doPost(request, response);

        verify(request).getParameter("UsernameField");
        verify(request).getParameter("PasswordField");
        verify(request).getParameter("RePasswordField");
        verify(request).getParameter("NameField");
    }

    @Test
    @DisplayName("doPost should set content type to text/html")
    void testDoPostSetsContentType() throws ServletException, IOException {
        when(response.getWriter()).thenReturn(printWriter);
        when(request.getParameter("UsernameField")).thenReturn("testUser");
        when(request.getParameter("PasswordField")).thenReturn("testPass");
        when(request.getParameter("RePasswordField")).thenReturn("testPass");
        when(request.getParameter("NameField")).thenReturn("Test Name");

        signUpServlet.doPost(request, response);

        verify(response).setContentType("text/html");
    }

    @Test
    @DisplayName("doPost should output failure message for invalid signup")
    void testDoPostWithInvalidSignup() throws ServletException, IOException {
        when(response.getWriter()).thenReturn(printWriter);
        when(request.getParameter("UsernameField")).thenReturn("");
        when(request.getParameter("PasswordField")).thenReturn("");
        when(request.getParameter("RePasswordField")).thenReturn("");
        when(request.getParameter("NameField")).thenReturn("");

        signUpServlet.doPost(request, response);

        assertTrue(stringWriter.toString().contains("Account creation failed"));
    }

    @Test
    @DisplayName("doPost should output failure for mismatched passwords")
    void testDoPostWithMismatchedPasswords() throws ServletException, IOException {
        when(response.getWriter()).thenReturn(printWriter);
        when(request.getParameter("UsernameField")).thenReturn("testUser");
        when(request.getParameter("PasswordField")).thenReturn("pass1");
        when(request.getParameter("RePasswordField")).thenReturn("pass2");
        when(request.getParameter("NameField")).thenReturn("Test Name");

        signUpServlet.doPost(request, response);

        assertTrue(stringWriter.toString().contains("Account creation failed"));
    }

    @Test
    @DisplayName("SignUpServlet should be instantiable")
    void testSignUpServletInstantiation() {
        assertDoesNotThrow(() -> new SignUpServlet());
    }

    @Test
    @DisplayName("destroy method should exist and be callable")
    void testDestroyMethod() throws ServletException, IOException {
        when(response.getWriter()).thenReturn(printWriter);
        when(request.getParameter("UsernameField")).thenReturn("");
        when(request.getParameter("PasswordField")).thenReturn("");
        when(request.getParameter("RePasswordField")).thenReturn("");
        when(request.getParameter("NameField")).thenReturn("");

        signUpServlet.doPost(request, response);
        assertDoesNotThrow(() -> signUpServlet.destroy());
    }

    @Test
    @DisplayName("showSuccess method should generate HTML with login form")
    void testShowSuccessGeneratesHtml() throws Exception {
        setPrivateField(signUpServlet, "output", printWriter);
        setPrivateField(signUpServlet, "Username", "testUser");
        
        invokePrivateMethod(signUpServlet, "showSuccess");
        
        String output = stringWriter.toString();
        assertTrue(output.contains("<HTML>"));
        assertTrue(output.contains("Congratulations"));
        assertTrue(output.contains("LoginPage"));
    }

    @Test
    @DisplayName("SignUpServlet should extend HttpServlet")
    void testSignUpServletExtendsHttpServlet() {
        assertTrue(signUpServlet instanceof javax.servlet.http.HttpServlet);
    }

    @Test
    @DisplayName("init should be callable without exception")
    void testInitCallable() {
        SignUpServlet servlet = new SignUpServlet();
        assertDoesNotThrow(() -> servlet.init(servletConfig));
    }

    @Test
    @DisplayName("Multiple SignUpServlet instances should be independent")
    void testMultipleInstances() throws Exception {
        SignUpServlet servlet1 = new SignUpServlet();
        SignUpServlet servlet2 = new SignUpServlet();
        servlet1.init(servletConfig);
        servlet2.init(servletConfig);
        
        assertNotSame(servlet1, servlet2);
    }

    @Test
    @DisplayName("Private fields should be initialized after init")
    void testPrivateFieldsInitialized() throws Exception {
        SignUpServlet servlet = new SignUpServlet();
        servlet.init(servletConfig);
        
        assertNotNull(getPrivateField(servlet, "Username"));
        assertNotNull(getPrivateField(servlet, "Password"));
        assertNotNull(getPrivateField(servlet, "Re_enterPassword"));
        assertNotNull(getPrivateField(servlet, "CustomerName"));
    }

    private Object getPrivateField(Object obj, String fieldName) throws Exception {
        Field field = obj.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(obj);
    }

    private void setPrivateField(Object obj, String fieldName, Object value) throws Exception {
        Field field = obj.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(obj, value);
    }

    private void invokePrivateMethod(Object obj, String methodName) throws Exception {
        java.lang.reflect.Method method = obj.getClass().getDeclaredMethod(methodName);
        method.setAccessible(true);
        method.invoke(obj);
    }
}
