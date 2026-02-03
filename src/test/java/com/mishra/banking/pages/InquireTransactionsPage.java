package com.mishra.banking.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import java.util.ArrayList;
import java.util.List;

public class InquireTransactionsPage extends BasePage {

    @FindBy(name = "StartDate")
    private WebElement startDateField;

    @FindBy(name = "EndDate")
    private WebElement endDateField;

    @FindBy(name = "submitBNTN")
    private WebElement searchButton;

    @FindBy(xpath = "//table[@id='transactionTable']//tr")
    private List<WebElement> transactionRows;

    @FindBy(xpath = "//td[contains(text(),'Start Date')]")
    private WebElement startDateLabel;

    @FindBy(xpath = "//td[contains(text(),'End Date')]")
    private WebElement endDateLabel;

    @FindBy(xpath = "//table//th[contains(text(),'Transaction Number')] | //table//td[contains(text(),'Trans_Number')]")
    private WebElement transactionNumberHeader;

    public InquireTransactionsPage() {
        super();
    }

    public void enterStartDate(String startDate) {
        type(startDateField, startDate);
    }

    public void enterEndDate(String endDate) {
        type(endDateField, endDate);
    }

    public void clickSearchButton() {
        click(searchButton);
    }

    public void searchTransactions(String startDate, String endDate) {
        enterStartDate(startDate);
        enterEndDate(endDate);
        clickSearchButton();
    }

    public boolean isStartDateFieldDisplayed() {
        return isElementDisplayed(startDateField);
    }

    public boolean isEndDateFieldDisplayed() {
        return isElementDisplayed(endDateField);
    }

    public boolean isSearchButtonDisplayed() {
        return isElementDisplayed(searchButton);
    }

    public boolean isInquireFormDisplayed() {
        return isStartDateFieldDisplayed() 
            && isEndDateFieldDisplayed() 
            && isSearchButtonDisplayed();
    }

    public int getTransactionCount() {
        return transactionRows.size() - 1;
    }

    public boolean hasTransactionResults() {
        return getTransactionCount() > 0;
    }

    public List<String> getTransactionNumbers() {
        List<String> transactionNumbers = new ArrayList<>();
        for (int i = 1; i < transactionRows.size(); i++) {
            WebElement row = transactionRows.get(i);
            List<WebElement> cells = row.findElements(By.tagName("td"));
            if (!cells.isEmpty()) {
                transactionNumbers.add(cells.get(0).getText());
            }
        }
        return transactionNumbers;
    }

    public List<String> getTransactionAmounts() {
        List<String> amounts = new ArrayList<>();
        for (int i = 1; i < transactionRows.size(); i++) {
            WebElement row = transactionRows.get(i);
            List<WebElement> cells = row.findElements(By.tagName("td"));
            if (cells.size() > 1) {
                amounts.add(cells.get(1).getText());
            }
        }
        return amounts;
    }

    public List<String> getTransactionTypes() {
        List<String> types = new ArrayList<>();
        for (int i = 1; i < transactionRows.size(); i++) {
            WebElement row = transactionRows.get(i);
            List<WebElement> cells = row.findElements(By.tagName("td"));
            if (cells.size() > 2) {
                types.add(cells.get(2).getText());
            }
        }
        return types;
    }

    public String getStartDateValue() {
        return getValue(startDateField);
    }

    public String getEndDateValue() {
        return getValue(endDateField);
    }

    public void clearDateFields() {
        startDateField.clear();
        endDateField.clear();
    }
}
