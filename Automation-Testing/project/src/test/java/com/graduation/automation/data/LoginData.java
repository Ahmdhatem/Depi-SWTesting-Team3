package com.graduation.automation.data;

import org.testng.annotations.DataProvider;

public final class LoginData {

    private LoginData() {
    }

    /** Every demo account except the standard user, which has its own smoke test. */
    @DataProvider(name = "nonStandardUsers")
    public static Object[][] nonStandardUsers() {
        return new Object[][]{
                {SauceUser.LOCKED_OUT},
                {SauceUser.PROBLEM},
                {SauceUser.ERROR},
                {SauceUser.VISUAL}
        };
    }
}
