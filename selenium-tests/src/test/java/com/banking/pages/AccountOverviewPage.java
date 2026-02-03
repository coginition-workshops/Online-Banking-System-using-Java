package com.banking.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class AccountOverviewPage {
    
    private WebDriver driver;
    private WebDriverWait wait;
    
    @FindBy(name = "AccountOverviewForm")
    private WebElement accountOverviewForm;
    
    @FindBy(xpath = "//td[contains(text(), 'Checking Account')]")
    private WebElement checkingAccountLabel;
    
    @FindBy(xpath = "//td[contains(text(), 'Saving Account')]")
    private WebElement savingAccountLabel;
    
    @FindBy(xpath = "//tr[contains(.,'Checking Account')]/td[2]")
    private WebElement checkingAccountNumber;
    
    @FindBy(xpath = "//tr[contains(.,'Checking Account')]/td[3]")
    private WebElement checkingAccountBalance;
    
    @FindBy(xpath = "//tr[contains(.,'Saving Account')]/td[2]")
    private WebElement savingAccountNumber;
    
    @FindBy(xpath = "//tr[contains(.,'Saving Account')]/td[3]")
    private WebElement savingAccountBalance;
    
    @FindBy(name = "submitBNTN")
    private WebElement refreshButton;
    
    public AccountOverviewPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        PageFactory.initElements(driver, this);
    }
    
    public boolean isAccountOverviewFormDisplayed() {
        try {
            wait.until(ExpectedConditions.visibilityOf(accountOverviewForm));
            return accountOverviewForm.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }
    
    public boolean isCheckingAccountDisplayed() {
        try {
            return checkingAccountLabel.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }
    
    public boolean isSavingAccountDisplayed() {
        try {
            return savingAccountLabel.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }
    
    public String getCheckingAccountNumber() {
        wait.until(ExpectedConditions.visibilityOf(checkingAccountNumber));
        return checkingAccountNumber.getText();
    }
    
    public String getCheckingAccountBalance() {
        wait.until(ExpectedConditions.visibilityOf(checkingAccountBalance));
        return checkingAccountBalance.getText();
    }
    
    public String getSavingAccountNumber() {
        wait.until(ExpectedConditions.visibilityOf(savingAccountNumber));
        return savingAccountNumber.getText();
    }
    
    public String getSavingAccountBalance() {
        wait.until(ExpectedConditions.visibilityOf(savingAccountBalance));
        return savingAccountBalance.getText();
    }
    
    public void clickRefreshButton() {
        wait.until(ExpectedConditions.elementToBeClickable(refreshButton));
        refreshButton.click();
    }
    
    public double getCheckingBalanceAsDouble() {
        String balance = getCheckingAccountBalance();
        return Double.parseDouble(balance.replaceAll("[^0-9.]", ""));
    }
    
    public double getSavingBalanceAsDouble() {
        String balance = getSavingAccountBalance();
        return Double.parseDouble(balance.replaceAll("[^0-9.]", ""));
    }
}
