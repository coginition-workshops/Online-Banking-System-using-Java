package com.banking.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class SignUpPage {
    
    private WebDriver driver;
    private WebDriverWait wait;
    
    @FindBy(name = "UsernameField")
    private WebElement usernameField;
    
    @FindBy(name = "PasswordField")
    private WebElement passwordField;
    
    @FindBy(name = "RePasswordField")
    private WebElement rePasswordField;
    
    @FindBy(name = "NameField")
    private WebElement nameField;
    
    @FindBy(xpath = "//input[@value='Register']")
    private WebElement registerButton;
    
    @FindBy(xpath = "//input[@value='Reset']")
    private WebElement resetButton;
    
    public SignUpPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        PageFactory.initElements(driver, this);
    }
    
    public void enterUsername(String username) {
        wait.until(ExpectedConditions.visibilityOf(usernameField));
        usernameField.clear();
        usernameField.sendKeys(username);
    }
    
    public void enterPassword(String password) {
        wait.until(ExpectedConditions.visibilityOf(passwordField));
        passwordField.clear();
        passwordField.sendKeys(password);
    }
    
    public void enterRePassword(String rePassword) {
        wait.until(ExpectedConditions.visibilityOf(rePasswordField));
        rePasswordField.clear();
        rePasswordField.sendKeys(rePassword);
    }
    
    public void enterName(String name) {
        wait.until(ExpectedConditions.visibilityOf(nameField));
        nameField.clear();
        nameField.sendKeys(name);
    }
    
    public void clickRegisterButton() {
        wait.until(ExpectedConditions.elementToBeClickable(registerButton));
        registerButton.click();
    }
    
    public void clickResetButton() {
        wait.until(ExpectedConditions.elementToBeClickable(resetButton));
        resetButton.click();
    }
    
    public void registerUser(String username, String password, String name) {
        enterUsername(username);
        enterPassword(password);
        enterRePassword(password);
        enterName(name);
        clickRegisterButton();
    }
    
    public boolean isUsernameFieldDisplayed() {
        try {
            return usernameField.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }
    
    public boolean isRegisterButtonDisplayed() {
        try {
            return registerButton.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }
    
    public String getUsernameFieldValue() {
        return usernameField.getAttribute("value");
    }
    
    public String getPasswordFieldValue() {
        return passwordField.getAttribute("value");
    }
}
