package com.labsure.qa.ui;

import com.labsure.qa.base.BaseUiTest;
import com.labsure.qa.config.ConfigManager;
import com.labsure.qa.pages.DashboardPage;
import com.labsure.qa.pages.LoginPage;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.testng.Assert;
import org.testng.annotations.Test;

@Feature("Authentication")
public class AuthUiTest extends BaseUiTest {

    @Test(groups = {"smoke", "ui"})
    @Story("Valid admin login")
    public void testValidAdminLogin() {
        LoginPage lp = new LoginPage(driver);
        DashboardPage dash = lp.loginAs(ConfigManager.adminUser(), ConfigManager.adminPass());
        Assert.assertEquals(dash.getUserRole(), "ADMIN");
        Assert.assertTrue(dash.isNavVisible("nav-users"), "Admin should see User Management menu");
    }

    @Test(groups = {"ui"})
    @Story("Invalid password rejected")
    public void testInvalidPasswordLogin() {
        LoginPage lp = new LoginPage(driver).open();
        lp.enterUsername(ConfigManager.adminUser()).enterPassword("WrongPass!99").clickSignIn();
        Assert.assertTrue(lp.getErrorMessage().toLowerCase().contains("invalid"));
    }

    @Test(groups = {"ui"})
    @Story("Empty username validation")
    public void testEmptyUsernameValidation() {
        LoginPage lp = new LoginPage(driver).open();
        lp.enterPassword("SomePass123").clickSignIn();
        Assert.assertTrue(lp.getErrorMessage().toLowerCase().contains("username"));
    }

    @Test(groups = {"ui"})
    @Story("Empty password validation")
    public void testEmptyPasswordValidation() {
        LoginPage lp = new LoginPage(driver).open();
        lp.enterUsername(ConfigManager.adminUser()).clickSignIn();
        Assert.assertTrue(lp.getErrorMessage().toLowerCase().contains("password"));
    }

    @Test(groups = {"smoke", "ui"})
    @Story("Logout redirects to login page")
    public void testLogoutFlow() {
        DashboardPage dash = new LoginPage(driver).loginAs(ConfigManager.adminUser(), ConfigManager.adminPass());
        LoginPage afterLogout = dash.logout();
        Assert.assertTrue(afterLogout.isAtLoginPage());
    }

    @Test(groups = {"ui", "security"})
    @Story("Unauthenticated user redirected from protected route")
    public void testUnauthorizedRouteRedirectsToLogin() {
        driver.get(ConfigManager.baseUrl() + "/samples");
        Assert.assertTrue(new LoginPage(driver).isAtLoginPage());
    }
}
