package com.labsure.qa.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class SamplesPage extends BasePage {

    public SamplesPage(WebDriver driver) {
        super(driver);
    }

    public SamplesPage search(String query) {
        type(byTestId("samples-search-input"), query);
        return this;
    }

    public SamplesPage filterByStatus(String status) {
        selectByValue(byTestId("samples-status-filter"), status);
        return this;
    }

    public void clearFilters() {
        click(byTestId("samples-clear-filters"));
    }

    public boolean isSampleRowPresent(String sampleCode) {
        try {
            return isVisible(byTestId("sample-row-" + sampleCode));
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isEmptyStateVisible() {
        return driver.findElements(By.xpath("//h3[contains(text(),'No samples found')]")).size() > 0;
    }

    public int getRowCount() {
        return driver.findElements(By.cssSelector("[data-testid='samples-table'] tbody tr")).size();
    }
}
