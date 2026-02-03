package com.mishra.banking.tests;

import com.mishra.banking.pages.*;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class WithdrawTest extends BaseTest {

    private LoginPage loginPage;
    private AfterLoginPage afterLoginPage;
    private WithdrawPage withdrawPage;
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

    @Test(description = "TC-WD-001: Verify successful withdrawal from Checking Account with sufficient balance")
    public void testWithdrawFromCheckingWithSufficientBalance() {
        afterLoginPage.switchToMenuFrame();
        accountOverviewPage = afterLoginPage.clickAccountOverview();
        float initialBalance = accountOverviewPage.getCheckingBalanceAsFloat();
        
        afterLoginPage.switchToMenuFrame();
        withdrawPage = afterLoginPage.clickWithdraw();
        withdrawPage.withdrawFromChecking("200");
        
        afterLoginPage.switchToMenuFrame();
        accountOverviewPage = afterLoginPage.clickAccountOverview();
        float newBalance = accountOverviewPage.getCheckingBalanceAsFloat();
        
        Assert.assertEquals(newBalance, initialBalance - 200, 0.01f, 
            "Checking balance should decrease by withdrawal amount");
    }

    @Test(description = "TC-WD-002: Verify successful withdrawal from Savings Account with sufficient balance")
    public void testWithdrawFromSavingsWithSufficientBalance() {
        afterLoginPage.switchToMenuFrame();
        accountOverviewPage = afterLoginPage.clickAccountOverview();
        float initialBalance = accountOverviewPage.getSavingBalanceAsFloat();
        
        afterLoginPage.switchToMenuFrame();
        withdrawPage = afterLoginPage.clickWithdraw();
        withdrawPage.withdrawFromSavings("100");
        
        afterLoginPage.switchToMenuFrame();
        accountOverviewPage = afterLoginPage.clickAccountOverview();
        float newBalance = accountOverviewPage.getSavingBalanceAsFloat();
        
        Assert.assertEquals(newBalance, initialBalance - 100, 0.01f, 
            "Savings balance should decrease by withdrawal amount");
    }

    @Test(description = "TC-WD-003: Verify withdrawal fails when amount exceeds balance")
    public void testWithdrawExceedingBalance() {
        afterLoginPage.switchToMenuFrame();
        accountOverviewPage = afterLoginPage.clickAccountOverview();
        float initialBalance = accountOverviewPage.getCheckingBalanceAsFloat();
        
        afterLoginPage.switchToMenuFrame();
        withdrawPage = afterLoginPage.clickWithdraw();
        withdrawPage.withdrawFromChecking("5000");
        
        afterLoginPage.switchToMenuFrame();
        accountOverviewPage = afterLoginPage.clickAccountOverview();
        float newBalance = accountOverviewPage.getCheckingBalanceAsFloat();
        
        Assert.assertEquals(newBalance, initialBalance, 0.01f, 
            "Balance should remain unchanged when withdrawal exceeds balance");
    }

    @Test(description = "TC-WD-004: Verify withdrawal from zero balance account fails")
    public void testWithdrawFromZeroBalanceAccount() {
        afterLoginPage.switchToMenuFrame();
        accountOverviewPage = afterLoginPage.clickAccountOverview();
        float initialBalance = accountOverviewPage.getCheckingBalanceAsFloat();
        
        afterLoginPage.switchToMenuFrame();
        withdrawPage = afterLoginPage.clickWithdraw();
        withdrawPage.withdrawFromChecking(String.valueOf((int) initialBalance));
        
        afterLoginPage.switchToMenuFrame();
        withdrawPage = afterLoginPage.clickWithdraw();
        withdrawPage.withdrawFromChecking("100");
        
        afterLoginPage.switchToMenuFrame();
        accountOverviewPage = afterLoginPage.clickAccountOverview();
        float finalBalance = accountOverviewPage.getCheckingBalanceAsFloat();
        
        Assert.assertEquals(finalBalance, 0, 0.01f, 
            "Balance should be zero and second withdrawal should fail");
    }

    @Test(description = "TC-WD-005: Verify withdraw form elements are displayed")
    public void testWithdrawFormElementsDisplayed() {
        afterLoginPage.switchToMenuFrame();
        withdrawPage = afterLoginPage.clickWithdraw();
        
        Assert.assertTrue(withdrawPage.isWithdrawFormDisplayed(), 
            "All withdraw form elements should be displayed");
    }

    @Test(description = "TC-WD-006: Verify withdrawal with decimal amount")
    public void testWithdrawDecimalAmount() {
        afterLoginPage.switchToMenuFrame();
        accountOverviewPage = afterLoginPage.clickAccountOverview();
        float initialBalance = accountOverviewPage.getCheckingBalanceAsFloat();
        
        afterLoginPage.switchToMenuFrame();
        withdrawPage = afterLoginPage.clickWithdraw();
        withdrawPage.withdrawFromChecking("50.50");
        
        afterLoginPage.switchToMenuFrame();
        accountOverviewPage = afterLoginPage.clickAccountOverview();
        float newBalance = accountOverviewPage.getCheckingBalanceAsFloat();
        
        Assert.assertEquals(newBalance, initialBalance - 50.50f, 0.01f, 
            "Balance should decrease by decimal withdrawal amount");
    }

    @Test(description = "TC-WD-007: Verify withdrawal of exact balance amount")
    public void testWithdrawExactBalance() {
        afterLoginPage.switchToMenuFrame();
        accountOverviewPage = afterLoginPage.clickAccountOverview();
        float initialBalance = accountOverviewPage.getCheckingBalanceAsFloat();
        
        afterLoginPage.switchToMenuFrame();
        withdrawPage = afterLoginPage.clickWithdraw();
        withdrawPage.withdrawFromChecking(String.valueOf((int) initialBalance));
        
        afterLoginPage.switchToMenuFrame();
        accountOverviewPage = afterLoginPage.clickAccountOverview();
        float newBalance = accountOverviewPage.getCheckingBalanceAsFloat();
        
        Assert.assertEquals(newBalance, 0, 0.01f, 
            "Balance should be zero after withdrawing exact balance");
    }

    @Test(description = "TC-WD-008: Verify multiple consecutive withdrawals")
    public void testMultipleWithdrawals() {
        afterLoginPage.switchToMenuFrame();
        accountOverviewPage = afterLoginPage.clickAccountOverview();
        float initialBalance = accountOverviewPage.getCheckingBalanceAsFloat();
        
        afterLoginPage.switchToMenuFrame();
        withdrawPage = afterLoginPage.clickWithdraw();
        withdrawPage.withdrawFromChecking("100");
        
        afterLoginPage.switchToMenuFrame();
        withdrawPage = afterLoginPage.clickWithdraw();
        withdrawPage.withdrawFromChecking("200");
        
        afterLoginPage.switchToMenuFrame();
        withdrawPage = afterLoginPage.clickWithdraw();
        withdrawPage.withdrawFromChecking("150");
        
        afterLoginPage.switchToMenuFrame();
        accountOverviewPage = afterLoginPage.clickAccountOverview();
        float finalBalance = accountOverviewPage.getCheckingBalanceAsFloat();
        
        Assert.assertEquals(finalBalance, initialBalance - 450, 0.01f, 
            "Balance should reflect all withdrawals");
    }
}
