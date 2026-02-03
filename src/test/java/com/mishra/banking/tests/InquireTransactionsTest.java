package com.mishra.banking.tests;

import com.mishra.banking.pages.*;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class InquireTransactionsTest extends BaseTest {

    private LoginPage loginPage;
    private AfterLoginPage afterLoginPage;
    private InquireTransactionsPage inquireTransactionsPage;
    private String testUsername;
    private String testPassword = "Test@123";
    private DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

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
        
        afterLoginPage.switchToMenuFrame();
        DepositPage depositPage = afterLoginPage.clickDeposit();
        depositPage.depositToChecking("200");
        
        afterLoginPage.switchToMenuFrame();
        WithdrawPage withdrawPage = afterLoginPage.clickWithdraw();
        withdrawPage.withdrawFromChecking("100");
        
        afterLoginPage.switchToMenuFrame();
        TransferPage transferPage = afterLoginPage.clickTransfer();
        transferPage.transferCheckingToSavings("150");
    }

    @Test(description = "TC-INQ-001: Verify transaction search with valid date range returns results")
    public void testSearchTransactionsWithValidDateRange() {
        afterLoginPage.switchToMenuFrame();
        inquireTransactionsPage = afterLoginPage.clickInquireTransaction();
        
        String startDate = LocalDate.now().minusDays(1).format(dateFormatter);
        String endDate = LocalDate.now().plusDays(1).format(dateFormatter);
        
        inquireTransactionsPage.searchTransactions(startDate, endDate);
        
        Assert.assertTrue(inquireTransactionsPage.hasTransactionResults(), 
            "Transaction results should be displayed for valid date range");
    }

    @Test(description = "TC-INQ-002: Verify no transactions found for date range with no transactions")
    public void testSearchTransactionsWithNoResults() {
        afterLoginPage.switchToMenuFrame();
        inquireTransactionsPage = afterLoginPage.clickInquireTransaction();
        
        String startDate = "2020-01-01";
        String endDate = "2020-01-31";
        
        inquireTransactionsPage.searchTransactions(startDate, endDate);
        
        Assert.assertFalse(inquireTransactionsPage.hasTransactionResults(), 
            "No transactions should be found for old date range");
    }

    @Test(description = "TC-INQ-003: Verify inquire transactions form elements are displayed")
    public void testInquireTransactionsFormElementsDisplayed() {
        afterLoginPage.switchToMenuFrame();
        inquireTransactionsPage = afterLoginPage.clickInquireTransaction();
        
        Assert.assertTrue(inquireTransactionsPage.isInquireFormDisplayed(), 
            "All inquire transactions form elements should be displayed");
    }

    @Test(description = "TC-INQ-004: Verify search with today's date range")
    public void testSearchTransactionsForToday() {
        afterLoginPage.switchToMenuFrame();
        inquireTransactionsPage = afterLoginPage.clickInquireTransaction();
        
        String today = LocalDate.now().format(dateFormatter);
        
        inquireTransactionsPage.searchTransactions(today, today);
        
        Assert.assertTrue(inquireTransactionsPage.hasTransactionResults(), 
            "Transactions from today should be displayed");
    }

    @Test(description = "TC-INQ-005: Verify transaction details are displayed correctly")
    public void testTransactionDetailsDisplayed() {
        afterLoginPage.switchToMenuFrame();
        inquireTransactionsPage = afterLoginPage.clickInquireTransaction();
        
        String startDate = LocalDate.now().minusDays(1).format(dateFormatter);
        String endDate = LocalDate.now().plusDays(1).format(dateFormatter);
        
        inquireTransactionsPage.searchTransactions(startDate, endDate);
        
        if (inquireTransactionsPage.hasTransactionResults()) {
            Assert.assertFalse(inquireTransactionsPage.getTransactionNumbers().isEmpty(), 
                "Transaction numbers should be displayed");
            Assert.assertFalse(inquireTransactionsPage.getTransactionAmounts().isEmpty(), 
                "Transaction amounts should be displayed");
        }
    }

    @Test(description = "TC-INQ-006: Verify search with wide date range")
    public void testSearchTransactionsWithWideDateRange() {
        afterLoginPage.switchToMenuFrame();
        inquireTransactionsPage = afterLoginPage.clickInquireTransaction();
        
        String startDate = LocalDate.now().minusMonths(6).format(dateFormatter);
        String endDate = LocalDate.now().plusMonths(1).format(dateFormatter);
        
        inquireTransactionsPage.searchTransactions(startDate, endDate);
        
        Assert.assertTrue(inquireTransactionsPage.hasTransactionResults(), 
            "Transactions should be found in wide date range");
    }

    @Test(description = "TC-INQ-007: Verify multiple searches can be performed")
    public void testMultipleSearches() {
        afterLoginPage.switchToMenuFrame();
        inquireTransactionsPage = afterLoginPage.clickInquireTransaction();
        
        String today = LocalDate.now().format(dateFormatter);
        inquireTransactionsPage.searchTransactions(today, today);
        boolean firstSearchHasResults = inquireTransactionsPage.hasTransactionResults();
        
        inquireTransactionsPage.clearDateFields();
        String oldDate = "2020-01-01";
        inquireTransactionsPage.searchTransactions(oldDate, oldDate);
        boolean secondSearchHasResults = inquireTransactionsPage.hasTransactionResults();
        
        Assert.assertTrue(firstSearchHasResults, "First search should have results");
        Assert.assertFalse(secondSearchHasResults, "Second search should have no results");
    }

    @Test(description = "TC-INQ-008: Verify transaction count matches expected operations")
    public void testTransactionCountMatchesOperations() {
        afterLoginPage.switchToMenuFrame();
        inquireTransactionsPage = afterLoginPage.clickInquireTransaction();
        
        String startDate = LocalDate.now().minusDays(1).format(dateFormatter);
        String endDate = LocalDate.now().plusDays(1).format(dateFormatter);
        
        inquireTransactionsPage.searchTransactions(startDate, endDate);
        
        int transactionCount = inquireTransactionsPage.getTransactionCount();
        Assert.assertTrue(transactionCount >= 3, 
            "At least 3 transactions should be recorded (deposit, withdraw, transfer)");
    }
}
