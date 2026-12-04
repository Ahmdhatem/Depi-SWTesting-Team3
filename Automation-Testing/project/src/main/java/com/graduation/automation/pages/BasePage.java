package com.graduation.automation.pages;

import com.graduation.automation.config.TestConfig;
import com.graduation.automation.utils.SlowMotion;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/** Shared interaction helpers. All waits are explicit; no implicit wait and no fixed sleeps. */
public abstract class BasePage {

    protected final WebDriver driver;
    private final WebDriverWait wait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, TestConfig.explicitWaitTimeout());
    }

    protected void click(By locator) {
        wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
        SlowMotion.pauseBetweenSteps();
    }

    protected void type(By locator, String text) {
        var element = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        if (text != null && !text.isEmpty()) {
            element.sendKeys(text); // an empty value simply leaves the field blank
        }
        SlowMotion.pauseBetweenSteps();
    }

    /** Returns true if the element shows the given text before the explicit timeout expires. */
    protected boolean isTextPresent(By locator, String expectedText) {
        try {
            return wait.until(ExpectedConditions.textToBePresentInElementLocated(locator, expectedText));
        } catch (TimeoutException e) {
            return false;
        }
    }
}
