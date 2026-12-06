package com.portfolio.automation.reporting;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.portfolio.automation.driver.DriverFactory;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriverException;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

public class ExtentReportListener implements ITestListener {
    private static final ExtentReports REPORT = createReport();
    private static final ThreadLocal<ExtentTest> CURRENT_TEST = new ThreadLocal<>();

    @Override
    public void onTestStart(ITestResult result) {
        CURRENT_TEST.set(REPORT.createTest(result.getMethod().getDescription() == null
                ? result.getMethod().getMethodName()
                : result.getMethod().getDescription()));
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        currentTest().pass("Test passed");
    }

    @Override
    public void onTestFailure(ITestResult result) {
        currentTest().fail(result.getThrowable());
        attachScreenshotIfAvailable();
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        currentTest().skip(result.getThrowable());
    }

    @Override
    public void onFinish(ITestContext context) {
        REPORT.flush();
        CURRENT_TEST.remove();
    }

    private static ExtentReports createReport() {
        Path reportDirectory = Path.of("target", "reports");
        try {
            Files.createDirectories(reportDirectory);
        } catch (java.io.IOException exception) {
            throw new IllegalStateException("Could not create the test report directory.", exception);
        }
        ExtentSparkReporter sparkReporter =
                new ExtentSparkReporter(reportDirectory.resolve("extent-report.html").toString());
        ExtentReports extentReports = new ExtentReports();
        extentReports.attachReporter(sparkReporter);
        extentReports.setSystemInfo("Framework", "Selenium + TestNG + Rest Assured");
        extentReports.setSystemInfo("Java", System.getProperty("java.version"));
        return extentReports;
    }

    private static ExtentTest currentTest() {
        ExtentTest test = CURRENT_TEST.get();
        if (test == null) {
            throw new IllegalStateException("No Extent test is active for this TestNG test.");
        }
        return test;
    }

    private static void attachScreenshotIfAvailable() {
        if (!DriverFactory.hasDriver()) {
            return;
        }

        try {
            Path screenshotDirectory = Path.of("target", "screenshots");
            Files.createDirectories(screenshotDirectory);
            String filename = "failure-" + System.currentTimeMillis() + ".png";
            Path screenshotPath = screenshotDirectory.resolve(filename);
            File screenshot = ((TakesScreenshot) DriverFactory.getDriver()).getScreenshotAs(OutputType.FILE);
            Files.copy(screenshot.toPath(), screenshotPath);
            currentTest().addScreenCaptureFromPath(screenshotPath.toString());
        } catch (java.io.IOException | WebDriverException exception) {
            currentTest().warning("Could not capture failure screenshot: " + exception.getMessage());
        }
    }
}
