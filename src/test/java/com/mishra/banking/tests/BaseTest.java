package com.mishra.banking.tests;

import com.mishra.banking.utils.ConfigReader;
import com.mishra.banking.utils.DriverFactory;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

public class BaseTest {

    @BeforeMethod
    public void setUp() {
        DriverFactory.initializeDriver();
    }

    @AfterMethod
    public void tearDown() {
        DriverFactory.quitDriver();
    }

    protected String getBaseUrl() {
        return ConfigReader.getBaseUrl();
    }

    protected String generateUniqueUsername() {
        return "testuser_" + System.currentTimeMillis();
    }

    protected String generateUniqueAccountNumber() {
        return "ACC" + System.currentTimeMillis();
    }
}
