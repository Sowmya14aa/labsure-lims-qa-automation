package com.labsure.qa.db;

import com.labsure.qa.api.ApiClient;
import com.labsure.qa.config.ConfigManager;
import io.qameta.allure.Feature;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Feature("Database Integrity & Reconciliation")
public class DatabaseIntegrityTest {

    @Test(groups = {"db", "smoke"})
    public void testCoreTablesPopulated() throws SQLException {
        Assert.assertTrue(DatabaseManager.queryCount("SELECT COUNT(*) FROM roles") >= 4, "All 4 RBAC roles must exist");
        Assert.assertTrue(DatabaseManager.queryCount("SELECT COUNT(*) FROM users") >= 4, "Demo users must exist");
        Assert.assertTrue(DatabaseManager.queryCount("SELECT COUNT(*) FROM laboratories") >= 1, "Laboratories must exist");
        Assert.assertTrue(DatabaseManager.queryCount("SELECT COUNT(*) FROM test_categories") >= 1, "Test categories must exist");
        Assert.assertTrue(DatabaseManager.queryCount("SELECT COUNT(*) FROM test_parameters") >= 1, "Test parameters must exist");
    }

    @Test(groups = {"db"})
    public void testNoDuplicateSampleCodes() throws SQLException {
        List<Map<String, Object>> dups = DatabaseManager.query(
                "SELECT sample_code, COUNT(*) AS cnt FROM samples GROUP BY sample_code HAVING COUNT(*) > 1");
        Assert.assertTrue(dups.isEmpty(), "Duplicate sample_code values detected: " + dups);
    }

    @Test(groups = {"db", "security"})
    public void testSegregationOfDutiesInApprovals() throws SQLException {
        List<Map<String, Object>> violations = DatabaseManager.query(
                "SELECT ra.id, ra.reviewer_id, tr.entered_by_id " +
                        "FROM result_approvals ra " +
                        "INNER JOIN test_results tr ON ra.assignment_id = tr.assignment_id " +
                        "WHERE ra.reviewer_id = tr.entered_by_id");
        Assert.assertTrue(violations.isEmpty(), "Segregation of duties violated: " + violations);
    }

    @Test(groups = {"db"})
    public void testRejectedApprovalsAlwaysHaveReason() throws SQLException {
        long missing = DatabaseManager.queryCount(
                "SELECT COUNT(*) FROM result_approvals " +
                        "WHERE decision = 'REJECTED' AND (rejection_reason IS NULL OR TRIM(rejection_reason) = '')");
        Assert.assertEquals(missing, 0L, "Every REJECTED decision must contain a non-empty rejection_reason");
    }

    @Test(groups = {"db"})
    public void testNoOrphanResultsOrMissingAuditLogs() throws SQLException {
        long orphans = DatabaseManager.queryCount(
                "SELECT COUNT(*) FROM test_results tr " +
                        "LEFT JOIN sample_assignments sa ON tr.assignment_id = sa.id " +
                        "LEFT JOIN test_parameters tp ON tr.parameter_id = tp.id " +
                        "WHERE sa.id IS NULL OR tp.id IS NULL");
        Assert.assertEquals(orphans, 0L, "Found orphan test_results rows");

        long unaudited = DatabaseManager.queryCount(
                "SELECT COUNT(*) FROM samples s " +
                        "LEFT JOIN audit_logs al ON al.entity_name = 'SAMPLE' " +
                        "AND al.entity_id = CAST(s.id AS CHAR) AND al.action = 'SAMPLE_CREATED' " +
                        "WHERE al.id IS NULL");
        Assert.assertEquals(unaudited, 0L, "Every registered sample must have a SAMPLE_CREATED audit record");
    }

    @Test(groups = {"db", "regression"})
    public void testApiToDatabaseReconciliationForNewSample() throws SQLException {
        String adminToken = ApiClient.loginAndGetToken(ConfigManager.adminUser(), ConfigManager.adminPass());
        long labId = ApiClient.authSpec(adminToken).get("/reference/laboratories").jsonPath().getLong("[0].id");
        String uniqueName = "JDBC Reconcile Sample " + System.currentTimeMillis();

        Response res = ApiClient.authSpec(adminToken)
                .body(Map.of(
                        "sampleName", uniqueName,
                        "sampleType", "Water",
                        "clientReference", "DB Recon Client",
                        "receivedDate", LocalDate.now().toString(),
                        "priority", "MEDIUM",
                        "laboratoryId", labId
                ))
                .post("/samples");
        Assert.assertEquals(res.statusCode(), 201);
        long id = res.jsonPath().getLong("id");
        String code = res.jsonPath().getString("sampleCode");

        List<Map<String, Object>> rows = DatabaseManager.query(
                "SELECT sample_code, sample_name, sample_type, client_reference, status, archived " +
                        "FROM samples WHERE id = ?", id);
        Assert.assertEquals(rows.size(), 1, "Newly created sample must exist in DB");
        Map<String, Object> dbRow = rows.get(0);
        Assert.assertEquals(dbRow.get("sample_code"), code);
        Assert.assertEquals(dbRow.get("sample_name"), uniqueName);
        Assert.assertEquals(dbRow.get("status"), "REGISTERED");

        long auditCount = DatabaseManager.queryCount(
                "SELECT COUNT(*) FROM audit_logs WHERE entity_name = 'SAMPLE' AND entity_id = ? AND action = 'SAMPLE_CREATED'",
                String.valueOf(id));
        Assert.assertEquals(auditCount, 1L, "Audit log must capture SAMPLE_CREATED");

        // Clean up by archiving via API
        ApiClient.authSpec(adminToken).delete("/samples/" + id).then().statusCode(204);
    }
}
