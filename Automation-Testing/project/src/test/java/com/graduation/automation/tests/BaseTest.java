package com.graduation.automation.tests;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.graduation.automation.config.TestConfig;
import com.graduation.automation.data.SauceUser;
import com.graduation.automation.drivers.DriverFactory;
import com.graduation.automation.pages.LoginPage;
import com.graduation.automation.reporting.ExtentManager;
import com.graduation.automation.utils.ScreenshotUtil;
import com.graduation.automation.utils.SlowMotion;
import org.openqa.selenium.WebDriver;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeMethod;

import java.util.Arrays;

/** Starts a fresh browser per test, wires reporting, and cleans up afterwards. */
public abstract class BaseTest {

    protected WebDriver driver;
    protected ExtentTest test;

    @BeforeMethod(alwaysRun = true)
    public void setUp(ITestResult result) {
        test = ExtentManager.getInstance().createTest(buildReportName(result));

        driver = DriverFactory.createChromeDriver();
        driver.get(TestConfig.baseUrl());

        SlowMotion.pauseBetweenSteps();
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        try {
            if (result.getStatus() == ITestResult.FAILURE) {
                test.fail(result.getThrowable());
                attachScreenshot(result.getMethod().getMethodName());
            } else if (result.getStatus() == ITestResult.SUCCESS) {
                test.pass("Test Passed Successfully");
            } else if (result.getStatus() == ITestResult.SKIP) {
                test.skip("Test Skipped");
            }

            SlowMotion.pauseBetweenSteps();
        } finally {
            // Always close the browser, even if reporting above throws.
            // (driver is null only if the browser failed to start in setUp.)
            if (driver != null) {
                driver.quit();
            }
        }
    }

    @AfterSuite(alwaysRun = true)
    public void flushReport() {
        ExtentManager.getInstance().flush();
    }

    /** Records a pass/fail entry with a screenshot in the report, and fails the test if the condition is false. */
    protected void recordCheckpoint(String name, boolean condition) {
        if (condition) {
            test.pass("Checkpoint Passed: " + name);
        } else {
            test.fail("Checkpoint Failed: " + name);
        }
        attachScreenshot(name);

        if (!condition) {
            throw new AssertionError("Checkpoint failed: " + name);
        }
    }

    /** Saves the screenshot under target/screenshots and embeds it in the report. */
    private void attachScreenshot(String name) {
        String base64 = ScreenshotUtil.capture(driver, name);
        test.info("Screenshot", MediaEntityBuilder.createScreenCaptureFromBase64String(base64).build());
    }

    protected void loginAs(SauceUser user) {
        new LoginPage(driver).login(user.getUsername(), TestConfig.password());
    }

    private String buildReportName(ITestResult result) {
        String name = getClass().getSimpleName() + "." + result.getMethod().getMethodName();
        Object[] parameters = result.getParameters();
        return parameters == null || parameters.length == 0
                ? name
                : name + Arrays.toString(parameters);
    }
}
