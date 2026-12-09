package ru.otus.wishlist.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Page Object for {@code /users}.
 */
public class UsersPage extends BasePage {

    private static final By HEADING = By.xpath("//h2[normalize-space()='Пользователи']");
    private static final By USER_CARDS = By.cssSelector("div.card");

    /**
     * @param driver Selenium WebDriver
     */
    public UsersPage(WebDriver driver) {
        super(driver);
    }

    /**
     * Opens the users directory.
     *
     * @return this page
     */
    public UsersPage openPage() {
        open("/users");
        waitVisible(HEADING);
        return this;
    }

    /**
     * @return {@code true} when the users heading is visible
     */
    public boolean isOpened() {
        return isDisplayed(HEADING);
    }

    /**
     * @return number of user cards currently rendered
     */
    public int getUserCardCount() {
        waitVisible(HEADING);
        return findAll(USER_CARDS).size();
    }
}
