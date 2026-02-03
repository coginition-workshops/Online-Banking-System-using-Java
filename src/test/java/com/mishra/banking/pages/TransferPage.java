package com.mishra.banking.pages;

import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

public class TransferPage extends BasePage {

    @FindBy(name = "FromCheckingOrSavings")
    private WebElement fromAccountDropdown;

    @FindBy(name = "ToCheckingOrSavings")
    private WebElement toAccountDropdown;

    @FindBy(name = "AmountField")
    private WebElement amountField;

    @FindBy(name = "submitBNTN")
    private WebElement transferButton;

    @FindBy(xpath = "//td[contains(text(),'Transfer From')]")
    private WebElement transferFromLabel;

    @FindBy(xpath = "//td[contains(text(),'Transfer To')]")
    private WebElement transferToLabel;

    @FindBy(xpath = "//td[contains(text(),'Amount to Transfer')]")
    private WebElement amountToTransferLabel;

    public TransferPage() {
        super();
    }

    public void selectFromAccount(String accountType) {
        selectByValue(fromAccountDropdown, accountType);
    }

    public void selectToAccount(String accountType) {
        selectByValue(toAccountDropdown, accountType);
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
        type(amountField, amount);
    }

    public void clickTransferButton() {
        click(transferButton);
    }

    public void transferCheckingToSavings(String amount) {
        selectFromChecking();
        selectToSavings();
        enterAmount(amount);
        clickTransferButton();
    }

    public void transferSavingsToChecking(String amount) {
        selectFromSavings();
        selectToChecking();
        enterAmount(amount);
        clickTransferButton();
    }

    public void transfer(String fromAccount, String toAccount, String amount) {
        selectFromAccount(fromAccount);
        selectToAccount(toAccount);
        enterAmount(amount);
        clickTransferButton();
    }

    public boolean isFromAccountDropdownDisplayed() {
        return isElementDisplayed(fromAccountDropdown);
    }

    public boolean isToAccountDropdownDisplayed() {
        return isElementDisplayed(toAccountDropdown);
    }

    public boolean isAmountFieldDisplayed() {
        return isElementDisplayed(amountField);
    }

    public boolean isTransferButtonDisplayed() {
        return isElementDisplayed(transferButton);
    }

    public boolean isTransferFormDisplayed() {
        return isFromAccountDropdownDisplayed() 
            && isToAccountDropdownDisplayed() 
            && isAmountFieldDisplayed() 
            && isTransferButtonDisplayed();
    }

    public String getAmountValue() {
        return getValue(amountField);
    }

    public void clearAmountField() {
        amountField.clear();
    }
}
