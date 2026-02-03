package com.banking.tests;

import com.banking.pages.LoginPage;
import com.banking.pages.NavigationPage;
import com.banking.utils.BaseTest;
import com.banking.utils.TestConfig;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class LoginTest extends BaseTest {
    
    private LoginPage loginPage;
    private NavigationPage navigationPage;
    
    @BeforeMethod
    public void setUpTest() {
        navigateToApp();
        switchToFrame(TestConfig.FRAME_MENU);
        loginPage = new LoginPage(driver);
    }
    
    @Test(description = "Verify login page elements are displayed")
    public void testLoginPageElementsDisplayed() {
        Assert.assertTrue(loginPage.isUsernameFieldDisplayed(), 
            "Username field should be displayed");
        Assert.assertTrue(loginPage.isPasswordFieldDisplayed(), 
            "Password field should be displayed");
        Assert.assertTrue(loginPage.isLoginButtonDisplayed(), 
            "Login button should be displayed");
    }
    
    @Test(description = "Verify successful login with valid credentials")
    public void testSuccessfulLogin() {
        loginPage.login(TestConfig.TEST_USERNAME, TestConfig.TEST_PASSWORD);
        
        navigationPage = new NavigationPage(driver);
        Assert.assertTrue(navigationPage.isWelcomeMessageDisplayed(), 
            "Welcome message should be displayed after successful login");
    }
    
    @Test(description = "Verify login fails with empty username")
    public void testLoginWithEmptyUsername() {
        loginPage.enterPassword(TestConfig.TEST_PASSWORD);
        loginPage.clickLoginButton();
        
        Assert.assertTrue(loginPage.isUsernameFieldDisplayed(), 
            "Should remain on login page when username is empty");
    }
    
    @Test(description = "Verify login fails with empty password")
    public void testLoginWithEmptyPassword() {
        loginPage.enterUsername(TestConfig.TEST_USERNAME);
        loginPage.clickLoginButton();
        
        Assert.assertTrue(loginPage.isPasswordFieldDisplayed(), 
            "Should remain on login page when password is empty");
    }
    
    @Test(description = "Verify login fails with invalid credentials")
    public void testLoginWithInvalidCredentials() {
        loginPage.login("invaliduser@test.com", "wrongpassword");
        
        String pageSource = driver.getPageSource();
        Assert.assertTrue(pageSource.contains("login failed") || loginPage.isUsernameFieldDisplayed(),
            "Should show error message or remain on login page for invalid credentials");
    }
    
    @Test(description = "Verify navigation links are displayed after login")
    public void testNavigationLinksAfterLogin() {
        loginPage.login(TestConfig.TEST_USERNAME, TestConfig.TEST_PASSWORD);
        
        navigationPage = new NavigationPage(driver);
        Assert.assertTrue(navigationPage.isAccountOverviewLinkDisplayed(), 
            "Account Overview link should be displayed");
        Assert.assertTrue(navigationPage.isDepositLinkDisplayed(), 
            "Deposit link should be displayed");
        Assert.assertTrue(navigationPage.isWithdrawLinkDisplayed(), 
            "Withdraw link should be displayed");
        Assert.assertTrue(navigationPage.isTransferLinkDisplayed(), 
            "Transfer link should be displayed");
    }
    
    @Test(description = "Verify Sign Up link is accessible from login page")
    public void testSignUpLinkAccessible() {
        Assert.assertTrue(driver.getPageSource().contains("Sign Up"), 
            "Sign Up link should be visible on login page");
    }
}
