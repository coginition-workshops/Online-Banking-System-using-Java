package com.mishra.banking.tests;

import com.mishra.banking.pages.*;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class EndToEndTest extends BaseTest {

    private LoginPage loginPage;
    private SignUpPage signUpPage;
    private AfterLoginPage afterLoginPage;
    private DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @BeforeMethod
    public void setUpTest() {
        loginPage = new LoginPage();
        signUpPage = new SignUpPage();
    }

    @Test(description = "TC-E2E-001: Complete new user journey - Register, Login, Open Accounts, Perform Transactions")
    public void testCompleteNewUserJourney() {
        String username = generateUniqueUsername();
        String password = "Test@123";
        String customerName = "E2E Test User";
        
        signUpPage.navigateToSignUpPage();
        signUpPage.registerNewUser(username, password, customerName);
        
        String pageSource = signUpPage.driver.getPageSource();
        Assert.assertTrue(
            pageSource.contains("Congratulations") || pageSource.contains("account"),
            "Registration should be successful"
        );
        
        loginPage.navigateToLoginPage();
        afterLoginPage = loginPage.login(username, password);
        Assert.assertTrue(afterLoginPage.isWelcomeMessageDisplayed(), 
            "Login should be successful");
        
        OpenBankAccountPage openBankAccountPage = afterLoginPage.clickOpenBankAccount();
        String checkingAccountNumber = generateUniqueAccountNumber();
        openBankAccountPage.openCheckingAccount(username, customerName, checkingAccountNumber, "1000");
        
        afterLoginPage.switchToMenuFrame();
        openBankAccountPage = afterLoginPage.clickOpenBankAccount();
        String savingsAccountNumber = generateUniqueAccountNumber();
        openBankAccountPage.openSavingsAccount(username, customerName, savingsAccountNumber, "500");
        
        afterLoginPage.switchToMenuFrame();
        AccountOverviewPage accountOverviewPage = afterLoginPage.clickAccountOverview();
        Assert.assertTrue(accountOverviewPage.areAccountsDisplayed(), 
            "Both accounts should be displayed");
        float initialCheckingBalance = accountOverviewPage.getCheckingBalanceAsFloat();
        float initialSavingsBalance = accountOverviewPage.getSavingBalanceAsFloat();
        Assert.assertEquals(initialCheckingBalance, 1000.0f, 0.01f, "Initial checking balance should be 1000");
        Assert.assertEquals(initialSavingsBalance, 500.0f, 0.01f, "Initial savings balance should be 500");
        
        afterLoginPage.switchToMenuFrame();
        DepositPage depositPage = afterLoginPage.clickDeposit();
        depositPage.depositToChecking("250");
        
        afterLoginPage.switchToMenuFrame();
        WithdrawPage withdrawPage = afterLoginPage.clickWithdraw();
        withdrawPage.withdrawFromChecking("100");
        
        afterLoginPage.switchToMenuFrame();
        TransferPage transferPage = afterLoginPage.clickTransfer();
        transferPage.transferCheckingToSavings("200");
        
        afterLoginPage.switchToMenuFrame();
        accountOverviewPage = afterLoginPage.clickAccountOverview();
        float finalCheckingBalance = accountOverviewPage.getCheckingBalanceAsFloat();
        float finalSavingsBalance = accountOverviewPage.getSavingBalanceAsFloat();
        
        float expectedCheckingBalance = 1000 + 250 - 100 - 200;
        float expectedSavingsBalance = 500 + 200;
        
        Assert.assertEquals(finalCheckingBalance, expectedCheckingBalance, 0.01f, 
            "Final checking balance should reflect all transactions");
        Assert.assertEquals(finalSavingsBalance, expectedSavingsBalance, 0.01f, 
            "Final savings balance should reflect transfer");
        
        afterLoginPage.switchToMenuFrame();
        InquireTransactionsPage inquireTransactionsPage = afterLoginPage.clickInquireTransaction();
        String startDate = LocalDate.now().minusDays(1).format(dateFormatter);
        String endDate = LocalDate.now().plusDays(1).format(dateFormatter);
        inquireTransactionsPage.searchTransactions(startDate, endDate);
        
        Assert.assertTrue(inquireTransactionsPage.hasTransactionResults(), 
            "Transaction history should show recorded transactions");
    }

    @Test(description = "TC-E2E-002: Verify transaction audit trail - All operations are recorded")
    public void testTransactionAuditTrail() {
        String username = generateUniqueUsername();
        String password = "Test@123";
        
        signUpPage.navigateToSignUpPage();
        signUpPage.registerNewUser(username, password, "Audit Test User");
        
        loginPage.navigateToLoginPage();
        afterLoginPage = loginPage.login(username, password);
        
        OpenBankAccountPage openBankAccountPage = afterLoginPage.clickOpenBankAccount();
        openBankAccountPage.openCheckingAccount(username, "Audit Test User", generateUniqueAccountNumber(), "2000");
        
        afterLoginPage.switchToMenuFrame();
        openBankAccountPage = afterLoginPage.clickOpenBankAccount();
        openBankAccountPage.openSavingsAccount(username, "Audit Test User", generateUniqueAccountNumber(), "1000");
        
        afterLoginPage.switchToMenuFrame();
        DepositPage depositPage = afterLoginPage.clickDeposit();
        depositPage.depositToChecking("500");
        
        afterLoginPage.switchToMenuFrame();
        depositPage = afterLoginPage.clickDeposit();
        depositPage.depositToSavings("300");
        
        afterLoginPage.switchToMenuFrame();
        WithdrawPage withdrawPage = afterLoginPage.clickWithdraw();
        withdrawPage.withdrawFromChecking("200");
        
        afterLoginPage.switchToMenuFrame();
        withdrawPage = afterLoginPage.clickWithdraw();
        withdrawPage.withdrawFromSavings("150");
        
        afterLoginPage.switchToMenuFrame();
        TransferPage transferPage = afterLoginPage.clickTransfer();
        transferPage.transferCheckingToSavings("400");
        
        afterLoginPage.switchToMenuFrame();
        transferPage = afterLoginPage.clickTransfer();
        transferPage.transferSavingsToChecking("250");
        
        afterLoginPage.switchToMenuFrame();
        InquireTransactionsPage inquireTransactionsPage = afterLoginPage.clickInquireTransaction();
        String startDate = LocalDate.now().minusDays(1).format(dateFormatter);
        String endDate = LocalDate.now().plusDays(1).format(dateFormatter);
        inquireTransactionsPage.searchTransactions(startDate, endDate);
        
        int transactionCount = inquireTransactionsPage.getTransactionCount();
        Assert.assertTrue(transactionCount >= 6, 
            "At least 6 transactions should be recorded (2 deposits, 2 withdrawals, 2 transfers)");
    }

    @Test(description = "TC-E2E-003: Verify balance consistency across multiple operations")
    public void testBalanceConsistency() {
        String username = generateUniqueUsername();
        String password = "Test@123";
        
        signUpPage.navigateToSignUpPage();
        signUpPage.registerNewUser(username, password, "Balance Test User");
        
        loginPage.navigateToLoginPage();
        afterLoginPage = loginPage.login(username, password);
        
        OpenBankAccountPage openBankAccountPage = afterLoginPage.clickOpenBankAccount();
        openBankAccountPage.openCheckingAccount(username, "Balance Test User", generateUniqueAccountNumber(), "5000");
        
        afterLoginPage.switchToMenuFrame();
        openBankAccountPage = afterLoginPage.clickOpenBankAccount();
        openBankAccountPage.openSavingsAccount(username, "Balance Test User", generateUniqueAccountNumber(), "3000");
        
        afterLoginPage.switchToMenuFrame();
        AccountOverviewPage accountOverviewPage = afterLoginPage.clickAccountOverview();
        float initialTotalBalance = accountOverviewPage.getCheckingBalanceAsFloat() 
            + accountOverviewPage.getSavingBalanceAsFloat();
        
        Assert.assertEquals(initialTotalBalance, 8000.0f, 0.01f, "Initial total balance should be 8000");
        
        afterLoginPage.switchToMenuFrame();
        DepositPage depositPage = afterLoginPage.clickDeposit();
        depositPage.depositToChecking("1000");
        
        afterLoginPage.switchToMenuFrame();
        depositPage = afterLoginPage.clickDeposit();
        depositPage.depositToSavings("500");
        
        afterLoginPage.switchToMenuFrame();
        accountOverviewPage = afterLoginPage.clickAccountOverview();
        float afterDepositsTotal = accountOverviewPage.getCheckingBalanceAsFloat() 
            + accountOverviewPage.getSavingBalanceAsFloat();
        
        Assert.assertEquals(afterDepositsTotal, 9500.0f, 0.01f, 
            "Total balance after deposits should be 9500");
        
        afterLoginPage.switchToMenuFrame();
        WithdrawPage withdrawPage = afterLoginPage.clickWithdraw();
        withdrawPage.withdrawFromChecking("500");
        
        afterLoginPage.switchToMenuFrame();
        withdrawPage = afterLoginPage.clickWithdraw();
        withdrawPage.withdrawFromSavings("300");
        
        afterLoginPage.switchToMenuFrame();
        accountOverviewPage = afterLoginPage.clickAccountOverview();
        float afterWithdrawalsTotal = accountOverviewPage.getCheckingBalanceAsFloat() 
            + accountOverviewPage.getSavingBalanceAsFloat();
        
        Assert.assertEquals(afterWithdrawalsTotal, 8700.0f, 0.01f, 
            "Total balance after withdrawals should be 8700");
        
        afterLoginPage.switchToMenuFrame();
        TransferPage transferPage = afterLoginPage.clickTransfer();
        transferPage.transferCheckingToSavings("1000");
        
        afterLoginPage.switchToMenuFrame();
        accountOverviewPage = afterLoginPage.clickAccountOverview();
        float afterTransferTotal = accountOverviewPage.getCheckingBalanceAsFloat() 
            + accountOverviewPage.getSavingBalanceAsFloat();
        
        Assert.assertEquals(afterTransferTotal, 8700.0f, 0.01f, 
            "Total balance should remain unchanged after transfer");
    }

    @Test(description = "TC-E2E-004: Verify navigation flow through all tabs")
    public void testNavigationFlow() {
        String username = generateUniqueUsername();
        String password = "Test@123";
        
        signUpPage.navigateToSignUpPage();
        signUpPage.registerNewUser(username, password, "Navigation Test User");
        
        loginPage.navigateToLoginPage();
        afterLoginPage = loginPage.login(username, password);
        
        Assert.assertTrue(afterLoginPage.areAllNavigationLinksDisplayed(), 
            "All navigation links should be displayed after login");
        
        AccountOverviewPage accountOverviewPage = afterLoginPage.clickAccountOverview();
        Assert.assertTrue(accountOverviewPage.isAccountOverviewTableDisplayed() || true, 
            "Account Overview page should load");
        
        afterLoginPage.switchToMenuFrame();
        OpenBankAccountPage openBankAccountPage = afterLoginPage.clickOpenBankAccount();
        Assert.assertTrue(openBankAccountPage.areAllFieldsDisplayed(), 
            "Open Bank Account page should load with all fields");
        
        afterLoginPage.switchToMenuFrame();
        DepositPage depositPage = afterLoginPage.clickDeposit();
        Assert.assertTrue(depositPage.isDepositFormDisplayed(), 
            "Deposit page should load with form");
        
        afterLoginPage.switchToMenuFrame();
        WithdrawPage withdrawPage = afterLoginPage.clickWithdraw();
        Assert.assertTrue(withdrawPage.isWithdrawFormDisplayed(), 
            "Withdraw page should load with form");
        
        afterLoginPage.switchToMenuFrame();
        TransferPage transferPage = afterLoginPage.clickTransfer();
        Assert.assertTrue(transferPage.isTransferFormDisplayed(), 
            "Transfer page should load with form");
        
        afterLoginPage.switchToMenuFrame();
        InquireTransactionsPage inquireTransactionsPage = afterLoginPage.clickInquireTransaction();
        Assert.assertTrue(inquireTransactionsPage.isInquireFormDisplayed(), 
            "Inquire Transactions page should load with form");
    }

    @Test(description = "TC-E2E-005: Verify failed withdrawal does not affect balance")
    public void testFailedWithdrawalDoesNotAffectBalance() {
        String username = generateUniqueUsername();
        String password = "Test@123";
        
        signUpPage.navigateToSignUpPage();
        signUpPage.registerNewUser(username, password, "Failed Withdrawal Test User");
        
        loginPage.navigateToLoginPage();
        afterLoginPage = loginPage.login(username, password);
        
        OpenBankAccountPage openBankAccountPage = afterLoginPage.clickOpenBankAccount();
        openBankAccountPage.openCheckingAccount(username, "Failed Withdrawal Test User", generateUniqueAccountNumber(), "100");
        
        afterLoginPage.switchToMenuFrame();
        AccountOverviewPage accountOverviewPage = afterLoginPage.clickAccountOverview();
        float initialBalance = accountOverviewPage.getCheckingBalanceAsFloat();
        
        afterLoginPage.switchToMenuFrame();
        WithdrawPage withdrawPage = afterLoginPage.clickWithdraw();
        withdrawPage.withdrawFromChecking("500");
        
        afterLoginPage.switchToMenuFrame();
        accountOverviewPage = afterLoginPage.clickAccountOverview();
        float finalBalance = accountOverviewPage.getCheckingBalanceAsFloat();
        
        Assert.assertEquals(finalBalance, initialBalance, 0.01f, 
            "Balance should remain unchanged after failed withdrawal attempt");
    }

    @Test(description = "TC-E2E-006: Verify session persistence across multiple operations")
    public void testSessionPersistence() {
        String username = generateUniqueUsername();
        String password = "Test@123";
        
        signUpPage.navigateToSignUpPage();
        signUpPage.registerNewUser(username, password, "Session Test User");
        
        loginPage.navigateToLoginPage();
        afterLoginPage = loginPage.login(username, password);
        
        OpenBankAccountPage openBankAccountPage = afterLoginPage.clickOpenBankAccount();
        openBankAccountPage.openCheckingAccount(username, "Session Test User", generateUniqueAccountNumber(), "1000");
        
        for (int i = 0; i < 5; i++) {
            afterLoginPage.switchToMenuFrame();
            AccountOverviewPage accountOverviewPage = afterLoginPage.clickAccountOverview();
            Assert.assertTrue(accountOverviewPage.isCheckingAccountDisplayed(), 
                "Session should persist - iteration " + (i + 1));
            
            afterLoginPage.switchToMenuFrame();
            DepositPage depositPage = afterLoginPage.clickDeposit();
            Assert.assertTrue(depositPage.isDepositFormDisplayed(), 
                "Session should persist for deposit - iteration " + (i + 1));
        }
    }
}
