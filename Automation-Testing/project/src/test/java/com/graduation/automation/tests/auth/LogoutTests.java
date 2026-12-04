package com.graduation.automation.tests.auth;

import com.graduation.automation.data.SauceUser;
import com.graduation.automation.pages.components.SideMenu;
import com.graduation.automation.tests.BaseTest;
import org.testng.annotations.Test;

import static com.graduation.automation.tests.TestGroups.REGRESSION;
import static com.graduation.automation.tests.TestGroups.SMOKE;

public class LogoutTests extends BaseTest {

    @Test(groups = {SMOKE, REGRESSION})
    public void logoutAfterLoginSucceeds() {
        loginAs(SauceUser.STANDARD);

        new SideMenu(driver).logout();

        test.pass("Logout success");
    }
}
