package com.mishra.banking.pages;

import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

public class WithdrawPage extends BasePage {

    @FindBy(name = "CheckingOrSavings")
    private WebElement accountTypeDropdown;

    @FindBy(name = "AmountField")
    private WebElement amountField;

    @FindBy(name = "submitBNTN")
    private WebElement withdrawButton;

    @FindBy(xpath = "//td[contains(text(),'Withdraw From')]")
    private WebElement withdrawFromLabel;

    @FindBy(xpath = "//td[contains(text(),'Amount to Withdraw')]")
    private WebElement amountToWithdrawLabel;

    public WithdrawPage() {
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

    public void clickWithdrawButton() {
        click(withdrawButton);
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

    public void withdraw(String accountType, String amount) {
        selectAccountType(accountType);
        enterAmount(amount);
        clickWithdrawButton();
    }

    public boolean isAccountTypeDropdownDisplayed() {
        return isElementDisplayed(accountTypeDropdown);
    }

    public boolean isAmountFieldDisplayed() {
        return isElementDisplayed(amountField);
    }

    public boolean isWithdrawButtonDisplayed() {
        return isElementDisplayed(withdrawButton);
    }

    public boolean isWithdrawFormDisplayed() {
        return isAccountTypeDropdownDisplayed() 
            && isAmountFieldDisplayed() 
            && isWithdrawButtonDisplayed();
    }

    public String getAmountValue() {
        return getValue(amountField);
    }

    public void clearAmountField() {
        amountField.clear();
    }
}
