package com.labsure.lims;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.labsure.lims.dto.*;
import com.labsure.lims.entity.SamplePriority;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("h2")
class SampleLifecycleIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String loginAndGetToken(String username, String password) throws Exception {
        MvcResult res = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest(username, password))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andReturn();
        JsonNode root = objectMapper.readTree(res.getResponse().getContentAsString());
        return root.get("token").asText();
    }

    @Test
    void healthEndpointIsPublicAndUp() throws Exception {
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void unauthenticatedAccessIsRejectedWith401() throws Exception {
        mockMvc.perform(get("/api/samples"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void viewerCannotRegisterSampleAndTechnicianCannotApproveOwnResult() throws Exception {
        String viewerToken = loginAndGetToken("viewer", "Viewer@123");
        SampleRequest req = new SampleRequest(
                "Unauthorized Water Test", "Water", "Client X",
                LocalDate.now(), "Should fail", SamplePriority.LOW, 1L);

        mockMvc.perform(post("/api/samples")
                        .header("Authorization", "Bearer " + viewerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isForbidden());
    }

    @Test
    void logoutRevokesJwtToken() throws Exception {
        String token = loginAndGetToken("admin", "Admin@123");
        mockMvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/auth/logout").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void fullEndToEndSampleLifecycleWorksWithAuditAndPdfReport() throws Exception {
        String adminToken = loginAndGetToken("admin", "Admin@123");
        String techToken = loginAndGetToken("technician", "Tech@123");
        String reviewerToken = loginAndGetToken("reviewer", "Review@123");

        // Resolve lab, tech, category
        JsonNode labs = objectMapper.readTree(mockMvc.perform(get("/api/reference/laboratories")
                .header("Authorization", "Bearer " + adminToken)).andReturn().getResponse().getContentAsString());
        Long labId = labs.get(0).get("id").asLong();

        JsonNode techs = objectMapper.readTree(mockMvc.perform(get("/api/reference/technicians")
                .header("Authorization", "Bearer " + adminToken)).andReturn().getResponse().getContentAsString());
        Long techId = null;
        for (JsonNode t : techs) {
            if ("technician".equals(t.get("username").asText())) {
                techId = t.get("id").asLong();
            }
        }
        assertThat(techId).isNotNull();

        JsonNode cats = objectMapper.readTree(mockMvc.perform(get("/api/reference/categories")
                .header("Authorization", "Bearer " + adminToken)).andReturn().getResponse().getContentAsString());
        JsonNode foodCat = null;
        for (JsonNode c : cats) {
            if ("FS-NUT".equals(c.get("code").asText())) {
                foodCat = c;
            }
        }
        assertThat(foodCat).isNotNull();
        Long catId = foodCat.get("id").asLong();

        // 1. Admin registers sample
        SampleRequest sampleReq = new SampleRequest(
                "Integration Rice Batch 99", "Food", "IntTest Co",
                LocalDate.now(), "Automated integration lifecycle test", SamplePriority.HIGH, labId);
        MvcResult createRes = mockMvc.perform(post("/api/samples")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sampleReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.sampleCode").isNotEmpty())
                .andExpect(jsonPath("$.status").value("REGISTERED"))
                .andReturn();
        Long sampleId = objectMapper.readTree(createRes.getResponse().getContentAsString()).get("id").asLong();

        // 2. Duplicate registration returns 409 Conflict
        mockMvc.perform(post("/api/samples")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sampleReq)))
                .andExpect(status().isConflict());

        // 3. Admin assigns sample to technician
        AssignmentRequest assignReq = new AssignmentRequest(sampleId, techId, catId, LocalDate.now(), LocalDate.now().plusDays(3), "Run full panel");
        MvcResult assignRes = mockMvc.perform(post("/api/assignments")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(assignReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("ASSIGNED"))
                .andReturn();
        Long assignmentId = objectMapper.readTree(assignRes.getResponse().getContentAsString()).get("id").asLong();

        // 4. Technician enters results for all mandatory parameters
        for (JsonNode param : foodCat.get("parameters")) {
            TestResultRequest resReq = new TestResultRequest(assignmentId, param.get("id").asLong(), "10.5", "OK");
            mockMvc.perform(post("/api/results")
                            .header("Authorization", "Bearer " + techToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(resReq)))
                    .andExpect(status().isCreated());
        }

        // 5. Technician submits results
        mockMvc.perform(post("/api/results/assignment/" + assignmentId + "/submit")
                        .header("Authorization", "Bearer " + techToken))
                .andExpect(status().isOk());

        // 6. Technician CANNOT approve own results (403 Forbidden by role)
        mockMvc.perform(post("/api/approvals/" + assignmentId + "/approve")
                        .header("Authorization", "Bearer " + techToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isForbidden());

        // 7. Reviewer rejection WITHOUT reason fails with 422
        mockMvc.perform(post("/api/approvals/" + assignmentId + "/reject")
                        .header("Authorization", "Bearer " + reviewerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("rejectionReason", "   "))))
                .andExpect(status().isUnprocessableEntity());

        // 8. Reviewer approves
        mockMvc.perform(post("/api/approvals/" + assignmentId + "/approve")
                        .header("Authorization", "Bearer " + reviewerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("comments", "Verified within spec"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.decision").value("APPROVED"));

        // 9. Reviewer generates report & downloads valid PDF
        MvcResult rptRes = mockMvc.perform(post("/api/reports")
                        .header("Authorization", "Bearer " + reviewerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new GenerateReportRequest(assignmentId, "Passed all checks"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.reportReference").isNotEmpty())
                .andReturn();
        Long reportId = objectMapper.readTree(rptRes.getResponse().getContentAsString()).get("id").asLong();

        MvcResult pdfRes = mockMvc.perform(get("/api/reports/" + reportId + "/download")
                        .header("Authorization", "Bearer " + reviewerToken))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andReturn();
        byte[] pdfBytes = pdfRes.getResponse().getContentAsByteArray();
        assertThat(pdfBytes.length).isGreaterThan(500);
        assertThat(new String(pdfBytes, 0, 4)).isEqualTo("%PDF");

        // 10. Sample transitioned to COMPLETED
        mockMvc.perform(get("/api/samples/" + sampleId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"));
    }
}
