package com.saucedemo.utils;

import com.saucedemo.constants.TimeoutConstants;
import com.saucedemo.drivers.DriverManager;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class WaitUtils {

    // always get driver from DriverManager
    private static WebDriverWait getWait(int seconds) {
        return new WebDriverWait(DriverManager.getDriver(), Duration.ofSeconds(seconds));
    }
    // wait until element is visible
    public static WebElement waitForVisibility(WebElement element) {
        return getWait(TimeoutConstants.EXPLICIT_WAIT).until(ExpectedConditions.visibilityOf(element));
    }

    // wait until element is clickable
    public static WebElement waitForClickability(WebElement element) {
        return getWait(TimeoutConstants.EXPLICIT_WAIT).until(ExpectedConditions.elementToBeClickable(element));
    }

    // wait until element disappears
    public static void waitForInvisibility(WebElement element) {
        getWait(TimeoutConstants.EXPLICIT_WAIT).until(ExpectedConditions.invisibilityOf(element));
    }

    // wait for URL to contain a string
    public static void waitForUrlToContain(String url) {
        getWait(TimeoutConstants.EXPLICIT_WAIT).until(ExpectedConditions.urlContains(url));
    }

    // wait with a custom timeout for special cases
    public static WebElement waitForVisibility(WebElement element, int seconds) {
        return getWait(seconds).until(ExpectedConditions.visibilityOf(element));
    }
}