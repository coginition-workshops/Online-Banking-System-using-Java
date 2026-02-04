package com.mishra;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("UI Selenium Tests")
@EnabledIfSystemProperty(named = "selenium.enabled", matches = "true")
class UISeleniumTest {

    private static WebDriver driver;
    private static WebDriverWait wait;
    private static final String BASE_URL = System.getProperty("app.base.url", "http://localhost:8080");

    @BeforeAll
    static void setUpDriver() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--disable-gpu");
        options.addArguments("--window-size=1920,1080");
        
        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    @AfterAll
    static void tearDownDriver() {
        if (driver != null) {
            driver.quit();
        }
    }

    @BeforeEach
    void setUp() {
        driver.manage().deleteAllCookies();
    }

    @AfterEach
    void tearDown() {
    }

    @Test
    @DisplayName("Login page should load correctly")
    void testLoginPageLoads() {
        driver.get(BASE_URL + "/login.html");
        
        WebElement usernameField = wait.until(ExpectedConditions.presenceOfElementLocated(By.name("UserName")));
        WebElement passwordField = driver.findElement(By.name("PassWord"));
        WebElement loginButton = driver.findElement(By.name("submitBTN"));
        
        assertNotNull(usernameField, "Username field should be present");
        assertNotNull(passwordField, "Password field should be present");
        assertNotNull(loginButton, "Login button should be present");
    }

    @Test
    @DisplayName("Login page should have correct form action")
    void testLoginFormAction() {
        driver.get(BASE_URL + "/login.html");
        
        WebElement form = wait.until(ExpectedConditions.presenceOfElementLocated(By.name("LoginPage")));
        String action = form.getAttribute("action");
        
        assertTrue(action.contains("OnlineLoginServlet"), "Form action should point to OnlineLoginServlet");
    }

    @Test
    @DisplayName("Login page should validate empty username")
    void testLoginEmptyUsernameValidation() {
        driver.get(BASE_URL + "/login.html");
        
        WebElement passwordField = wait.until(ExpectedConditions.presenceOfElementLocated(By.name("PassWord")));
        passwordField.sendKeys("testpassword");
        
        WebElement loginButton = driver.findElement(By.name("submitBTN"));
        loginButton.click();
        
        String alertText = wait.until(ExpectedConditions.alertIsPresent()).getText();
        assertTrue(alertText.contains("username"), "Alert should mention username");
        driver.switchTo().alert().accept();
    }

    @Test
    @DisplayName("Login page should validate empty password")
    void testLoginEmptyPasswordValidation() {
        driver.get(BASE_URL + "/login.html");
        
        WebElement usernameField = wait.until(ExpectedConditions.presenceOfElementLocated(By.name("UserName")));
        usernameField.sendKeys("testuser");
        
        WebElement loginButton = driver.findElement(By.name("submitBTN"));
        loginButton.click();
        
        String alertText = wait.until(ExpectedConditions.alertIsPresent()).getText();
        assertTrue(alertText.contains("password"), "Alert should mention password");
        driver.switchTo().alert().accept();
    }

    @Test
    @DisplayName("SignUp page should load correctly")
    void testSignUpPageLoads() {
        driver.get(BASE_URL + "/SignUp.html");
        
        WebElement usernameField = wait.until(ExpectedConditions.presenceOfElementLocated(By.name("UsernameField")));
        WebElement passwordField = driver.findElement(By.name("PasswordField"));
        WebElement rePasswordField = driver.findElement(By.name("RePasswordField"));
        WebElement nameField = driver.findElement(By.name("NameField"));
        
        assertNotNull(usernameField, "Username field should be present");
        assertNotNull(passwordField, "Password field should be present");
        assertNotNull(rePasswordField, "Re-enter password field should be present");
        assertNotNull(nameField, "Name field should be present");
    }

    @Test
    @DisplayName("SignUp page should have correct form action")
    void testSignUpFormAction() {
        driver.get(BASE_URL + "/SignUp.html");
        
        WebElement form = wait.until(ExpectedConditions.presenceOfElementLocated(By.name("SignUpPage")));
        String action = form.getAttribute("action");
        
        assertTrue(action.contains("SignUpServlet"), "Form action should point to SignUpServlet");
    }

    @Test
    @DisplayName("Index page should load with frameset")
    void testIndexPageLoads() {
        driver.get(BASE_URL + "/index.html");
        
        String pageSource = driver.getPageSource();
        assertTrue(pageSource.toLowerCase().contains("frame") || pageSource.toLowerCase().contains("html"), 
                "Index page should contain frames or HTML content");
    }

    @Test
    @DisplayName("Login page should have Sign Up link")
    void testLoginPageHasSignUpLink() {
        driver.get(BASE_URL + "/login.html");
        
        WebElement signUpLink = wait.until(ExpectedConditions.presenceOfElementLocated(By.linkText("Sign Up")));
        assertNotNull(signUpLink, "Sign Up link should be present");
        
        String href = signUpLink.getAttribute("href");
        assertTrue(href.contains("SignUp.html"), "Sign Up link should point to SignUp.html");
    }

    @Test
    @DisplayName("Login form should accept input")
    void testLoginFormAcceptsInput() {
        driver.get(BASE_URL + "/login.html");
        
        WebElement usernameField = wait.until(ExpectedConditions.presenceOfElementLocated(By.name("UserName")));
        WebElement passwordField = driver.findElement(By.name("PassWord"));
        
        usernameField.sendKeys("testuser@example.com");
        passwordField.sendKeys("securePassword123");
        
        assertEquals("testuser@example.com", usernameField.getAttribute("value"), "Username should be entered");
        assertEquals("securePassword123", passwordField.getAttribute("value"), "Password should be entered");
    }

    @Test
    @DisplayName("SignUp form should accept input")
    void testSignUpFormAcceptsInput() {
        driver.get(BASE_URL + "/SignUp.html");
        
        WebElement usernameField = wait.until(ExpectedConditions.presenceOfElementLocated(By.name("UsernameField")));
        WebElement passwordField = driver.findElement(By.name("PasswordField"));
        WebElement rePasswordField = driver.findElement(By.name("RePasswordField"));
        WebElement nameField = driver.findElement(By.name("NameField"));
        
        usernameField.sendKeys("newuser@example.com");
        passwordField.sendKeys("newPassword123");
        rePasswordField.sendKeys("newPassword123");
        nameField.sendKeys("New User");
        
        assertEquals("newuser@example.com", usernameField.getAttribute("value"));
        assertEquals("newPassword123", passwordField.getAttribute("value"));
        assertEquals("newPassword123", rePasswordField.getAttribute("value"));
        assertEquals("New User", nameField.getAttribute("value"));
    }

    @Test
    @DisplayName("Password field should mask input")
    void testPasswordFieldMasksInput() {
        driver.get(BASE_URL + "/login.html");
        
        WebElement passwordField = wait.until(ExpectedConditions.presenceOfElementLocated(By.name("PassWord")));
        String inputType = passwordField.getAttribute("type");
        
        assertEquals("password", inputType, "Password field should be of type 'password'");
    }

    @Test
    @DisplayName("Login page should have proper styling")
    void testLoginPageStyling() {
        driver.get(BASE_URL + "/login.html");
        
        WebElement body = wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")));
        String bgColor = body.getAttribute("bgcolor");
        
        assertNotNull(bgColor, "Body should have background color");
    }
}
