package com.mishra.banking.tests;

import com.mishra.banking.pages.AfterLoginPage;
import com.mishra.banking.pages.LoginPage;
import com.mishra.banking.pages.SignUpPage;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class LoginTest extends BaseTest {

    private LoginPage loginPage;

    @BeforeMethod
    public void setUpTest() {
        loginPage = new LoginPage();
    }

    @Test(description = "TC-LOGIN-001: Verify successful login with valid credentials")
    public void testSuccessfulLogin() {
        SignUpPage signUpPage = new SignUpPage();
        signUpPage.navigateToSignUpPage();
        String username = generateUniqueUsername();
        String password = "Test@123";
        signUpPage.registerNewUser(username, password, "Test User");
        
        loginPage.navigateToLoginPage();
        AfterLoginPage afterLoginPage = loginPage.login(username, password);
        
        Assert.assertTrue(
            afterLoginPage.isWelcomeMessageDisplayed(),
            "Welcome message should be displayed after successful login"
        );
    }

    @Test(description = "TC-LOGIN-002: Verify login fails with invalid credentials")
    public void testLoginWithInvalidCredentials() {
        loginPage.navigateToLoginPage();
        
        loginPage.loginExpectingFailure("invaliduser", "wrongpassword");
        
        String pageSource = loginPage.driver.getPageSource();
        Assert.assertTrue(
            pageSource.contains("failed") || pageSource.contains("invalid"),
            "Login failure message should be displayed"
        );
    }

    @Test(description = "TC-LOGIN-003: Verify validation when username field is empty")
    public void testLoginWithEmptyUsername() {
        loginPage.navigateToLoginPage();
        
        loginPage.enterPassword("Test@123");
        loginPage.clickLoginButton();
        
        Assert.assertTrue(loginPage.isAlertDisplayed(), "Alert should be displayed for empty username");
        String alertMessage = loginPage.getAlertMessage();
        Assert.assertTrue(
            alertMessage.contains("username"),
            "Alert should prompt to enter username"
        );
    }

    @Test(description = "TC-LOGIN-004: Verify validation when password field is empty")
    public void testLoginWithEmptyPassword() {
        loginPage.navigateToLoginPage();
        
        loginPage.enterUsername("testuser");
        loginPage.clickLoginButton();
        
        Assert.assertTrue(loginPage.isAlertDisplayed(), "Alert should be displayed for empty password");
        String alertMessage = loginPage.getAlertMessage();
        Assert.assertTrue(
            alertMessage.contains("password"),
            "Alert should prompt to enter password"
        );
    }

    @Test(description = "TC-LOGIN-005: Verify validation when both fields are empty")
    public void testLoginWithBothFieldsEmpty() {
        loginPage.navigateToLoginPage();
        
        loginPage.clickLoginButton();
        
        Assert.assertTrue(loginPage.isAlertDisplayed(), "Alert should be displayed for empty fields");
        String alertMessage = loginPage.getAlertMessage();
        Assert.assertTrue(
            alertMessage.contains("username") && alertMessage.contains("password"),
            "Alert should prompt to enter both username and password"
        );
    }

    @Test(description = "TC-LOGIN-006: Verify login page elements are displayed")
    public void testLoginPageElementsDisplayed() {
        loginPage.navigateToLoginPage();
        
        Assert.assertTrue(loginPage.isUsernameFieldDisplayed(), "Username field should be displayed");
        Assert.assertTrue(loginPage.isPasswordFieldDisplayed(), "Password field should be displayed");
        Assert.assertTrue(loginPage.isLoginButtonDisplayed(), "Login button should be displayed");
    }

    @Test(description = "TC-LOGIN-007: Verify Sign Up link navigates to registration page")
    public void testSignUpLinkNavigation() {
        loginPage.navigateToLoginPage();
        
        SignUpPage signUpPage = loginPage.clickSignUpLink();
        
        Assert.assertTrue(
            signUpPage.isUsernameFieldDisplayed(),
            "Sign Up page should be displayed after clicking Sign Up link"
        );
    }

    @Test(description = "TC-LOGIN-008: Verify login with correct username but wrong password")
    public void testLoginWithWrongPassword() {
        SignUpPage signUpPage = new SignUpPage();
        signUpPage.navigateToSignUpPage();
        String username = generateUniqueUsername();
        signUpPage.registerNewUser(username, "CorrectPassword@123", "Test User");
        
        loginPage.navigateToLoginPage();
        loginPage.loginExpectingFailure(username, "WrongPassword@456");
        
        String pageSource = loginPage.driver.getPageSource();
        Assert.assertTrue(
            pageSource.contains("failed"),
            "Login should fail with wrong password"
        );
    }
}
