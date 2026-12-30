# Detailed Manual Test Cases — LabSure LIMS (65 Test Cases)

> **Integrity Notice:** Only test cases verified by actual execution are marked `PASS`. Unexecuted manual/exploratory checks are honestly marked `Not Executed` until executed in a live session.

| TC ID | Module | Test Scenario | Preconditions | Test Steps | Test Data | Expected Result | Actual Result | Status |
|---|---|---|---|---|---|---|---|---|
| TC-AUTH-01 | Auth | Valid Admin login via UI | App running | 1. Open `/login` 2. Enter admin creds 3. Click Sign In | `admin` / env pass | Redirected to Dashboard, role badge `ADMIN` | Pending live UI run | Not Executed |
| TC-AUTH-02 | Auth | Valid Technician login via UI | App running | Enter technician creds & Sign In | `technician` / env pass | Dashboard shown, role badge `TECHNICIAN` | Pending live UI run | Not Executed |
| TC-AUTH-03 | Auth | Valid Reviewer login via UI | App running | Enter reviewer creds & Sign In | `reviewer` / env pass | Dashboard shown, role badge `REVIEWER` | Pending live UI run | Not Executed |
| TC-AUTH-04 | Auth | Valid Viewer login via UI | App running | Enter viewer creds & Sign In | `viewer` / env pass | Dashboard shown, role badge `VIEWER` | Pending live UI run | Not Executed |
| TC-AUTH-05 | Auth | Invalid password rejected | On `/login` | Enter valid user + wrong password | `admin` / `Wrong!99` | Error banner shown; stays on `/login` | Pending live UI run | Not Executed |
| TC-AUTH-06 | Auth | Empty username rejected | On `/login` | Leave username blank, enter pass, submit | `""` / `Admin@123` | Inline error: username required | Pending live UI run | Not Executed |
| TC-AUTH-07 | Auth | Empty password rejected | On `/login` | Enter username, leave password blank, submit | `admin` / `""` | Inline error: password required | Pending live UI run | Not Executed |
| TC-AUTH-08 | Auth | API login returns valid JWT & schema | Backend up | `POST /api/auth/login` | Valid admin JSON | `200 OK`, `tokenType: Bearer`, valid JWT | Verified in MockMvc | PASS |
| TC-AUTH-09 | Auth | Logout revokes JWT server-side | Valid JWT | `POST /api/auth/logout`, then `GET /api/auth/me` | Active Bearer JWT | Logout `200`; subsequent `/me` returns `401` | Verified in MockMvc | PASS |
| TC-AUTH-10 | Auth | Unauthenticated `/samples` blocked | No token | `GET /api/samples` | None | `401 Unauthorized` + `ApiError` JSON | Verified in MockMvc | PASS |
| TC-AUTH-11 | Auth | Unauthenticated UI route redirects | Signed out | Navigate directly to `/samples` | URL `/samples` | Redirected to `/login` | Pending live UI run | Not Executed |
| TC-AUTH-12 | Auth | Deactivated user cannot log in | User `active=false` | `POST /api/auth/login` | Inactive account | `403 Forbidden` account deactivated | Not Executed | Not Executed |
| TC-SMP-01 | Samples | Register valid sample generates ID | Admin logged in | Fill all required fields & submit | Water, HIGH, today | `201 Created`, unique `LS-YYYY-NNNN`, status `REGISTERED` | Verified in MockMvc | PASS |
| TC-SMP-02 | Samples | Missing mandatory fields blocked | Admin on Register | Leave name/client blank & submit | Blank fields | Validation error displayed; no record created | Pending live UI run | Not Executed |
| TC-SMP-03 | Samples | Duplicate sample submission blocked | Sample exists | Re-submit identical name/type/client/date | Same business key | `409 Conflict` duplicate message shown | Verified in MockMvc | PASS |
| TC-SMP-04 | Samples | Future received date rejected (BVA) | Admin logged in | Set `receivedDate = today + 1 day` | Future ISO date | `400 Bad Request` future date rejected | Pending API run | Not Executed |
| TC-SMP-05 | Samples | Boundary received date = today valid | Admin logged in | Set `receivedDate = today` | Current date | `201 Created` accepted | Verified in MockMvc | PASS |
| TC-SMP-06 | Samples | Search sample by exact sample code | Samples seeded | Enter `LS-YYYY-0001` in search box | Existing code | Only matching row displayed | Pending live UI run | Not Executed |
| TC-SMP-07 | Samples | Search nonexistent sample shows empty state | Samples seeded | Enter `LS-DOES-NOT-EXIST-99999` | Invalid code | Empty state message displayed cleanly | Pending live UI run | Not Executed |
| TC-SMP-08 | Samples | Filter samples by lifecycle status | Samples seeded | Select `COMPLETED` in status dropdown | `COMPLETED` | Only completed samples returned | Pending live UI run | Not Executed |
| TC-SMP-09 | Samples | Filter samples by sample type | Samples seeded | Select `Water` | `Water` | Only Water samples displayed | Not Executed | Not Executed |
| TC-SMP-10 | Samples | Filter samples by received date range | Samples seeded | Set `fromDate` | Valid past date | Only samples on/after date returned | Not Executed | Not Executed |
| TC-SMP-11 | Samples | Update non-completed sample details | Admin logged in | Edit sample name & priority, save | Valid fields | `200 OK`, updated values persisted + audit logged | Not Executed | Not Executed |
| TC-SMP-12 | Samples | Update completed sample rejected | Sample `COMPLETED` | Attempt `PUT /api/samples/{id}` | Valid body | `422 Unprocessable Entity` | Not Executed | Not Executed |
| TC-SMP-13 | Samples | Archive (soft-delete) sample | Admin logged in | Click Archive -> confirm dialog | Active sample | `204 No Content`, hidden from active list, kept in DB | Not Executed | Not Executed |
| TC-SMP-14 | Samples | Invalid sample ID returns 404 | Authenticated | `GET /api/samples/9999999` | Nonexistent ID | `404 Not Found` + `ApiError` JSON | Pending API run | Not Executed |
| TC-SMP-15 | Samples | Viewer cannot register sample (RBAC) | Viewer token | `POST /api/samples` | Valid sample JSON | `403 Forbidden` | Verified in MockMvc | PASS |
| TC-SMP-16 | Samples | Technician cannot register sample (RBAC) | Tech token | `POST /api/samples` | Valid sample JSON | `403 Forbidden` | Pending API run | Not Executed |
| TC-ASG-01 | Assignments | Admin assigns sample to technician | Registered sample | Open Assign modal, select sample/tech/category | Active tech & cat | `201 Created`, sample transitions to `ASSIGNED` | Verified in MockMvc | PASS |
| TC-ASG-02 | Assignments | Viewer cannot assign sample | Viewer token | `POST /api/assignments` | Valid payload | `403 Forbidden` | Pending API run | Not Executed |
| TC-ASG-03 | Assignments | Technician cannot assign sample | Tech token | `POST /api/assignments` | Valid payload | `403 Forbidden` | Not Executed | Not Executed |
| TC-ASG-04 | Assignments | Due date earlier than assigned date rejected | Admin logged in | Set `dueDate < assignedDate` | Invalid range | `422 Unprocessable Entity` | Not Executed | Not Executed |
| TC-ASG-05 | Assignments | Assign completed sample rejected | Sample `COMPLETED` | `POST /api/assignments` | Completed sample | `422 Unprocessable Entity` | Not Executed | Not Executed |
| TC-ASG-06 | Assignments | Technician starts testing | Assigned sample | Click Start Testing (`PATCH /start`) | Assignment ID | Status changes `ASSIGNED -> IN_PROGRESS` | Not Executed | Not Executed |
| TC-ASG-07 | Assignments | Technician list scoped to own assignments | 2 techs seeded | `GET /api/assignments` as tech1 | Tech1 JWT | Only tech1 assignments returned | Not Executed | Not Executed |
| TC-RES-01 | Test Results | Save valid numeric parameter | Assigned/In Progress | Enter value inside range & Save | pH `7.20` | Saved as `DRAFT`, flag `NORMAL` | Verified in MockMvc | PASS |
| TC-RES-02 | Test Results | Flag LOW below reference min (BVA) | Water panel | Enter pH `6.49` | `6.49` (min 6.50) | Saved with flag `LOW` | Not Executed | Not Executed |
| TC-RES-03 | Test Results | Flag NORMAL at exact reference min (BVA) | Water panel | Enter pH `6.50` | `6.50` (min 6.50) | Saved with flag `NORMAL` | Not Executed | Not Executed |
| TC-RES-04 | Test Results | Flag HIGH above reference max (BVA) | Water panel | Enter pH `8.51` | `8.51` (max 8.50) | Saved with flag `HIGH` | Not Executed | Not Executed |
| TC-RES-05 | Test Results | Non-numeric value rejected | Numeric param | Enter `ABC` & Save | `"ABC"` | `422 Unprocessable Entity` numeric error | Pending API run | Not Executed |
| TC-RES-06 | Test Results | Submit incomplete mandatory panel blocked | Missing param | Enter 1 of 3 params, click Submit | Partial results | `422 Unprocessable Entity` missing parameter msg | Not Executed | Not Executed |
| TC-RES-07 | Test Results | Submit complete panel transitions sample | All params entered | Click Submit for Review | All mandatory | Status becomes `SUBMITTED_FOR_REVIEW` | Verified in MockMvc | PASS |
| TC-RES-08 | Test Results | Edit approved result blocked | Result `APPROVED` | `PUT /api/results/{id}` | New value | `422 Unprocessable Entity` locked | Not Executed | Not Executed |
| TC-RES-09 | Test Results | Unassigned technician cannot edit results | Different tech | `POST /api/results` | Other tech's ID | `422 Unprocessable Entity` denied | Not Executed | Not Executed |
| TC-APR-01 | Approvals | Reviewer approves submitted results | `SUBMITTED_FOR_REVIEW` | Click Approve + optional comment | Valid reviewer | Decision `APPROVED`, sample `APPROVED` | Verified in MockMvc | PASS |
| TC-APR-02 | Approvals | Reviewer rejects with mandatory reason | `SUBMITTED_FOR_REVIEW` | Enter rejection reason & confirm | Clear explanation | Decision `REJECTED`, sample returns `REJECTED` | Not Executed | Not Executed |
| TC-APR-03 | Approvals | Reject without reason blocked | `SUBMITTED_FOR_REVIEW` | Submit blank rejection reason | `""` / `"   "` | `422 Unprocessable Entity` reason mandatory | Verified in MockMvc | PASS |
| TC-APR-04 | Approvals | Technician cannot approve own results | Tech token | `POST /api/approvals/{id}/approve` | Tech JWT | `403 Forbidden` (role) + service SoD check | Verified in MockMvc | PASS |
| TC-APR-05 | Approvals | Viewer cannot approve or reject | Viewer token | `POST /api/approvals/{id}/approve` | Viewer JWT | `403 Forbidden` | Not Executed | Not Executed |
| TC-APR-06 | Approvals | Approve sample not in SUBMITTED status blocked | Sample `IN_PROGRESS` | `POST /api/approvals/{id}/approve` | Non-submitted | `422 Unprocessable Entity` | Not Executed | Not Executed |
| TC-RPT-01 | Reports | Generate PDF report for approved assignment | Sample `APPROVED` | Click Generate Report & confirm | Assignment ID | `201 Created`, unique `RPT-YYYY-NNNN`, sample `COMPLETED` | Verified in MockMvc | PASS |
| TC-RPT-02 | Reports | Downloaded file is valid PDF (`%PDF`) | Report exists | `GET /api/reports/{id}/download` | Report ID | `200 OK`, `application/pdf`, `%PDF` header | Verified in MockMvc | PASS |
| TC-RPT-03 | Reports | Generate report before approval blocked | Sample `IN_PROGRESS` | `POST /api/reports` | Unapproved ID | `422 Unprocessable Entity` | Not Executed | Not Executed |
| TC-RPT-04 | Reports | Viewer sees approved reports only (no generate btn) | Viewer logged in | Open `/reports` | Viewer session | Only `APPROVED` reports listed; no Generate btn | Pending live UI run | Not Executed |
| TC-RPT-05 | Reports | Viewer cannot call `POST /api/reports` | Viewer token | `POST /api/reports` | Valid payload | `403 Forbidden` | Not Executed | Not Executed |
| TC-AUD-01 | Audit Logs | Registration records `SAMPLE_CREATED` audit | Sample created | Query `/api/audit-logs?entityName=SAMPLE` | Sample ID | Audit entry present with actor & JSON snapshot | Not Executed | Not Executed |
| TC-AUD-02 | Audit Logs | Approval/rejection recorded in audit trail | Decision made | Query `/api/audit-logs?entityName=APPROVAL` | Approval ID | Immutable row with previous/updated status | Not Executed | Not Executed |
| TC-AUD-03 | Audit Logs | Viewer cannot access `/api/audit-logs` | Viewer token | `GET /api/audit-logs` | Viewer JWT | `403 Forbidden` | Not Executed | Not Executed |
| TC-DSH-01 | Dashboard | Summary metrics match live DB counts | Seeded DB | `GET /api/dashboard/summary` vs SQL | Live DB | Exact count match | Pending API/DB run | Not Executed |
| TC-ADM-01 | Users | Admin creates new user with BCrypt hash | Admin logged in | Submit Add User form | Valid user | `201 Created`; DB stores `$2a$` BCrypt hash | Not Executed | Not Executed |
| TC-ADM-02 | Users | Duplicate username rejected | User exists | `POST /api/users` | Existing username | `409 Conflict` | Not Executed | Not Executed |
| TC-ADM-03 | Users | Viewer/Tech cannot list or edit users | Non-admin JWT | `GET /api/users` | Non-admin token | `403 Forbidden` | Not Executed | Not Executed |
| TC-SET-01 | Settings | Admin updates setting & audit logged | Admin logged in | Update turnaround days | `"7"` | Persisted & `SETTING_UPDATED` audit entry | Not Executed | Not Executed |
| TC-UI-01 | UI / Responsive | Mobile viewport sidebar drawer toggles | 375×812 viewport | Click menu icon, open/close nav | Mobile width | Drawer opens smoothly without horizontal overflow | Not Executed | Not Executed |
| TC-DB-01 | Database | Zero orphan records & zero SoD violations | Seeded MySQL 8 | Run `database/validation_queries.sql` | Q02,Q03,Q10,Q11,Q12,Q15,Q18 | All integrity checks return `0` violations | Pending MySQL CI run | Not Executed |
