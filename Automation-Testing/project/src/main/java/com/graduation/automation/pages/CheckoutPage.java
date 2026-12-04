package com.graduation.automation.pages;

import com.graduation.automation.models.CheckoutInformation;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class CheckoutPage extends BasePage {

    private static final By FIRST_NAME_INPUT = By.id("first-name");
    private static final By LAST_NAME_INPUT = By.id("last-name");
    private static final By POSTAL_CODE_INPUT = By.id("postal-code");
    private static final By CONTINUE_BUTTON = By.id("continue");
    private static final By FINISH_BUTTON = By.id("finish");
    private static final By ERROR_MESSAGE = By.cssSelector("[data-test=\"error\"]");

    public CheckoutPage(WebDriver driver) {
        super(driver);
    }

    public void fillCustomerInformation(CheckoutInformation information) {
        type(FIRST_NAME_INPUT, information.firstName());
        type(LAST_NAME_INPUT, information.lastName());
        type(POSTAL_CODE_INPUT, information.postalCode());
    }

    public void continueToOverview() {
        click(CONTINUE_BUTTON);
    }

    public void finishOrder() {
        click(FINISH_BUTTON);
    }

    /** Fills the form, continues to the overview and finishes the order. */
    public void completeCheckout(CheckoutInformation information) {
        fillCustomerInformation(information);
        continueToOverview();
        finishOrder();
    }

    public boolean isErrorMessageDisplayed(String expectedText) {
        return isTextPresent(ERROR_MESSAGE, expectedText);
    }
}
