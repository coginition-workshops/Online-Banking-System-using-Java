package com.banking.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class WithdrawPage {
    
    private WebDriver driver;
    private WebDriverWait wait;
    
    @FindBy(name = "WithdrawForm")
    private WebElement withdrawForm;
    
    @FindBy(name = "CheckingOrSavings")
    private WebElement accountTypeDropdown;
    
    @FindBy(name = "AmountField")
    private WebElement amountField;
    
    @FindBy(name = "submitBNTN")
    private WebElement withdrawButton;
    
    public WithdrawPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        PageFactory.initElements(driver, this);
    }
    
    public boolean isWithdrawFormDisplayed() {
        try {
            wait.until(ExpectedConditions.visibilityOf(withdrawForm));
            return withdrawForm.isDisplayed();
        } catch (Exception e) {
            return false;
        }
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
    
    public void enterAmount(String amount) {
        wait.until(ExpectedConditions.visibilityOf(amountField));
        amountField.clear();
        amountField.sendKeys(amount);
    }
    
    public void enterAmount(double amount) {
        enterAmount(String.valueOf(amount));
    }
    
    public void clickWithdrawButton() {
        wait.until(ExpectedConditions.elementToBeClickable(withdrawButton));
        withdrawButton.click();
    }
    
    public void withdrawFromChecking(String amount) {
        selectCheckingAccount();
        enterAmount(amount);
        clickWithdrawButton();
    }
    
    public void withdrawFromSavings(String amount) {
        selectSavingsAccount();
        enterAmount(amount);
        clickWithdrawButton();
    }
    
    public String getSelectedAccountType() {
        Select select = new Select(accountTypeDropdown);
        return select.getFirstSelectedOption().getAttribute("value");
    }
    
    public String getAmountFieldValue() {
        return amountField.getAttribute("value");
    }
}
