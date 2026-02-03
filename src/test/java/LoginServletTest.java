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
import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("LoginServlet Class Tests")
class LoginServletTest {

    private LoginServlet loginServlet;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private ServletConfig servletConfig;

    @Mock
    private RequestDispatcher requestDispatcher;

    private StringWriter stringWriter;
    private PrintWriter printWriter;

    @BeforeEach
    void setUp() throws ServletException {
        loginServlet = new LoginServlet();
        loginServlet.init(servletConfig);
        stringWriter = new StringWriter();
        printWriter = new PrintWriter(stringWriter);
    }

    @Test
    @DisplayName("init should initialize Username and Password as empty strings")
    void testInit() throws Exception {
        LoginServlet servlet = new LoginServlet();
        servlet.init(servletConfig);

        assertEquals("", getPrivateField(servlet, "Username"));
        assertEquals("", getPrivateField(servlet, "Password"));
    }

    @Test
    @DisplayName("LoginServlet should be instantiable")
    void testLoginServletInstantiation() {
        assertDoesNotThrow(() -> new LoginServlet());
    }

    @Test
    @DisplayName("LoginServlet should extend HttpServlet")
    void testLoginServletExtendsHttpServlet() {
        assertTrue(loginServlet instanceof javax.servlet.http.HttpServlet);
    }

    @Test
    @DisplayName("init should be callable without exception")
    void testInitCallable() {
        LoginServlet servlet = new LoginServlet();
        assertDoesNotThrow(() -> servlet.init(servletConfig));
    }

    @Test
    @DisplayName("Multiple LoginServlet instances should be independent")
    void testMultipleInstances() throws Exception {
        LoginServlet servlet1 = new LoginServlet();
        LoginServlet servlet2 = new LoginServlet();
        servlet1.init(servletConfig);
        servlet2.init(servletConfig);
        
        assertNotSame(servlet1, servlet2);
    }

    @Test
    @DisplayName("Private fields should be initialized after init")
    void testPrivateFieldsInitialized() throws Exception {
        LoginServlet servlet = new LoginServlet();
        servlet.init(servletConfig);
        
        assertNotNull(getPrivateField(servlet, "Username"));
        assertNotNull(getPrivateField(servlet, "Password"));
    }

    @Test
    @DisplayName("Username field should be empty string after init")
    void testUsernameFieldAfterInit() throws Exception {
        LoginServlet servlet = new LoginServlet();
        servlet.init(servletConfig);
        
        String username = (String) getPrivateField(servlet, "Username");
        assertEquals("", username);
    }

    @Test
    @DisplayName("Password field should be empty string after init")
    void testPasswordFieldAfterInit() throws Exception {
        LoginServlet servlet = new LoginServlet();
        servlet.init(servletConfig);
        
        String password = (String) getPrivateField(servlet, "Password");
        assertEquals("", password);
    }

    private Object getPrivateField(Object obj, String fieldName) throws Exception {
        Field field = obj.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(obj);
    }
}
