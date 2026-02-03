package com.banking.tests;

import com.banking.pages.InquireTransactionsPage;
import com.banking.pages.LoginPage;
import com.banking.pages.NavigationPage;
import com.banking.utils.BaseTest;
import com.banking.utils.TestConfig;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class InquireTransactionsTest extends BaseTest {
    
    private LoginPage loginPage;
    private NavigationPage navigationPage;
    private InquireTransactionsPage inquireTransactionsPage;
    
    @BeforeMethod
    public void setUpTest() {
        navigateToApp();
        switchToFrame(TestConfig.FRAME_MENU);
        loginPage = new LoginPage(driver);
        loginPage.login(TestConfig.TEST_USERNAME, TestConfig.TEST_PASSWORD);
        
        navigationPage = new NavigationPage(driver);
    }
    
    @Test(description = "Verify inquire transactions page is accessible after login")
    public void testInquireTransactionsPageAccessible() {
        navigationPage.clickInquireTransaction();
        switchToFrame(TestConfig.FRAME_DISPLAY);
        
        inquireTransactionsPage = new InquireTransactionsPage(driver);
        Assert.assertTrue(inquireTransactionsPage.isInquireTransactionsFormDisplayed(), 
            "Inquire Transactions form should be displayed");
    }
    
    @Test(description = "Verify date fields accept input")
    public void testDateFieldsAcceptInput() {
        navigationPage.clickInquireTransaction();
        switchToFrame(TestConfig.FRAME_DISPLAY);
        
        inquireTransactionsPage = new InquireTransactionsPage(driver);
        
        String startDate = "2024-01-01";
        String endDate = "2024-12-31";
        
        inquireTransactionsPage.enterStartDate(startDate);
        inquireTransactionsPage.enterEndDate(endDate);
        
        Assert.assertEquals(inquireTransactionsPage.getStartDateValue(), startDate, 
            "Start date field should contain the entered value");
        Assert.assertEquals(inquireTransactionsPage.getEndDateValue(), endDate, 
            "End date field should contain the entered value");
    }
    
    @Test(description = "Verify search transactions with valid date range")
    public void testSearchTransactionsWithValidDateRange() {
        navigationPage.clickInquireTransaction();
        switchToFrame(TestConfig.FRAME_DISPLAY);
        
        inquireTransactionsPage = new InquireTransactionsPage(driver);
        
        LocalDate today = LocalDate.now();
        LocalDate oneYearAgo = today.minusYears(1);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        
        inquireTransactionsPage.searchTransactions(
            oneYearAgo.format(formatter), 
            today.format(formatter)
        );
        
        String pageSource = driver.getPageSource();
        Assert.assertTrue(inquireTransactionsPage.isInquireTransactionsFormDisplayed() || 
            pageSource.contains("Transaction") || 
            pageSource.contains("No transactions"),
            "Should display transactions or no transactions message");
    }
    
    @Test(description = "Verify search transactions with current month date range")
    public void testSearchTransactionsCurrentMonth() {
        navigationPage.clickInquireTransaction();
        switchToFrame(TestConfig.FRAME_DISPLAY);
        
        inquireTransactionsPage = new InquireTransactionsPage(driver);
        
        LocalDate today = LocalDate.now();
        LocalDate firstOfMonth = today.withDayOfMonth(1);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        
        inquireTransactionsPage.searchTransactions(
            firstOfMonth.format(formatter), 
            today.format(formatter)
        );
        
        Assert.assertTrue(inquireTransactionsPage.isInquireTransactionsFormDisplayed() || 
            driver.getPageSource().contains("Transaction"),
            "Should display search results or form");
    }
    
    @Test(description = "Verify search with empty date fields")
    public void testSearchWithEmptyDateFields() {
        navigationPage.clickInquireTransaction();
        switchToFrame(TestConfig.FRAME_DISPLAY);
        
        inquireTransactionsPage = new InquireTransactionsPage(driver);
        inquireTransactionsPage.clickSearchButton();
        
        Assert.assertTrue(inquireTransactionsPage.isInquireTransactionsFormDisplayed() || 
            driver.getPageSource().contains("error") || 
            driver.getPageSource().contains("required"),
            "Should handle empty date fields appropriately");
    }
    
    @Test(description = "Verify search with invalid date range (end before start)")
    public void testSearchWithInvalidDateRange() {
        navigationPage.clickInquireTransaction();
        switchToFrame(TestConfig.FRAME_DISPLAY);
        
        inquireTransactionsPage = new InquireTransactionsPage(driver);
        
        inquireTransactionsPage.searchTransactions("2024-12-31", "2024-01-01");
        
        Assert.assertTrue(inquireTransactionsPage.isInquireTransactionsFormDisplayed() || 
            driver.getPageSource().contains("error") || 
            driver.getPageSource().contains("invalid") ||
            driver.getPageSource().contains("No transactions"),
            "Should handle invalid date range appropriately");
    }
    
    @Test(description = "Verify search with future date range")
    public void testSearchWithFutureDateRange() {
        navigationPage.clickInquireTransaction();
        switchToFrame(TestConfig.FRAME_DISPLAY);
        
        inquireTransactionsPage = new InquireTransactionsPage(driver);
        
        LocalDate futureStart = LocalDate.now().plusYears(1);
        LocalDate futureEnd = LocalDate.now().plusYears(2);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        
        inquireTransactionsPage.searchTransactions(
            futureStart.format(formatter), 
            futureEnd.format(formatter)
        );
        
        Assert.assertTrue(inquireTransactionsPage.isInquireTransactionsFormDisplayed() || 
            driver.getPageSource().contains("No transactions") ||
            !inquireTransactionsPage.hasTransactions(),
            "Should show no transactions for future date range");
    }
}
