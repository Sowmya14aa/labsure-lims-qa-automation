# Interview Preparation Guide — LabSure LIMS & QA Automation

## 1. Two-Minute Project Pitch
> "I built **LabSure**, a full-stack Laboratory Information Management System using **Java Spring Boot 3, React TypeScript, and MySQL 8**, paired with a completely independent **Java QA Automation Framework** using **Selenium WebDriver, TestNG, Cucumber BDD, REST Assured, JDBC, Allure Reports, Docker, and GitHub Actions**.
> Rather than a simple login demo, LabSure enforces a realistic regulated workflow: `Registered -> Assigned -> In Progress -> Submitted for Review -> Approved/Rejected -> Completed`, with server-side JWT logout revocation, BCrypt password hashing, four RBAC roles, segregation of duties preventing technicians from approving their own results, mandatory rejection reasons, OpenPDF certificate generation, and an immutable audit trail.
> My independent QA framework tests the live application across three layers—UI via Page Object Model and Cucumber BDD, REST APIs via REST Assured with JSON Schema validation, and MySQL 8 integrity via JDBC plus 20 SQL validation queries—all gated inside a GitHub Actions CI/CD pipeline."

## 2. Three ATS-Friendly Resume Bullets
*(Update test counts from `docs/TEST_SUMMARY_REPORT.md` after final CI verification.)*
- **Architected LabSure LIMS**, a full-stack sample lifecycle platform using **Java 17/21, Spring Boot 3, Spring Security (JWT + RBAC), MySQL 8, OpenPDF, and React/TypeScript**, enforcing strict state transitions, segregation of duties, duplicate prevention, and immutable audit logging across 13 normalized tables.
- **Built an independent Java QA Automation Framework** combining **Selenium WebDriver 4 (Page Object Model), TestNG, Cucumber BDD, REST Assured with JSON Schema validation, and JDBC**, adding failure screenshot capture, **Allure Reports**, a **12-request Postman collection**, and **20 SQL validation queries**.
- **Implemented a multi-stage GitHub Actions CI/CD pipeline & Docker Compose stack** with MySQL 8 service containers, automated API/DB quality gates, headless Chrome execution, and automated Allure HTML artifact publishing.

## 3. Top 20 Likely Interview Questions & Concise Answers

1. **Why did you separate `qa-automation/` from `backend/`?**  
   Mirrors real-world SDET architecture: QA tests the running system as a black-box over HTTP, browser DOM, and JDBC without compile-time coupling to internal application classes.
2. **How do you prevent flaky Selenium tests?**  
   By using stable `data-testid` selectors, explicit `WebDriverWait` conditions instead of `Thread.sleep()`, thread-local `WebDriver` instances, and capturing screenshots automatically on failure via TestNG `ITestListener`.
3. **Explain your Page Object Model structure.**  
   `BasePage` encapsulates explicit wait helpers (`waitVisible`, `click`, `type`, `byTestId`). Each page (`LoginPage`, `DashboardPage`, `SamplesPage`, `RegisterSamplePage`, `ApprovalsPage`, `ReportsPage`) exposes business actions returning target page objects so tests read cleanly.
4. **How does `DriverFactory` handle driver binaries and CI?**  
   Uses Selenium 4's built-in Selenium Manager (no manual chromedriver downloads) and toggles `--headless=new` via `-Dheadless=true` or `QA_HEADLESS`.
5. **How do you verify logout really invalidates JWTs?**  
   `TokenRevocationService` records the SHA-256 hash of logged-out tokens until natural expiration; `JwtAuthenticationFilter` rejects revoked tokens with `401 Unauthorized`. Both MockMvc and REST Assured verify `/api/auth/me` fails after `/api/auth/logout`.
6. **How is segregation of duties enforced?**  
   Defense in depth: UI hides review buttons for technicians, `@PreAuthorize` blocks non-reviewers (`403`), `ApprovalService` verifies `reviewer.id != enteredBy.id` (`422`), and SQL query Q10 + JDBC tests audit zero violations in the database.
7. **What JSON Schema validation do you run in REST Assured?**  
   `matchesJsonSchemaInClasspath(...)` validates structural contracts for `login-response-schema.json`, `sample-response-schema.json`, `dashboard-summary-schema.json`, and `api-error-schema.json`.
8. **What happens if a duplicate sample is submitted?**  
   Both application-level existence check and DB `UNIQUE(sample_name, sample_type, client_reference, received_date)` reject it with `409 Conflict`.
9. **How do you test databases in Java?**  
   Via `DatabaseManager` using JDBC `PreparedStatement` queries checking row counts, duplicates, orphan joins, segregation-of-duties violations, rejection reasons, audit completeness, and API-to-DB reconciliation.
10. **What SQL concepts do you demonstrate in `validation_queries.sql`?**  
    `INNER JOIN`, `LEFT JOIN`, `RIGHT JOIN`, `GROUP BY`, `HAVING`, `UNION ALL`, `CASE WHEN`, subqueries, correlated subqueries, and `DATE_FORMAT` trend aggregation.
11. **Why Cucumber BDD alongside TestNG?**  
    Feature files written in Gherkin express acceptance criteria in business language readable by POs/manual QAs, while TestNG orchestrates groups (`smoke`, `api`, `ui`, `db`, `security`), listeners, and Allure reports.
12. **How do you handle negative API testing?**  
    Test invalid passwords (`401`), blank inputs (`400`), future dates (`400`), forbidden roles (`403`), nonexistent IDs (`404`), duplicate keys (`409`), non-numeric results (`422`), and missing rejection reasons (`422`).
13. **How are PDF reports generated and tested?**  
    Server-side with OpenPDF (`com.github.librepdf:openpdf`). Automated tests verify `200 OK`, `application/pdf` content type, non-trivial byte size, and `%PDF` magic bytes.
14. **How do you secure secrets?**  
    No hardcoded prod passwords or keys; `.env.example` holds placeholders, `.gitignore` excludes `.env`, passwords are BCrypt-hashed, and JWT secrets are injected from environment variables.
15. **What is the biggest bug you caught during development?**  
    Found an invalid role typo (`TECHNER`) in `ApprovalController`, a race condition lacking explicit wait in `SampleUiTest`, and a missing `contents: write` permission blocking Allure GitHub Pages deployment.
16. **How does your CI/CD pipeline enforce quality gates?**  
    Job 1 builds frontend/backend and fails on unit/integration test failure. Job 2 spins up a real MySQL 8 container, boots the app, and fails if REST Assured API or JDBC integrity suites fail.
17. **What are `ApiError` responses standardized for?**  
    Every exception returns consistent JSON (`timestamp`, `status`, `error`, `message`, `path`, optional `validationErrors`), preventing stack-trace leaks.
18. **Why soft-delete (archive) instead of hard-delete samples?**  
    Preserves regulatory audit trail and foreign-key integrity across historical assignments, test results, approvals, and reports.
19. **How is the dashboard kept accurate?**  
    Zero hardcoded numbers: `DashboardService` runs live JPA/JPQL aggregations over `samples`, `sample_assignments`, `test_results`, `generated_reports`, and `audit_logs`.
20. **What would you improve next?**  
    Add Redis-backed distributed token revocation, Flyway versioned migrations, parallel Selenium Grid cross-browser execution, and k6 load-testing pipelines.
