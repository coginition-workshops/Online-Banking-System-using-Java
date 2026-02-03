package com.mishra.banking.tests;

import com.mishra.banking.pages.AfterLoginPage;
import com.mishra.banking.pages.LoginPage;
import com.mishra.banking.pages.OpenBankAccountPage;
import com.mishra.banking.pages.SignUpPage;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class OpenBankAccountTest extends BaseTest {

    private LoginPage loginPage;
    private AfterLoginPage afterLoginPage;
    private OpenBankAccountPage openBankAccountPage;
    private String testUsername;
    private String testPassword = "Test@123";

    @BeforeMethod
    public void setUpTest() {
        loginPage = new LoginPage();
        
        SignUpPage signUpPage = new SignUpPage();
        signUpPage.navigateToSignUpPage();
        testUsername = generateUniqueUsername();
        signUpPage.registerNewUser(testUsername, testPassword, "Test User");
        
        loginPage.navigateToLoginPage();
        afterLoginPage = loginPage.login(testUsername, testPassword);
    }

    @Test(description = "TC-OPEN-001: Verify successful opening of Checking Account")
    public void testOpenCheckingAccount() {
        openBankAccountPage = afterLoginPage.clickOpenBankAccount();
        
        String accountNumber = generateUniqueAccountNumber();
        openBankAccountPage.openCheckingAccount(
            testUsername,
            "Test Customer",
            accountNumber,
            "1000"
        );
        
        String pageSource = openBankAccountPage.driver.getPageSource();
        Assert.assertTrue(
            !pageSource.contains("error") && !pageSource.contains("failed"),
            "Checking account should be created successfully"
        );
    }

    @Test(description = "TC-OPEN-002: Verify successful opening of Savings Account")
    public void testOpenSavingsAccount() {
        openBankAccountPage = afterLoginPage.clickOpenBankAccount();
        
        String accountNumber = generateUniqueAccountNumber();
        openBankAccountPage.openSavingsAccount(
            testUsername,
            "Test Customer",
            accountNumber,
            "500"
        );
        
        String pageSource = openBankAccountPage.driver.getPageSource();
        Assert.assertTrue(
            !pageSource.contains("error") && !pageSource.contains("failed"),
            "Savings account should be created successfully"
        );
    }

    @Test(description = "TC-OPEN-003: Verify opening account with duplicate account number fails")
    public void testOpenAccountWithDuplicateNumber() {
        openBankAccountPage = afterLoginPage.clickOpenBankAccount();
        
        String accountNumber = generateUniqueAccountNumber();
        openBankAccountPage.openCheckingAccount(
            testUsername,
            "Test Customer",
            accountNumber,
            "1000"
        );
        
        afterLoginPage.switchToMenuFrame();
        openBankAccountPage = afterLoginPage.clickOpenBankAccount();
        openBankAccountPage.openCheckingAccount(
            testUsername,
            "Test Customer",
            accountNumber,
            "500"
        );
        
        String pageSource = openBankAccountPage.driver.getPageSource();
        Assert.assertTrue(
            pageSource.contains("error") || pageSource.contains("failed") || pageSource.contains("exists"),
            "Duplicate account number should be rejected"
        );
    }

    @Test(description = "TC-OPEN-004: Verify Open Bank Account form elements are displayed")
    public void testOpenBankAccountFormElements() {
        openBankAccountPage = afterLoginPage.clickOpenBankAccount();
        
        Assert.assertTrue(
            openBankAccountPage.areAllFieldsDisplayed(),
            "All form fields should be displayed on Open Bank Account page"
        );
    }

    @Test(description = "TC-OPEN-005: Verify opening account with zero deposit")
    public void testOpenAccountWithZeroDeposit() {
        openBankAccountPage = afterLoginPage.clickOpenBankAccount();
        
        String accountNumber = generateUniqueAccountNumber();
        openBankAccountPage.openCheckingAccount(
            testUsername,
            "Test Customer",
            accountNumber,
            "0"
        );
        
        String pageSource = openBankAccountPage.driver.getPageSource();
        Assert.assertNotNull(pageSource, "Page should respond to zero deposit request");
    }

    @Test(description = "TC-OPEN-006: Verify opening both Checking and Savings accounts for same user")
    public void testOpenBothAccountTypes() {
        openBankAccountPage = afterLoginPage.clickOpenBankAccount();
        
        String checkingAccountNumber = generateUniqueAccountNumber();
        openBankAccountPage.openCheckingAccount(
            testUsername,
            "Test Customer",
            checkingAccountNumber,
            "1000"
        );
        
        afterLoginPage.switchToMenuFrame();
        openBankAccountPage = afterLoginPage.clickOpenBankAccount();
        
        String savingsAccountNumber = generateUniqueAccountNumber();
        openBankAccountPage.openSavingsAccount(
            testUsername,
            "Test Customer",
            savingsAccountNumber,
            "500"
        );
        
        String pageSource = openBankAccountPage.driver.getPageSource();
        Assert.assertTrue(
            !pageSource.contains("error"),
            "Both account types should be created successfully"
        );
    }
}
