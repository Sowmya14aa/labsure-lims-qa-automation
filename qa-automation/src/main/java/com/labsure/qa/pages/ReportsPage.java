package com.labsure.qa.pages;

import org.openqa.selenium.WebDriver;

public class ReportsPage extends BasePage {

    public ReportsPage(WebDriver driver) {
        super(driver);
    }

    public boolean isReportsTableVisible() {
        return isVisible(byTestId("reports-table"));
    }

    public boolean isGenerateButtonPresent() {
        return driver.findElements(byTestId("generate-report-btn")).size() > 0;
    }
}
