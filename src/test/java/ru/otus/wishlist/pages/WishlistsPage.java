package ru.otus.wishlist.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/**
 * Page Object for {@code /wishlists} (my lists).
 */
public class WishlistsPage extends BasePage {

    private static final By HEADING = By.xpath("//h2[normalize-space()='Мои списки желаний']");
    private static final By CREATE_BUTTON = By.xpath("//button[normalize-space()='Создать новый список']");
    private static final By MODAL = By.cssSelector("div.modal[role='dialog']");
    private static final By MODAL_TITLE_INPUT = By.cssSelector("div.modal[role='dialog'] input[type='text']");
    private static final By MODAL_DESCRIPTION = By.cssSelector("div.modal[role='dialog'] textarea");
    private static final By MODAL_SUBMIT = By.cssSelector("div.modal[role='dialog'] button[type='submit']");

    /**
     * @param driver Selenium WebDriver
     */
    public WishlistsPage(WebDriver driver) {
        super(driver);
    }

    /**
     * Opens my wishlists page (requires auth).
     *
     * @return this page
     */
    public WishlistsPage openPage() {
        open("/wishlists");
        return waitUntilLoaded();
    }

    /**
     * Waits until the page heading is visible.
     *
     * @return this page
     */
    public WishlistsPage waitUntilLoaded() {
        waitVisible(HEADING);
        waitVisible(CREATE_BUTTON);
        return this;
    }

    /**
     * @return {@code true} when the page heading is visible
     */
    public boolean isOpened() {
        return isDisplayed(HEADING);
    }

    /**
     * Creates a new wishlist via the modal dialog.
     *
     * @param title       required title
     * @param description optional description (may be {@code null} or blank)
     * @return this page after the modal closes
     */
    public WishlistsPage createWishlist(String title, String description) {
        logger.info("Creating wishlist '{}'", title);
        waitClickable(CREATE_BUTTON).click();
        waitVisible(MODAL);
        clearAndType(waitVisible(MODAL_TITLE_INPUT), title);
        if (description != null && !description.isBlank()) {
            clearAndType(driver.findElement(MODAL_DESCRIPTION), description);
        }
        waitClickable(MODAL_SUBMIT).click();
        waitInvisible(MODAL);
        waitUntilCardVisible(title);
        return this;
    }

    /**
     * @param title wishlist card title
     * @return {@code true} if a card with the title is present
     */
    public boolean isWishlistPresent(String title) {
        return !findAll(cardByTitle(title)).isEmpty();
    }

    /**
     * Opens a wishlist by clicking "Просмотр" on its card.
     *
     * @param title wishlist title
     * @return detail page
     */
    public WishlistDetailPage openWishlist(String title) {
        logger.info("Opening wishlist '{}'", title);
        WebElement card = waitVisible(cardByTitle(title));
        card.findElement(By.xpath(".//button[normalize-space()='Просмотр']")).click();
        return new WishlistDetailPage(driver).waitUntilLoaded(title);
    }

    /**
     * Deletes a wishlist from the card list (no confirmation).
     *
     * @param title wishlist title
     * @return this page
     */
    public WishlistsPage deleteWishlist(String title) {
        logger.info("Deleting wishlist '{}' from cards", title);
        WebElement card = waitVisible(cardByTitle(title));
        card.findElement(By.xpath(".//button[normalize-space()='Удалить']")).click();
        wait.until(driver -> findAll(cardByTitle(title)).isEmpty());
        return this;
    }

    private void waitUntilCardVisible(String title) {
        waitVisible(cardByTitle(title));
    }

    private By cardByTitle(String title) {
        return By.xpath("//div[contains(@class,'card') and .//*[contains(@class,'card-title')"
                + " and normalize-space()='" + title + "']]");
    }
}
