package ru.otus.wishlist.utils;

import java.util.UUID;

/**
 * Generates unique disposable data for independent UI tests.
 */
public final class TestData {

    private static final String PASSWORD = "Autotest123!";

    private TestData() {
    }

    /**
     * @return unique username for registration
     */
    public static String uniqueUsername() {
        return "autotest_" + shortId();
    }

    /**
     * @return unique email for registration
     */
    public static String uniqueEmail() {
        return "autotest." + shortId() + "@example.com";
    }

    /**
     * @return strong password accepted by the API
     */
    public static String password() {
        return PASSWORD;
    }

    /**
     * @param prefix human-readable prefix
     * @return unique wishlist title
     */
    public static String wishlistTitle(String prefix) {
        return prefix + " " + shortId();
    }

    /**
     * @param prefix human-readable prefix
     * @return unique gift name
     */
    public static String giftName(String prefix) {
        return prefix + " " + shortId();
    }

    private static String shortId() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 12);
    }
}
