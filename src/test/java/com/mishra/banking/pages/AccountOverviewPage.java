package com.mishra.banking.pages;

import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

public class AccountOverviewPage extends BasePage {

    @FindBy(xpath = "//td[contains(text(),'Checking Account')]")
    private WebElement checkingAccountLabel;

    @FindBy(xpath = "//td[contains(text(),'Saving Account')]")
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

    @FindBy(xpath = "//td[contains(text(),'Account Type')]")
    private WebElement accountTypeHeader;

    @FindBy(xpath = "//td[contains(text(),'Account Number')]")
    private WebElement accountNumberHeader;

    @FindBy(xpath = "//td[contains(text(),'Balance')]")
    private WebElement balanceHeader;

    public AccountOverviewPage() {
        super();
    }

    public boolean isCheckingAccountDisplayed() {
        return isElementDisplayed(checkingAccountLabel);
    }

    public boolean isSavingAccountDisplayed() {
        return isElementDisplayed(savingAccountLabel);
    }

    public String getCheckingAccountNumber() {
        return getText(checkingAccountNumber);
    }

    public String getCheckingAccountBalance() {
        return getText(checkingAccountBalance);
    }

    public String getSavingAccountNumber() {
        return getText(savingAccountNumber);
    }

    public String getSavingAccountBalance() {
        return getText(savingAccountBalance);
    }

    public float getCheckingBalanceAsFloat() {
        String balance = getCheckingAccountBalance();
        return Float.parseFloat(balance);
    }

    public float getSavingBalanceAsFloat() {
        String balance = getSavingAccountBalance();
        return Float.parseFloat(balance);
    }

    public void clickRefresh() {
        click(refreshButton);
    }

    public boolean isRefreshButtonDisplayed() {
        return isElementDisplayed(refreshButton);
    }

    public boolean isAccountOverviewTableDisplayed() {
        return isElementDisplayed(accountTypeHeader) 
            && isElementDisplayed(accountNumberHeader) 
            && isElementDisplayed(balanceHeader);
    }

    public boolean areAccountsDisplayed() {
        return isCheckingAccountDisplayed() && isSavingAccountDisplayed();
    }
}
