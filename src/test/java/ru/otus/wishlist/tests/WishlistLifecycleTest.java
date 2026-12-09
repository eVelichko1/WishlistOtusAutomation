package ru.otus.wishlist.tests;

import org.testng.Assert;
import org.testng.annotations.Test;
import ru.otus.wishlist.pages.WishlistsPage;
import ru.otus.wishlist.utils.TestData;

/**
 * Critical flow: create a wishlist.
 */
public class WishlistLifecycleTest extends BaseTest {

    /**
     * Authenticated user creates a wishlist and sees it in the card grid.
     */
    @Test(description = "Создание нового списка желаний")
    public void createWishlist() {
        WishlistsPage wishlistsPage = registerAndLogin();

        String title = TestData.wishlistTitle("Список");
        String description = "Описание автотеста " + title;

        wishlistsPage.createWishlist(title, description);

        Assert.assertTrue(wishlistsPage.isWishlistPresent(title),
                "Карточка списка '" + title + "' должна отображаться");

        // cleanup
        wishlistsPage.deleteWishlist(title);
        Assert.assertFalse(wishlistsPage.isWishlistPresent(title),
                "Список должен быть удалён после cleanup");
    }
}
