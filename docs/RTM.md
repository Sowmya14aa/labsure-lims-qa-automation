# Requirement Traceability Matrix (RTM) — LabSure LIMS

| Req ID | Description | Manual TCs | Automated UI / BDD | Automated API / DB |
|---|---|---|---|---|
| REQ-AUTH-01 | BCrypt + JWT login | TC-AUTH-01..04, 08 | `AuthUiTest.testValidAdminLogin`, `authentication.feature` | `AuthApiTest.testValidLoginMatchesJsonSchema` |
| REQ-AUTH-02 | Invalid/blank login errors | TC-AUTH-05..07 | `AuthUiTest` (invalid/empty), `authentication.feature` | `AuthApiTest` (401/400) |
| REQ-AUTH-03 | Server-side JWT logout revocation | TC-AUTH-09 | `AuthUiTest.testLogoutFlow` | `AuthApiTest.testLogoutRevokesBearerToken`, `SampleLifecycleIntegrationTest` |
| REQ-RBAC-01 | Backend role authorization | TC-AUTH-10..11, TC-SMP-15..16, TC-ASG-02..03 | `RoleAccessUiTest`, `sample_assignment.feature` | `SampleLifecycleApiTest`, `AuthApiTest` |
| REQ-SMP-01 | Unique `LS-YYYY-NNNN` generation | TC-SMP-01 | `SampleUiTest.testRegisterValidSampleAndDuplicateBlocked` | `SampleLifecycleApiTest`, `DatabaseIntegrityTest` |
| REQ-SMP-02 | Duplicate & boundary validation | TC-SMP-02..05 | `SampleUiTest` | `SampleLifecycleApiTest.testFutureReceivedDateAndMissingFieldsRejected` |
| REQ-SMP-03 | Search, filter, pagination, archive | TC-SMP-06..14 | `SampleUiTest` | `SampleLifecycleApiTest` |
| REQ-ASG-01..02 | Technician assignment & progress | TC-ASG-01..07 | `sample_assignment.feature` | `SampleLifecycleApiTest`, `DatabaseIntegrityTest` |
| REQ-RES-01..03 | Result entry, flags & locking | TC-RES-01..09 | — | `SampleLifecycleApiTest` |
| REQ-APR-01..03 | Review, SoD & rejection reason | TC-APR-01..06 | `approval_workflow.feature` | `SampleLifecycleApiTest`, `DatabaseIntegrityTest.testSegregationOfDutiesInApprovals` |
| REQ-RPT-01..02 | PDF generation & Viewer access | TC-RPT-01..05 | `RoleAccessUiTest`, `laboratory_reports.feature` | `SampleLifecycleApiTest` (`%PDF` header check) |
| REQ-AUD-01 | Immutable audit trail | TC-AUD-01..03 | — | `DatabaseIntegrityTest.testNoOrphanResultsOrMissingAuditLogs` |
| REQ-DSH-01 | Live DB-backed dashboard | TC-DSH-01 | `DashboardPage` assertions | `SampleLifecycleApiTest.testDashboardSummaryMatchesJsonSchema` |
| REQ-ADM-01 | User & settings management | TC-ADM-01..03, TC-SET-01 | — | `validation_queries.sql` Q19 |
