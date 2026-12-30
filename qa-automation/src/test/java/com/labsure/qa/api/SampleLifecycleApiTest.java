package com.labsure.qa.api;

import com.labsure.qa.config.ConfigManager;
import io.qameta.allure.Feature;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.*;

@Feature("API Sample Lifecycle & RBAC")
public class SampleLifecycleApiTest {

    private String adminToken;
    private String techToken;
    private String reviewerToken;
    private String viewerToken;
    private long labId;
    private long techId;
    private long foodCategoryId;
    private List<Map<String, Object>> foodParams;

    @BeforeClass(alwaysRun = true)
    public void setupTokensAndRefs() {
        adminToken = ApiClient.loginAndGetToken(ConfigManager.adminUser(), ConfigManager.adminPass());
        techToken = ApiClient.loginAndGetToken(ConfigManager.techUser(), ConfigManager.techPass());
        reviewerToken = ApiClient.loginAndGetToken(ConfigManager.reviewerUser(), ConfigManager.reviewerPass());
        viewerToken = ApiClient.loginAndGetToken(ConfigManager.viewerUser(), ConfigManager.viewerPass());

        labId = ApiClient.authSpec(adminToken).get("/reference/laboratories").jsonPath().getLong("[0].id");

        List<Map<String, Object>> techs = ApiClient.authSpec(adminToken).get("/reference/technicians").jsonPath().getList("$");
        techId = techs.stream()
                .filter(t -> ConfigManager.techUser().equals(t.get("username")))
                .map(t -> ((Number) t.get("id")).longValue())
                .findFirst().orElseThrow();

        List<Map<String, Object>> cats = ApiClient.authSpec(adminToken).get("/reference/categories").jsonPath().getList("$");
        Map<String, Object> foodCat = cats.stream()
                .filter(c -> "FS-NUT".equals(c.get("code")))
                .findFirst().orElseThrow();
        foodCategoryId = ((Number) foodCat.get("id")).longValue();
        //noinspection unchecked
        foodParams = (List<Map<String, Object>>) foodCat.get("parameters");
    }

    @Test(groups = {"api", "smoke"})
    public void testDashboardSummaryMatchesJsonSchema() {
        ApiClient.authSpec(adminToken)
                .when().get("/dashboard/summary")
                .then()
                .statusCode(200)
                .time(lessThan(3000L))
                .body(matchesJsonSchemaInClasspath("schemas/dashboard-summary-schema.json"));
    }

    @Test(groups = {"api", "security"})
    public void testUnauthenticatedSamplesEndpointReturns401() {
        ApiClient.baseSpec()
                .when().get("/samples")
                .then()
                .statusCode(401)
                .body(matchesJsonSchemaInClasspath("schemas/api-error-schema.json"));
    }

    @Test(groups = {"api", "security"})
    public void testViewerAndTechCannotRegisterSamples() {
        Map<String, Object> payload = Map.of(
                "sampleName", "Forbidden Sample " + System.currentTimeMillis(),
                "sampleType", "Water",
                "clientReference", "NegTest",
                "receivedDate", LocalDate.now().toString(),
                "priority", "LOW",
                "laboratoryId", labId
        );
        ApiClient.authSpec(viewerToken).body(payload).post("/samples").then().statusCode(403);
        ApiClient.authSpec(techToken).body(payload).post("/samples").then().statusCode(403);
    }

    @Test(groups = {"api"})
    public void testFutureReceivedDateAndMissingFieldsRejected() {
        Map<String, Object> futurePayload = Map.of(
                "sampleName", "Future Date Test",
                "sampleType", "Water",
                "clientReference", "BoundaryTest",
                "receivedDate", LocalDate.now().plusDays(10).toString(),
                "priority", "MEDIUM",
                "laboratoryId", labId
        );
        ApiClient.authSpec(adminToken).body(futurePayload).post("/samples").then().statusCode(400);
        ApiClient.authSpec(adminToken).body(Map.of()).post("/samples").then().statusCode(400);
    }

    @Test(groups = {"api"})
    public void testInvalidSampleIdReturns404() {
        ApiClient.authSpec(adminToken).get("/samples/9999999")
                .then().statusCode(404)
                .body(matchesJsonSchemaInClasspath("schemas/api-error-schema.json"));
    }

    @Test(groups = {"api", "smoke", "regression"})
    public void testFullLifecycleFromRegistrationToPdfReport() {
        String sampleName = "API Lifecycle Grain " + System.currentTimeMillis();
        Map<String, Object> samplePayload = Map.of(
                "sampleName", sampleName,
                "sampleType", "Food",
                "clientReference", "REST Assured QA",
                "receivedDate", LocalDate.now().toString(),
                "description", "Automated end-to-end API workflow test",
                "priority", "HIGH",
                "laboratoryId", labId
        );

        // 1. Register Sample & validate JSON schema
        Response createRes = ApiClient.authSpec(adminToken).body(samplePayload).post("/samples");
        createRes.then().statusCode(201)
                .body(matchesJsonSchemaInClasspath("schemas/sample-response-schema.json"))
                .body("status", equalTo("REGISTERED"));
        long sampleId = createRes.jsonPath().getLong("id");

        // 2. Duplicate submission rejected (409)
        ApiClient.authSpec(adminToken).body(samplePayload).post("/samples").then().statusCode(409);

        // 3. Unauthorized assignment blocked (403)
        Map<String, Object> assignPayload = Map.of(
                "sampleId", sampleId,
                "technicianId", techId,
                "categoryId", foodCategoryId,
                "assignedDate", LocalDate.now().toString(),
                "notes", "REST Assured assignment test"
        );
        ApiClient.authSpec(viewerToken).body(assignPayload).post("/assignments").then().statusCode(403);

        // 4. Admin assigns sample
        Response assignRes = ApiClient.authSpec(adminToken).body(assignPayload).post("/assignments");
        assignRes.then().statusCode(201).body("status", equalTo("ASSIGNED"));
        long assignmentId = assignRes.jsonPath().getLong("id");

        // 5. Technician saves invalid non-numeric value -> 422
        long firstParamId = ((Number) foodParams.get(0).get("id")).longValue();
        ApiClient.authSpec(techToken)
                .body(Map.of("assignmentId", assignmentId, "parameterId", firstParamId, "measuredValue", "NOT_A_NUMBER"))
                .post("/results").then().statusCode(422);

        // 6. Technician enters all mandatory parameters
        for (Map<String, Object> p : foodParams) {
            long pid = ((Number) p.get("id")).longValue();
            ApiClient.authSpec(techToken)
                    .body(Map.of("assignmentId", assignmentId, "parameterId", pid, "measuredValue", "11.2"))
                    .post("/results").then().statusCode(201);
        }

        // 7. Submit for review
        ApiClient.authSpec(techToken).post("/results/assignment/" + assignmentId + "/submit").then().statusCode(200);

        // 8. Technician CANNOT approve own results (403)
        ApiClient.authSpec(techToken).body("{}").post("/approvals/" + assignmentId + "/approve").then().statusCode(403);

        // 9. Reviewer cannot reject without reason (422)
        ApiClient.authSpec(reviewerToken)
                .body(Map.of("rejectionReason", ""))
                .post("/approvals/" + assignmentId + "/reject").then().statusCode(422);

        // 10. Reviewer approves
        ApiClient.authSpec(reviewerToken)
                .body(Map.of("comments", "Verified by REST Assured"))
                .post("/approvals/" + assignmentId + "/approve")
                .then().statusCode(200)
                .body("decision", equalTo("APPROVED"));

        // 11. Generate & download valid PDF report
        Response rptRes = ApiClient.authSpec(reviewerToken)
                .body(Map.of("assignmentId", assignmentId, "summary", "Automated PDF test"))
                .post("/reports");
        rptRes.then().statusCode(201).body("reportStatus", equalTo("APPROVED"));
        long reportId = rptRes.jsonPath().getLong("id");

        byte[] pdf = ApiClient.authSpec(viewerToken)
                .accept("application/pdf")
                .get("/reports/" + reportId + "/download")
                .then().statusCode(200)
                .contentType(containsString("application/pdf"))
                .extract().asByteArray();
        Assert.assertTrue(pdf.length > 500, "Generated PDF should be non-empty");
        Assert.assertEquals(new String(pdf, 0, 4), "%PDF", "Downloaded bytes must start with %PDF magic header");

        // 12. Sample is now COMPLETED
        ApiClient.authSpec(adminToken).get("/samples/" + sampleId)
                .then().statusCode(200).body("status", equalTo("COMPLETED"));

        // 13. Viewer cannot modify sample (403)
        ApiClient.authSpec(viewerToken).delete("/samples/" + sampleId).then().statusCode(403);

        // 14. Archive test sample via admin (clean-up)
        ApiClient.authSpec(adminToken).delete("/samples/" + sampleId).then().statusCode(204);
    }
}
