package com.labsure.qa.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class RegisterSamplePage extends BasePage {

    public RegisterSamplePage(WebDriver driver) {
        super(driver);
    }

    public RegisterSamplePage fillSampleDetails(String name, String type, String client, String date, String priority, String desc) {
        type(byTestId("reg-sample-name"), name);
        selectByVisibleText(byTestId("reg-sample-type"), type);
        type(byTestId("reg-client-ref"), client);
        type(byTestId("reg-received-date"), date);
        selectByValue(byTestId("reg-priority"), priority);
        if (desc != null && !desc.isBlank()) {
            type(byTestId("reg-description"), desc);
        }
        return this;
    }

    public void submit() {
        click(byTestId("reg-submit-btn"));
    }

    public String getGeneratedSampleCode() {
        return textOf(byTestId("generated-sample-code"));
    }

    public String getErrorMessage() {
        return textOf(byTestId("register-error"));
    }

    public boolean isSuccessDisplayed() {
        return isVisible(byTestId("register-success"));
    }

    public boolean isAccessDenied() {
        return isVisible(By.cssSelector("[data-testid='access-denied-banner']"));
    }
}
