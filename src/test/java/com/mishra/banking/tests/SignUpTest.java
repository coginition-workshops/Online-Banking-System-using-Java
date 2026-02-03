package com.mishra.banking.tests;

import com.mishra.banking.pages.LoginPage;
import com.mishra.banking.pages.SignUpPage;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class SignUpTest extends BaseTest {

    private SignUpPage signUpPage;
    private LoginPage loginPage;

    @BeforeMethod
    public void setUpTest() {
        signUpPage = new SignUpPage();
        loginPage = new LoginPage();
    }

    @Test(description = "TC-REG-001: Verify successful user registration with valid data")
    public void testSuccessfulRegistration() {
        signUpPage.navigateToSignUpPage();
        
        String uniqueUsername = generateUniqueUsername();
        String password = "Test@123";
        String name = "Test User";
        
        signUpPage.registerNewUser(uniqueUsername, password, name);
        
        String pageSource = signUpPage.driver.getPageSource();
        Assert.assertTrue(
            pageSource.contains("Congratulations") || pageSource.contains("You have an account"),
            "Registration success message should be displayed"
        );
    }

    @Test(description = "TC-REG-002: Verify registration fails with duplicate username")
    public void testRegistrationWithDuplicateUsername() {
        signUpPage.navigateToSignUpPage();
        
        String existingUsername = "existinguser";
        String password = "Test@123";
        String name = "Test User";
        
        signUpPage.registerNewUser(existingUsername, password, name);
        
        signUpPage.navigateToSignUpPage();
        signUpPage.registerNewUser(existingUsername, password, name);
        
        String pageSource = signUpPage.driver.getPageSource();
        Assert.assertTrue(
            pageSource.contains("failed") || pageSource.contains("existing username"),
            "Error message for duplicate username should be displayed"
        );
    }

    @Test(description = "TC-REG-003: Verify registration fails when passwords do not match")
    public void testRegistrationWithPasswordMismatch() {
        signUpPage.navigateToSignUpPage();
        
        String username = generateUniqueUsername();
        String password = "Test@123";
        String differentPassword = "Different@456";
        String name = "Test User";
        
        signUpPage.registerUser(username, password, differentPassword, name);
        
        Assert.assertTrue(signUpPage.isAlertDisplayed(), "Alert should be displayed for password mismatch");
        String alertMessage = signUpPage.getAlertMessage();
        Assert.assertTrue(
            alertMessage.contains("not same") || alertMessage.contains("passwords"),
            "Alert should indicate password mismatch"
        );
    }

    @Test(description = "TC-REG-004: Verify validation when username field is empty")
    public void testRegistrationWithEmptyUsername() {
        signUpPage.navigateToSignUpPage();
        
        signUpPage.enterPassword("Test@123");
        signUpPage.enterReEnterPassword("Test@123");
        signUpPage.enterName("Test User");
        signUpPage.clickRegisterButton();
        
        Assert.assertTrue(signUpPage.isAlertDisplayed(), "Alert should be displayed for empty username");
        String alertMessage = signUpPage.getAlertMessage();
        Assert.assertTrue(
            alertMessage.contains("username"),
            "Alert should prompt to enter username"
        );
    }

    @Test(description = "TC-REG-005: Verify validation when password field is empty")
    public void testRegistrationWithEmptyPassword() {
        signUpPage.navigateToSignUpPage();
        
        signUpPage.enterUsername(generateUniqueUsername());
        signUpPage.enterReEnterPassword("Test@123");
        signUpPage.enterName("Test User");
        signUpPage.clickRegisterButton();
        
        Assert.assertTrue(signUpPage.isAlertDisplayed(), "Alert should be displayed for empty password");
        String alertMessage = signUpPage.getAlertMessage();
        Assert.assertTrue(
            alertMessage.contains("password"),
            "Alert should prompt to enter password"
        );
    }

    @Test(description = "TC-REG-006: Verify validation when name field is empty")
    public void testRegistrationWithEmptyName() {
        signUpPage.navigateToSignUpPage();
        
        signUpPage.enterUsername(generateUniqueUsername());
        signUpPage.enterPassword("Test@123");
        signUpPage.enterReEnterPassword("Test@123");
        signUpPage.clickRegisterButton();
        
        Assert.assertTrue(signUpPage.isAlertDisplayed(), "Alert should be displayed for empty name");
        String alertMessage = signUpPage.getAlertMessage();
        Assert.assertTrue(
            alertMessage.contains("name"),
            "Alert should prompt to enter name"
        );
    }

    @Test(description = "TC-REG-007: Verify reset button clears all fields")
    public void testResetButtonClearsFields() {
        signUpPage.navigateToSignUpPage();
        
        signUpPage.enterUsername("testuser");
        signUpPage.enterPassword("Test@123");
        signUpPage.enterReEnterPassword("Test@123");
        signUpPage.enterName("Test User");
        
        signUpPage.clickResetButton();
        
        Assert.assertTrue(signUpPage.areFieldsCleared(), "All fields should be cleared after reset");
    }

    @Test(description = "TC-REG-008: Verify all form elements are displayed on Sign Up page")
    public void testSignUpPageElementsDisplayed() {
        signUpPage.navigateToSignUpPage();
        
        Assert.assertTrue(signUpPage.isUsernameFieldDisplayed(), "Username field should be displayed");
        Assert.assertTrue(signUpPage.isPasswordFieldDisplayed(), "Password field should be displayed");
        Assert.assertTrue(signUpPage.isReEnterPasswordFieldDisplayed(), "Re-enter password field should be displayed");
        Assert.assertTrue(signUpPage.isNameFieldDisplayed(), "Name field should be displayed");
        Assert.assertTrue(signUpPage.isRegisterButtonDisplayed(), "Register button should be displayed");
    }
}
