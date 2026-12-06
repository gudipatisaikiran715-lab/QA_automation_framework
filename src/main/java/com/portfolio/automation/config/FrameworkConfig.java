package com.portfolio.automation.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;
import java.util.Properties;

public final class FrameworkConfig {
    private static final String CONFIG_FILE = "/config.properties";
    private static final Properties DEFAULTS = loadDefaults();

    private FrameworkConfig() {
    }

    public static String get(String key) {
        String systemValue = System.getProperty(key);
        if (systemValue != null && !systemValue.isBlank()) {
            return systemValue;
        }

        String environmentKey = key.replace('.', '_').toUpperCase(Locale.ROOT);
        String environmentValue = System.getenv(environmentKey);
        if (environmentValue != null && !environmentValue.isBlank()) {
            return environmentValue;
        }

        String configuredValue = DEFAULTS.getProperty(key);
        if (configuredValue == null || configuredValue.isBlank()) {
            throw new IllegalArgumentException("Missing configuration value: " + key);
        }
        return configuredValue.trim();
    }

    public static String uiBaseUrl() {
        return get("ui.baseUrl");
    }

    public static String apiBaseUrl() {
        return get("api.baseUrl");
    }

    public static String browser() {
        return get("browser");
    }

    public static boolean headless() {
        return Boolean.parseBoolean(get("headless"));
    }

    public static int timeoutSeconds() {
        return Integer.parseInt(get("timeout.seconds"));
    }

    private static Properties loadDefaults() {
        Properties properties = new Properties();
        try (InputStream input = FrameworkConfig.class.getResourceAsStream(CONFIG_FILE)) {
            if (input == null) {
                throw new IllegalStateException("Configuration file not found: " + CONFIG_FILE);
            }
            properties.load(input);
            return properties;
        } catch (IOException exception) {
            throw new IllegalStateException("Could not load configuration file: " + CONFIG_FILE, exception);
        }
    }
}
