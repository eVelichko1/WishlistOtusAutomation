package ru.otus.wishlist.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

/**
 * Retries a failed TestNG method once to absorb intermittent live-API latency.
 */
public class RetryAnalyzer implements IRetryAnalyzer {

    private static final Logger LOGGER = LogManager.getLogger(RetryAnalyzer.class);
    private static final int MAX_RETRIES = 1;
    private int attempt;

    /**
     * @param result failed test result
     * @return {@code true} when the test should be re-executed
     */
    @Override
    public boolean retry(ITestResult result) {
        if (attempt < MAX_RETRIES) {
            attempt++;
            LOGGER.warn("Retrying {} (attempt {}/{})",
                    result.getMethod().getMethodName(), attempt, MAX_RETRIES);
            return true;
        }
        return false;
    }
}
