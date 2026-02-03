package com.banking.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class NavigationPage {
    
    private WebDriver driver;
    private WebDriverWait wait;
    
    @FindBy(linkText = "Account Overview")
    private WebElement accountOverviewLink;
    
    @FindBy(linkText = "Open Bank Account")
    private WebElement openBankAccountLink;
    
    @FindBy(linkText = "Withdraw")
    private WebElement withdrawLink;
    
    @FindBy(linkText = "Deposit")
    private WebElement depositLink;
    
    @FindBy(linkText = "Transfer")
    private WebElement transferLink;
    
    @FindBy(linkText = "Inquire Transaction")
    private WebElement inquireTransactionLink;
    
    @FindBy(linkText = "Logout")
    private WebElement logoutLink;
    
    @FindBy(xpath = "//h4[contains(text(), 'Welcome')]")
    private WebElement welcomeMessage;
    
    public NavigationPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        PageFactory.initElements(driver, this);
    }
    
    public void clickAccountOverview() {
        wait.until(ExpectedConditions.elementToBeClickable(accountOverviewLink));
        accountOverviewLink.click();
    }
    
    public void clickOpenBankAccount() {
        wait.until(ExpectedConditions.elementToBeClickable(openBankAccountLink));
        openBankAccountLink.click();
    }
    
    public void clickWithdraw() {
        wait.until(ExpectedConditions.elementToBeClickable(withdrawLink));
        withdrawLink.click();
    }
    
    public void clickDeposit() {
        wait.until(ExpectedConditions.elementToBeClickable(depositLink));
        depositLink.click();
    }
    
    public void clickTransfer() {
        wait.until(ExpectedConditions.elementToBeClickable(transferLink));
        transferLink.click();
    }
    
    public void clickInquireTransaction() {
        wait.until(ExpectedConditions.elementToBeClickable(inquireTransactionLink));
        inquireTransactionLink.click();
    }
    
    public void clickLogout() {
        wait.until(ExpectedConditions.elementToBeClickable(logoutLink));
        logoutLink.click();
    }
    
    public boolean isWelcomeMessageDisplayed() {
        try {
            wait.until(ExpectedConditions.visibilityOf(welcomeMessage));
            return welcomeMessage.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }
    
    public String getWelcomeMessageText() {
        wait.until(ExpectedConditions.visibilityOf(welcomeMessage));
        return welcomeMessage.getText();
    }
    
    public boolean isAccountOverviewLinkDisplayed() {
        try {
            return accountOverviewLink.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }
    
    public boolean isDepositLinkDisplayed() {
        try {
            return depositLink.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }
    
    public boolean isWithdrawLinkDisplayed() {
        try {
            return withdrawLink.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }
    
    public boolean isTransferLinkDisplayed() {
        try {
            return transferLink.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }
}
