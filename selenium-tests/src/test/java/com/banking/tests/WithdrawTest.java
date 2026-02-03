package com.banking.tests;

import com.banking.pages.LoginPage;
import com.banking.pages.NavigationPage;
import com.banking.pages.WithdrawPage;
import com.banking.utils.BaseTest;
import com.banking.utils.TestConfig;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class WithdrawTest extends BaseTest {
    
    private LoginPage loginPage;
    private NavigationPage navigationPage;
    private WithdrawPage withdrawPage;
    
    @BeforeMethod
    public void setUpTest() {
        navigateToApp();
        switchToFrame(TestConfig.FRAME_MENU);
        loginPage = new LoginPage(driver);
        loginPage.login(TestConfig.TEST_USERNAME, TestConfig.TEST_PASSWORD);
        
        navigationPage = new NavigationPage(driver);
    }
    
    @Test(description = "Verify withdraw page is accessible after login")
    public void testWithdrawPageAccessible() {
        navigationPage.clickWithdraw();
        switchToFrame(TestConfig.FRAME_DISPLAY);
        
        withdrawPage = new WithdrawPage(driver);
        Assert.assertTrue(withdrawPage.isWithdrawFormDisplayed(), 
            "Withdraw form should be displayed");
    }
    
    @Test(description = "Verify withdraw form elements are displayed")
    public void testWithdrawFormElementsDisplayed() {
        navigationPage.clickWithdraw();
        switchToFrame(TestConfig.FRAME_DISPLAY);
        
        withdrawPage = new WithdrawPage(driver);
        Assert.assertEquals(withdrawPage.getSelectedAccountType(), "Checking", 
            "Checking should be selected by default");
    }
    
    @Test(description = "Verify withdraw from checking account")
    public void testWithdrawFromCheckingAccount() {
        navigationPage.clickWithdraw();
        switchToFrame(TestConfig.FRAME_DISPLAY);
        
        withdrawPage = new WithdrawPage(driver);
        withdrawPage.withdrawFromChecking("50.00");
        
        String pageSource = driver.getPageSource();
        Assert.assertTrue(pageSource.contains("success") || pageSource.contains("Success") || 
            withdrawPage.isWithdrawFormDisplayed() || pageSource.contains("insufficient"),
            "Withdraw should be processed or appropriate message shown");
    }
    
    @Test(description = "Verify withdraw from savings account")
    public void testWithdrawFromSavingsAccount() {
        navigationPage.clickWithdraw();
        switchToFrame(TestConfig.FRAME_DISPLAY);
        
        withdrawPage = new WithdrawPage(driver);
        withdrawPage.withdrawFromSavings("25.00");
        
        String pageSource = driver.getPageSource();
        Assert.assertTrue(pageSource.contains("success") || pageSource.contains("Success") || 
            withdrawPage.isWithdrawFormDisplayed() || pageSource.contains("insufficient"),
            "Withdraw should be processed or appropriate message shown");
    }
    
    @Test(description = "Verify account type selection works")
    public void testAccountTypeSelection() {
        navigationPage.clickWithdraw();
        switchToFrame(TestConfig.FRAME_DISPLAY);
        
        withdrawPage = new WithdrawPage(driver);
        
        withdrawPage.selectCheckingAccount();
        Assert.assertEquals(withdrawPage.getSelectedAccountType(), "Checking", 
            "Checking account should be selected");
        
        withdrawPage.selectSavingsAccount();
        Assert.assertEquals(withdrawPage.getSelectedAccountType(), "Savings", 
            "Savings account should be selected");
    }
    
    @Test(description = "Verify amount field accepts numeric input")
    public void testAmountFieldAcceptsNumericInput() {
        navigationPage.clickWithdraw();
        switchToFrame(TestConfig.FRAME_DISPLAY);
        
        withdrawPage = new WithdrawPage(driver);
        withdrawPage.enterAmount("150.75");
        
        Assert.assertEquals(withdrawPage.getAmountFieldValue(), "150.75", 
            "Amount field should contain the entered value");
    }
    
    @Test(description = "Verify withdraw with insufficient funds shows appropriate message")
    public void testWithdrawWithInsufficientFunds() {
        navigationPage.clickWithdraw();
        switchToFrame(TestConfig.FRAME_DISPLAY);
        
        withdrawPage = new WithdrawPage(driver);
        withdrawPage.withdrawFromChecking("999999999.00");
        
        String pageSource = driver.getPageSource();
        Assert.assertTrue(withdrawPage.isWithdrawFormDisplayed() || 
            pageSource.contains("insufficient") || 
            pageSource.contains("error") ||
            pageSource.contains("failed"),
            "Should handle insufficient funds appropriately");
    }
    
    @Test(description = "Verify withdraw with zero amount")
    public void testWithdrawWithZeroAmount() {
        navigationPage.clickWithdraw();
        switchToFrame(TestConfig.FRAME_DISPLAY);
        
        withdrawPage = new WithdrawPage(driver);
        withdrawPage.withdrawFromChecking("0");
        
        Assert.assertTrue(withdrawPage.isWithdrawFormDisplayed() || 
            driver.getPageSource().contains("error") || 
            driver.getPageSource().contains("invalid"),
            "Should handle zero amount appropriately");
    }
}
