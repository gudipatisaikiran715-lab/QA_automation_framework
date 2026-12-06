package com.portfolio.automation.driver;

import com.portfolio.automation.config.FrameworkConfig;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.safari.SafariOptions;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.safari.SafariDriver;

import java.util.Locale;

public final class DriverFactory {
    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

    private DriverFactory() {
    }

    public static WebDriver createDriver() {
        String browser = FrameworkConfig.browser().toLowerCase(Locale.ROOT);
        WebDriver driver;
        switch (browser) {
            case "chrome" -> {
                ChromeOptions options = new ChromeOptions();
                if (FrameworkConfig.headless()) {
                    options.addArguments("--headless=new");
                }
                options.addArguments("--window-size=1440,1000", "--disable-notifications");
                if (isLinux()) {
                    options.addArguments("--no-sandbox", "--disable-dev-shm-usage");
                }
                driver = new ChromeDriver(options);
            }
            case "firefox" -> {
                FirefoxOptions options = new FirefoxOptions();
                if (FrameworkConfig.headless()) {
                    options.addArguments("-headless");
                }
                driver = new FirefoxDriver(options);
            }
            case "safari" -> {
                if (FrameworkConfig.headless()) {
                    throw new IllegalArgumentException("Headless mode is not supported by Safari.");
                }
                driver = new SafariDriver(new SafariOptions());
            }
            default -> throw new IllegalArgumentException(
                    "Unsupported browser '" + browser + "'. Choose chrome, firefox, or safari.");
        }
        DRIVER.set(driver);
        return driver;
    }

    public static WebDriver getDriver() {
        WebDriver driver = DRIVER.get();
        if (driver == null) {
            throw new IllegalStateException("WebDriver has not been created for this test.");
        }
        return driver;
    }

    public static boolean hasDriver() {
        return DRIVER.get() != null;
    }

    public static void quitDriver() {
        WebDriver driver = DRIVER.get();
        try {
            if (driver != null) {
                driver.quit();
            }
        } catch (WebDriverException exception) {
            throw new IllegalStateException("Could not close the WebDriver session.", exception);
        } finally {
            DRIVER.remove();
        }
    }

    private static boolean isLinux() {
        return System.getProperty("os.name").toLowerCase().contains("linux");
    }
}
