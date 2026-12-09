package ru.otus.wishlist.tests;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import ru.otus.wishlist.config.ConfigReader;
import ru.otus.wishlist.driver.DriverFactory;
import ru.otus.wishlist.pages.LoginPage;
import ru.otus.wishlist.pages.RegisterPage;
import ru.otus.wishlist.pages.WishlistsPage;
import ru.otus.wishlist.utils.TestData;

/**
 * Common TestNG lifecycle: creates and quits WebDriver per test method.
 */
public abstract class BaseTest {

    protected final Logger logger = LogManager.getLogger(getClass());
    protected WebDriver driver;
    protected ConfigReader config;

    /**
     * Starts a fresh browser session before each test.
     */
    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        config = ConfigReader.getInstance();
        logger.info("=== Starting test ===");
        driver = DriverFactory.createDriver();
    }

    /**
     * Quits the browser after each test.
     */
    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            logger.info("=== Closing browser ===");
            driver.quit();
            driver = null;
        }
    }

    /**
     * Registers a unique user and logs in. Retries once with fresh credentials
     * if the shared registration API rejects the first attempt.
     *
     * @return authenticated wishlists page
     */
    protected WishlistsPage registerAndLogin() {
        RuntimeException lastError = null;
        for (int attempt = 1; attempt <= 2; attempt++) {
            String username = TestData.uniqueUsername();
            String email = TestData.uniqueEmail();
            String password = TestData.password();
            logger.info("Provisioning disposable user {} (attempt {})", username, attempt);
            try {
                new RegisterPage(driver)
                        .openPage()
                        .register(username, email, password);
                return new LoginPage(driver).loginAs(username, password);
            } catch (RuntimeException exception) {
                lastError = exception;
                logger.warn("Registration/login attempt {} failed: {}",
                        attempt, exception.getMessage());
            }
        }
        throw lastError;
    }
}
