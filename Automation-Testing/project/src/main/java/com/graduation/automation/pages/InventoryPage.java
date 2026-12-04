package com.graduation.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.util.List;
import java.util.stream.Stream;

public class InventoryPage extends BasePage {

    private static final List<By> ADD_TO_CART_BUTTONS = Stream.of(
                    "add-to-cart-sauce-labs-backpack",
                    "add-to-cart-sauce-labs-bike-light",
                    "add-to-cart-sauce-labs-bolt-t-shirt",
                    "add-to-cart-sauce-labs-fleece-jacket",
                    "add-to-cart-sauce-labs-onesie",
                    "add-to-cart-test.allthethings()-t-shirt-(red)")
            .map(By::id)
            .toList();

    public InventoryPage(WebDriver driver) {
        super(driver);
    }

    public void addAllItemsToCart() {
        ADD_TO_CART_BUTTONS.forEach(this::click);
    }
}
