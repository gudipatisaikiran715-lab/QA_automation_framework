package com.portfolio.automation.tests.ui;

import com.portfolio.automation.pages.LoginPage;
import com.portfolio.automation.pages.ProductsPage;
import com.portfolio.automation.pages.CartPage;
import com.portfolio.automation.pages.CheckoutOverviewPage;
import com.portfolio.automation.pages.CheckoutPage;
import com.portfolio.automation.tests.base.UiBaseTest;
import org.testng.annotations.Test;

import java.util.List;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

public class LoginTest extends UiBaseTest {
    @Test(description = "A standard demo user can sign in and see the product list")
    public void standardUserCanLogIn() {
        LoginPage loginPage = new LoginPage().open();
        loginPage.login("standard_user", "secret_sauce");

        ProductsPage productsPage = new ProductsPage();
        assertTrue(productsPage.isLoaded(), "The inventory page should be displayed after login.");
        assertEquals(productsPage.title(), "Products");
    }

    @Test(description = "An invalid password displays a clear login error")
    public void invalidPasswordShowsError() {
        LoginPage loginPage = new LoginPage().open();
        loginPage.login("standard_user", "incorrect_password");

        assertTrue(loginPage.errorMessage().contains("Username and password do not match"),
                "The page should explain why authentication failed.");
    }

    @Test(description = "A standard user can add a product to the cart and review checkout")
    public void standardUserCanReviewCheckout() {
        LoginPage loginPage = new LoginPage().open();
        loginPage.login("standard_user", "secret_sauce");

        ProductsPage productsPage = new ProductsPage();
        productsPage.addBackpackToCart();
        assertEquals(productsPage.cartCount(), "1");

        CartPage cartPage = productsPage.openCart();
        assertEquals(cartPage.itemNames(), List.of("Sauce Labs Backpack"));

        CheckoutPage checkoutPage = cartPage.checkout();
        CheckoutOverviewPage overviewPage =
                checkoutPage.enterCustomerInformation("Portfolio", "Tester", "12345");
        assertEquals(overviewPage.itemNames(), List.of("Sauce Labs Backpack"));
        assertTrue(overviewPage.totalLabel().contains("$"), "The order summary should show a total.");
    }
}
