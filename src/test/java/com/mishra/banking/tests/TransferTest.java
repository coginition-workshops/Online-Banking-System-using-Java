package com.mishra.banking.tests;

import com.mishra.banking.pages.*;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class TransferTest extends BaseTest {

    private LoginPage loginPage;
    private AfterLoginPage afterLoginPage;
    private TransferPage transferPage;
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

    @Test(description = "TC-TRF-001: Verify successful transfer from Checking to Savings")
    public void testTransferCheckingToSavings() {
        afterLoginPage.switchToMenuFrame();
        accountOverviewPage = afterLoginPage.clickAccountOverview();
        float initialCheckingBalance = accountOverviewPage.getCheckingBalanceAsFloat();
        float initialSavingsBalance = accountOverviewPage.getSavingBalanceAsFloat();
        
        afterLoginPage.switchToMenuFrame();
        transferPage = afterLoginPage.clickTransfer();
        transferPage.transferCheckingToSavings("200");
        
        afterLoginPage.switchToMenuFrame();
        accountOverviewPage = afterLoginPage.clickAccountOverview();
        float newCheckingBalance = accountOverviewPage.getCheckingBalanceAsFloat();
        float newSavingsBalance = accountOverviewPage.getSavingBalanceAsFloat();
        
        Assert.assertEquals(newCheckingBalance, initialCheckingBalance - 200, 0.01f, 
            "Checking balance should decrease by transfer amount");
        Assert.assertEquals(newSavingsBalance, initialSavingsBalance + 200, 0.01f, 
            "Savings balance should increase by transfer amount");
    }

    @Test(description = "TC-TRF-002: Verify successful transfer from Savings to Checking")
    public void testTransferSavingsToChecking() {
        afterLoginPage.switchToMenuFrame();
        accountOverviewPage = afterLoginPage.clickAccountOverview();
        float initialCheckingBalance = accountOverviewPage.getCheckingBalanceAsFloat();
        float initialSavingsBalance = accountOverviewPage.getSavingBalanceAsFloat();
        
        afterLoginPage.switchToMenuFrame();
        transferPage = afterLoginPage.clickTransfer();
        transferPage.transferSavingsToChecking("100");
        
        afterLoginPage.switchToMenuFrame();
        accountOverviewPage = afterLoginPage.clickAccountOverview();
        float newCheckingBalance = accountOverviewPage.getCheckingBalanceAsFloat();
        float newSavingsBalance = accountOverviewPage.getSavingBalanceAsFloat();
        
        Assert.assertEquals(newSavingsBalance, initialSavingsBalance - 100, 0.01f, 
            "Savings balance should decrease by transfer amount");
        Assert.assertEquals(newCheckingBalance, initialCheckingBalance + 100, 0.01f, 
            "Checking balance should increase by transfer amount");
    }

    @Test(description = "TC-TRF-003: Verify transfer fails when amount exceeds source balance")
    public void testTransferExceedingBalance() {
        afterLoginPage.switchToMenuFrame();
        accountOverviewPage = afterLoginPage.clickAccountOverview();
        float initialCheckingBalance = accountOverviewPage.getCheckingBalanceAsFloat();
        float initialSavingsBalance = accountOverviewPage.getSavingBalanceAsFloat();
        
        afterLoginPage.switchToMenuFrame();
        transferPage = afterLoginPage.clickTransfer();
        transferPage.transferCheckingToSavings("5000");
        
        afterLoginPage.switchToMenuFrame();
        accountOverviewPage = afterLoginPage.clickAccountOverview();
        float newCheckingBalance = accountOverviewPage.getCheckingBalanceAsFloat();
        float newSavingsBalance = accountOverviewPage.getSavingBalanceAsFloat();
        
        Assert.assertEquals(newCheckingBalance, initialCheckingBalance, 0.01f, 
            "Checking balance should remain unchanged when transfer exceeds balance");
        Assert.assertEquals(newSavingsBalance, initialSavingsBalance, 0.01f, 
            "Savings balance should remain unchanged when transfer exceeds balance");
    }

    @Test(description = "TC-TRF-004: Verify transfer form elements are displayed")
    public void testTransferFormElementsDisplayed() {
        afterLoginPage.switchToMenuFrame();
        transferPage = afterLoginPage.clickTransfer();
        
        Assert.assertTrue(transferPage.isTransferFormDisplayed(), 
            "All transfer form elements should be displayed");
    }

    @Test(description = "TC-TRF-005: Verify transfer with decimal amount")
    public void testTransferDecimalAmount() {
        afterLoginPage.switchToMenuFrame();
        accountOverviewPage = afterLoginPage.clickAccountOverview();
        float initialCheckingBalance = accountOverviewPage.getCheckingBalanceAsFloat();
        float initialSavingsBalance = accountOverviewPage.getSavingBalanceAsFloat();
        
        afterLoginPage.switchToMenuFrame();
        transferPage = afterLoginPage.clickTransfer();
        transferPage.transferCheckingToSavings("75.50");
        
        afterLoginPage.switchToMenuFrame();
        accountOverviewPage = afterLoginPage.clickAccountOverview();
        float newCheckingBalance = accountOverviewPage.getCheckingBalanceAsFloat();
        float newSavingsBalance = accountOverviewPage.getSavingBalanceAsFloat();
        
        Assert.assertEquals(newCheckingBalance, initialCheckingBalance - 75.50f, 0.01f, 
            "Checking balance should decrease by decimal transfer amount");
        Assert.assertEquals(newSavingsBalance, initialSavingsBalance + 75.50f, 0.01f, 
            "Savings balance should increase by decimal transfer amount");
    }

    @Test(description = "TC-TRF-006: Verify transfer of entire balance")
    public void testTransferEntireBalance() {
        afterLoginPage.switchToMenuFrame();
        accountOverviewPage = afterLoginPage.clickAccountOverview();
        float initialCheckingBalance = accountOverviewPage.getCheckingBalanceAsFloat();
        float initialSavingsBalance = accountOverviewPage.getSavingBalanceAsFloat();
        
        afterLoginPage.switchToMenuFrame();
        transferPage = afterLoginPage.clickTransfer();
        transferPage.transferCheckingToSavings(String.valueOf((int) initialCheckingBalance));
        
        afterLoginPage.switchToMenuFrame();
        accountOverviewPage = afterLoginPage.clickAccountOverview();
        float newCheckingBalance = accountOverviewPage.getCheckingBalanceAsFloat();
        float newSavingsBalance = accountOverviewPage.getSavingBalanceAsFloat();
        
        Assert.assertEquals(newCheckingBalance, 0, 0.01f, 
            "Checking balance should be zero after transferring entire balance");
        Assert.assertEquals(newSavingsBalance, initialSavingsBalance + initialCheckingBalance, 0.01f, 
            "Savings balance should increase by entire checking balance");
    }

    @Test(description = "TC-TRF-007: Verify multiple consecutive transfers")
    public void testMultipleTransfers() {
        afterLoginPage.switchToMenuFrame();
        accountOverviewPage = afterLoginPage.clickAccountOverview();
        float initialCheckingBalance = accountOverviewPage.getCheckingBalanceAsFloat();
        float initialSavingsBalance = accountOverviewPage.getSavingBalanceAsFloat();
        
        afterLoginPage.switchToMenuFrame();
        transferPage = afterLoginPage.clickTransfer();
        transferPage.transferCheckingToSavings("100");
        
        afterLoginPage.switchToMenuFrame();
        transferPage = afterLoginPage.clickTransfer();
        transferPage.transferSavingsToChecking("50");
        
        afterLoginPage.switchToMenuFrame();
        transferPage = afterLoginPage.clickTransfer();
        transferPage.transferCheckingToSavings("75");
        
        afterLoginPage.switchToMenuFrame();
        accountOverviewPage = afterLoginPage.clickAccountOverview();
        float finalCheckingBalance = accountOverviewPage.getCheckingBalanceAsFloat();
        float finalSavingsBalance = accountOverviewPage.getSavingBalanceAsFloat();
        
        float expectedCheckingBalance = initialCheckingBalance - 100 + 50 - 75;
        float expectedSavingsBalance = initialSavingsBalance + 100 - 50 + 75;
        
        Assert.assertEquals(finalCheckingBalance, expectedCheckingBalance, 0.01f, 
            "Checking balance should reflect all transfers");
        Assert.assertEquals(finalSavingsBalance, expectedSavingsBalance, 0.01f, 
            "Savings balance should reflect all transfers");
    }

    @Test(description = "TC-TRF-008: Verify total balance remains constant after transfer")
    public void testTotalBalanceRemainsConstant() {
        afterLoginPage.switchToMenuFrame();
        accountOverviewPage = afterLoginPage.clickAccountOverview();
        float initialTotalBalance = accountOverviewPage.getCheckingBalanceAsFloat() 
            + accountOverviewPage.getSavingBalanceAsFloat();
        
        afterLoginPage.switchToMenuFrame();
        transferPage = afterLoginPage.clickTransfer();
        transferPage.transferCheckingToSavings("300");
        
        afterLoginPage.switchToMenuFrame();
        accountOverviewPage = afterLoginPage.clickAccountOverview();
        float finalTotalBalance = accountOverviewPage.getCheckingBalanceAsFloat() 
            + accountOverviewPage.getSavingBalanceAsFloat();
        
        Assert.assertEquals(finalTotalBalance, initialTotalBalance, 0.01f, 
            "Total balance should remain constant after transfer");
    }
}
