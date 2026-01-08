package com.mortgage.tests.utils;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class TestConfig {

    private static final Properties properties = new Properties();
    private static TestConfig instance;

    private TestConfig() {
        loadProperties();
    }

    public static synchronized TestConfig getInstance() {
        if (instance == null) {
            instance = new TestConfig();
        }
        return instance;
    }

    private void loadProperties() {
        try (InputStream input = getClass().getClassLoader().getResourceAsStream("test-config.properties")) {
            if (input != null) {
                properties.load(input);
            }
        } catch (IOException e) {
            System.err.println("Warning: Could not load test-config.properties: " + e.getMessage());
        }

        properties.putIfAbsent("browser", System.getProperty("browser", "chrome"));
        properties.putIfAbsent("headless", System.getProperty("headless", "true"));
        properties.putIfAbsent("baseUrl", System.getProperty("baseUrl", "http://localhost:8080"));
        properties.putIfAbsent("implicitWait", "10");
        properties.putIfAbsent("explicitWait", "15");
        properties.putIfAbsent("pageLoadTimeout", "30");
        properties.putIfAbsent("screenshotOnFailure", "true");
        properties.putIfAbsent("screenshotDir", "target/screenshots");
    }

    public String getBrowser() {
        return properties.getProperty("browser");
    }

    public boolean isHeadless() {
        return Boolean.parseBoolean(properties.getProperty("headless"));
    }

    public String getBaseUrl() {
        return properties.getProperty("baseUrl");
    }

    public int getImplicitWait() {
        return Integer.parseInt(properties.getProperty("implicitWait"));
    }

    public int getExplicitWait() {
        return Integer.parseInt(properties.getProperty("explicitWait"));
    }

    public int getPageLoadTimeout() {
        return Integer.parseInt(properties.getProperty("pageLoadTimeout"));
    }

    public boolean isScreenshotOnFailure() {
        return Boolean.parseBoolean(properties.getProperty("screenshotOnFailure"));
    }

    public String getScreenshotDir() {
        return properties.getProperty("screenshotDir");
    }

    public String getProperty(String key) {
        return properties.getProperty(key);
    }

    public String getProperty(String key, String defaultValue) {
        return properties.getProperty(key, defaultValue);
    }
}
