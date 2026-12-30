package com.labsure.qa.pages;

import com.labsure.qa.config.ConfigManager;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public LoginPage open() {
        driver.get(ConfigManager.baseUrl() + "/login");
        waitVisible(byTestId("login-username"));
        return this;
    }

    public LoginPage enterUsername(String username) {
        type(byTestId("login-username"), username);
        return this;
    }

    public LoginPage enterPassword(String password) {
        type(byTestId("login-password"), password);
        return this;
    }

    public void clickSignIn() {
        click(byTestId("login-submit"));
    }

    public DashboardPage loginAs(String username, String password) {
        open();
        enterUsername(username);
        enterPassword(password);
        clickSignIn();
        DashboardPage dash = new DashboardPage(driver);
        dash.waitLoaded();
        return dash;
    }

    public String getErrorMessage() {
        return textOf(byTestId("login-error"));
    }

    public boolean isAtLoginPage() {
        return isVisible(byTestId("login-submit"));
    }
}
