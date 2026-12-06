package com.portfolio.automation.pages;

import com.portfolio.automation.config.FrameworkConfig;
import com.portfolio.automation.driver.DriverFactory;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class CheckoutOverviewPage {
    private final WebDriver driver;
    private final WebDriverWait wait;
    private final By itemNames = By.cssSelector(".cart_item .inventory_item_name");
    private final By totalLabel = By.className("summary_total_label");

    public CheckoutOverviewPage() {
        this.driver = DriverFactory.getDriver();
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(FrameworkConfig.timeoutSeconds()));
    }

    public List<String> itemNames() {
        wait.until(ExpectedConditions.presenceOfElementLocated(itemNames));
        return driver.findElements(itemNames).stream()
                .map(item -> item.getText())
                .toList();
    }

    public String totalLabel() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(totalLabel)).getText();
    }
}
