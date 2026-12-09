package ru.otus.wishlist.pages;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import ru.otus.wishlist.config.ConfigReader;

import java.time.Duration;
import java.util.List;

/**
 * Base Page Object with common waits and navigation helpers.
 */
public abstract class BasePage {

    protected final Logger logger = LogManager.getLogger(getClass());
    protected final WebDriver driver;
    protected final WebDriverWait wait;
    protected final String baseUrl;

    private static final By NAV_BRAND = By.cssSelector("a.navbar-brand");
    private static final By NAV_LOGIN = By.cssSelector("a.nav-link[href='/login']");
    private static final By NAV_REGISTER = By.cssSelector("a.nav-link[href='/register']");
    private static final By NAV_MY_LISTS = By.cssSelector("a.nav-link[href='/wishlists']");
    private static final By NAV_USERS = By.cssSelector("a.nav-link[href='/users']");
    private static final By NAV_LOGOUT = By.xpath("//a[normalize-space()='Выйти']");

    /**
     * Creates a page object bound to the given driver.
     *
     * @param driver Selenium WebDriver
     */
    protected BasePage(WebDriver driver) {
        this.driver = driver;
        ConfigReader config = ConfigReader.getInstance();
        this.baseUrl = config.getBaseUrl();
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(config.getExplicitWaitSeconds()));
    }

    /**
     * Opens an absolute path under the configured base URL.
     *
     * @param path path starting with {@code /}
     */
    public void open(String path) {
        String url = baseUrl + path;
        logger.info("Opening {}", url);
        driver.get(url);
    }

    /**
     * @return current browser URL
     */
    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    /**
     * @return page title from the browser
     */
    public String getPageTitle() {
        return driver.getTitle();
    }

    /**
     * @return navbar brand text
     */
    public String getBrandText() {
        return waitVisible(NAV_BRAND).getText().trim();
    }

    /**
     * Clicks navbar "Войти".
     *
     * @return login page
     */
    public LoginPage clickNavLogin() {
        waitClickable(NAV_LOGIN).click();
        return new LoginPage(driver);
    }

    /**
     * Clicks navbar "Регистрация".
     *
     * @return register page
     */
    public RegisterPage clickNavRegister() {
        waitClickable(NAV_REGISTER).click();
        return new RegisterPage(driver);
    }

    /**
     * Clicks navbar "Мои списки".
     *
     * @return wishlists page
     */
    public WishlistsPage clickNavMyLists() {
        waitClickable(NAV_MY_LISTS).click();
        return new WishlistsPage(driver);
    }

    /**
     * Clicks navbar "Пользователи".
     *
     * @return users page
     */
    public UsersPage clickNavUsers() {
        waitClickable(NAV_USERS).click();
        return new UsersPage(driver);
    }

    /**
     * Clicks navbar "Выйти".
     *
     * @return login page after logout
     */
    public LoginPage clickLogout() {
        waitClickable(NAV_LOGOUT).click();
        return new LoginPage(driver);
    }

    /**
     * @return {@code true} if logout link is visible (user is authenticated)
     */
    public boolean isLoggedIn() {
        try {
            return waitVisible(NAV_LOGOUT).isDisplayed();
        } catch (TimeoutException exception) {
            return false;
        }
    }

    /**
     * Waits until an element is visible.
     *
     * @param locator element locator
     * @return visible element
     */
    protected WebElement waitVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    /**
     * Waits until an element is clickable.
     *
     * @param locator element locator
     * @return clickable element
     */
    protected WebElement waitClickable(By locator) {
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    /**
     * Waits until the URL contains the given fragment.
     *
     * @param fragment URL substring
     */
    protected void waitUrlContains(String fragment) {
        wait.until(ExpectedConditions.urlContains(fragment));
    }

    /**
     * Waits until an element becomes invisible or is removed.
     *
     * @param locator element locator
     */
    protected void waitInvisible(By locator) {
        wait.until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }

    /**
     * Replaces the current input value. Uses Ctrl+A then type (no Delete):
     * emptying a React-controlled number input resets it to {@code 0}.
     *
     * @param element target input
     * @param text    text to type
     */
    protected void clearAndType(WebElement element, String text) {
        element.click();
        new Actions(driver)
                .keyDown(Keys.CONTROL)
                .sendKeys("a")
                .keyUp(Keys.CONTROL)
                .sendKeys(text)
                .perform();
    }

    /**
     * Checks whether a locator matches at least one displayed element within the timeout.
     *
     * @param locator element locator
     * @return {@code true} if found and displayed
     */
    protected boolean isDisplayed(By locator) {
        try {
            return waitVisible(locator).isDisplayed();
        } catch (TimeoutException exception) {
            return false;
        }
    }

    /**
     * Finds all matching elements without waiting.
     *
     * @param locator element locator
     * @return matching elements
     */
    protected List<WebElement> findAll(By locator) {
        return driver.findElements(locator);
    }
}
