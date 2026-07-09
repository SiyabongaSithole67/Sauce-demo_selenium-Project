package com.saucedemo.constants;

/**
 * AppConstants — Holds all static, non-changing application values.
 *
 * <p>Does NOT hold test data like credentials or expected results —
 * those live in loginData.json and are read via JsonUtils.
 *
 * <p>Holds values that:
 * <ul>
 *   <li>Never change regardless of environment</li>
 *   <li>Are needed across multiple page objects and tests</li>
 *   <li>Are application owned — URLs, messages, titles</li>
 * </ul>
 */
public class AppConstants {

    private AppConstants() {}

    // ── URL Paths ──────────────────────────────────────────────────────────────
    // base URL lives in qa.properties — only paths go here
    public static final String INVENTORY_URL         = "/inventory.html";
    public static final String CART_URL              = "/cart.html";
    public static final String CHECKOUT_URL          = "/checkout-step-one.html";
    public static final String CHECKOUT_OVERVIEW_URL = "/checkout-step-two.html";
    public static final String CHECKOUT_COMPLETE_URL = "/checkout-complete.html";

    // ── Error Messages ─────────────────────────────────────────────────────────
    // these are what we assert against in tests
    public static final String LOCKED_ERROR      = "Epic sadface: Sorry, this user has been locked out.";
    public static final String INVALID_ERROR     = "Epic sadface: Username and password do not match any user in this service";
    public static final String USERNAME_REQUIRED = "Epic sadface: Username is required";
    public static final String PASSWORD_REQUIRED = "Epic sadface: Password is required";

    // ── Page Titles ────────────────────────────────────────────────────────────
    public static final String INVENTORY_TITLE   = "Products";
    public static final String CART_TITLE        = "Your Cart";
    public static final String CHECKOUT_TITLE    = "Checkout: Your Information";
    public static final String COMPLETE_TITLE    = "Checkout: Complete!";

    // ── Order Messages ─────────────────────────────────────────────────────────
    public static final String ORDER_COMPLETE    = "Thank you for your order!";
}