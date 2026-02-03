package com.banking.utils;

public class TestConfig {
    
    public static final String BASE_URL = getEnvOrDefault("TEST_BASE_URL", "http://localhost:8080/CSCI6810");
    
    public static final String LOGIN_PAGE = BASE_URL + "/index.html";
    public static final String SIGNUP_PAGE = BASE_URL + "/SignUp.html";
    
    public static final int IMPLICIT_WAIT_SECONDS = 10;
    public static final int EXPLICIT_WAIT_SECONDS = 15;
    public static final int PAGE_LOAD_TIMEOUT_SECONDS = 30;
    
    public static final String TEST_USERNAME = getEnvOrDefault("TEST_USERNAME", "testuser@example.com");
    public static final String TEST_PASSWORD = getEnvOrDefault("TEST_PASSWORD", "changeme");
    public static final String TEST_CUSTOMER_NAME = getEnvOrDefault("TEST_CUSTOMER_NAME", "Test User");
    
    public static final String FRAME_LOGO = "logo";
    public static final String FRAME_MENU = "menu";
    public static final String FRAME_DISPLAY = "display";
    
    private static String getEnvOrDefault(String envVar, String defaultValue) {
        String value = System.getenv(envVar);
        return (value != null && !value.isEmpty()) ? value : defaultValue;
    }
}
