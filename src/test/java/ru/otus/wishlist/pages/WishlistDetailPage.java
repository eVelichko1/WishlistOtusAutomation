package ru.otus.wishlist.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/**
 * Page Object for {@code /wishlists/{id}} (wishlist details and gifts).
 */
public class WishlistDetailPage extends BasePage {

    private static final By ADD_GIFT_BUTTON = By.xpath("//button[normalize-space()='Добавить подарок']");
    private static final By DELETE_LIST_BUTTON = By.xpath("//button[normalize-space()='Удалить список']");
    private static final By MODAL = By.cssSelector("div.modal[role='dialog']");
    private static final By MODAL_NAME = By.cssSelector("div.modal[role='dialog'] input[type='text']");
    private static final By MODAL_DESCRIPTION = By.cssSelector("div.modal[role='dialog'] textarea");
    private static final By MODAL_STORE_URL = By.xpath("(//div[@role='dialog']//input[@type='url'])[1]");
    private static final By MODAL_PRICE = By.cssSelector("div.modal[role='dialog'] input[type='number']");
    private static final By MODAL_IMAGE_URL = By.xpath("(//div[@role='dialog']//input[@type='url'])[2]");
    private static final By MODAL_SUBMIT = By.cssSelector("div.modal[role='dialog'] button[type='submit']");

    /**
     * @param driver Selenium WebDriver
     */
    public WishlistDetailPage(WebDriver driver) {
        super(driver);
    }

    /**
     * Waits until the detail page for the given title is ready.
     *
     * @param title wishlist title shown as {@code h2}
     * @return this page
     */
    public WishlistDetailPage waitUntilLoaded(String title) {
        waitVisible(By.xpath("//h2[normalize-space()='" + title + "']"));
        waitVisible(ADD_GIFT_BUTTON);
        return this;
    }

    /**
     * @param title expected heading
     * @return {@code true} if heading is visible
     */
    public boolean isOpened(String title) {
        return isDisplayed(By.xpath("//h2[normalize-space()='" + title + "']"));
    }

    /**
     * Adds a gift. The live API requires a store URL and a price greater than zero
     * (despite UI labels marking both as optional).
     *
     * @param name        gift name
     * @param description gift description
     * @param price       positive price
     * @return this page after the modal closes
     */
    public WishlistDetailPage addGift(String name, String description, int price) {
        return addGift(name, description, "https://example.com/product", price, null);
    }

    /**
     * Adds a gift with optional URLs.
     *
     * @param name        gift name
     * @param description gift description
     * @param storeUrl    optional store URL
     * @param price       positive price
     * @param imageUrl    optional image URL
     * @return this page
     */
    public WishlistDetailPage addGift(String name,
                                      String description,
                                      String storeUrl,
                                      int price,
                                      String imageUrl) {
        logger.info("Adding gift '{}' with price {}", name, price);
        waitClickable(ADD_GIFT_BUTTON).click();
        waitVisible(MODAL);
        clearAndType(waitVisible(MODAL_NAME), name);
        clearAndType(driver.findElement(MODAL_DESCRIPTION), description);
        if (storeUrl != null && !storeUrl.isBlank()) {
            clearAndType(driver.findElement(MODAL_STORE_URL), storeUrl);
        }
        clearAndType(driver.findElement(MODAL_PRICE), String.valueOf(price));
        if (imageUrl != null && !imageUrl.isBlank()) {
            clearAndType(driver.findElement(MODAL_IMAGE_URL), imageUrl);
        }
        waitClickable(MODAL_SUBMIT).click();
        waitInvisible(MODAL);
        waitVisible(giftCardByName(name));
        return this;
    }

    /**
     * @param name gift card title
     * @return {@code true} if gift card is present
     */
    public boolean isGiftPresent(String name) {
        return !findAll(giftCardByName(name)).isEmpty();
    }

    /**
     * Reserves a gift by clicking "Зарезервировать".
     *
     * @param name gift name
     * @return this page
     */
    public WishlistDetailPage reserveGift(String name) {
        logger.info("Reserving gift '{}'", name);
        WebElement card = waitVisible(giftCardByName(name));
        card.findElement(By.xpath(".//button[normalize-space()='Зарезервировать']")).click();
        wait.until(driver -> !findAll(By.xpath(
                "//div[contains(@class,'card') and .//*[contains(@class,'card-title')"
                        + " and normalize-space()='" + name + "']]"
                        + "//button[normalize-space()='Снять резерв']")).isEmpty());
        return this;
    }

    /**
     * @param name gift name
     * @return {@code true} if gift shows reserved state
     */
    public boolean isGiftReserved(String name) {
        return !findAll(By.xpath(
                "//div[contains(@class,'card') and .//*[contains(@class,'card-title')"
                        + " and normalize-space()='" + name + "']]"
                        + "//button[normalize-space()='Снять резерв']")).isEmpty();
    }

    /**
     * Deletes the current wishlist from the detail page.
     * The SPA leaves stale content on the same URL; navigation goes via direct open.
     *
     * @return wishlists page after delete
     */
    public WishlistsPage deleteListAndGoToMyLists() {
        logger.info("Deleting wishlist from detail page");
        waitClickable(DELETE_LIST_BUTTON).click();
        return new WishlistsPage(driver).openPage();
    }

    private By giftCardByName(String name) {
        return By.xpath("//div[contains(@class,'card') and .//*[contains(@class,'card-title')"
                + " and normalize-space()='" + name + "']]");
    }
}
