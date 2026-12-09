package ru.otus.wishlist.driver;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.MutableCapabilities;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.RemoteWebDriver;
import ru.otus.wishlist.config.ConfigReader;

import java.net.MalformedURLException;
import java.net.URI;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

/**
 * Creates and configures {@link WebDriver} instances for local and remote execution.
 * Browser binaries are resolved via WebDriverManager.
 */
public final class DriverFactory {

    private static final Logger LOGGER = LogManager.getLogger(DriverFactory.class);

    private DriverFactory() {
    }

    /**
     * Creates a WebDriver according to {@link ConfigReader} settings.
     *
     * @return configured {@link WebDriver}
     */
    public static WebDriver createDriver() {
        ConfigReader config = ConfigReader.getInstance();
        String browser = config.getBrowser();
        boolean headless = config.isHeadless();
        boolean remote = config.isRemote();

        LOGGER.info("Creating WebDriver: browser={}, headless={}, remote={}",
                browser, headless, remote);

        MutableCapabilities options = createOptions(browser, headless);
        WebDriver driver;
        if (remote) {
            driver = createRemoteDriver(config.getRemoteUrl(), options);
        } else {
            driver = createLocalDriver(browser, options);
        }

        driver.manage().timeouts().implicitlyWait(Duration.ZERO);
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(60));
        // Keep width >= 992px so Bootstrap navbar links stay visible (not collapsed).
        driver.manage().window().setSize(new Dimension(1920, 1080));
        return driver;
    }

    private static MutableCapabilities createOptions(String browser, boolean headless) {
        switch (browser) {
            case "firefox":
                FirefoxOptions firefoxOptions = new FirefoxOptions();
                if (headless) {
                    firefoxOptions.addArguments("-headless");
                }
                return firefoxOptions;
            case "chrome":
            default:
                if (!"chrome".equals(browser)) {
                    LOGGER.warn("Unknown browser '{}', falling back to chrome", browser);
                }
                ChromeOptions chromeOptions = new ChromeOptions();
                if (headless) {
                    chromeOptions.addArguments("--headless=new");
                }
                chromeOptions.addArguments(
                        "--window-size=1920,1080",
                        "--no-sandbox",
                        "--disable-dev-shm-usage",
                        "--disable-gpu",
                        "--lang=ru-RU"
                );
                Map<String, Object> prefs = new HashMap<>();
                prefs.put("intl.accept_languages", "ru-RU,ru");
                chromeOptions.setExperimentalOption("prefs", prefs);
                return chromeOptions;
        }
    }

    private static WebDriver createLocalDriver(String browser, MutableCapabilities options) {
        if ("firefox".equals(browser)) {
            WebDriverManager.firefoxdriver().setup();
            return new FirefoxDriver((FirefoxOptions) options);
        }
        WebDriverManager.chromedriver().setup();
        return new ChromeDriver((ChromeOptions) options);
    }

    private static WebDriver createRemoteDriver(String remoteUrl, MutableCapabilities options) {
        try {
            LOGGER.info("Connecting to remote WebDriver at {}", remoteUrl);
            return new RemoteWebDriver(URI.create(remoteUrl).toURL(), options);
        } catch (MalformedURLException exception) {
            throw new IllegalArgumentException("Invalid remoteUrl: " + remoteUrl, exception);
        }
    }
}
