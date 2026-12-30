package com.labsure.qa.ui;

import com.labsure.qa.base.BaseUiTest;
import com.labsure.qa.config.ConfigManager;
import com.labsure.qa.pages.DashboardPage;
import com.labsure.qa.pages.LoginPage;
import com.labsure.qa.pages.RegisterSamplePage;
import com.labsure.qa.pages.ReportsPage;
import io.qameta.allure.Feature;
import org.testng.Assert;
import org.testng.annotations.Test;

@Feature("Role-Based Access Control")
public class RoleAccessUiTest extends BaseUiTest {

    @Test(groups = {"ui", "security"})
    public void testViewerSeesRestrictedNavigationAndCannotGenerateReports() {
        DashboardPage dash = new LoginPage(driver).loginAs(ConfigManager.viewerUser(), ConfigManager.viewerPass());
        Assert.assertEquals(dash.getUserRole(), "VIEWER");
        Assert.assertFalse(dash.isNavVisible("nav-register-sample"));
        Assert.assertFalse(dash.isNavVisible("nav-users"));
        Assert.assertFalse(dash.isNavVisible("nav-settings"));
        Assert.assertFalse(dash.isNavVisible("nav-audit-logs"));

        ReportsPage reports = dash.goToReports();
        Assert.assertFalse(reports.isGenerateButtonPresent(), "Viewer must not see Generate Report button");

        // Direct URL access attempt must display Access Restricted banner
        driver.get(ConfigManager.baseUrl() + "/samples/register");
        Assert.assertTrue(new RegisterSamplePage(driver).isAccessDenied());
    }

    @Test(groups = {"ui", "security"})
    public void testTechnicianCannotSeeAdminNavigation() {
        DashboardPage dash = new LoginPage(driver).loginAs(ConfigManager.techUser(), ConfigManager.techPass());
        Assert.assertEquals(dash.getUserRole(), "TECHNICIAN");
        Assert.assertFalse(dash.isNavVisible("nav-users"));
        Assert.assertFalse(dash.isNavVisible("nav-register-sample"));
        Assert.assertTrue(dash.isNavVisible("nav-results"));
    }

    @Test(groups = {"ui", "security"})
    public void testReviewerSeesApprovalsAndAuditLogs() {
        DashboardPage dash = new LoginPage(driver).loginAs(ConfigManager.reviewerUser(), ConfigManager.reviewerPass());
        Assert.assertEquals(dash.getUserRole(), "REVIEWER");
        Assert.assertTrue(dash.isNavVisible("nav-approvals"));
        Assert.assertTrue(dash.isNavVisible("nav-audit-logs"));
        Assert.assertFalse(dash.isNavVisible("nav-users"));
    }
}
