package ru.otus.wishlist.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Page Object for {@code /login}.
 */
public class LoginPage extends BasePage {

    private static final By HEADING = By.xpath("//h2[normalize-space()='Вход в систему']");
    private static final By USERNAME_INPUT = By.cssSelector("form input[type='text']");
    private static final By PASSWORD_INPUT = By.cssSelector("form input[type='password']");
    private static final By SUBMIT_BUTTON = By.cssSelector("form button[type='submit']");
    private static final By ERROR_ALERT = By.cssSelector("div.alert.alert-danger[role='alert']");

    /**
     * @param driver Selenium WebDriver
     */
    public LoginPage(WebDriver driver) {
        super(driver);
    }

    /**
     * Opens the login page directly.
     *
     * @return this page
     */
    public LoginPage openPage() {
        open("/login");
        waitVisible(HEADING);
        return this;
    }

    /**
     * @return {@code true} when the login heading is visible
     */
    public boolean isOpened() {
        return isDisplayed(HEADING);
    }

    /**
     * Fills credentials and submits the form.
     *
     * @param username username
     * @param password password
     * @return wishlists page on success
     */
    public WishlistsPage loginAs(String username, String password) {
        logger.info("Logging in as {}", username);
        waitVisible(USERNAME_INPUT).clear();
        driver.findElement(USERNAME_INPUT).sendKeys(username);
        driver.findElement(PASSWORD_INPUT).clear();
        driver.findElement(PASSWORD_INPUT).sendKeys(password);
        waitClickable(SUBMIT_BUTTON).click();
        waitUrlContains("/wishlists");
        return new WishlistsPage(driver).waitUntilLoaded();
    }

    /**
     * Attempts login expecting an error alert.
     *
     * @param username username
     * @param password password
     * @return this page
     */
    public LoginPage loginExpectingError(String username, String password) {
        logger.info("Logging in with invalid credentials as {}", username);
        waitVisible(USERNAME_INPUT).clear();
        driver.findElement(USERNAME_INPUT).sendKeys(username);
        driver.findElement(PASSWORD_INPUT).clear();
        driver.findElement(PASSWORD_INPUT).sendKeys(password);
        waitClickable(SUBMIT_BUTTON).click();
        waitVisible(ERROR_ALERT);
        return this;
    }

    /**
     * @return text of the danger alert
     */
    public String getErrorText() {
        return waitVisible(ERROR_ALERT).getText().trim();
    }
}
