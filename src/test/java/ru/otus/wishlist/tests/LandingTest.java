package ru.otus.wishlist.tests;

import org.testng.Assert;
import org.testng.annotations.Test;
import ru.otus.wishlist.pages.LoginPage;

/**
 * Critical flow: anonymous user opens the app and lands on login.
 */
public class LandingTest extends BaseTest {

    /**
     * Opening {@code /wishlists/} without a token must redirect to {@code /login}.
     */
    @Test(description = "Анонимный пользователь открывает /wishlists/ и попадает на /login")
    public void anonymousUserIsRedirectedToLogin() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open("/wishlists/");

        Assert.assertTrue(loginPage.isOpened(), "Ожидалась страница входа");
        Assert.assertTrue(loginPage.getCurrentUrl().contains("/login"),
                "URL должен содержать /login, фактический: " + loginPage.getCurrentUrl());
        Assert.assertEquals(loginPage.getPageTitle(), "WishList App");
        Assert.assertEquals(loginPage.getBrandText(), "Список Желаний");
    }
}
