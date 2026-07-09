package com.saucedemo.pages;

import com.saucedemo.base.BasePage;
import com.saucedemo.constants.AppConstants;
import com.saucedemo.drivers.DriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

public class LoginPage extends BasePage {


    public LoginPage(WebDriver webDriver) {
        super(webDriver);
    }

    @FindBy(id = "user-name")
    private WebElement userName;

    public void enterUserName(String userName) {

        elementUtils.type(this.userName, userName);


    }

    @FindBy(id = "password")
    private WebElement password;

    public void enterPassword(String password) {

        elementUtils.type(this.password, password);


    }

    @FindBy(id = "login-button")
    private WebElement btnLogin;

    public void clickLogin() {
        elementUtils.click(btnLogin);

    }

    /**
     * Returns the error message displayed on failed login.
     * Used in test assertions to verify the correct error is shown.
     */
    @FindBy(css = "[data-test='error']")
    private WebElement errorMessage;
    public String getErrorMessage() {
        return elementUtils.getText(errorMessage);
    }

    /**
     * Returns true if login was successful.
     * Checks if current URL contains the inventory page path.
     */
    public boolean isLoginSuccessful() {
        return DriverManager.getDriver()
                .getCurrentUrl()
                .contains(AppConstants.INVENTORY_URL);


    }
}
