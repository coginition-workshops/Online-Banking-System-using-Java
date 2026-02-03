package com.mishra.banking.pages;

import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

public class AfterLoginPage extends BasePage {

    @FindBy(linkText = "Account Overview")
    private WebElement accountOverviewLink;

    @FindBy(linkText = "Open Bank Account")
    private WebElement openBankAccountLink;

    @FindBy(linkText = "Withdraw")
    private WebElement withdrawLink;

    @FindBy(linkText = "Deposit")
    private WebElement depositLink;

    @FindBy(linkText = "Transfer")
    private WebElement transferLink;

    @FindBy(linkText = "Inquire Transaction")
    private WebElement inquireTransactionLink;

    @FindBy(linkText = "Logout")
    private WebElement logoutLink;

    @FindBy(xpath = "//h4[contains(text(),'Welcome to your link page')]")
    private WebElement welcomeMessage;

    public AfterLoginPage() {
        super();
    }

    public void switchToMenuFrame() {
        switchToDefaultContent();
        switchToFrame("menu");
    }

    public boolean isWelcomeMessageDisplayed() {
        switchToMenuFrame();
        return isElementDisplayed(welcomeMessage);
    }

    public String getWelcomeMessage() {
        switchToMenuFrame();
        return getText(welcomeMessage);
    }

    public AccountOverviewPage clickAccountOverview() {
        switchToMenuFrame();
        click(accountOverviewLink);
        switchToDefaultContent();
        switchToFrame("display");
        return new AccountOverviewPage();
    }

    public OpenBankAccountPage clickOpenBankAccount() {
        switchToMenuFrame();
        click(openBankAccountLink);
        switchToDefaultContent();
        switchToFrame("display");
        return new OpenBankAccountPage();
    }

    public WithdrawPage clickWithdraw() {
        switchToMenuFrame();
        click(withdrawLink);
        switchToDefaultContent();
        switchToFrame("display");
        return new WithdrawPage();
    }

    public DepositPage clickDeposit() {
        switchToMenuFrame();
        click(depositLink);
        switchToDefaultContent();
        switchToFrame("display");
        return new DepositPage();
    }

    public TransferPage clickTransfer() {
        switchToMenuFrame();
        click(transferLink);
        switchToDefaultContent();
        switchToFrame("display");
        return new TransferPage();
    }

    public InquireTransactionsPage clickInquireTransaction() {
        switchToMenuFrame();
        click(inquireTransactionLink);
        switchToDefaultContent();
        switchToFrame("display");
        return new InquireTransactionsPage();
    }

    public LoginPage clickLogout() {
        switchToMenuFrame();
        click(logoutLink);
        return new LoginPage();
    }

    public boolean isAccountOverviewLinkDisplayed() {
        switchToMenuFrame();
        return isElementDisplayed(accountOverviewLink);
    }

    public boolean isOpenBankAccountLinkDisplayed() {
        switchToMenuFrame();
        return isElementDisplayed(openBankAccountLink);
    }

    public boolean isWithdrawLinkDisplayed() {
        switchToMenuFrame();
        return isElementDisplayed(withdrawLink);
    }

    public boolean isDepositLinkDisplayed() {
        switchToMenuFrame();
        return isElementDisplayed(depositLink);
    }

    public boolean isTransferLinkDisplayed() {
        switchToMenuFrame();
        return isElementDisplayed(transferLink);
    }

    public boolean isInquireTransactionLinkDisplayed() {
        switchToMenuFrame();
        return isElementDisplayed(inquireTransactionLink);
    }

    public boolean isLogoutLinkDisplayed() {
        switchToMenuFrame();
        return isElementDisplayed(logoutLink);
    }

    public boolean areAllNavigationLinksDisplayed() {
        return isAccountOverviewLinkDisplayed()
            && isOpenBankAccountLinkDisplayed()
            && isWithdrawLinkDisplayed()
            && isDepositLinkDisplayed()
            && isTransferLinkDisplayed()
            && isInquireTransactionLinkDisplayed()
            && isLogoutLinkDisplayed();
    }
}
