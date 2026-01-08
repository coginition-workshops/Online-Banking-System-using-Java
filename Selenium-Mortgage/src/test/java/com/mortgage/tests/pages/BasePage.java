package com.mortgage.tests.pages;

import com.mortgage.tests.utils.WaitUtil;
import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.Select;

import java.util.List;

public abstract class BasePage {

    protected final WebDriver driver;
    protected final WaitUtil waitUtil;
    protected final Actions actions;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.waitUtil = new WaitUtil(driver);
        this.actions = new Actions(driver);
        PageFactory.initElements(driver, this);
    }

    protected void click(By locator) {
        waitUtil.waitForElementClickable(locator).click();
    }

    protected void click(WebElement element) {
        waitUtil.waitForElementClickable(getLocatorFromElement(element));
        element.click();
    }

    protected void type(By locator, String text) {
        WebElement element = waitUtil.waitForElementVisible(locator);
        element.clear();
        element.sendKeys(text);
    }

    protected void type(WebElement element, String text) {
        element.clear();
        element.sendKeys(text);
    }

    protected void clearAndType(By locator, String text) {
        WebElement element = waitUtil.waitForElementVisible(locator);
        element.clear();
        element.sendKeys(text);
    }

    protected String getText(By locator) {
        return waitUtil.waitForElementVisible(locator).getText();
    }

    protected String getText(WebElement element) {
        return element.getText();
    }

    protected String getValue(By locator) {
        return waitUtil.waitForElementVisible(locator).getAttribute("value");
    }

    protected String getAttribute(By locator, String attribute) {
        return waitUtil.waitForElementVisible(locator).getAttribute(attribute);
    }

    protected boolean isDisplayed(By locator) {
        try {
            return driver.findElement(locator).isDisplayed();
        } catch (NoSuchElementException e) {
            return false;
        }
    }

    protected boolean isEnabled(By locator) {
        try {
            return driver.findElement(locator).isEnabled();
        } catch (NoSuchElementException e) {
            return false;
        }
    }

    protected void selectByVisibleText(By locator, String text) {
        WebElement element = waitUtil.waitForElementVisible(locator);
        Select select = new Select(element);
        select.selectByVisibleText(text);
    }

    protected void selectByValue(By locator, String value) {
        WebElement element = waitUtil.waitForElementVisible(locator);
        Select select = new Select(element);
        select.selectByValue(value);
    }

    protected void selectByIndex(By locator, int index) {
        WebElement element = waitUtil.waitForElementVisible(locator);
        Select select = new Select(element);
        select.selectByIndex(index);
    }

    protected List<WebElement> findElements(By locator) {
        return driver.findElements(locator);
    }

    protected WebElement findElement(By locator) {
        return waitUtil.waitForElementVisible(locator);
    }

    protected void scrollToElement(By locator) {
        WebElement element = driver.findElement(locator);
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", element);
    }

    protected void scrollToElement(WebElement element) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", element);
    }

    protected void executeJavaScript(String script, Object... args) {
        ((JavascriptExecutor) driver).executeScript(script, args);
    }

    protected void hover(By locator) {
        WebElement element = waitUtil.waitForElementVisible(locator);
        actions.moveToElement(element).perform();
    }

    protected void doubleClick(By locator) {
        WebElement element = waitUtil.waitForElementClickable(locator);
        actions.doubleClick(element).perform();
    }

    protected void rightClick(By locator) {
        WebElement element = waitUtil.waitForElementClickable(locator);
        actions.contextClick(element).perform();
    }

    protected void dragAndDrop(By source, By target) {
        WebElement sourceElement = waitUtil.waitForElementVisible(source);
        WebElement targetElement = waitUtil.waitForElementVisible(target);
        actions.dragAndDrop(sourceElement, targetElement).perform();
    }

    protected void pressKey(Keys key) {
        actions.sendKeys(key).perform();
    }

    protected void pressEnter() {
        pressKey(Keys.ENTER);
    }

    protected void pressTab() {
        pressKey(Keys.TAB);
    }

    protected void pressEscape() {
        pressKey(Keys.ESCAPE);
    }

    protected String getPageTitle() {
        return driver.getTitle();
    }

    protected String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    protected void navigateTo(String url) {
        driver.get(url);
        waitUtil.waitForPageLoad();
    }

    protected void refreshPage() {
        driver.navigate().refresh();
        waitUtil.waitForPageLoad();
    }

    protected void goBack() {
        driver.navigate().back();
        waitUtil.waitForPageLoad();
    }

    protected void goForward() {
        driver.navigate().forward();
        waitUtil.waitForPageLoad();
    }

    protected Alert switchToAlert() {
        return driver.switchTo().alert();
    }

    protected void acceptAlert() {
        switchToAlert().accept();
    }

    protected void dismissAlert() {
        switchToAlert().dismiss();
    }

    protected String getAlertText() {
        return switchToAlert().getText();
    }

    protected void switchToFrame(By locator) {
        WebElement frame = waitUtil.waitForElementVisible(locator);
        driver.switchTo().frame(frame);
    }

    protected void switchToDefaultContent() {
        driver.switchTo().defaultContent();
    }

    protected void switchToWindow(String windowHandle) {
        driver.switchTo().window(windowHandle);
    }

    protected String getWindowHandle() {
        return driver.getWindowHandle();
    }

    protected java.util.Set<String> getWindowHandles() {
        return driver.getWindowHandles();
    }

    private By getLocatorFromElement(WebElement element) {
        String elementString = element.toString();
        if (elementString.contains("id:")) {
            String id = elementString.split("id:")[1].split("]")[0].trim();
            return By.id(id);
        } else if (elementString.contains("name:")) {
            String name = elementString.split("name:")[1].split("]")[0].trim();
            return By.name(name);
        }
        return By.xpath("//*");
    }

    public abstract boolean isPageLoaded();
}
