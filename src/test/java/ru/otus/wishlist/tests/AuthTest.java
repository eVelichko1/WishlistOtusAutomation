package ru.otus.wishlist.tests;

import org.testng.Assert;
import org.testng.annotations.Test;
import ru.otus.wishlist.pages.LoginPage;
import ru.otus.wishlist.pages.RegisterPage;
import ru.otus.wishlist.pages.WishlistsPage;
import ru.otus.wishlist.utils.RetryAnalyzer;
import ru.otus.wishlist.utils.TestData;

/**
 * Critical flow: registration and login.
 */
public class AuthTest extends BaseTest {

    /**
     * Registers a unique user, then logs in and sees "Мои списки желаний".
     */
    @Test(description = "Регистрация нового пользователя и успешный вход",
            retryAnalyzer = RetryAnalyzer.class)
    public void registerAndLoginSuccessfully() {
        String username = TestData.uniqueUsername();
        String email = TestData.uniqueEmail();
        String password = TestData.password();

        RegisterPage registerPage = new RegisterPage(driver).openPage();
        Assert.assertTrue(registerPage.isOpened(), "Страница регистрации не открылась");

        LoginPage loginPage = registerPage.register(username, email, password);
        Assert.assertTrue(loginPage.isOpened(), "После регистрации ожидался /login");

        WishlistsPage wishlistsPage = loginPage.loginAs(username, password);
        Assert.assertTrue(wishlistsPage.isOpened(), "После входа ожидались 'Мои списки желаний'");
        Assert.assertTrue(wishlistsPage.isLoggedIn(), "В навбаре должна быть ссылка 'Выйти'");
    }
}
