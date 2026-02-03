package com.banking.tests;

import com.banking.pages.AccountOverviewPage;
import com.banking.pages.LoginPage;
import com.banking.pages.NavigationPage;
import com.banking.utils.BaseTest;
import com.banking.utils.TestConfig;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class AccountOverviewTest extends BaseTest {
    
    private LoginPage loginPage;
    private NavigationPage navigationPage;
    private AccountOverviewPage accountOverviewPage;
    
    @BeforeMethod
    public void setUpTest() {
        navigateToApp();
        switchToFrame(TestConfig.FRAME_MENU);
        loginPage = new LoginPage(driver);
        loginPage.login(TestConfig.TEST_USERNAME, TestConfig.TEST_PASSWORD);
        
        navigationPage = new NavigationPage(driver);
    }
    
    @Test(description = "Verify account overview page is accessible after login")
    public void testAccountOverviewPageAccessible() {
        navigationPage.clickAccountOverview();
        switchToFrame(TestConfig.FRAME_DISPLAY);
        
        accountOverviewPage = new AccountOverviewPage(driver);
        Assert.assertTrue(accountOverviewPage.isAccountOverviewFormDisplayed(), 
            "Account Overview form should be displayed");
    }
    
    @Test(description = "Verify checking account is displayed")
    public void testCheckingAccountDisplayed() {
        navigationPage.clickAccountOverview();
        switchToFrame(TestConfig.FRAME_DISPLAY);
        
        accountOverviewPage = new AccountOverviewPage(driver);
        Assert.assertTrue(accountOverviewPage.isCheckingAccountDisplayed(), 
            "Checking account should be displayed");
    }
    
    @Test(description = "Verify saving account is displayed")
    public void testSavingAccountDisplayed() {
        navigationPage.clickAccountOverview();
        switchToFrame(TestConfig.FRAME_DISPLAY);
        
        accountOverviewPage = new AccountOverviewPage(driver);
        Assert.assertTrue(accountOverviewPage.isSavingAccountDisplayed(), 
            "Saving account should be displayed");
    }
    
    @Test(description = "Verify checking account number is displayed")
    public void testCheckingAccountNumberDisplayed() {
        navigationPage.clickAccountOverview();
        switchToFrame(TestConfig.FRAME_DISPLAY);
        
        accountOverviewPage = new AccountOverviewPage(driver);
        String accountNumber = accountOverviewPage.getCheckingAccountNumber();
        Assert.assertNotNull(accountNumber, "Checking account number should not be null");
        Assert.assertFalse(accountNumber.isEmpty(), "Checking account number should not be empty");
    }
    
    @Test(description = "Verify saving account number is displayed")
    public void testSavingAccountNumberDisplayed() {
        navigationPage.clickAccountOverview();
        switchToFrame(TestConfig.FRAME_DISPLAY);
        
        accountOverviewPage = new AccountOverviewPage(driver);
        String accountNumber = accountOverviewPage.getSavingAccountNumber();
        Assert.assertNotNull(accountNumber, "Saving account number should not be null");
        Assert.assertFalse(accountNumber.isEmpty(), "Saving account number should not be empty");
    }
    
    @Test(description = "Verify checking account balance is displayed")
    public void testCheckingAccountBalanceDisplayed() {
        navigationPage.clickAccountOverview();
        switchToFrame(TestConfig.FRAME_DISPLAY);
        
        accountOverviewPage = new AccountOverviewPage(driver);
        String balance = accountOverviewPage.getCheckingAccountBalance();
        Assert.assertNotNull(balance, "Checking account balance should not be null");
    }
    
    @Test(description = "Verify saving account balance is displayed")
    public void testSavingAccountBalanceDisplayed() {
        navigationPage.clickAccountOverview();
        switchToFrame(TestConfig.FRAME_DISPLAY);
        
        accountOverviewPage = new AccountOverviewPage(driver);
        String balance = accountOverviewPage.getSavingAccountBalance();
        Assert.assertNotNull(balance, "Saving account balance should not be null");
    }
    
    @Test(description = "Verify refresh button works")
    public void testRefreshButtonWorks() {
        navigationPage.clickAccountOverview();
        switchToFrame(TestConfig.FRAME_DISPLAY);
        
        accountOverviewPage = new AccountOverviewPage(driver);
        accountOverviewPage.clickRefreshButton();
        
        Assert.assertTrue(accountOverviewPage.isAccountOverviewFormDisplayed(), 
            "Account Overview form should still be displayed after refresh");
    }
}
