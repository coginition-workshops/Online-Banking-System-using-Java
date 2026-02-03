package com.banking.tests;

import com.banking.pages.LoginPage;
import com.banking.pages.SignUpPage;
import com.banking.utils.BaseTest;
import com.banking.utils.TestConfig;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.UUID;

public class SignUpTest extends BaseTest {
    
    private LoginPage loginPage;
    private SignUpPage signUpPage;
    
    @BeforeMethod
    public void setUpTest() {
        navigateToApp();
        switchToFrame(TestConfig.FRAME_MENU);
        loginPage = new LoginPage(driver);
    }
    
    @Test(description = "Verify sign up page elements are displayed")
    public void testSignUpPageElementsDisplayed() {
        loginPage.clickSignUpLink();
        switchToFrame(TestConfig.FRAME_DISPLAY);
        
        signUpPage = new SignUpPage(driver);
        Assert.assertTrue(signUpPage.isUsernameFieldDisplayed(), 
            "Username field should be displayed on sign up page");
        Assert.assertTrue(signUpPage.isRegisterButtonDisplayed(), 
            "Register button should be displayed on sign up page");
    }
    
    @Test(description = "Verify successful user registration")
    public void testSuccessfulRegistration() {
        loginPage.clickSignUpLink();
        switchToFrame(TestConfig.FRAME_DISPLAY);
        
        signUpPage = new SignUpPage(driver);
        String uniqueUsername = "testuser_" + UUID.randomUUID().toString().substring(0, 8) + "@test.com";
        signUpPage.registerUser(uniqueUsername, "testpass123", "Test User");
        
        String pageSource = driver.getPageSource();
        Assert.assertTrue(pageSource.contains("success") || pageSource.contains("Success") || 
            pageSource.contains("registered") || pageSource.contains("Login"),
            "Should show success message or redirect to login after registration");
    }
    
    @Test(description = "Verify registration fails with empty username")
    public void testRegistrationWithEmptyUsername() {
        loginPage.clickSignUpLink();
        switchToFrame(TestConfig.FRAME_DISPLAY);
        
        signUpPage = new SignUpPage(driver);
        signUpPage.enterPassword("testpass123");
        signUpPage.enterRePassword("testpass123");
        signUpPage.enterName("Test User");
        signUpPage.clickRegisterButton();
        
        Assert.assertTrue(signUpPage.isUsernameFieldDisplayed(), 
            "Should remain on sign up page when username is empty");
    }
    
    @Test(description = "Verify registration fails with mismatched passwords")
    public void testRegistrationWithMismatchedPasswords() {
        loginPage.clickSignUpLink();
        switchToFrame(TestConfig.FRAME_DISPLAY);
        
        signUpPage = new SignUpPage(driver);
        signUpPage.enterUsername("testuser@test.com");
        signUpPage.enterPassword("password1");
        signUpPage.enterRePassword("password2");
        signUpPage.enterName("Test User");
        signUpPage.clickRegisterButton();
        
        Assert.assertTrue(signUpPage.isUsernameFieldDisplayed(), 
            "Should remain on sign up page when passwords don't match");
    }
    
    @Test(description = "Verify reset button clears all fields")
    public void testResetButtonClearsFields() {
        loginPage.clickSignUpLink();
        switchToFrame(TestConfig.FRAME_DISPLAY);
        
        signUpPage = new SignUpPage(driver);
        signUpPage.enterUsername("testuser@test.com");
        signUpPage.enterPassword("testpass123");
        signUpPage.clickResetButton();
        
        Assert.assertEquals(signUpPage.getUsernameFieldValue(), "", 
            "Username field should be cleared after reset");
        Assert.assertEquals(signUpPage.getPasswordFieldValue(), "", 
            "Password field should be cleared after reset");
    }
}
