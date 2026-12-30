# Test Plan — LabSure LIMS (IEEE 829 Aligned)

## 1. Test Objectives
Verify functional correctness, RBAC security, API contract integrity, database referential integrity, UI responsiveness, and CI/CD quality gates across all LabSure modules.

## 2. Scope
- **In Scope:** Authentication & JWT revocation, RBAC across 4 roles, sample registration/search/filter/update/archive, technician assignments, test result entry/validation/flagging/submission, review/approval/rejection with segregation of duties, PDF report generation & access control, audit logging, dashboard accuracy, user management, settings, MySQL 8 schema & constraints.
- **Out of Scope:** Load/stress testing above single-node capacity, clinical/medical validity of synthetic laboratory values, third-party penetration testing.

## 3. Test Levels & Strategy
1. **Backend Integration Tests (JUnit 5 + Spring MockMvc):** Fast in-process validation of security filters, transactions, validation rules, and PDF generation.
2. **API Automation (REST Assured + JSON Schema + Postman):** Black-box contract, negative, boundary, authorization, SLA, and lifecycle testing.
3. **Database Testing (Java JDBC + SQL Scripts):** Constraint enforcement, duplicate detection, orphan checks, segregation-of-duties SQL audit, and API-to-DB reconciliation.
4. **UI Automation (Selenium WebDriver + TestNG + Cucumber BDD + POM):** Headless Chrome end-to-end tests with explicit waits, stable `data-testid` selectors, failure screenshots, and Allure reporting.
5. **Manual & Exploratory Testing:** 65 documented manual test cases, regression checklist, and exploratory charters.

## 4. Entry & Exit Criteria
- **Entry Criteria:** Backend compiles and passes `mvn test`; frontend passes `tsc -b && vite build`; test database initialized with synthetic seed data.
- **Exit Criteria:** 100% pass rate on Smoke, API Contract, RBAC Security, and Database Integrity quality gates; zero unresolved Critical/High defects.

## 5. Quality Gates (CI/CD)
1. Backend Maven build & Spring Boot integration tests must pass.
2. REST Assured API regression suite must pass.
3. JDBC database integrity & reconciliation suite must pass.
4. Selenium UI & Cucumber BDD results and Allure HTML report published as artifacts.

## 6. Deliverables
SRS, Test Plan, 65 Manual Test Cases, RTM, Bug Reports, Exploratory Charter, Regression Checklist, API & DB Testing Docs, Automation Frameworks, Postman Collection, Allure Report, Test Summary Report.
