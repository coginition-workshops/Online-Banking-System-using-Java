import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletConfig;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

import com.mishra.DBConnection;
import com.mishra.DBConnectionFactory;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

public class SignUpServletTest {

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private ServletConfig servletConfig;

    @Mock
    private RequestDispatcher requestDispatcher;

    private SignUpServlet servlet;
    private StringWriter stringWriter;
    private PrintWriter printWriter;
    private Connection testConnection;
    private static final String H2_URL = "jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1";
    private AutoCloseable mocks;

    @BeforeEach
    public void setUp() throws Exception {
        mocks = MockitoAnnotations.openMocks(this);
        
        DBConnection.setDriverClass("org.h2.Driver");
        DBConnection.setDefaultURL(H2_URL);
        
        testConnection = DriverManager.getConnection(H2_URL);
        createTables();
        
        servlet = new SignUpServlet();
        servlet.init(servletConfig);
        
        stringWriter = new StringWriter();
        printWriter = new PrintWriter(stringWriter);
        when(response.getWriter()).thenReturn(printWriter);
    }

    @AfterEach
    public void tearDown() throws Exception {
        dropTables();
        if (testConnection != null && !testConnection.isClosed()) {
            testConnection.close();
        }
        DBConnectionFactory.resetFactory();
        if (mocks != null) {
            mocks.close();
        }
    }

    private void createTables() throws Exception {
        Statement stmt = testConnection.createStatement();
        stmt.execute("CREATE TABLE IF NOT EXISTS Account (" +
                "Username VARCHAR(50) PRIMARY KEY, " +
                "Password VARCHAR(50), " +
                "Name VARCHAR(50))");
        stmt.close();
    }

    private void dropTables() throws Exception {
        Statement stmt = testConnection.createStatement();
        stmt.execute("DROP TABLE IF EXISTS Account");
        stmt.close();
    }

    @Test
    @DisplayName("Test init method")
    public void testInit() throws ServletException {
        SignUpServlet newServlet = new SignUpServlet();
        assertDoesNotThrow(() -> newServlet.init(servletConfig));
    }

    @Test
    @DisplayName("Test doPost with valid registration")
    public void testDoPostValidRegistration() throws Exception {
        when(request.getParameter("UsernameField")).thenReturn("newuser");
        when(request.getParameter("PasswordField")).thenReturn("pass123");
        when(request.getParameter("RePasswordField")).thenReturn("pass123");
        when(request.getParameter("NameField")).thenReturn("New User");
        
        servlet.doPost(request, response);
        
        printWriter.flush();
        String output = stringWriter.toString();
        assertTrue(output.contains("Congratulations"));
    }

    @Test
    @DisplayName("Test doGet delegates to doPost with valid registration")
    public void testDoGet() throws Exception {
        when(request.getParameter("UsernameField")).thenReturn("newuser2");
        when(request.getParameter("PasswordField")).thenReturn("pass123");
        when(request.getParameter("RePasswordField")).thenReturn("pass123");
        when(request.getParameter("NameField")).thenReturn("New User 2");
        
        servlet.doGet(request, response);
        
        printWriter.flush();
        String output = stringWriter.toString();
        assertTrue(output.contains("Congratulations"));
    }

    @Test
    @DisplayName("Test doPost with mismatched passwords")
    public void testDoPostMismatchedPasswords() throws Exception {
        when(request.getParameter("UsernameField")).thenReturn("newuser3");
        when(request.getParameter("PasswordField")).thenReturn("pass123");
        when(request.getParameter("RePasswordField")).thenReturn("pass456");
        when(request.getParameter("NameField")).thenReturn("New User 3");
        
        servlet.doPost(request, response);
        
        printWriter.flush();
        String output = stringWriter.toString();
        assertTrue(output.contains("failed"));
    }

    @Test
    @DisplayName("Test doPost with existing username")
    public void testDoPostExistingUsername() throws Exception {
        Statement stmt = testConnection.createStatement();
        stmt.execute("INSERT INTO Account (Username, Password, Name) VALUES ('existinguser', 'pass123', 'Existing User')");
        stmt.close();
        
        when(request.getParameter("UsernameField")).thenReturn("existinguser");
        when(request.getParameter("PasswordField")).thenReturn("newpass");
        when(request.getParameter("RePasswordField")).thenReturn("newpass");
        when(request.getParameter("NameField")).thenReturn("New User");
        
        servlet.doPost(request, response);
        
        printWriter.flush();
        String output = stringWriter.toString();
        assertTrue(output.contains("failed"));
    }
}
