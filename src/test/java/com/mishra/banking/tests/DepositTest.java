package com.mishra.banking.tests;

import com.mishra.banking.pages.*;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class DepositTest extends BaseTest {

    private LoginPage loginPage;
    private AfterLoginPage afterLoginPage;
    private DepositPage depositPage;
    private AccountOverviewPage accountOverviewPage;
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
        
        OpenBankAccountPage openBankAccountPage = afterLoginPage.clickOpenBankAccount();
        openBankAccountPage.openCheckingAccount(testUsername, "Test User", generateUniqueAccountNumber(), "1000");
        
        afterLoginPage.switchToMenuFrame();
        openBankAccountPage = afterLoginPage.clickOpenBankAccount();
        openBankAccountPage.openSavingsAccount(testUsername, "Test User", generateUniqueAccountNumber(), "500");
    }

    @Test(description = "TC-DEP-001: Verify successful deposit to Checking Account")
    public void testDepositToCheckingAccount() {
        afterLoginPage.switchToMenuFrame();
        accountOverviewPage = afterLoginPage.clickAccountOverview();
        float initialBalance = accountOverviewPage.getCheckingBalanceAsFloat();
        
        afterLoginPage.switchToMenuFrame();
        depositPage = afterLoginPage.clickDeposit();
        depositPage.depositToChecking("200");
        
        afterLoginPage.switchToMenuFrame();
        accountOverviewPage = afterLoginPage.clickAccountOverview();
        float newBalance = accountOverviewPage.getCheckingBalanceAsFloat();
        
        Assert.assertEquals(newBalance, initialBalance + 200, 0.01f, 
            "Checking balance should increase by deposit amount");
    }

    @Test(description = "TC-DEP-002: Verify successful deposit to Savings Account")
    public void testDepositToSavingsAccount() {
        afterLoginPage.switchToMenuFrame();
        accountOverviewPage = afterLoginPage.clickAccountOverview();
        float initialBalance = accountOverviewPage.getSavingBalanceAsFloat();
        
        afterLoginPage.switchToMenuFrame();
        depositPage = afterLoginPage.clickDeposit();
        depositPage.depositToSavings("150");
        
        afterLoginPage.switchToMenuFrame();
        accountOverviewPage = afterLoginPage.clickAccountOverview();
        float newBalance = accountOverviewPage.getSavingBalanceAsFloat();
        
        Assert.assertEquals(newBalance, initialBalance + 150, 0.01f, 
            "Savings balance should increase by deposit amount");
    }

    @Test(description = "TC-DEP-003: Verify deposit form elements are displayed")
    public void testDepositFormElementsDisplayed() {
        afterLoginPage.switchToMenuFrame();
        depositPage = afterLoginPage.clickDeposit();
        
        Assert.assertTrue(depositPage.isDepositFormDisplayed(), 
            "All deposit form elements should be displayed");
    }

    @Test(description = "TC-DEP-004: Verify deposit with zero amount")
    public void testDepositZeroAmount() {
        afterLoginPage.switchToMenuFrame();
        accountOverviewPage = afterLoginPage.clickAccountOverview();
        float initialBalance = accountOverviewPage.getCheckingBalanceAsFloat();
        
        afterLoginPage.switchToMenuFrame();
        depositPage = afterLoginPage.clickDeposit();
        depositPage.depositToChecking("0");
        
        afterLoginPage.switchToMenuFrame();
        accountOverviewPage = afterLoginPage.clickAccountOverview();
        float newBalance = accountOverviewPage.getCheckingBalanceAsFloat();
        
        Assert.assertEquals(newBalance, initialBalance, 0.01f, 
            "Balance should remain unchanged for zero deposit");
    }

    @Test(description = "TC-DEP-005: Verify deposit with decimal amount")
    public void testDepositDecimalAmount() {
        afterLoginPage.switchToMenuFrame();
        accountOverviewPage = afterLoginPage.clickAccountOverview();
        float initialBalance = accountOverviewPage.getCheckingBalanceAsFloat();
        
        afterLoginPage.switchToMenuFrame();
        depositPage = afterLoginPage.clickDeposit();
        depositPage.depositToChecking("99.99");
        
        afterLoginPage.switchToMenuFrame();
        accountOverviewPage = afterLoginPage.clickAccountOverview();
        float newBalance = accountOverviewPage.getCheckingBalanceAsFloat();
        
        Assert.assertEquals(newBalance, initialBalance + 99.99f, 0.01f, 
            "Balance should increase by decimal deposit amount");
    }

    @Test(description = "TC-DEP-006: Verify multiple consecutive deposits")
    public void testMultipleDeposits() {
        afterLoginPage.switchToMenuFrame();
        accountOverviewPage = afterLoginPage.clickAccountOverview();
        float initialBalance = accountOverviewPage.getCheckingBalanceAsFloat();
        
        afterLoginPage.switchToMenuFrame();
        depositPage = afterLoginPage.clickDeposit();
        depositPage.depositToChecking("100");
        
        afterLoginPage.switchToMenuFrame();
        depositPage = afterLoginPage.clickDeposit();
        depositPage.depositToChecking("200");
        
        afterLoginPage.switchToMenuFrame();
        depositPage = afterLoginPage.clickDeposit();
        depositPage.depositToChecking("300");
        
        afterLoginPage.switchToMenuFrame();
        accountOverviewPage = afterLoginPage.clickAccountOverview();
        float finalBalance = accountOverviewPage.getCheckingBalanceAsFloat();
        
        Assert.assertEquals(finalBalance, initialBalance + 600, 0.01f, 
            "Balance should reflect all deposits");
    }

    @Test(description = "TC-DEP-007: Verify deposit with large amount")
    public void testDepositLargeAmount() {
        afterLoginPage.switchToMenuFrame();
        accountOverviewPage = afterLoginPage.clickAccountOverview();
        float initialBalance = accountOverviewPage.getCheckingBalanceAsFloat();
        
        afterLoginPage.switchToMenuFrame();
        depositPage = afterLoginPage.clickDeposit();
        depositPage.depositToChecking("100000");
        
        afterLoginPage.switchToMenuFrame();
        accountOverviewPage = afterLoginPage.clickAccountOverview();
        float newBalance = accountOverviewPage.getCheckingBalanceAsFloat();
        
        Assert.assertEquals(newBalance, initialBalance + 100000, 0.01f, 
            "Balance should increase by large deposit amount");
    }
}
