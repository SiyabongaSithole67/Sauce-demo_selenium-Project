package com.saucedemo.utils;

import com.saucedemo.constants.FrameworkConstants;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

/**
 * ConfigReader — Reads environment-specific configuration from .properties files.
 *
 * <p>Determines which properties file to load based on the {@code env} system
 * property passed at runtime:
 * <ul>
 *   <li>{@code -Denv=qa}   → loads qa.properties</li>
 *   <li>{@code -Denv=uat}  → loads uat.properties</li>
 *   <li>{@code -Denv=prod} → loads prod.properties</li>
 * </ul>
 *
 * <p>Defaults to {@code qa} if no environment is specified.
 *
 * <p>The properties file is loaded once when the class is first accessed
 * via the static initialiser block — not on every method call.
 *
 * <p>All methods are static — this class is never instantiated.
 *
 * <p><b>Usage:</b>
 * <pre>
 *   String browser = ConfigReader.getBrowser();
 *   String baseUrl = ConfigReader.getBaseUrl();
 * </pre>
 */
public class ConfigReader {

    /**
     * Holds the loaded properties from the selected environment file.
     * Populated once in the static initialiser block.
     */
    private static final Properties properties = new Properties();

    /**
     * Private constructor — prevents instantiation.
     * All methods are static; this class is a utility holder only.
     */
    private ConfigReader() {}

    /**
     * Static initialiser — runs once when the class is first loaded.
     *
     * <p>Reads the {@code env} system property to determine which
     * properties file to load. Defaults to {@code qa} if not set.
     *
     * <p>This means the file is read from disk exactly once per
     * test run — not on every call to a getter method.
     */
    static {
        // Read the env system property — default to qa if not provided
        String env = System.getProperty("env", "qa").toLowerCase().trim();

        // Resolve the correct file path based on the environment
        String configFilePath = null;

        switch (env) {
            case "uat":
                configFilePath = FrameworkConstants.QA_CONFIG;
                break;
//            case "prod":
//                configFilePath = FrameworkConstants.PROD_CONFIG;
//                break;
//            case "qa":
//            default:
//                configFilePath = FrameworkConstants.UAT_CONFIG;
//                break;
        }

        // Load the properties file
        try {
            FileInputStream fis = new FileInputStream(configFilePath);
            properties.load(fis);
            fis.close();
        } catch (IOException e) {
            throw new RuntimeException(
                    "Failed to load config file: " + configFilePath
                            + ". Make sure the file exists at that path.", e
            );
        }
    }

    // ── Private Helper ─────────────────────────────────────────────────────────

    /**
     * Retrieves the value for the given key from the loaded properties.
     *
     * <p>Throws a clear exception if the key is missing rather than
     * returning null and causing a confusing NullPointerException elsewhere.
     *
     * @param key the property key to look up
     * @return the trimmed value associated with the key
     * @throws RuntimeException if the key does not exist in the properties file
     */
    private static String get(String key) {
        String value = properties.getProperty(key);
        if (value == null || value.trim().isEmpty()) {
            throw new RuntimeException(
                    "Key '" + key + "' not found in config file. "
                            + "Make sure it is defined in your .properties file."
            );
        }
        return value.trim();
    }

    // ── Public Getters ─────────────────────────────────────────────────────────

    /**
     * Returns the browser to use for this test run.
     *
     * <p>Value must match a {@link com.saucedemo.drivers.BrowserType} enum name.
     * Example values: {@code CHROME}, {@code FIREFOX}, {@code EDGE}.
     *
     * <p>Used by {@code BaseTest} to create the correct WebDriver via
     * {@code DriverFactory.createDriver(BrowserType.valueOf(getBrowser()))}.
     *
     * @return browser name as an uppercase String
     */
    public static String getBrowser() {
        return get("browser").toUpperCase();
    }

    /**
     * Returns the base URL of the application under test for this environment.
     *
     * <p>Used by {@code BaseTest} to navigate to the application after
     * the WebDriver is created.
     *
     * @return base URL as a String, e.g. {@code https://www.saucedemo.com}
     */
    public static String getBaseUrl() {
        return get("baseUrl");
    }
}