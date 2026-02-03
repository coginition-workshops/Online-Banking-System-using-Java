package com.banking.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class TransferPage {
    
    private WebDriver driver;
    private WebDriverWait wait;
    
    @FindBy(name = "TransferForm")
    private WebElement transferForm;
    
    @FindBy(name = "FromCheckingOrSavings")
    private WebElement fromAccountDropdown;
    
    @FindBy(name = "ToCheckingOrSavings")
    private WebElement toAccountDropdown;
    
    @FindBy(name = "AmountField")
    private WebElement amountField;
    
    @FindBy(name = "submitBNTN")
    private WebElement transferButton;
    
    public TransferPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        PageFactory.initElements(driver, this);
    }
    
    public boolean isTransferFormDisplayed() {
        try {
            wait.until(ExpectedConditions.visibilityOf(transferForm));
            return transferForm.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }
    
    public void selectFromAccount(String accountType) {
        wait.until(ExpectedConditions.visibilityOf(fromAccountDropdown));
        Select select = new Select(fromAccountDropdown);
        select.selectByValue(accountType);
    }
    
    public void selectToAccount(String accountType) {
        wait.until(ExpectedConditions.visibilityOf(toAccountDropdown));
        Select select = new Select(toAccountDropdown);
        select.selectByValue(accountType);
    }
    
    public void selectFromChecking() {
        selectFromAccount("Checking");
    }
    
    public void selectFromSavings() {
        selectFromAccount("Savings");
    }
    
    public void selectToChecking() {
        selectToAccount("Checking");
    }
    
    public void selectToSavings() {
        selectToAccount("Savings");
    }
    
    public void enterAmount(String amount) {
        wait.until(ExpectedConditions.visibilityOf(amountField));
        amountField.clear();
        amountField.sendKeys(amount);
    }
    
    public void enterAmount(double amount) {
        enterAmount(String.valueOf(amount));
    }
    
    public void clickTransferButton() {
        wait.until(ExpectedConditions.elementToBeClickable(transferButton));
        transferButton.click();
    }
    
    public void transferFromCheckingToSavings(String amount) {
        selectFromChecking();
        selectToSavings();
        enterAmount(amount);
        clickTransferButton();
    }
    
    public void transferFromSavingsToChecking(String amount) {
        selectFromSavings();
        selectToChecking();
        enterAmount(amount);
        clickTransferButton();
    }
    
    public String getSelectedFromAccount() {
        Select select = new Select(fromAccountDropdown);
        return select.getFirstSelectedOption().getAttribute("value");
    }
    
    public String getSelectedToAccount() {
        Select select = new Select(toAccountDropdown);
        return select.getFirstSelectedOption().getAttribute("value");
    }
    
    public String getAmountFieldValue() {
        return amountField.getAttribute("value");
    }
}
