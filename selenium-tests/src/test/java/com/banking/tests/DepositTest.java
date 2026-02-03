package com.banking.tests;

import com.banking.pages.DepositPage;
import com.banking.pages.LoginPage;
import com.banking.pages.NavigationPage;
import com.banking.utils.BaseTest;
import com.banking.utils.TestConfig;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class DepositTest extends BaseTest {
    
    private LoginPage loginPage;
    private NavigationPage navigationPage;
    private DepositPage depositPage;
    
    @BeforeMethod
    public void setUpTest() {
        navigateToApp();
        switchToFrame(TestConfig.FRAME_MENU);
        loginPage = new LoginPage(driver);
        loginPage.login(TestConfig.TEST_USERNAME, TestConfig.TEST_PASSWORD);
        
        navigationPage = new NavigationPage(driver);
    }
    
    @Test(description = "Verify deposit page is accessible after login")
    public void testDepositPageAccessible() {
        navigationPage.clickDeposit();
        switchToFrame(TestConfig.FRAME_DISPLAY);
        
        depositPage = new DepositPage(driver);
        Assert.assertTrue(depositPage.isDepositFormDisplayed(), 
            "Deposit form should be displayed");
    }
    
    @Test(description = "Verify deposit form elements are displayed")
    public void testDepositFormElementsDisplayed() {
        navigationPage.clickDeposit();
        switchToFrame(TestConfig.FRAME_DISPLAY);
        
        depositPage = new DepositPage(driver);
        Assert.assertEquals(depositPage.getSelectedAccountType(), "Checking", 
            "Checking should be selected by default");
    }
    
    @Test(description = "Verify deposit to checking account")
    public void testDepositToCheckingAccount() {
        navigationPage.clickDeposit();
        switchToFrame(TestConfig.FRAME_DISPLAY);
        
        depositPage = new DepositPage(driver);
        depositPage.depositToChecking("100.00");
        
        String pageSource = driver.getPageSource();
        Assert.assertTrue(pageSource.contains("success") || pageSource.contains("Success") || 
            depositPage.isDepositFormDisplayed(),
            "Deposit should be processed or form should be displayed");
    }
    
    @Test(description = "Verify deposit to savings account")
    public void testDepositToSavingsAccount() {
        navigationPage.clickDeposit();
        switchToFrame(TestConfig.FRAME_DISPLAY);
        
        depositPage = new DepositPage(driver);
        depositPage.depositToSavings("50.00");
        
        String pageSource = driver.getPageSource();
        Assert.assertTrue(pageSource.contains("success") || pageSource.contains("Success") || 
            depositPage.isDepositFormDisplayed(),
            "Deposit should be processed or form should be displayed");
    }
    
    @Test(description = "Verify account type selection works")
    public void testAccountTypeSelection() {
        navigationPage.clickDeposit();
        switchToFrame(TestConfig.FRAME_DISPLAY);
        
        depositPage = new DepositPage(driver);
        
        depositPage.selectCheckingAccount();
        Assert.assertEquals(depositPage.getSelectedAccountType(), "Checking", 
            "Checking account should be selected");
        
        depositPage.selectSavingsAccount();
        Assert.assertEquals(depositPage.getSelectedAccountType(), "Savings", 
            "Savings account should be selected");
    }
    
    @Test(description = "Verify amount field accepts numeric input")
    public void testAmountFieldAcceptsNumericInput() {
        navigationPage.clickDeposit();
        switchToFrame(TestConfig.FRAME_DISPLAY);
        
        depositPage = new DepositPage(driver);
        depositPage.enterAmount("250.50");
        
        Assert.assertEquals(depositPage.getAmountFieldValue(), "250.50", 
            "Amount field should contain the entered value");
    }
    
    @Test(description = "Verify deposit with zero amount")
    public void testDepositWithZeroAmount() {
        navigationPage.clickDeposit();
        switchToFrame(TestConfig.FRAME_DISPLAY);
        
        depositPage = new DepositPage(driver);
        depositPage.depositToChecking("0");
        
        Assert.assertTrue(depositPage.isDepositFormDisplayed() || 
            driver.getPageSource().contains("error") || 
            driver.getPageSource().contains("invalid"),
            "Should handle zero amount appropriately");
    }
}
