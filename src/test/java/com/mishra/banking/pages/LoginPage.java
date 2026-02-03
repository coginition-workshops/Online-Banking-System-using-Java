package com.mishra.banking.pages;

import com.mishra.banking.utils.ConfigReader;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

public class LoginPage extends BasePage {

    @FindBy(name = "UserName")
    private WebElement usernameField;

    @FindBy(name = "PassWord")
    private WebElement passwordField;

    @FindBy(name = "submitBTN")
    private WebElement loginButton;

    @FindBy(linkText = "Sign Up")
    private WebElement signUpLink;

    public LoginPage() {
        super();
    }

    public void navigateToLoginPage() {
        driver.get(ConfigReader.getBaseUrl() + "/index.html");
        waitForPageLoad();
        switchToFrame("menu");
    }

    public void enterUsername(String username) {
        type(usernameField, username);
    }

    public void enterPassword(String password) {
        type(passwordField, password);
    }

    public void clickLoginButton() {
        click(loginButton);
    }

    public AfterLoginPage login(String username, String password) {
        enterUsername(username);
        enterPassword(password);
        clickLoginButton();
        return new AfterLoginPage();
    }

    public void loginExpectingFailure(String username, String password) {
        enterUsername(username);
        enterPassword(password);
        clickLoginButton();
    }

    public SignUpPage clickSignUpLink() {
        click(signUpLink);
        switchToDefaultContent();
        switchToFrame("display");
        return new SignUpPage();
    }

    public boolean isUsernameFieldDisplayed() {
        return isElementDisplayed(usernameField);
    }

    public boolean isPasswordFieldDisplayed() {
        return isElementDisplayed(passwordField);
    }

    public boolean isLoginButtonDisplayed() {
        return isElementDisplayed(loginButton);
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

    public void clearFields() {
        usernameField.clear();
        passwordField.clear();
    }
}
