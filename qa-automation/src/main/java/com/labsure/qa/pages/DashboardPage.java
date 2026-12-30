package com.labsure.qa.pages;

import org.openqa.selenium.WebDriver;

public class DashboardPage extends BasePage {

    public DashboardPage(WebDriver driver) {
        super(driver);
    }

    public void waitLoaded() {
        waitVisible(byTestId("kpi-total-samples"));
    }

    public String getUserRole() {
        return textOf(byTestId("sidebar-user-role"));
    }

    public String getUserName() {
        return textOf(byTestId("sidebar-user-name"));
    }

    public boolean isNavVisible(String testId) {
        return driver.findElements(byTestId(testId)).size() > 0;
    }

    public SamplesPage goToSamples() {
        click(byTestId("nav-samples"));
        waitVisible(byTestId("samples-search-input"));
        return new SamplesPage(driver);
    }

    public RegisterSamplePage goToRegisterSample() {
        click(byTestId("nav-register-sample"));
        waitVisible(byTestId("reg-sample-name"));
        return new RegisterSamplePage(driver);
    }

    public ApprovalsPage goToApprovals() {
        click(byTestId("nav-approvals"));
        return new ApprovalsPage(driver);
    }

    public ReportsPage goToReports() {
        click(byTestId("nav-reports"));
        return new ReportsPage(driver);
    }

    public LoginPage logout() {
        click(byTestId("logout-button"));
        LoginPage lp = new LoginPage(driver);
        lp.isAtLoginPage();
        return lp;
    }
}
