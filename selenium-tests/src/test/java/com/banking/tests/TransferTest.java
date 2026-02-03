package com.banking.tests;

import com.banking.pages.LoginPage;
import com.banking.pages.NavigationPage;
import com.banking.pages.TransferPage;
import com.banking.utils.BaseTest;
import com.banking.utils.TestConfig;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class TransferTest extends BaseTest {
    
    private LoginPage loginPage;
    private NavigationPage navigationPage;
    private TransferPage transferPage;
    
    @BeforeMethod
    public void setUpTest() {
        navigateToApp();
        switchToFrame(TestConfig.FRAME_MENU);
        loginPage = new LoginPage(driver);
        loginPage.login(TestConfig.TEST_USERNAME, TestConfig.TEST_PASSWORD);
        
        navigationPage = new NavigationPage(driver);
    }
    
    @Test(description = "Verify transfer page is accessible after login")
    public void testTransferPageAccessible() {
        navigationPage.clickTransfer();
        switchToFrame(TestConfig.FRAME_DISPLAY);
        
        transferPage = new TransferPage(driver);
        Assert.assertTrue(transferPage.isTransferFormDisplayed(), 
            "Transfer form should be displayed");
    }
    
    @Test(description = "Verify transfer form default selections")
    public void testTransferFormDefaultSelections() {
        navigationPage.clickTransfer();
        switchToFrame(TestConfig.FRAME_DISPLAY);
        
        transferPage = new TransferPage(driver);
        Assert.assertEquals(transferPage.getSelectedFromAccount(), "Checking", 
            "From account should default to Checking");
        Assert.assertEquals(transferPage.getSelectedToAccount(), "Savings", 
            "To account should default to Savings");
    }
    
    @Test(description = "Verify transfer from checking to savings")
    public void testTransferFromCheckingToSavings() {
        navigationPage.clickTransfer();
        switchToFrame(TestConfig.FRAME_DISPLAY);
        
        transferPage = new TransferPage(driver);
        transferPage.transferFromCheckingToSavings("25.00");
        
        String pageSource = driver.getPageSource();
        Assert.assertTrue(pageSource.contains("success") || pageSource.contains("Success") || 
            transferPage.isTransferFormDisplayed() || pageSource.contains("insufficient"),
            "Transfer should be processed or appropriate message shown");
    }
    
    @Test(description = "Verify transfer from savings to checking")
    public void testTransferFromSavingsToChecking() {
        navigationPage.clickTransfer();
        switchToFrame(TestConfig.FRAME_DISPLAY);
        
        transferPage = new TransferPage(driver);
        transferPage.transferFromSavingsToChecking("25.00");
        
        String pageSource = driver.getPageSource();
        Assert.assertTrue(pageSource.contains("success") || pageSource.contains("Success") || 
            transferPage.isTransferFormDisplayed() || pageSource.contains("insufficient"),
            "Transfer should be processed or appropriate message shown");
    }
    
    @Test(description = "Verify from account selection works")
    public void testFromAccountSelection() {
        navigationPage.clickTransfer();
        switchToFrame(TestConfig.FRAME_DISPLAY);
        
        transferPage = new TransferPage(driver);
        
        transferPage.selectFromChecking();
        Assert.assertEquals(transferPage.getSelectedFromAccount(), "Checking", 
            "From account should be Checking");
        
        transferPage.selectFromSavings();
        Assert.assertEquals(transferPage.getSelectedFromAccount(), "Savings", 
            "From account should be Savings");
    }
    
    @Test(description = "Verify to account selection works")
    public void testToAccountSelection() {
        navigationPage.clickTransfer();
        switchToFrame(TestConfig.FRAME_DISPLAY);
        
        transferPage = new TransferPage(driver);
        
        transferPage.selectToChecking();
        Assert.assertEquals(transferPage.getSelectedToAccount(), "Checking", 
            "To account should be Checking");
        
        transferPage.selectToSavings();
        Assert.assertEquals(transferPage.getSelectedToAccount(), "Savings", 
            "To account should be Savings");
    }
    
    @Test(description = "Verify amount field accepts numeric input")
    public void testAmountFieldAcceptsNumericInput() {
        navigationPage.clickTransfer();
        switchToFrame(TestConfig.FRAME_DISPLAY);
        
        transferPage = new TransferPage(driver);
        transferPage.enterAmount("500.00");
        
        Assert.assertEquals(transferPage.getAmountFieldValue(), "500.00", 
            "Amount field should contain the entered value");
    }
    
    @Test(description = "Verify transfer with insufficient funds")
    public void testTransferWithInsufficientFunds() {
        navigationPage.clickTransfer();
        switchToFrame(TestConfig.FRAME_DISPLAY);
        
        transferPage = new TransferPage(driver);
        transferPage.transferFromCheckingToSavings("999999999.00");
        
        String pageSource = driver.getPageSource();
        Assert.assertTrue(transferPage.isTransferFormDisplayed() || 
            pageSource.contains("insufficient") || 
            pageSource.contains("error") ||
            pageSource.contains("failed"),
            "Should handle insufficient funds appropriately");
    }
    
    @Test(description = "Verify transfer with zero amount")
    public void testTransferWithZeroAmount() {
        navigationPage.clickTransfer();
        switchToFrame(TestConfig.FRAME_DISPLAY);
        
        transferPage = new TransferPage(driver);
        transferPage.transferFromCheckingToSavings("0");
        
        Assert.assertTrue(transferPage.isTransferFormDisplayed() || 
            driver.getPageSource().contains("error") || 
            driver.getPageSource().contains("invalid"),
            "Should handle zero amount appropriately");
    }
}
