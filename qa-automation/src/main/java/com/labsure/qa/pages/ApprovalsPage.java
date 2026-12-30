package com.labsure.qa.pages;

import org.openqa.selenium.WebDriver;

public class ApprovalsPage extends BasePage {

    public ApprovalsPage(WebDriver driver) {
        super(driver);
    }

    public boolean isApprovalCardPresent(String sampleCode) {
        return isVisible(byTestId("approval-card-" + sampleCode));
    }

    public void clickReject(String sampleCode) {
        click(byTestId("reject-btn-" + sampleCode));
    }

    public void clickApprove(String sampleCode) {
        click(byTestId("approve-btn-" + sampleCode));
    }

    public void enterRejectionReason(String reason) {
        type(byTestId("rejection-reason-input"), reason);
    }

    public void confirmDecision() {
        click(byTestId("confirm-decision-btn"));
    }

    public String getModalError() {
        return textOf(byTestId("approval-modal-error"));
    }
}
