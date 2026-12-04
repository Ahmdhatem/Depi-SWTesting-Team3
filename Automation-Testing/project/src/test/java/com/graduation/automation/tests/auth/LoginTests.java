package com.graduation.automation.tests.auth;

import com.graduation.automation.data.LoginData;
import com.graduation.automation.data.SauceUser;
import com.graduation.automation.pages.LoginPage;
import com.graduation.automation.tests.BaseTest;
import org.testng.annotations.Test;

import static com.graduation.automation.tests.TestGroups.REGRESSION;
import static com.graduation.automation.tests.TestGroups.SMOKE;

public class LoginTests extends BaseTest {

    private static final String LOGIN_ERROR_PREFIX = "Epic sadface";
    private static final String BLANK_VALUE = "   ";

    @Test(groups = {SMOKE, REGRESSION})
    public void loginWithStandardUserSucceeds() {
        test.info("Valid login test");

        loginAs(SauceUser.STANDARD);

        test.pass("Login success");
    }

    @Test(groups = REGRESSION, dataProvider = "nonStandardUsers", dataProviderClass = LoginData.class)
    public void loginWithNonStandardUserCompletesAttempt(SauceUser user) {
        loginAs(user);

        test.pass("Login executed");
    }

    @Test(groups = REGRESSION)
    public void loginWithBlankPasswordShowsErrorMessage() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.login("secret_sauce", BLANK_VALUE);

        recordCheckpoint("login_empty_password", loginPage.isErrorMessageDisplayed(LOGIN_ERROR_PREFIX));
    }

    @Test(groups = REGRESSION)
    public void loginWithBlankUsernameShowsErrorMessage() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.login(BLANK_VALUE, "standard_user");

        recordCheckpoint("login_empty_username", loginPage.isErrorMessageDisplayed(LOGIN_ERROR_PREFIX));
    }
}
