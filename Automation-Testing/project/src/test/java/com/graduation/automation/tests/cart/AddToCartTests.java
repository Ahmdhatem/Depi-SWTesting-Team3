package com.graduation.automation.tests.cart;

import com.graduation.automation.data.SauceUser;
import com.graduation.automation.pages.InventoryPage;
import com.graduation.automation.tests.BaseTest;
import org.testng.annotations.Test;

import static com.graduation.automation.tests.TestGroups.REGRESSION;
import static com.graduation.automation.tests.TestGroups.SMOKE;

public class AddToCartTests extends BaseTest {

    @Test(groups = {SMOKE, REGRESSION})
    public void addAllItemsToCartSucceeds() {
        loginAs(SauceUser.STANDARD);

        new InventoryPage(driver).addAllItemsToCart();

        test.pass("Items added");
    }
}
