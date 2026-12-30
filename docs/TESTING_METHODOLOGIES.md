# Testing Methodologies Applied to LabSure LIMS

| Methodology | How It Is Applied in LabSure |
|---|---|
| **Functional Testing** | Validates all 10 application modules end-to-end against SRS requirements. |
| **Positive Testing** | Happy-path workflows: valid login, registration, assignment, result entry, approval, PDF download. |
| **Negative Testing** | Invalid passwords, blank fields, duplicate submissions (`409`), missing rejection reason (`422`), non-numeric values (`422`), nonexistent IDs (`404`). |
| **Boundary-Value Analysis** | Received date at `today` (valid) vs `today + 1` (rejected `400`); reference range min/max edges (`6.50`/`8.50` pH flags); password min length `8` chars; pagination size limits (`1..100`). |
| **Equivalence Partitioning** | Priority enums (`LOW/MEDIUM/HIGH/URGENT`), result flag bands (`< min = LOW`, `[min, max] = NORMAL`, `> max = HIGH`), 4 distinct RBAC role partitions. |
| **Smoke Testing** | `@smoke` group covering health endpoint, login, dashboard schema, sample registration, and full API lifecycle. |
| **Sanity Testing** | Targeted verification after fixes (e.g., `ApprovalController` annotation fix, `SampleUiTest` explicit wait fix). |
| **Regression Testing** | Full CI/CD TestNG + REST Assured + JDBC + Cucumber suites re-run automatically on every push and PR. |
| **Integration Testing** | Spring Boot `MockMvc` end-to-end tests + Frontend→API→MySQL reconciliation. |
| **End-to-End Testing** | Full sample lifecycle `REGISTERED → ASSIGNED → IN_PROGRESS → SUBMITTED_FOR_REVIEW → APPROVED → COMPLETED` with PDF download. |
| **Exploratory Testing** | Time-boxed charters testing rapid double-clicks, stale tabs after logout, and cross-role URL manipulation. |
| **Database Testing** | 20 SQL validation queries + JDBC automated tests verifying PK/FK/UK/CHECK constraints, duplicates, orphans, and audit completeness. |
| **API Testing** | REST Assured Java suite with JSON Schema validation + SLA timing checks + 12-request Postman collection. |
| **Authorization Testing** | Matrix testing every role (`ADMIN`, `TECHNICIAN`, `REVIEWER`, `VIEWER`) against UI menus, direct URLs, and backend endpoints. |
| **Cross-Browser Testing** | `DriverFactory` supports Chrome, Edge, and Firefox via `-Dbrowser=chrome|edge|firefox`. |
| **Basic Accessibility Testing** | Semantic HTML forms, `<label htmlFor>`, `role="alert"` on errors, `role="dialog" aria-modal="true"` on modals, `aria-label` on icon buttons, keyboard-navigable sidebar. |
