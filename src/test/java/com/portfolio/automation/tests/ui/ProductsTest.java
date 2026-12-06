package com.portfolio.automation.tests.ui;

import com.portfolio.automation.pages.LoginPage;
import com.portfolio.automation.pages.ProductsPage;
import com.portfolio.automation.tests.base.UiBaseTest;
import org.testng.annotations.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.testng.Assert.assertEquals;

public class ProductsTest extends UiBaseTest {
    @Test(description = "The product catalog can be sorted from lowest to highest price")
    public void sortProductsByPriceAscending() {
        LoginPage loginPage = new LoginPage().open();
        loginPage.login("standard_user", "secret_sauce");

        List<BigDecimal> prices = new ProductsPage().sortByPriceAscendingAndGetPrices();

        assertEquals(prices, prices.stream().sorted().toList(),
                "Product prices should be in ascending order after selecting Price (low to high).");
    }
}
