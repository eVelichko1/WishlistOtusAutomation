package ru.otus.wishlist.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Page Object for {@code /register}.
 */
public class RegisterPage extends BasePage {

    private static final By HEADING = By.xpath("//h2[normalize-space()='Регистрация']");
    private static final By USERNAME_INPUT = By.cssSelector("form input[type='text']");
    private static final By EMAIL_INPUT = By.cssSelector("form input[type='email']");
    private static final By PASSWORD_INPUT = By.cssSelector("form input[type='password']");
    private static final By SUBMIT_BUTTON = By.cssSelector("form button[type='submit']");
    private static final By ERROR_ALERT = By.cssSelector("div.alert.alert-danger[role='alert']");

    /**
     * @param driver Selenium WebDriver
     */
    public RegisterPage(WebDriver driver) {
        super(driver);
    }

    /**
     * Opens the registration page.
     *
     * @return this page
     */
    public RegisterPage openPage() {
        open("/register");
        waitVisible(HEADING);
        return this;
    }

    /**
     * @return {@code true} when the registration heading is visible
     */
    public boolean isOpened() {
        return isDisplayed(HEADING);
    }

    /**
     * Registers a new user. On success the SPA navigates to {@code /login}.
     *
     * @param username username
     * @param email    email
     * @param password password
     * @return login page
     */
    public LoginPage register(String username, String email, String password) {
        logger.info("Registering user {}", username);
        clearAndType(waitVisible(USERNAME_INPUT), username);
        clearAndType(driver.findElement(EMAIL_INPUT), email);
        clearAndType(driver.findElement(PASSWORD_INPUT), password);
        waitClickable(SUBMIT_BUTTON).click();
        wait.until(webDriver -> {
            String url = webDriver.getCurrentUrl();
            boolean onLogin = url != null && url.contains("/login");
            boolean hasError = !webDriver.findElements(ERROR_ALERT).isEmpty()
                    && webDriver.findElement(ERROR_ALERT).isDisplayed();
            return onLogin || hasError;
        });
        if (getCurrentUrl().contains("/register")) {
            throw new IllegalStateException("Registration failed: " + getErrorText());
        }
        return new LoginPage(driver);
    }

    /**
     * @return text of the danger alert if present
     */
    public String getErrorText() {
        return waitVisible(ERROR_ALERT).getText().trim();
    }
}
