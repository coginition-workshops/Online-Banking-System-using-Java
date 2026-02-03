package com.mishra.banking.pages;

import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

public class DepositPage extends BasePage {

    @FindBy(name = "CheckingOrSavings")
    private WebElement accountTypeDropdown;

    @FindBy(name = "AmountField")
    private WebElement amountField;

    @FindBy(name = "submitBNTN")
    private WebElement depositButton;

    @FindBy(xpath = "//td[contains(text(),'Deposit From')]")
    private WebElement depositFromLabel;

    @FindBy(xpath = "//td[contains(text(),'Amount to Deposit')]")
    private WebElement amountToDepositLabel;

    public DepositPage() {
        super();
    }

    public void selectAccountType(String accountType) {
        selectByValue(accountTypeDropdown, accountType);
    }

    public void selectCheckingAccount() {
        selectAccountType("Checking");
    }

    public void selectSavingsAccount() {
        selectAccountType("Savings");
    }

    public void enterAmount(String amount) {
        type(amountField, amount);
    }

    public void clickDepositButton() {
        click(depositButton);
    }

    public void depositToChecking(String amount) {
        selectCheckingAccount();
        enterAmount(amount);
        clickDepositButton();
    }

    public void depositToSavings(String amount) {
        selectSavingsAccount();
        enterAmount(amount);
        clickDepositButton();
    }

    public void deposit(String accountType, String amount) {
        selectAccountType(accountType);
        enterAmount(amount);
        clickDepositButton();
    }

    public boolean isAccountTypeDropdownDisplayed() {
        return isElementDisplayed(accountTypeDropdown);
    }

    public boolean isAmountFieldDisplayed() {
        return isElementDisplayed(amountField);
    }

    public boolean isDepositButtonDisplayed() {
        return isElementDisplayed(depositButton);
    }

    public boolean isDepositFormDisplayed() {
        return isAccountTypeDropdownDisplayed() 
            && isAmountFieldDisplayed() 
            && isDepositButtonDisplayed();
    }

    public String getAmountValue() {
        return getValue(amountField);
    }

    public void clearAmountField() {
        amountField.clear();
    }
}
