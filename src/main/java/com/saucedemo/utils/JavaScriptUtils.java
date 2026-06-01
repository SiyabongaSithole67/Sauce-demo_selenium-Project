package com.saucedemo.utils;


import com.saucedemo.drivers.DriverManager;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;

public class JavaScriptUtils {

    private JavascriptExecutor getJs() {
        return (JavascriptExecutor) DriverManager.getDriver();
    }

    // Click via JS — useful when normal click is blocked or intercepted
    public void jsClick(WebElement element) {
        getJs().executeScript("arguments[0].click();", element);
    }

    // Scroll element into view
    public void scrollToElement(WebElement element) {
        getJs().executeScript("arguments[0].scrollIntoView(true);", element);
    }

    // Scroll to top of page
    public void scrollToTop() {
        getJs().executeScript("window.scrollTo(0, 0);");
    }

    // Scroll to bottom of page
    public void scrollToBottom() {
        getJs().executeScript("window.scrollTo(0, document.body.scrollHeight);");
    }

    // Highlight element — useful for debugging
    public void highlightElement(WebElement element) {
        getJs().executeScript("arguments[0].style.border='3px solid red';", element);
    }

    // Get page title via JS
    public String getPageTitle() {
        return (String) getJs().executeScript("return document.title;");
    }
}
