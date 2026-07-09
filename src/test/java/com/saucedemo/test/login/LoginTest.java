package com.saucedemo.test.login;

import com.saucedemo.base.BaseTest;
import com.saucedemo.constants.AppConstants;
import com.saucedemo.constants.FrameworkConstants;
import com.saucedemo.drivers.DriverManager;
import com.saucedemo.pages.LoginPage;
import com.saucedemo.utils.JsonUtils;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

public class LoginTest extends BaseTest {

    private LoginPage loginPage;

    @BeforeEach
    void setUpPage() {
        loginPage = new LoginPage(DriverManager.getDriver());
    }

    static Stream<Map<String, String>> loginData() {
        List<Map<String, String>> data = JsonUtils.readAsListOfMaps(
                FrameworkConstants.LOGIN_DATA
        );
        return data.stream();
    }

    @ParameterizedTest
    @MethodSource("loginData")
    void loginTest(Map<String, String> testData) {

        String username       = testData.get("username");
        String password       = testData.get("password");
        String expectedResult = testData.get("expectedResult");

        loginPage.enterUserName(username);
        loginPage.enterPassword(password);
        loginPage.clickLogin();

        switch (expectedResult) {

            case "success":
                Assertions.assertTrue(
                        loginPage.isLoginSuccessful(),
                        "Expected redirect to inventory page for user: " + username
                );
                break;

            case "locked":
                Assertions.assertEquals(
                        AppConstants.LOCKED_ERROR,
                        loginPage.getErrorMessage(),
                        "Expected locked out error for user: " + username
                );
                break;

            case "invalid":
                Assertions.assertEquals(
                        AppConstants.INVALID_ERROR,
                        loginPage.getErrorMessage(),
                        "Expected invalid credentials error for user: " + username
                );
                break;

            case "username_required":
                Assertions.assertEquals(
                        AppConstants.USERNAME_REQUIRED,
                        loginPage.getErrorMessage(),
                        "Expected username required error"
                );
                break;

            case "password_required":
                Assertions.assertEquals(
                        AppConstants.PASSWORD_REQUIRED,
                        loginPage.getErrorMessage(),
                        "Expected password required error"
                );
                break;

            default:
                Assertions.fail(
                        "Unknown expectedResult in loginData.json: " + expectedResult
                );
        }
    }
}