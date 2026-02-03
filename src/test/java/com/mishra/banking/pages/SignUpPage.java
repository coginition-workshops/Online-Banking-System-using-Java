package com.mishra.banking.pages;

import com.mishra.banking.utils.ConfigReader;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

public class SignUpPage extends BasePage {

    @FindBy(name = "UsernameField")
    private WebElement usernameField;

    @FindBy(name = "PasswordField")
    private WebElement passwordField;

    @FindBy(name = "RePasswordField")
    private WebElement reEnterPasswordField;

    @FindBy(name = "NameField")
    private WebElement nameField;

    @FindBy(xpath = "//input[@value='Register']")
    private WebElement registerButton;

    @FindBy(xpath = "//input[@value='Reset']")
    private WebElement resetButton;

    public SignUpPage() {
        super();
    }

    public void navigateToSignUpPage() {
        driver.get(ConfigReader.getBaseUrl() + "/SignUp.html");
        waitForPageLoad();
    }

    public void enterUsername(String username) {
        type(usernameField, username);
    }

    public void enterPassword(String password) {
        type(passwordField, password);
    }

    public void enterReEnterPassword(String password) {
        type(reEnterPasswordField, password);
    }

    public void enterName(String name) {
        type(nameField, name);
    }

    public void clickRegisterButton() {
        click(registerButton);
    }

    public void clickResetButton() {
        click(resetButton);
    }

    public void registerUser(String username, String password, String rePassword, String name) {
        enterUsername(username);
        enterPassword(password);
        enterReEnterPassword(rePassword);
        enterName(name);
        clickRegisterButton();
    }

    public void registerNewUser(String username, String password, String name) {
        registerUser(username, password, password, name);
    }

    public boolean isUsernameFieldDisplayed() {
        return isElementDisplayed(usernameField);
    }

    public boolean isPasswordFieldDisplayed() {
        return isElementDisplayed(passwordField);
    }

    public boolean isReEnterPasswordFieldDisplayed() {
        return isElementDisplayed(reEnterPasswordField);
    }

    public boolean isNameFieldDisplayed() {
        return isElementDisplayed(nameField);
    }

    public boolean isRegisterButtonDisplayed() {
        return isElementDisplayed(registerButton);
    }

    public String getAlertMessage() {
        if (isAlertPresent()) {
            String alertText = getAlertText();
            acceptAlert();
            return alertText;
        }
        return "";
    }

    public boolean isAlertDisplayed() {
        return isAlertPresent();
    }

    public String getUsernameValue() {
        return getValue(usernameField);
    }

    public String getPasswordValue() {
        return getValue(passwordField);
    }

    public String getReEnterPasswordValue() {
        return getValue(reEnterPasswordField);
    }

    public String getNameValue() {
        return getValue(nameField);
    }

    public boolean areFieldsCleared() {
        return getUsernameValue().isEmpty() 
            && getPasswordValue().isEmpty() 
            && getReEnterPasswordValue().isEmpty() 
            && getNameValue().isEmpty();
    }
}
