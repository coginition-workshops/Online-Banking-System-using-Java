package com.mishra.banking.pages;

import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

public class OpenBankAccountPage extends BasePage {

    @FindBy(name = "CheckingOrSavings")
    private WebElement accountTypeDropdown;

    @FindBy(name = "UserNameField")
    private WebElement userNameField;

    @FindBy(name = "CustomerNameField")
    private WebElement customerNameField;

    @FindBy(name = "AccountNumberField")
    private WebElement accountNumberField;

    @FindBy(name = "OpeningDepositField")
    private WebElement openingDepositField;

    @FindBy(name = "submitBNTN")
    private WebElement openButton;

    public OpenBankAccountPage() {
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

    public void enterUserName(String userName) {
        type(userNameField, userName);
    }

    public void enterCustomerName(String customerName) {
        type(customerNameField, customerName);
    }

    public void enterAccountNumber(String accountNumber) {
        type(accountNumberField, accountNumber);
    }

    public void enterOpeningDeposit(String deposit) {
        type(openingDepositField, deposit);
    }

    public void clickOpenButton() {
        click(openButton);
    }

    public void openCheckingAccount(String userName, String customerName, String accountNumber, String deposit) {
        selectCheckingAccount();
        enterUserName(userName);
        enterCustomerName(customerName);
        enterAccountNumber(accountNumber);
        enterOpeningDeposit(deposit);
        clickOpenButton();
    }

    public void openSavingsAccount(String userName, String customerName, String accountNumber, String deposit) {
        selectSavingsAccount();
        enterUserName(userName);
        enterCustomerName(customerName);
        enterAccountNumber(accountNumber);
        enterOpeningDeposit(deposit);
        clickOpenButton();
    }

    public boolean isAccountTypeDropdownDisplayed() {
        return isElementDisplayed(accountTypeDropdown);
    }

    public boolean isUserNameFieldDisplayed() {
        return isElementDisplayed(userNameField);
    }

    public boolean isCustomerNameFieldDisplayed() {
        return isElementDisplayed(customerNameField);
    }

    public boolean isAccountNumberFieldDisplayed() {
        return isElementDisplayed(accountNumberField);
    }

    public boolean isOpeningDepositFieldDisplayed() {
        return isElementDisplayed(openingDepositField);
    }

    public boolean isOpenButtonDisplayed() {
        return isElementDisplayed(openButton);
    }

    public boolean areAllFieldsDisplayed() {
        return isAccountTypeDropdownDisplayed()
            && isUserNameFieldDisplayed()
            && isCustomerNameFieldDisplayed()
            && isAccountNumberFieldDisplayed()
            && isOpeningDepositFieldDisplayed()
            && isOpenButtonDisplayed();
    }
}
