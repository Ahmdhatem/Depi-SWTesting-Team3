package com.graduation.automation.pages.components;

import com.graduation.automation.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** The burger menu available on every page after login. */
public class SideMenu extends BasePage {

    private static final By MENU_BUTTON = By.id("react-burger-menu-btn");
    private static final By LOGOUT_LINK = By.id("logout_sidebar_link");

    public SideMenu(WebDriver driver) {
        super(driver);
    }

    public void openMenu() {
        click(MENU_BUTTON);
    }

    public void logout() {
        openMenu();
        click(LOGOUT_LINK);
    }
}
