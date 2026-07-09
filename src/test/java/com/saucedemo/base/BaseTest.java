
package com.saucedemo.base;

import com.saucedemo.drivers.BrowserType;
import com.saucedemo.drivers.DriverFactory;
import com.saucedemo.drivers.DriverManager;
import com.saucedemo.utils.ConfigReader;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.openqa.selenium.WebDriver;

/**
 * BaseTest — Base class for all test classes in the framework.
 *
 * <p>Manages the full WebDriver lifecycle for every test:
 * <ul>
 *   <li>{@code @BeforeEach} — creates the driver, stores it in
 *       {@link DriverManager}, and navigates to the base URL</li>
 *   <li>{@code @AfterEach}  — quits the driver and clears the
 *       ThreadLocal to prevent memory leaks</li>
 * </ul>
 *
 * <p>Every test class extends this class to get browser setup
 * and teardown automatically without repeating the logic.
 *
 * <p><b>Usage:</b>
 * <pre>
 *   public class LoginTest extends BaseTest {
 *
 *       {@literal @}Test
 *       void standardUserCanLogin() {
 *           // browser is already open and on the base URL
 *       }
 *   }
 * </pre>
 *
 * <p>Browser and base URL are driven by {@link ConfigReader}
 * which reads from the environment properties file selected
 * via the {@code -Denv} system property (defaults to qa).
 *
 * @see DriverFactory  for browser creation logic
 * @see DriverManager  for ThreadLocal driver storage
 * @see ConfigReader   for environment configuration
 */
public class BaseTest {

    /**
     * Runs before every test method.
     *
     * <p>Reads the browser type from config, creates the WebDriver
     * via {@link DriverFactory}, stores it in {@link DriverManager},
     * and navigates to the base URL of the application under test.
     *
     * <p>By the time the test method runs, the browser is open
     * and sitting on the application — ready to interact.
     */
    @BeforeEach
    void setUp() {
        // Read browser from config and convert to BrowserType enum
        BrowserType browserType = BrowserType.valueOf(ConfigReader.getBrowser());

        // Create the correct WebDriver instance
        WebDriver driver = DriverFactory.createDriver(browserType);

        // Store in ThreadLocal — safe for parallel test execution
        DriverManager.setDriver(driver);

        // Navigate to the application base URL
        DriverManager.getDriver().get(ConfigReader.getBaseUrl());
    }

    /**
     * Runs after every test method — whether it passed or failed.
     *
     * <p>Quits the browser and clears the ThreadLocal via
     * {@link DriverManager#quitDriver()} to prevent memory leaks
     * during parallel test execution.
     */
    @AfterEach
    void tearDown() {
        DriverManager.quitDriver();
    }
}