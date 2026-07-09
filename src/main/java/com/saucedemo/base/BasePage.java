package com.saucedemo.base;

import com.saucedemo.utils.ElementUtils;
import com.saucedemo.utils.WaitUtils;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.PageFactory;

public class BasePage {
    protected ElementUtils elementUtils;
    protected WaitUtils waitUtils;

    protected WebDriver driver;

    public BasePage(WebDriver driver) {
        this.driver = driver;
        PageFactory.initElements(driver, this);

        waitUtils = new WaitUtils();
        elementUtils = new ElementUtils();

    }
}
