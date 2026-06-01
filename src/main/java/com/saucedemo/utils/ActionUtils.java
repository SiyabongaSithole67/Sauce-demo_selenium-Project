package com.saucedemo.utils;

import com.saucedemo.drivers.DriverManager;
import org.checkerframework.checker.units.qual.A;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;

import java.sql.Driver;

/**
 * ActionUtils — Wrapper around Selenium's {@link Actions} class.
 *
 * <p>Handles all user gesture simulations that go beyond standard element
 * interactions — mouse movements, drag and drop, hover, and keyboard combinations.
 *
 * <p>Every method in this class:
 * <ul>
 *   <li>Waits for the element to be ready via {@link WaitUtils} before acting</li>
 *   <li>Builds an {@link Actions} chain and fires it with {@code .perform()}</li>
 *   <li>Gets a fresh {@link Actions} instance per call via {@link #getActions()}</li>
 * </ul>
 *
 * <p>Used by page objects through {@code BasePage} — never called directly from tests.
 *
 * @see ElementUtils  for standard WebElement interactions
 * @see JavaScriptUtils for JavaScript executor interactions
 * @see WaitUtils for explicit wait strategies
 */
public class ActionUtils {

    /**
     * Creates and returns a fresh {@link Actions} instance using the current
     * thread's WebDriver from {@link DriverManager}.
     *
     * <p>Called internally by every method in this class.
     * A fresh instance is created per call to avoid state carrying over
     * between separate gesture operations.
     *
     * @return a new {@link Actions} instance bound to the current driver
     */


    private Actions getActions() {

        return new Actions(DriverManager.getDriver());
    }

    // ── Click Gestures ─────────────────────────────────────────────────────────

    /**
     * Simulates a double click on the given element.
     *
     * <p>Waits for the element to be clickable before performing the gesture.
     *
     * <p><b>Use for:</b> text selection, opening items in file managers,
     * or any UI component that responds to a double click event.
     *
     * @param element the {@link WebElement} to double click
     */
    public void doubleClick(WebElement element) {
        WaitUtils.waitForClickability(element);
        getActions()
                .doubleClick(element)
                .perform();
    }

    /**
     * Simulates a right mouse button click on the given element.
     *
     * <p>Waits for the element to be clickable before performing the gesture.
     * Opens the browser or application context menu on the element.
     *
     * <p><b>Use for:</b> testing context menus that appear on right click.
     *
     * @param element the {@link WebElement} to right click
     */
    public void rightClick(WebElement element) {
        WaitUtils.waitForClickability(element);
        getActions()
                .contextClick(element)
                .perform();
    }

    // ── Mouse Movement ─────────────────────────────────────────────────────────

    /**
     * Moves the mouse cursor over the given element without clicking.
     *
     * <p>Waits for the element to be visible before performing the gesture.
     *
     * <p><b>Use for:</b> navigation menus that only appear when the mouse
     * is over a parent element, or tooltips that appear on hover.
     *
     * @param element the {@link WebElement} to hover over
     */
    public void hover(WebElement element) {
        WaitUtils.waitForVisibility(element);
        getActions()
                .moveToElement(element)
                .perform();
    }

    /**
     * Hovers over one element to reveal a second element, then clicks it.
     *
     * <p>Waits for the hover element to be visible before performing the gesture.
     * The click target is expected to become interactable after the hover.
     *
     * <p><b>Use for:</b> navigation dropdowns — hover a parent nav item to open
     * the dropdown, then click an option inside that dropdown.
     *
     * @param elementToHover  the {@link WebElement} to move the mouse over
     * @param elementToClick  the {@link WebElement} revealed by the hover to click
     */
    public void hoverAndClick(WebElement elementToHover, WebElement elementToClick) {
        WaitUtils.waitForVisibility(elementToHover);
        getActions()
                .moveToElement(elementToHover)
                .click(elementToClick)
                .perform();
    }

    /**
     * Moves the mouse to the given element then offsets by the specified pixels.
     *
     * <p>Waits for the element to be visible before performing the gesture.
     * The offset is relative to the centre of the element:
     * <ul>
     *   <li>Positive {@code xOffset} moves right, negative moves left</li>
     *   <li>Positive {@code yOffset} moves down, negative moves up</li>
     * </ul>
     *
     * <p><b>Use for:</b> precise mouse positioning on canvas elements,
     * custom sliders, or interactive map components.
     *
     * @param element  the {@link WebElement} to move the mouse to
     * @param xOffset  horizontal offset in pixels from the element centre
     * @param yOffset  vertical offset in pixels from the element centre
     */
    public void moveByOffset(WebElement element, int xOffset, int yOffset) {
        WaitUtils.waitForVisibility(element);
        getActions()
                .moveToElement(element, xOffset, yOffset)
                .perform();
    }

    // ── Drag and Drop ──────────────────────────────────────────────────────────

    /**
     * Clicks and holds the source element, drags it to the target element,
     * then releases the mouse button.
     *
     * <p>Waits for the source element to be visible before performing the gesture.
     *
     * <p><b>Use for:</b> sortable lists, kanban boards, file upload drop zones,
     * or any drag-and-drop UI component with a defined target.
     *
     * @param source  the {@link WebElement} to drag
     * @param target  the {@link WebElement} to drop onto
     */
    public void dragAndDrop(WebElement source, WebElement target) {
        WaitUtils.waitForVisibility(source);
        getActions()
                .dragAndDrop(source, target)
                .perform();
    }

    /**
     * Clicks and holds the source element, moves it by the given pixel offset,
     * then releases the mouse button.
     *
     * <p>Waits for the source element to be visible before performing the gesture.
     * Use this when there is no specific target element to drop onto.
     *
     * <p><b>Use for:</b> range sliders, resizable panels, or canvas interactions
     * where movement is measured in pixels rather than targeting another element.
     *
     * @param source   the {@link WebElement} to drag
     * @param xOffset  horizontal distance in pixels to drag (positive = right)
     * @param yOffset  vertical distance in pixels to drag (positive = down)
     */
    public void dragAndDropByOffset(WebElement source, int xOffset, int yOffset) {
        WaitUtils.waitForVisibility(source);
        getActions()
                .dragAndDropBy(source, xOffset, yOffset)
                .perform();
    }

    /**
     * Presses and holds the mouse button down on the given element without releasing.
     *
     * <p>Waits for the element to be visible before performing the gesture.
     *
     * <p><b>Use for:</b> starting a manual drag sequence when the built-in
     * {@link #dragAndDrop} method does not work as expected on a specific component.
     *
     * <p><b>Important:</b> always follow this with {@link #release(WebElement)}
     * to complete the sequence — leaving the mouse button held causes
     * all subsequent interactions to behave unexpectedly.
     *
     * @param element the {@link WebElement} to click and hold
     */
    public void clickAndHold(WebElement element) {
        WaitUtils.waitForVisibility(element);
        getActions()
                .clickAndHold(element)
                .perform();
    }

    /**
     * Releases the held mouse button on the given target element.
     *
     * <p><b>Use for:</b> completing a manual drag sequence started
     * with {@link #clickAndHold(WebElement)}.
     *
     * <p><b>Important:</b> always pair with {@link #clickAndHold(WebElement)} —
     * calling release without a prior hold has no effect.
     *
     * @param element the {@link WebElement} to release the mouse button on
     */
    public void release(WebElement element) {
        getActions()
                .release(element)
                .perform();
    }

    // ── Keyboard Gestures ──────────────────────────────────────────────────────

    /**
     * Presses and holds the given modifier key globally on the page.
     *
     * <p><b>Use for:</b> keyboard shortcuts — {@link Keys#SHIFT}, {@link Keys#CONTROL},
     * {@link Keys#ALT} — applied to the whole page rather than a specific element.
     *
     * <p><b>Important:</b> always follow with {@link #keyUp(Keys)} to release
     * the key — leaving a modifier held causes all subsequent interactions
     * to behave as if the key is continuously pressed.
     *
     * @param key the modifier {@link Keys} to press and hold
     */
    public void keyDown(Keys key) {
        getActions()
                .keyDown(key)
                .perform();
    }

    /**
     * Releases a modifier key previously held with {@link #keyDown(Keys)}.
     *
     * <p><b>Important:</b> always pair with {@link #keyDown(Keys)} —
     * never leave a modifier key in a held state.
     *
     * @param key the modifier {@link Keys} to release
     */
    public void keyUp(Keys key) {
        getActions()
                .keyUp(key)
                .perform();
    }

    /**
     * Focuses the given element then presses and holds the modifier key on it.
     *
     * <p>Waits for the element to be visible before performing the gesture.
     *
     * <p><b>Use for:</b> keyboard shortcuts that must apply to a specific
     * focused element rather than the whole page — for example,
     * {@link Keys#SHIFT} + click for multi-select within a list component.
     *
     * <p><b>Important:</b> always follow with {@link #keyUp(WebElement, Keys)}
     * to release the key from the element.
     *
     * @param element the {@link WebElement} to focus and apply the key to
     * @param key     the modifier {@link Keys} to press and hold
     */
    public void keyDown(WebElement element, Keys key) {
        WaitUtils.waitForVisibility(element);
        getActions()
                .keyDown(element, key)
                .perform();
    }

    /**
     * Releases a modifier key from the given focused element.
     *
     * <p>Waits for the element to be visible before performing the gesture.
     *
     * <p><b>Important:</b> always pair with {@link #keyDown(WebElement, Keys)} —
     * never leave a modifier key in a held state on an element.
     *
     * @param element the {@link WebElement} to release the key from
     * @param key     the modifier {@link Keys} to release
     */
    public void keyUp(WebElement element, Keys key) {
        WaitUtils.waitForVisibility(element);
        getActions()
                .keyUp(element, key)
                .perform();
    }
}