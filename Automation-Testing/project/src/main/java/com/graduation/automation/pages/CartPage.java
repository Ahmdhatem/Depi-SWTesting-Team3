package com.graduation.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class CartPage extends BasePage {

    private static final By CART_LINK = By.className("shopping_cart_link");
    private static final By CHECKOUT_BUTTON = By.id("checkout");

    public CartPage(WebDriver driver) {
        super(driver);
    }

    public void openCart() {
        click(CART_LINK);
    }

    public void proceedToCheckout() {
        click(CHECKOUT_BUTTON);
    }
}
