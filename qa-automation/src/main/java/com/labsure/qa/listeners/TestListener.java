package com.labsure.qa.listeners;

import com.labsure.qa.driver.DriverFactory;
import com.labsure.qa.utils.ScreenshotUtils;
import org.openqa.selenium.WebDriver;
import org.testng.ITestListener;
import org.testng.ITestResult;

public class TestListener implements ITestListener {

    @Override
    public void onTestFailure(ITestResult result) {
        WebDriver driver = DriverFactory.getDriver();
        if (driver != null) {
            ScreenshotUtils.captureToFile(driver, "FAIL_" + result.getName());
        }
    }
}
