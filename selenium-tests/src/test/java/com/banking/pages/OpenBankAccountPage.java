package com.banking.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class OpenBankAccountPage {
    
    private WebDriver driver;
    private WebDriverWait wait;
    
    @FindBy(name = "OpenBankAccountForm")
    private WebElement openBankAccountForm;
    
    @FindBy(name = "AccountNumber")
    private WebElement accountNumberField;
    
    @FindBy(name = "OpeningDeposit")
    private WebElement openingDepositField;
    
    @FindBy(name = "CheckingOrSavings")
    private WebElement accountTypeDropdown;
    
    @FindBy(name = "submitBNTN")
    private WebElement openAccountButton;
    
    public OpenBankAccountPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        PageFactory.initElements(driver, this);
    }
    
    public boolean isOpenBankAccountFormDisplayed() {
        try {
            wait.until(ExpectedConditions.visibilityOf(openBankAccountForm));
            return openBankAccountForm.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }
    
    public void enterAccountNumber(String accountNumber) {
        wait.until(ExpectedConditions.visibilityOf(accountNumberField));
        accountNumberField.clear();
        accountNumberField.sendKeys(accountNumber);
    }
    
    public void enterOpeningDeposit(String amount) {
        wait.until(ExpectedConditions.visibilityOf(openingDepositField));
        openingDepositField.clear();
        openingDepositField.sendKeys(amount);
    }
    
    public void enterOpeningDeposit(double amount) {
        enterOpeningDeposit(String.valueOf(amount));
    }
    
    public void selectAccountType(String accountType) {
        wait.until(ExpectedConditions.visibilityOf(accountTypeDropdown));
        Select select = new Select(accountTypeDropdown);
        select.selectByValue(accountType);
    }
    
    public void selectCheckingAccount() {
        selectAccountType("Checking");
    }
    
    public void selectSavingsAccount() {
        selectAccountType("Savings");
    }
    
    public void clickOpenAccountButton() {
        wait.until(ExpectedConditions.elementToBeClickable(openAccountButton));
        openAccountButton.click();
    }
    
    public void openCheckingAccount(String accountNumber, String openingDeposit) {
        enterAccountNumber(accountNumber);
        enterOpeningDeposit(openingDeposit);
        selectCheckingAccount();
        clickOpenAccountButton();
    }
    
    public void openSavingsAccount(String accountNumber, String openingDeposit) {
        enterAccountNumber(accountNumber);
        enterOpeningDeposit(openingDeposit);
        selectSavingsAccount();
        clickOpenAccountButton();
    }
    
    public String getSelectedAccountType() {
        Select select = new Select(accountTypeDropdown);
        return select.getFirstSelectedOption().getAttribute("value");
    }
}
