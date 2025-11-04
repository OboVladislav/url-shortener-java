package com.urlshortener.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class AppConfig {
    private static final String CONFIG_FILE = "config.properties";
    private final Properties properties;

    public AppConfig() {
        properties = new Properties();
        try (InputStream input = getClass().getClassLoader().getResourceAsStream(CONFIG_FILE)) {
            if (input != null) {
                properties.load(input);
            } else {
                // Default values
                setDefaultProperties();
            }
        } catch (IOException e) {
            setDefaultProperties();
        }
    }

    private void setDefaultProperties() {
        properties.setProperty("default.ttl.hours", "24");
        properties.setProperty("default.click.limit", "100");
        properties.setProperty("cleanup.interval.minutes", "60");
        properties.setProperty("base.url", "http://localhost:8080/");
    }

    public int getDefaultTtlHours() {
        return Integer.parseInt(properties.getProperty("default.ttl.hours", "24"));
    }

    public int getDefaultClickLimit() {
        return Integer.parseInt(properties.getProperty("default.click.limit", "100"));
    }

    public int getCleanupIntervalMinutes() {
        return Integer.parseInt(properties.getProperty("cleanup.interval.minutes", "60"));
    }

    public String getBaseUrl() {
        return properties.getProperty("base.url", "http://localhost:8080/");
    }
}