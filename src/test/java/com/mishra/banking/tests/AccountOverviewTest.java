package com.mishra.banking.tests;

import com.mishra.banking.pages.*;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class AccountOverviewTest extends BaseTest {

    private LoginPage loginPage;
    private AfterLoginPage afterLoginPage;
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

    @Test(description = "TC-OVERVIEW-001: Verify Account Overview displays both account balances")
    public void testAccountOverviewDisplaysBothAccounts() {
        afterLoginPage.switchToMenuFrame();
        accountOverviewPage = afterLoginPage.clickAccountOverview();
        
        Assert.assertTrue(
            accountOverviewPage.isCheckingAccountDisplayed(),
            "Checking account should be displayed"
        );
        Assert.assertTrue(
            accountOverviewPage.isSavingAccountDisplayed(),
            "Saving account should be displayed"
        );
    }

    @Test(description = "TC-OVERVIEW-002: Verify Account Overview table structure is correct")
    public void testAccountOverviewTableStructure() {
        afterLoginPage.switchToMenuFrame();
        accountOverviewPage = afterLoginPage.clickAccountOverview();
        
        Assert.assertTrue(
            accountOverviewPage.isAccountOverviewTableDisplayed(),
            "Account Overview table with headers should be displayed"
        );
    }

    @Test(description = "TC-OVERVIEW-003: Verify Checking Account balance is displayed correctly")
    public void testCheckingAccountBalanceDisplayed() {
        afterLoginPage.switchToMenuFrame();
        accountOverviewPage = afterLoginPage.clickAccountOverview();
        
        String checkingBalance = accountOverviewPage.getCheckingAccountBalance();
        Assert.assertNotNull(checkingBalance, "Checking account balance should be displayed");
        Assert.assertFalse(checkingBalance.isEmpty(), "Checking account balance should not be empty");
    }

    @Test(description = "TC-OVERVIEW-004: Verify Saving Account balance is displayed correctly")
    public void testSavingAccountBalanceDisplayed() {
        afterLoginPage.switchToMenuFrame();
        accountOverviewPage = afterLoginPage.clickAccountOverview();
        
        String savingBalance = accountOverviewPage.getSavingAccountBalance();
        Assert.assertNotNull(savingBalance, "Saving account balance should be displayed");
        Assert.assertFalse(savingBalance.isEmpty(), "Saving account balance should not be empty");
    }

    @Test(description = "TC-OVERVIEW-005: Verify account numbers are displayed (last 4 digits)")
    public void testAccountNumbersDisplayed() {
        afterLoginPage.switchToMenuFrame();
        accountOverviewPage = afterLoginPage.clickAccountOverview();
        
        String checkingAccountNumber = accountOverviewPage.getCheckingAccountNumber();
        String savingAccountNumber = accountOverviewPage.getSavingAccountNumber();
        
        Assert.assertNotNull(checkingAccountNumber, "Checking account number should be displayed");
        Assert.assertNotNull(savingAccountNumber, "Saving account number should be displayed");
        Assert.assertEquals(checkingAccountNumber.length(), 4, "Only last 4 digits of checking account should be shown");
        Assert.assertEquals(savingAccountNumber.length(), 4, "Only last 4 digits of saving account should be shown");
    }

    @Test(description = "TC-OVERVIEW-006: Verify Refresh button is displayed and functional")
    public void testRefreshButtonFunctionality() {
        afterLoginPage.switchToMenuFrame();
        accountOverviewPage = afterLoginPage.clickAccountOverview();
        
        Assert.assertTrue(
            accountOverviewPage.isRefreshButtonDisplayed(),
            "Refresh button should be displayed"
        );
        
        String initialCheckingBalance = accountOverviewPage.getCheckingAccountBalance();
        accountOverviewPage.clickRefresh();
        String refreshedCheckingBalance = accountOverviewPage.getCheckingAccountBalance();
        
        Assert.assertNotNull(refreshedCheckingBalance, "Balance should be displayed after refresh");
    }

    @Test(description = "TC-OVERVIEW-007: Verify initial balances match opening deposits")
    public void testInitialBalancesMatchOpeningDeposits() {
        afterLoginPage.switchToMenuFrame();
        accountOverviewPage = afterLoginPage.clickAccountOverview();
        
        float checkingBalance = accountOverviewPage.getCheckingBalanceAsFloat();
        float savingBalance = accountOverviewPage.getSavingBalanceAsFloat();
        
        Assert.assertEquals(checkingBalance, 1000.0f, 0.01f, "Checking balance should match opening deposit");
        Assert.assertEquals(savingBalance, 500.0f, 0.01f, "Saving balance should match opening deposit");
    }
}
