package com.graduation.automation.tests.checkout;

import com.graduation.automation.data.CheckoutData;
import com.graduation.automation.data.SauceUser;
import com.graduation.automation.models.CheckoutInformation;
import com.graduation.automation.pages.CartPage;
import com.graduation.automation.pages.CheckoutPage;
import com.graduation.automation.pages.InventoryPage;
import com.graduation.automation.tests.BaseTest;
import org.testng.annotations.Test;

import static com.graduation.automation.tests.TestGroups.REGRESSION;

public class CheckoutTests extends BaseTest {

    private static final String CHECKOUT_ERROR_PREFIX = "Error";
    private static final String EMPTY_VALUE = "";

    @Test(groups = REGRESSION, dataProvider = "validCheckoutInformation", dataProviderClass = CheckoutData.class)
    public void checkoutWithValidInformationCompletesOrder(CheckoutInformation information) {
        openCheckoutForm();

        new CheckoutPage(driver).completeCheckout(information);

        test.pass("Checkout success");
    }

    @Test(groups = REGRESSION)
    public void checkoutWithBlankFirstNameShowsErrorMessage() {
        openCheckoutForm();

        CheckoutPage checkoutPage = new CheckoutPage(driver);
        checkoutPage.fillCustomerInformation(new CheckoutInformation(EMPTY_VALUE, "Mohamed", "12345"));
        checkoutPage.continueToOverview();

        recordCheckpoint("checkout_empty_firstname", checkoutPage.isErrorMessageDisplayed(CHECKOUT_ERROR_PREFIX));
    }

    @Test(groups = REGRESSION)
    public void checkoutWithBlankLastNameShowsErrorMessage() {
        openCheckoutForm();

        CheckoutPage checkoutPage = new CheckoutPage(driver);
        checkoutPage.fillCustomerInformation(new CheckoutInformation("Mostafa", EMPTY_VALUE, "12345"));
        checkoutPage.continueToOverview();

        recordCheckpoint("checkout_empty_lastname", checkoutPage.isErrorMessageDisplayed(CHECKOUT_ERROR_PREFIX));
    }

    private void openCheckoutForm() {
        loginAs(SauceUser.STANDARD);

        new InventoryPage(driver).addAllItemsToCart();

        CartPage cartPage = new CartPage(driver);
        cartPage.openCart();
        cartPage.proceedToCheckout();
    }
}
