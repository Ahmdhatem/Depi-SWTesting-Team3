package com.graduation.automation.data;

import com.graduation.automation.models.CheckoutInformation;
import org.testng.annotations.DataProvider;

public final class CheckoutData {

    private CheckoutData() {
    }

    @DataProvider(name = "validCheckoutInformation")
    public static Object[][] validCheckoutInformation() {
        return new Object[][]{
                {new CheckoutInformation("Mai", "Mohamed", "12345")},
                {new CheckoutInformation("Mostafa", "Yaser", "12")},
                {new CheckoutInformation("Test", "User", "99999")},
                {new CheckoutInformation("m", "m", "1")},
                {new CheckoutInformation("Mohamed", "Bishr", "123456")}
        };
    }
}
