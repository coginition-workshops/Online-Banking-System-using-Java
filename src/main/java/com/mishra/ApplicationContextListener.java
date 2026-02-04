package com.mishra;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;

public class ApplicationContextListener implements ServletContextListener {

    private static final Logger logger = LoggerFactory.getLogger(ApplicationContextListener.class);

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        logger.info("Online Banking System application starting up...");
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        logger.info("Online Banking System application shutting down...");
        DBConnection.shutdown();
        logger.info("Database connection pool shut down successfully");
    }
}
