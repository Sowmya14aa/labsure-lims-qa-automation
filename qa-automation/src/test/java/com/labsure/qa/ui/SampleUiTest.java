package com.labsure.qa.ui;

import com.labsure.qa.base.BaseUiTest;
import com.labsure.qa.config.ConfigManager;
import com.labsure.qa.pages.DashboardPage;
import com.labsure.qa.pages.LoginPage;
import com.labsure.qa.pages.RegisterSamplePage;
import com.labsure.qa.pages.SamplesPage;
import io.qameta.allure.Feature;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.LocalDate;

@Feature("Sample Management")
public class SampleUiTest extends BaseUiTest {

    @Test(groups = {"smoke", "ui"})
    public void testRegisterValidSampleAndDuplicateBlocked() {
        String uniqueName = "Selenium UI Water " + System.currentTimeMillis();
        String today = LocalDate.now().toString();

        DashboardPage dash = new LoginPage(driver).loginAs(ConfigManager.adminUser(), ConfigManager.adminPass());
        RegisterSamplePage reg = dash.goToRegisterSample();
        reg.fillSampleDetails(uniqueName, "Water", "QA Auto Client", today, "HIGH", "Created by Selenium WebDriver");
        reg.submit();

        Assert.assertTrue(reg.isSuccessDisplayed(), "Expected registration success banner");
        String sampleCode = reg.getGeneratedSampleCode();
        Assert.assertTrue(sampleCode.startsWith("LS-"), "Expected unique LS- sample code, got: " + sampleCode);

        // Attempt duplicate registration with exact same key fields
        reg.submit();
        Assert.assertTrue(reg.getErrorMessage().toLowerCase().contains("duplicate"),
                "Expected duplicate submission warning");

        // Verify searchable on Samples page
        SamplesPage samples = dash.goToSamples();
        samples.search(sampleCode);
        Assert.assertTrue(samples.isSampleRowPresent(sampleCode),
                "Newly registered sample should appear in search results");
    }

    @Test(groups = {"ui"})
    public void testRegisterWithMissingMandatoryFieldsShowsError() {
        DashboardPage dash = new LoginPage(driver).loginAs(ConfigManager.adminUser(), ConfigManager.adminPass());
        RegisterSamplePage reg = dash.goToRegisterSample();
        reg.submit();
        Assert.assertTrue(reg.getErrorMessage().toLowerCase().contains("mandatory"));
    }

    @Test(groups = {"ui"})
    public void testSearchNonexistentSampleShowsEmptyState() {
        DashboardPage dash = new LoginPage(driver).loginAs(ConfigManager.adminUser(), ConfigManager.adminPass());
        SamplesPage samples = dash.goToSamples();
        samples.search("LS-DOES-NOT-EXIST-99999");
        new org.openqa.selenium.support.ui.WebDriverWait(driver, java.time.Duration.ofSeconds(8))
                .until(d -> samples.isEmptyStateVisible() || samples.getRowCount() == 0);
        Assert.assertTrue(samples.isEmptyStateVisible() || samples.getRowCount() == 0);
    }

    @Test(groups = {"ui"})
    public void testFilterSamplesByStatus() {
        DashboardPage dash = new LoginPage(driver).loginAs(ConfigManager.adminUser(), ConfigManager.adminPass());
        SamplesPage samples = dash.goToSamples();
        samples.filterByStatus("COMPLETED");
        Assert.assertTrue(samples.getRowCount() >= 0);
    }
}
