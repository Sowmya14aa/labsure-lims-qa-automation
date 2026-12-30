package com.labsure.qa.bdd;

import com.labsure.qa.config.ConfigManager;
import com.labsure.qa.driver.DriverFactory;
import com.labsure.qa.pages.*;
import com.labsure.qa.utils.ScreenshotUtils;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import io.cucumber.java.en.*;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;

import java.time.LocalDate;

public class LabSureSteps {

    private WebDriver driver;
    private LoginPage loginPage;
    private DashboardPage dashboardPage;
    private RegisterSamplePage registerSamplePage;
    private ReportsPage reportsPage;

    @Before
    public void beforeScenario() {
        driver = DriverFactory.initDriver();
    }

    @After
    public void afterScenario(Scenario scenario) {
        if (scenario.isFailed()) {
            ScreenshotUtils.captureToFile(driver, "BDD_FAIL_" + scenario.getName());
        }
        DriverFactory.quitDriver();
    }

    @Given("the user is on the LabSure login page")
    public void openLoginPage() {
        loginPage = new LoginPage(driver).open();
    }

    @When("the user logs in as role {string}")
    public void loginAsRole(String role) {
        String[] creds = credentialsFor(role);
        dashboardPage = loginPage.loginAs(creds[0], creds[1]);
    }

    @When("the user enters username {string} and password {string}")
    public void enterCredentials(String username, String password) {
        loginPage.enterUsername(username).enterPassword(password);
    }

    @When("submits the login form")
    public void submitLogin() {
        loginPage.clickSignIn();
    }

    @Then("the user should be redirected to the dashboard with role {string}")
    public void verifyDashboardRole(String expectedRole) {
        if (dashboardPage == null) {
            dashboardPage = new DashboardPage(driver);
            dashboardPage.waitLoaded();
        }
        Assert.assertEquals(dashboardPage.getUserRole(), expectedRole);
    }

    @Then("an authentication error message should be displayed")
    public void verifyAuthError() {
        Assert.assertFalse(loginPage.getErrorMessage().isBlank());
    }

    @Given("the user is logged into LabSure as {string}")
    public void loggedInAs(String role) {
        String[] creds = credentialsFor(role);
        loginPage = new LoginPage(driver);
        dashboardPage = loginPage.loginAs(creds[0], creds[1]);
    }

    @When("the user signs out of LabSure")
    public void signOut() {
        loginPage = dashboardPage.logout();
    }

    @Then("the login page should be displayed")
    public void verifyLoginDisplayed() {
        Assert.assertTrue(loginPage.isAtLoginPage());
    }

    @When("the administrator navigates to sample registration")
    public void goToSampleRegistration() {
        registerSamplePage = dashboardPage.goToRegisterSample();
    }

    @When("submits a unique sample of type {string} with priority {string}")
    public void submitUniqueSample(String type, String priority) {
        String name = "BDD Sample " + System.currentTimeMillis();
        registerSamplePage.fillSampleDetails(name, type, "BDD Client Corp", LocalDate.now().toString(), priority, "Cucumber BDD run");
        registerSamplePage.submit();
    }

    @Then("the sample should be registered successfully with a generated {string} ID")
    public void verifySampleRegistered(String prefix) {
        Assert.assertTrue(registerSamplePage.isSuccessDisplayed());
        Assert.assertTrue(registerSamplePage.getGeneratedSampleCode().startsWith(prefix));
    }

    @When("submits the registration form with empty fields")
    public void submitEmptyRegistration() {
        registerSamplePage.submit();
    }

    @Then("a validation error message should be displayed on registration")
    public void verifyRegistrationError() {
        Assert.assertFalse(registerSamplePage.getErrorMessage().isBlank());
    }

    @When("the viewer attempts to open the sample registration page directly")
    public void viewerDirectNavigate() {
        driver.get(ConfigManager.baseUrl() + "/samples/register");
        registerSamplePage = new RegisterSamplePage(driver);
    }

    @Then("an access restricted warning should be displayed")
    public void verifyAccessRestricted() {
        Assert.assertTrue(registerSamplePage.isAccessDenied());
    }

    @Then("the administrative user management link should not be visible")
    public void verifyNoUserMgmtLink() {
        Assert.assertFalse(dashboardPage.isNavVisible("nav-users"));
    }

    @When("the user opens the laboratory reports page")
    public void openReportsPage() {
        reportsPage = dashboardPage.goToReports();
    }

    @Then("the generate report action should not be available")
    public void verifyNoGenerateReportButton() {
        Assert.assertFalse(reportsPage.isGenerateButtonPresent());
    }

    private String[] credentialsFor(String role) {
        return switch (role.toUpperCase()) {
            case "ADMIN" -> new String[]{ConfigManager.adminUser(), ConfigManager.adminPass()};
            case "TECHNICIAN" -> new String[]{ConfigManager.techUser(), ConfigManager.techPass()};
            case "REVIEWER" -> new String[]{ConfigManager.reviewerUser(), ConfigManager.reviewerPass()};
            case "VIEWER" -> new String[]{ConfigManager.viewerUser(), ConfigManager.viewerPass()};
            default -> throw new IllegalArgumentException("Unknown role: " + role);
        };
    }
}
