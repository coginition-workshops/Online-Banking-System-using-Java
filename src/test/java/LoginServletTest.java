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

public class LoginServletTest {

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private ServletConfig servletConfig;

    @Mock
    private RequestDispatcher requestDispatcher;

    private LoginServlet servlet;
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
        
        servlet = new LoginServlet();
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

    private void insertTestAccount(String username, String password, String name) throws Exception {
        Statement stmt = testConnection.createStatement();
        stmt.execute("INSERT INTO Account (Username, Password, Name) VALUES ('" + 
                username + "', '" + password + "', '" + name + "')");
        stmt.close();
    }

    @Test
    @DisplayName("Test init method")
    public void testInit() throws ServletException {
        LoginServlet newServlet = new LoginServlet();
        assertDoesNotThrow(() -> newServlet.init(servletConfig));
    }

    @Test
    @DisplayName("Test doPost with valid credentials")
    public void testDoPostValidCredentials() throws Exception {
        insertTestAccount("testuser", "pass123", "Test User");
        
        when(request.getParameter("UserName")).thenReturn("testuser");
        when(request.getParameter("PassWord")).thenReturn("pass123");
        when(request.getRequestDispatcher("/CSCI6810/afterlogin.jsp")).thenReturn(requestDispatcher);
        
        servlet.doPost(request, response);
        
        verify(request).setAttribute("Username", "testuser");
        verify(request).setAttribute("CustomerName", "Test User");
        verify(requestDispatcher).forward(request, response);
    }

    @Test
    @DisplayName("Test doGet delegates to doPost with valid credentials")
    public void testDoGet() throws Exception {
        insertTestAccount("testuser", "pass123", "Test User");
        
        when(request.getParameter("UserName")).thenReturn("testuser");
        when(request.getParameter("PassWord")).thenReturn("pass123");
        when(request.getRequestDispatcher("/CSCI6810/afterlogin.jsp")).thenReturn(requestDispatcher);
        
        servlet.doGet(request, response);
        
        verify(request).setAttribute("Username", "testuser");
        verify(request).setAttribute("CustomerName", "Test User");
    }
}
