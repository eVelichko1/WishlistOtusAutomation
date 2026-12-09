package ru.otus.wishlist.tests;

import org.testng.Assert;
import org.testng.annotations.Test;
import ru.otus.wishlist.pages.WishlistDetailPage;
import ru.otus.wishlist.pages.WishlistsPage;
import ru.otus.wishlist.utils.TestData;

/**
 * Critical flow: add a gift (wish item) to a wishlist; optional reserve.
 */
public class GiftTest extends BaseTest {

    /**
     * Creates a list, adds a gift with price &gt; 0, optionally reserves it, then cleans up.
     */
    @Test(description = "Добавление подарка в список и резервирование")
    public void addGiftToWishlistAndReserve() {
        WishlistsPage wishlistsPage = registerAndLogin();

        String listTitle = TestData.wishlistTitle("Подарки");
        String giftName = TestData.giftName("Подарок");
        String giftDescription = "Описание подарка для автотеста";

        wishlistsPage.createWishlist(listTitle, "Список для подарков");
        WishlistDetailPage detailPage = wishlistsPage.openWishlist(listTitle);

        detailPage.addGift(giftName, giftDescription, 1999);
        Assert.assertTrue(detailPage.isGiftPresent(giftName),
                "Подарок '" + giftName + "' должен появиться в списке");

        detailPage.reserveGift(giftName);
        Assert.assertTrue(detailPage.isGiftReserved(giftName),
                "Подарок должен быть зарезервирован");

        // cleanup via card delete on my lists
        wishlistsPage = detailPage.clickNavMyLists().waitUntilLoaded();
        wishlistsPage.deleteWishlist(listTitle);
        Assert.assertFalse(wishlistsPage.isWishlistPresent(listTitle));
    }
}
