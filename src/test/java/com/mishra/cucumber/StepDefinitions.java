package com.mishra.cucumber;

import com.mishra.*;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.And;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.sql.ResultSet;
import java.util.Vector;

import static org.junit.jupiter.api.Assertions.*;

public class StepDefinitions {

    private static final String H2_URL = "jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1";
    private Connection testConnection;
    
    private boolean registrationResult;
    private boolean signInResult;
    private String signInName;
    private boolean passwordChangeResult;
    private boolean checkingAccountResult;
    private boolean savingAccountResult;
    private boolean depositResult;
    private boolean withdrawalResult;
    private String accountNumber;
    private float balance;
    private String transactionNumber;
    private Vector transactionResults;

    @Before
    public void setUp() throws Exception {
        DBConnection.setDriverClass("org.h2.Driver");
        DBConnection.setDefaultURL(H2_URL);
        testConnection = DriverManager.getConnection(H2_URL);
        createTables();
    }

    @After
    public void tearDown() throws Exception {
        dropTables();
        if (testConnection != null && !testConnection.isClosed()) {
            testConnection.close();
        }
        DBConnectionFactory.resetFactory();
    }

    private void createTables() throws Exception {
        Statement stmt = testConnection.createStatement();
        
        stmt.execute("CREATE TABLE IF NOT EXISTS Account (" +
                "Username VARCHAR(50) PRIMARY KEY, " +
                "Password VARCHAR(50), " +
                "Name VARCHAR(50))");
        
        stmt.execute("CREATE TABLE IF NOT EXISTS CheckingAccount (" +
                "CheckingAccountNumber VARCHAR(50) PRIMARY KEY, " +
                "CustomerName VARCHAR(50), " +
                "Balance FLOAT, " +
                "CustomerID VARCHAR(50))");
        
        stmt.execute("CREATE TABLE IF NOT EXISTS SavingAccount (" +
                "SavingAccountNumber VARCHAR(50) PRIMARY KEY, " +
                "CustomerName VARCHAR(50), " +
                "Balance FLOAT, " +
                "InterestRate FLOAT, " +
                "CustomerID VARCHAR(50))");
        
        stmt.execute("CREATE TABLE IF NOT EXISTS Transactions (" +
                "TransactionNumber VARCHAR(50) PRIMARY KEY, " +
                "TransactionType VARCHAR(50), " +
                "TransactionAmount FLOAT, " +
                "TransactionTime VARCHAR(50), " +
                "TransactionDate VARCHAR(50), " +
                "FromAccount VARCHAR(50), " +
                "ToAccount VARCHAR(50), " +
                "CustomerID VARCHAR(50))");
        
        stmt.close();
    }

    private void dropTables() throws Exception {
        Statement stmt = testConnection.createStatement();
        stmt.execute("DROP TABLE IF EXISTS Account");
        stmt.execute("DROP TABLE IF EXISTS CheckingAccount");
        stmt.execute("DROP TABLE IF EXISTS SavingAccount");
        stmt.execute("DROP TABLE IF EXISTS Transactions");
        stmt.close();
    }

    @Given("the database is initialized")
    public void theDatabaseIsInitialized() {
        assertNotNull(testConnection);
    }

    @Given("a user exists with username {string} and password {string}")
    public void aUserExistsWithUsernameAndPassword(String username, String password) throws Exception {
        Statement stmt = testConnection.createStatement();
        stmt.execute("INSERT INTO Account (Username, Password, Name) VALUES ('" + 
                username + "', '" + password + "', 'Test User')");
        stmt.close();
    }

    @When("I register with username {string} password {string} and name {string}")
    public void iRegisterWithUsernamePasswordAndName(String username, String password, String name) {
        Account account = new Account(username, password, password, name);
        registrationResult = account.signUp();
    }

    @When("I register with username {string} password {string} confirm {string} and name {string}")
    public void iRegisterWithUsernamePasswordConfirmAndName(String username, String password, String confirm, String name) {
        Account account = new Account(username, password, confirm, name);
        registrationResult = account.signUp();
    }

    @Then("the registration should be successful")
    public void theRegistrationShouldBeSuccessful() {
        assertTrue(registrationResult);
    }

    @Then("the registration should fail")
    public void theRegistrationShouldFail() {
        assertFalse(registrationResult);
    }

    @When("I sign in with username {string} and password {string}")
    public void iSignInWithUsernameAndPassword(String username, String password) {
        Account account = new Account(username, password);
        signInName = account.signIn();
        signInResult = signInName != null;
    }

    @Then("the sign in should be successful")
    public void theSignInShouldBeSuccessful() {
        assertTrue(signInResult);
    }

    @Then("the sign in should fail")
    public void theSignInShouldFail() {
        assertFalse(signInResult);
    }

    @And("I should be able to sign in with username {string} and password {string}")
    public void iShouldBeAbleToSignInWithUsernameAndPassword(String username, String password) {
        Account account = new Account(username, password);
        String name = account.signIn();
        assertNotNull(name);
    }

    @When("I change password for user {string} from {string} to {string}")
    public void iChangePasswordForUserFromTo(String username, String oldPassword, String newPassword) {
        Account account = new Account(username, oldPassword);
        passwordChangeResult = account.changePassword(newPassword);
    }

    @Then("the password change should be successful")
    public void thePasswordChangeShouldBeSuccessful() {
        assertTrue(passwordChangeResult);
    }

    @Given("a checking account {string} exists with balance {float} for customer {string}")
    public void aCheckingAccountExistsWithBalanceForCustomer(String accountNum, float bal, String customerId) throws Exception {
        Statement stmt = testConnection.createStatement();
        stmt.execute("INSERT INTO CheckingAccount (CheckingAccountNumber, CustomerName, Balance, CustomerID) VALUES ('" + 
                accountNum + "', 'Test Customer', " + bal + ", '" + customerId + "')");
        stmt.close();
    }

    @When("I open a checking account {string} for customer {string} with ID {string} and initial deposit {string}")
    public void iOpenACheckingAccountForCustomerWithIDAndInitialDeposit(String accountNum, String customerName, String customerId, String amount) {
        CheckingAccount account = new CheckingAccount(accountNum, customerName, customerId, amount);
        checkingAccountResult = account.openAcct();
    }

    @Then("the checking account should be created successfully")
    public void theCheckingAccountShouldBeCreatedSuccessfully() {
        assertTrue(checkingAccountResult);
    }

    @Then("the checking account creation should fail")
    public void theCheckingAccountCreationShouldFail() {
        assertFalse(checkingAccountResult);
    }

    @And("the checking account {string} should have balance {float}")
    public void theCheckingAccountShouldHaveBalance(String accountNum, float expectedBalance) {
        CheckingAccount account = new CheckingAccount(accountNum);
        float actualBalance = account.getBalance();
        assertEquals(expectedBalance, actualBalance, 0.01);
    }

    @When("I deposit {float} into checking account {string} for customer {string}")
    public void iDepositIntoCheckingAccountForCustomer(float amount, String accountNum, String customerId) {
        CheckingAccount account = new CheckingAccount(accountNum, "Test Customer", customerId, String.valueOf(amount));
        depositResult = account.deposit(customerId);
    }

    @Then("the deposit should be successful")
    public void theDepositShouldBeSuccessful() {
        assertTrue(depositResult);
    }

    @When("I withdraw {float} from checking account {string} for customer {string}")
    public void iWithdrawFromCheckingAccountForCustomer(float amount, String accountNum, String customerId) {
        CheckingAccount account = new CheckingAccount(accountNum, "Test Customer", customerId, String.valueOf(amount));
        withdrawalResult = account.Withdraw(customerId);
    }

    @Then("the withdrawal should be successful")
    public void theWithdrawalShouldBeSuccessful() {
        assertTrue(withdrawalResult);
    }

    @When("I look up the checking account for customer {string}")
    public void iLookUpTheCheckingAccountForCustomer(String customerId) {
        CheckingAccount account = new CheckingAccount();
        accountNumber = account.getAccno(customerId);
    }

    @Then("I should get account number {string}")
    public void iShouldGetAccountNumber(String expectedAccountNum) {
        assertEquals(expectedAccountNum, accountNumber);
    }

    @When("I check the balance of checking account {string}")
    public void iCheckTheBalanceOfCheckingAccount(String accountNum) {
        CheckingAccount account = new CheckingAccount(accountNum);
        balance = account.getBalance();
    }

    @Then("the balance should be {float}")
    public void theBalanceShouldBe(float expectedBalance) {
        assertEquals(expectedBalance, balance, 0.01);
    }

    @Given("a saving account {string} exists with balance {float} for customer {string}")
    public void aSavingAccountExistsWithBalanceForCustomer(String accountNum, float bal, String customerId) throws Exception {
        Statement stmt = testConnection.createStatement();
        stmt.execute("INSERT INTO SavingAccount (SavingAccountNumber, CustomerName, Balance, CustomerID) VALUES ('" + 
                accountNum + "', 'Test Customer', " + bal + ", '" + customerId + "')");
        stmt.close();
    }

    @When("I open a saving account {string} for customer {string} with ID {string} and initial deposit {string}")
    public void iOpenASavingAccountForCustomerWithIDAndInitialDeposit(String accountNum, String customerName, String customerId, String amount) {
        SavingAccount account = new SavingAccount(accountNum, customerName, customerId, amount);
        savingAccountResult = account.openAcct();
    }

    @Then("the saving account should be created successfully")
    public void theSavingAccountShouldBeCreatedSuccessfully() {
        assertTrue(savingAccountResult);
    }

    @Then("the saving account creation should fail")
    public void theSavingAccountCreationShouldFail() {
        assertFalse(savingAccountResult);
    }

    @And("the saving account {string} should have balance {float}")
    public void theSavingAccountShouldHaveBalance(String accountNum, float expectedBalance) {
        SavingAccount account = new SavingAccount(accountNum);
        float actualBalance = account.getBalance();
        assertEquals(expectedBalance, actualBalance, 0.01);
    }

    @When("I deposit {float} into saving account {string} for customer {string}")
    public void iDepositIntoSavingAccountForCustomer(float amount, String accountNum, String customerId) {
        SavingAccount account = new SavingAccount(accountNum, "Test Customer", customerId, String.valueOf(amount));
        depositResult = account.deposit(customerId);
    }

    @Then("the saving deposit should be successful")
    public void theSavingDepositShouldBeSuccessful() {
        assertTrue(depositResult);
    }

    @When("I withdraw {float} from saving account {string} for customer {string}")
    public void iWithdrawFromSavingAccountForCustomer(float amount, String accountNum, String customerId) {
        SavingAccount account = new SavingAccount(accountNum, "Test Customer", customerId, String.valueOf(amount));
        account.getBalance();
        withdrawalResult = account.Withdraw(customerId);
    }

    @Then("the saving withdrawal should be successful")
    public void theSavingWithdrawalShouldBeSuccessful() {
        assertTrue(withdrawalResult);
    }

    @When("I look up the saving account for customer {string}")
    public void iLookUpTheSavingAccountForCustomer(String customerId) {
        SavingAccount account = new SavingAccount();
        accountNumber = account.getAccno(customerId);
    }

    @Then("I should get saving account number {string}")
    public void iShouldGetSavingAccountNumber(String expectedAccountNum) {
        assertEquals(expectedAccountNum, accountNumber);
    }

    @When("I check the balance of saving account {string}")
    public void iCheckTheBalanceOfSavingAccount(String accountNum) {
        SavingAccount account = new SavingAccount(accountNum);
        balance = account.getBalance();
    }

    @Then("the saving balance should be {float}")
    public void theSavingBalanceShouldBe(float expectedBalance) {
        assertEquals(expectedBalance, balance, 0.01);
    }

    @When("I record a deposit transaction of {float} to {string} account for customer {string}")
    public void iRecordADepositTransactionOfToAccountForCustomer(float amount, String accountType, String customerId) {
        Transaction transaction = new Transaction(accountType, "External", customerId, String.valueOf(amount), "Deposit");
        transactionNumber = transaction.recordTransaction();
    }

    @When("I record a transfer of {float} from {string} to {string} for customer {string}")
    public void iRecordATransferOfFromToForCustomer(float amount, String fromAccount, String toAccount, String customerId) {
        Transaction transaction = new Transaction(toAccount, fromAccount, customerId, String.valueOf(amount), "Transfer");
        transactionNumber = transaction.recordTransaction();
    }

    @Then("the transaction should be recorded successfully")
    public void theTransactionShouldBeRecordedSuccessfully() {
        assertNotNull(transactionNumber);
    }

    @And("a transaction number should be generated")
    public void aTransactionNumberShouldBeGenerated() {
        assertNotNull(transactionNumber);
        assertTrue(transactionNumber.length() > 0);
    }

    @Given("a transaction exists with number {string} type {string} amount {float} on date {string}")
    public void aTransactionExistsWithNumberTypeAmountOnDate(String transNum, String transType, float amount, String date) throws Exception {
        Statement stmt = testConnection.createStatement();
        stmt.execute("INSERT INTO Transactions (TransactionNumber, TransactionType, TransactionAmount, TransactionTime, TransactionDate, FromAccount, ToAccount, CustomerID) VALUES ('" + 
                transNum + "', '" + transType + "', " + amount + ", '10:00:00', '" + date + "', 'External', 'Checking', 'user1')");
        stmt.close();
    }

    @When("I search transactions from {string} to {string}")
    public void iSearchTransactionsFromTo(String startDate, String endDate) {
        Transaction transaction = new Transaction(startDate, endDate);
        transactionResults = transaction.searchTransaction("user1");
    }

    @Then("I should find {int} transactions")
    public void iShouldFindTransactions(int expectedCount) {
        assertNotNull(transactionResults);
        assertEquals(expectedCount, transactionResults.size());
    }
}
