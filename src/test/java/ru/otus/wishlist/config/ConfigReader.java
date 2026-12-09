package ru.otus.wishlist.config;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.util.Objects;
import java.util.Properties;

/**
 * Loads test configuration from {@code config.properties} and optional system properties.
 * System properties override file values (useful for Maven {@code -D} flags).
 */
public final class ConfigReader {

    private static final Logger LOGGER = LogManager.getLogger(ConfigReader.class);
    private static final String RESOURCE = "config.properties";
    private static final ConfigReader INSTANCE = new ConfigReader();

    private final Properties properties = new Properties();

    private ConfigReader() {
        try (InputStream stream = Thread.currentThread()
                .getContextClassLoader()
                .getResourceAsStream(RESOURCE)) {
            if (stream == null) {
                throw new IllegalStateException("Resource not found: " + RESOURCE);
            }
            properties.load(stream);
            LOGGER.info("Loaded configuration from {}", RESOURCE);
        } catch (IOException exception) {
            throw new IllegalStateException("Failed to load " + RESOURCE, exception);
        }
    }

    /**
     * Returns the singleton configuration reader.
     *
     * @return shared {@link ConfigReader} instance
     */
    public static ConfigReader getInstance() {
        return INSTANCE;
    }

    /**
     * Returns a property value. System property (if set and non-blank) wins over file value.
     *
     * @param key property key
     * @return resolved value or empty string
     */
    public String get(String key) {
        String systemValue = System.getProperty(key);
        if (systemValue != null && !systemValue.isBlank()) {
            return systemValue.trim();
        }
        return Objects.toString(properties.getProperty(key), "").trim();
    }

    /**
     * @return application base URL without trailing slash
     */
    public String getBaseUrl() {
        String url = get("baseUrl");
        if (url.endsWith("/")) {
            return url.substring(0, url.length() - 1);
        }
        return url;
    }

    /**
     * @return browser name ({@code chrome} or {@code firefox})
     */
    public String getBrowser() {
        String browser = get("browser");
        return browser.isEmpty() ? "chrome" : browser.toLowerCase();
    }

    /**
     * @return {@code true} when headless mode is enabled
     */
    public boolean isHeadless() {
        return Boolean.parseBoolean(get("headless"));
    }

    /**
     * @return remote WebDriver URL or empty string for local driver
     */
    public String getRemoteUrl() {
        return get("remoteUrl");
    }

    /**
     * @return whether RemoteWebDriver should be used
     */
    public boolean isRemote() {
        return !getRemoteUrl().isEmpty();
    }

    /**
     * @return explicit wait timeout in seconds
     */
    public int getExplicitWaitSeconds() {
        String value = get("explicitWaitSeconds");
        if (value.isEmpty()) {
            return 20;
        }
        return Integer.parseInt(value);
    }
}
