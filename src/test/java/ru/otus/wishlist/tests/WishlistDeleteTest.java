package ru.otus.wishlist.tests;

import org.testng.Assert;
import org.testng.annotations.Test;
import ru.otus.wishlist.pages.WishlistDetailPage;
import ru.otus.wishlist.pages.WishlistsPage;
import ru.otus.wishlist.utils.TestData;

/**
 * Critical flow: delete a wishlist (UI has no edit; delete is the available mutation).
 */
public class WishlistDeleteTest extends BaseTest {

    /**
     * Creates a wishlist, opens it, deletes via detail page, verifies absence on my lists.
     */
    @Test(description = "Удаление списка желаний")
    public void deleteWishlistFromDetailPage() {
        WishlistsPage wishlistsPage = registerAndLogin();

        String title = TestData.wishlistTitle("Удаление");
        wishlistsPage.createWishlist(title, "Будет удалён");
        Assert.assertTrue(wishlistsPage.isWishlistPresent(title));

        WishlistDetailPage detailPage = wishlistsPage.openWishlist(title);
        Assert.assertTrue(detailPage.isOpened(title));

        wishlistsPage = detailPage.deleteListAndGoToMyLists();
        Assert.assertFalse(wishlistsPage.isWishlistPresent(title),
                "Удалённый список не должен отображаться на /wishlists");
    }
}
