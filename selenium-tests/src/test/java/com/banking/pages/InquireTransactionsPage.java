package com.banking.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class InquireTransactionsPage {
    
    private WebDriver driver;
    private WebDriverWait wait;
    
    @FindBy(name = "InquireTransactionsForm")
    private WebElement inquireTransactionsForm;
    
    @FindBy(name = "StartDate")
    private WebElement startDateField;
    
    @FindBy(name = "EndDate")
    private WebElement endDateField;
    
    @FindBy(name = "submitBNTN")
    private WebElement searchButton;
    
    @FindBy(xpath = "//table//tr")
    private List<WebElement> transactionRows;
    
    public InquireTransactionsPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        PageFactory.initElements(driver, this);
    }
    
    public boolean isInquireTransactionsFormDisplayed() {
        try {
            wait.until(ExpectedConditions.visibilityOf(inquireTransactionsForm));
            return inquireTransactionsForm.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }
    
    public void enterStartDate(String startDate) {
        wait.until(ExpectedConditions.visibilityOf(startDateField));
        startDateField.clear();
        startDateField.sendKeys(startDate);
    }
    
    public void enterEndDate(String endDate) {
        wait.until(ExpectedConditions.visibilityOf(endDateField));
        endDateField.clear();
        endDateField.sendKeys(endDate);
    }
    
    public void clickSearchButton() {
        wait.until(ExpectedConditions.elementToBeClickable(searchButton));
        searchButton.click();
    }
    
    public void searchTransactions(String startDate, String endDate) {
        enterStartDate(startDate);
        enterEndDate(endDate);
        clickSearchButton();
    }
    
    public int getTransactionCount() {
        try {
            return transactionRows.size() - 1;
        } catch (Exception e) {
            return 0;
        }
    }
    
    public List<WebElement> getTransactionRows() {
        return transactionRows;
    }
    
    public boolean hasTransactions() {
        return getTransactionCount() > 0;
    }
    
    public String getStartDateValue() {
        return startDateField.getAttribute("value");
    }
    
    public String getEndDateValue() {
        return endDateField.getAttribute("value");
    }
}
