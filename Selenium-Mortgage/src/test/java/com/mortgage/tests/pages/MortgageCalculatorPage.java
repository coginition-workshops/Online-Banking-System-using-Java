package com.mortgage.tests.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import java.util.List;

public class MortgageCalculatorPage extends BasePage {

    private static final By PRINCIPAL_INPUT = By.id("principal");
    private static final By INTEREST_RATE_INPUT = By.id("interestRate");
    private static final By LOAN_TERM_INPUT = By.id("loanTerm");
    private static final By CALCULATE_BUTTON = By.id("calculateBtn");
    private static final By RESET_BUTTON = By.id("resetBtn");
    private static final By MONTHLY_PAYMENT_RESULT = By.id("monthlyPayment");
    private static final By TOTAL_PAYMENT_RESULT = By.id("totalPayment");
    private static final By TOTAL_INTEREST_RESULT = By.id("totalInterest");
    private static final By AMORTIZATION_TABLE = By.id("amortizationTable");
    private static final By AMORTIZATION_ROWS = By.cssSelector("#amortizationTable tbody tr");
    private static final By ERROR_MESSAGE = By.className("error-message");
    private static final By SUCCESS_MESSAGE = By.className("success-message");
    private static final By LOADING_SPINNER = By.className("loading-spinner");
    private static final By PAGE_TITLE = By.tagName("h1");

    @FindBy(id = "principal")
    private WebElement principalInput;

    @FindBy(id = "interestRate")
    private WebElement interestRateInput;

    @FindBy(id = "loanTerm")
    private WebElement loanTermInput;

    @FindBy(id = "calculateBtn")
    private WebElement calculateButton;

    @FindBy(id = "resetBtn")
    private WebElement resetButton;

    @FindBy(id = "monthlyPayment")
    private WebElement monthlyPaymentResult;

    @FindBy(id = "totalPayment")
    private WebElement totalPaymentResult;

    @FindBy(id = "totalInterest")
    private WebElement totalInterestResult;

    @FindBy(id = "amortizationTable")
    private WebElement amortizationTable;

    public MortgageCalculatorPage(WebDriver driver) {
        super(driver);
    }

    @Override
    public boolean isPageLoaded() {
        try {
            return isDisplayed(PRINCIPAL_INPUT) &&
                   isDisplayed(INTEREST_RATE_INPUT) &&
                   isDisplayed(LOAN_TERM_INPUT) &&
                   isDisplayed(CALCULATE_BUTTON);
        } catch (Exception e) {
            return false;
        }
    }

    public MortgageCalculatorPage enterPrincipal(String principal) {
        clearAndType(PRINCIPAL_INPUT, principal);
        return this;
    }

    public MortgageCalculatorPage enterPrincipal(double principal) {
        return enterPrincipal(String.valueOf(principal));
    }

    public MortgageCalculatorPage enterInterestRate(String rate) {
        clearAndType(INTEREST_RATE_INPUT, rate);
        return this;
    }

    public MortgageCalculatorPage enterInterestRate(double rate) {
        return enterInterestRate(String.valueOf(rate));
    }

    public MortgageCalculatorPage enterLoanTerm(String years) {
        clearAndType(LOAN_TERM_INPUT, years);
        return this;
    }

    public MortgageCalculatorPage enterLoanTerm(int years) {
        return enterLoanTerm(String.valueOf(years));
    }

    public MortgageCalculatorPage clickCalculate() {
        click(CALCULATE_BUTTON);
        waitForCalculationComplete();
        return this;
    }

    public MortgageCalculatorPage clickReset() {
        click(RESET_BUTTON);
        return this;
    }

    public MortgageCalculatorPage calculateMortgage(double principal, double rate, int years) {
        enterPrincipal(principal);
        enterInterestRate(rate);
        enterLoanTerm(years);
        clickCalculate();
        return this;
    }

    public MortgageCalculatorPage calculateMortgage(String principal, String rate, String years) {
        enterPrincipal(principal);
        enterInterestRate(rate);
        enterLoanTerm(years);
        clickCalculate();
        return this;
    }

    public String getMonthlyPayment() {
        return getText(MONTHLY_PAYMENT_RESULT);
    }

    public double getMonthlyPaymentAsDouble() {
        String text = getMonthlyPayment().replaceAll("[^0-9.]", "");
        return Double.parseDouble(text);
    }

    public String getTotalPayment() {
        return getText(TOTAL_PAYMENT_RESULT);
    }

    public double getTotalPaymentAsDouble() {
        String text = getTotalPayment().replaceAll("[^0-9.]", "");
        return Double.parseDouble(text);
    }

    public String getTotalInterest() {
        return getText(TOTAL_INTEREST_RESULT);
    }

    public double getTotalInterestAsDouble() {
        String text = getTotalInterest().replaceAll("[^0-9.]", "");
        return Double.parseDouble(text);
    }

    public String getPrincipalValue() {
        return getValue(PRINCIPAL_INPUT);
    }

    public String getInterestRateValue() {
        return getValue(INTEREST_RATE_INPUT);
    }

    public String getLoanTermValue() {
        return getValue(LOAN_TERM_INPUT);
    }

    public boolean isAmortizationTableDisplayed() {
        return isDisplayed(AMORTIZATION_TABLE);
    }

    public int getAmortizationRowCount() {
        List<WebElement> rows = findElements(AMORTIZATION_ROWS);
        return rows.size();
    }

    public List<WebElement> getAmortizationRows() {
        return findElements(AMORTIZATION_ROWS);
    }

    public String getAmortizationCellValue(int row, int column) {
        By cellLocator = By.cssSelector(
                String.format("#amortizationTable tbody tr:nth-child(%d) td:nth-child(%d)", row, column));
        return getText(cellLocator);
    }

    public boolean isErrorMessageDisplayed() {
        return isDisplayed(ERROR_MESSAGE);
    }

    public String getErrorMessage() {
        if (isErrorMessageDisplayed()) {
            return getText(ERROR_MESSAGE);
        }
        return "";
    }

    public boolean isSuccessMessageDisplayed() {
        return isDisplayed(SUCCESS_MESSAGE);
    }

    public String getSuccessMessage() {
        if (isSuccessMessageDisplayed()) {
            return getText(SUCCESS_MESSAGE);
        }
        return "";
    }

    public boolean isCalculateButtonEnabled() {
        return isEnabled(CALCULATE_BUTTON);
    }

    public boolean isResetButtonEnabled() {
        return isEnabled(RESET_BUTTON);
    }

    public boolean isPrincipalInputEnabled() {
        return isEnabled(PRINCIPAL_INPUT);
    }

    public boolean isInterestRateInputEnabled() {
        return isEnabled(INTEREST_RATE_INPUT);
    }

    public boolean isLoanTermInputEnabled() {
        return isEnabled(LOAN_TERM_INPUT);
    }

    public String getPageTitleText() {
        return getText(PAGE_TITLE);
    }

    public boolean isLoadingSpinnerDisplayed() {
        return isDisplayed(LOADING_SPINNER);
    }

    public void waitForCalculationComplete() {
        try {
            Thread.sleep(500);
            int maxWait = 10;
            int waited = 0;
            while (isLoadingSpinnerDisplayed() && waited < maxWait) {
                Thread.sleep(500);
                waited++;
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public MortgageCalculatorPage clearAllFields() {
        clearAndType(PRINCIPAL_INPUT, "");
        clearAndType(INTEREST_RATE_INPUT, "");
        clearAndType(LOAN_TERM_INPUT, "");
        return this;
    }

    public boolean areResultsDisplayed() {
        return isDisplayed(MONTHLY_PAYMENT_RESULT) &&
               isDisplayed(TOTAL_PAYMENT_RESULT) &&
               isDisplayed(TOTAL_INTEREST_RESULT);
    }

    public MortgageCalculatorPage tabThroughFields() {
        click(PRINCIPAL_INPUT);
        pressTab();
        pressTab();
        pressTab();
        return this;
    }

    public MortgageCalculatorPage submitWithEnter() {
        click(PRINCIPAL_INPUT);
        pressEnter();
        return this;
    }
}
