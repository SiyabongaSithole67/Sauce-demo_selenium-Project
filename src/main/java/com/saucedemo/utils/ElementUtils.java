package com.saucedemo.utils;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.Select;

public class ElementUtils {

    // ── Click Actions ──────────────────────────────────────────────────────────

    /**
     * Waits for element to be clickable then clicks it.
     * Use for buttons, links, checkboxes, radio buttons.
     */
    public void click(WebElement element) {
        WaitUtils.waitForClickability(element);
        element.click();
    }

    /**
     * Waits for element to be visible then clears its content.
     * Use before typing into a field that may already have a value.
     */
    public void clearField(WebElement element) {
        WaitUtils.waitForVisibility(element);
        element.clear();
    }

    // ── Input Actions ──────────────────────────────────────────────────────────

    /**
     * Waits for visibility, clears the field, then types the given text.
     * Standard method for filling any input field.
     */
    public void type(WebElement element, String text) {
        WaitUtils.waitForVisibility(element);
        element.clear();
        element.sendKeys(text);
    }

    /**
     * Waits for visibility then types without clearing first.
     * Use when appending to existing field content.
     */
    public void typeWithoutClear(WebElement element, String text) {
        WaitUtils.waitForVisibility(element);
        element.sendKeys(text);
    }

    /**
     * Waits for visibility then sends a keyboard key.
     * Use for Keys.ENTER, Keys.TAB, Keys.ESCAPE etc.
     */
    public void pressKey(WebElement element, Keys key) {
        WaitUtils.waitForVisibility(element);
        element.sendKeys(key);
    }

    // ── Reading Element Data ───────────────────────────────────────────────────

    /**
     * Waits for visibility then returns visible text content.
     * Use for paragraphs, headings, labels, error messages.
     */
    public String getText(WebElement element) {
        WaitUtils.waitForVisibility(element);
        return element.getText();
    }

    /**
     * Waits for visibility then returns the value attribute.
     * Use specifically for input and textarea fields — getText() returns empty for these.
     */
    public String getValue(WebElement element) {
        WaitUtils.waitForVisibility(element);
        return element.getAttribute("value");
    }

    /**
     * Waits for visibility then returns any HTML attribute.
     * Use for href, src, class, placeholder, disabled etc.
     */
    public String getAttribute(WebElement element, String attribute) {
        WaitUtils.waitForVisibility(element);
        return element.getAttribute(attribute);
    }

    /**
     * Waits for visibility then returns a computed CSS property.
     * Use for color, background-color, font-size assertions.
     */
    public String getCssValue(WebElement element, String property) {
        WaitUtils.waitForVisibility(element);
        return element.getCssValue(property);
    }

    // ── Element State ──────────────────────────────────────────────────────────

    /**
     * Returns true if element is visible on screen.
     * Returns false if element is hidden or does not exist in DOM.
     */
    public boolean isDisplayed(WebElement element) {
        try {
            return element.isDisplayed();
        } catch (NoSuchElementException | StaleElementReferenceException e) {
            return false;
        }
    }

    /**
     * Returns true if element is enabled and interactive.
     * Use for buttons that can be in a disabled state.
     */
    public boolean isEnabled(WebElement element) {
        try {
            return element.isEnabled();
        } catch (NoSuchElementException | StaleElementReferenceException e) {
            return false;
        }
    }

    /**
     * Returns true if a checkbox or radio button is selected.
     * Use for asserting toggle element state.
     */
    public boolean isSelected(WebElement element) {
        try {
            return element.isSelected();
        } catch (NoSuchElementException | StaleElementReferenceException e) {
            return false;
        }
    }

    // ── Dropdown Actions ───────────────────────────────────────────────────────

    /**
     * Selects dropdown option by its visible text.
     * Most natural selection — mirrors how a real user reads and picks.
     */
    public void selectByVisibleText(WebElement element, String text) {
        WaitUtils.waitForVisibility(element);
        new Select(element).selectByVisibleText(text);
    }

    /**
     * Selects dropdown option by its HTML value attribute.
     * Use when visible text and HTML value differ.
     */
    public void selectByValue(WebElement element, String value) {
        WaitUtils.waitForVisibility(element);
        new Select(element).selectByValue(value);
    }

    /**
     * Selects dropdown option by its zero-based index position.
     * Use when selecting by position rather than a specific value.
     */
    public void selectByIndex(WebElement element, int index) {
        WaitUtils.waitForVisibility(element);
        new Select(element).selectByIndex(index);
    }

    /**
     * Returns the visible text of the currently selected dropdown option.
     * Use in assertions to verify the correct option is selected.
     */
    public String getSelectedOption(WebElement element) {
        WaitUtils.waitForVisibility(element);
        return new Select(element).getFirstSelectedOption().getText();
    }
}