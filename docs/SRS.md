# Software Requirements Specification (SRS) — LabSure LIMS

**Version:** 1.0  
**Project:** LabSure — Laboratory Information Management System (LIMS) with End-to-End QA Automation Framework  
**Date:** December 2026  

## 1. Purpose & Scope
LabSure is a full-stack enterprise web application managing the end-to-end lifecycle of laboratory samples: registration, unique ID generation, assignment to technicians, analytical parameter entry, segregated review/approval, PDF certificate generation, audit logging, and live operational dashboards.

## 2. User Roles (RBAC)
| Role | Capabilities |
|---|---|
| `ADMIN` | Full access: users, settings, samples (CRUD/archive), assignments, results, approvals, reports, audit logs, dashboard |
| `TECHNICIAN` | View assigned samples, start testing, save/submit test results; **cannot** approve own results or manage users |
| `REVIEWER` | View submitted results, approve/reject with mandatory reason, generate approved PDF reports, view audit logs |
| `VIEWER` | Read-only access to permitted samples and **approved** laboratory PDF reports |

## 3. Functional Requirements
| Req ID | Module | Requirement |
|---|---|---|
| REQ-AUTH-01 | Authentication | Users authenticate via username/email and password using BCrypt hashing and HS256 JWT tokens. |
| REQ-AUTH-02 | Authentication | Invalid credentials or blank fields return clear errors (`401` / `400`). |
| REQ-AUTH-03 | Authentication | `POST /api/auth/logout` revokes the active JWT server-side so subsequent calls return `401`. |
| REQ-RBAC-01 | Authorization | Backend `@PreAuthorize` guards enforce role permissions independently of frontend navigation. |
| REQ-SMP-01 | Sample Mgmt | Administrators register samples with auto-generated unique codes (`LS-YYYY-NNNN`). |
| REQ-SMP-02 | Sample Mgmt | Mandatory fields, non-future received dates, and duplicate `(name, type, client, receivedDate)` submissions are validated (`400`/`409`). |
| REQ-SMP-03 | Sample Mgmt | Samples support search (code/name/client), filters (type/status/date), pagination, update, and soft-archive. |
| REQ-ASG-01 | Assignment | Only Administrators assign active samples to active Technicians under a Test Category. |
| REQ-ASG-02 | Assignment | Assignment transitions sample status `REGISTERED -> ASSIGNED`; starting testing moves it to `IN_PROGRESS`. |
| REQ-RES-01 | Test Results | Assigned technicians save parameter values with automatic `LOW/NORMAL/HIGH` reference flagging. |
| REQ-RES-02 | Test Results | Non-numeric input on numeric parameters and incomplete mandatory submissions are rejected (`422`). |
| REQ-RES-03 | Test Results | Approved results are locked against silent modification. |
| REQ-APR-01 | Approvals | Workflow strictly enforces `REGISTERED -> ASSIGNED -> IN_PROGRESS -> SUBMITTED_FOR_REVIEW -> APPROVED/REJECTED -> COMPLETED`. |
| REQ-APR-02 | Approvals | Segregation of duties: technicians can **never** approve or reject their own submitted results. |
| REQ-APR-03 | Approvals | Rejecting results requires a non-blank rejection reason. |
| REQ-RPT-01 | Reports | Approved assignments generate downloadable PDF reports (`%PDF`) with unique `RPT-YYYY-NNNN` references. |
| REQ-RPT-02 | Reports | Viewers can only list and download `APPROVED` reports. |
| REQ-AUD-01 | Audit Trail | Critical operations append immutable `audit_logs` records with actor, entity, action, previous/updated JSON, IP, and timestamp. |
| REQ-DSH-01 | Dashboard | All KPI counts, status distributions, monthly bars, workload cards, and activity feed come from live database queries. |
| REQ-ADM-01 | Admin | Administrators manage user accounts, roles, activation status, and application settings. |

## 4. Non-Functional Requirements
- **Security:** Stateless JWT, BCrypt cost 10, parameterized queries via JPA/Hibernate, explicit CORS origins, env-based secrets.
- **Performance:** Standard API reads respond within 3,000 ms under local/CI load.
- **Usability:** Responsive layout across desktop, tablet, and mobile viewports with loading, empty, error, and toast states.
- **Portability:** Containerized with Docker / Docker Compose; reproducible CI execution via GitHub Actions.
