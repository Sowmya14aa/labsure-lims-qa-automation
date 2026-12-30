<div align="center">

# LabSure — Laboratory Information Management System (LIMS)
### End-to-End Web Application + Automated Software Testing (QA) Portfolio Project

**A real-world laboratory sample tracking system paired with an independent Java automation suite that tests the UI, REST APIs, and MySQL database — automatically on every push.**

[![CI/CD Pipeline](https://github.com/Sowmya14aa/labsure-lims-qa-automation/actions/workflows/labsure-ci-cd.yml/badge.svg)](https://github.com/Sowmya14aa/labsure-lims-qa-automation/actions/workflows/labsure-ci-cd.yml)
![Automated Tests](https://img.shields.io/badge/Automated%20Tests-43%20Passed%20(100%25)-brightgreen)
![Java 17/21](https://img.shields.io/badge/Java-17%20%2F%2021-blue)
![Spring Boot 3.4](https://img.shields.io/badge/Spring%20Boot-3.4.2-6DB33F)
![React 18 + TS](https://img.shields.io/badge/React%2018-TypeScript-61DAFB)
![MySQL 8](https://img.shields.io/badge/MySQL-8.0-4479A1)
![Selenium 4](https://img.shields.io/badge/Selenium-4.27.0-43B02A)
![REST Assured](https://img.shields.io/badge/REST%20Assured-5.5.0-009688)

**[Live Allure Test Report](https://sowmya14aa.github.io/labsure-lims-qa-automation/) · [Verified CI/CD Run (43/43 Passed)](https://github.com/Sowmya14aa/labsure-lims-qa-automation/actions/runs/52701789615) · [Documentation](docs/)**

</div>

---

## 1. What Is This Project? (In Simple Words)

Imagine a real testing lab that checks **drinking water, food quality, soil, or metal strength**. Every day, dozens of samples arrive from different clients.

If a lab tracks samples in Excel spreadsheets, big mistakes happen:
- Two samples accidentally get the same ID.
- Nobody knows who is currently testing a sample.
- A technician might accidentally approve their **own** test results.
- Past edits disappear with no history.

**LabSure solves this.** It is a web application that tracks a laboratory sample from the moment it walks through the door until its final signed PDF report is ready:

```
1. REGISTERED            →  Admin logs the new sample (gets unique ID like LS-2026-0001)
2. ASSIGNED              →  Admin assigns it to a Laboratory Technician
3. IN PROGRESS           →  Technician starts testing and enters measured values
4. SUBMITTED FOR REVIEW  →  Technician sends completed results to a Reviewer
5. APPROVED / REJECTED   →  Reviewer checks the work (cannot approve your own test!)
                            • If rejected → must give a clear reason → goes back for retest
                            • If approved → locked so no one can quietly change it
6. COMPLETED             →  Official PDF Certificate is generated and downloaded
```

Every single action is saved in an **Audit Log** (who did what, when, and what changed).

**AND the second half of this project is a separate QA Automation Framework** — a robot testing suite written in **Java** that acts like a real user clicking buttons in Chrome, sends API requests directly to the server, checks the MySQL database rows, and publishes a visual **Allure Test Report** automatically on GitHub Actions.

> **Note:** All sample names, lab readings, and accounts in this project are **100% synthetic demo data** created purely for learning and software quality assurance demonstration. They are **not** real medical or clinical data.

---

## 2. Live Links

| Resource | Link | Status |
|---|---|---|
| **GitHub Repository** | https://github.com/Sowmya14aa/labsure-lims-qa-automation | Live (`HTTP 200`) |
| **Interactive Allure Test Report** | https://sowmya14aa.github.io/labsure-lims-qa-automation/ | Live (`HTTP 200`) |
| **Verified CI/CD Pipeline Run** | https://github.com/Sowmya14aa/labsure-lims-qa-automation/actions/runs/52701789615 | Passed (`43/43` tests) |
| **Hosted Web App & Swagger API** | Deployment configs ready ([render.yaml](render.yaml), [frontend/vercel.json](frontend/vercel.json), [docker-compose.yml](docker-compose.yml)) | Pending cloud account link (Railway / Vercel / Render) |

---

## 3. Application Screenshots

All screenshots below are real captures from the running LabSure application and Swagger API docs:

| Login Page (with Demo Accounts) | Live Laboratory Dashboard |
|---|---|
| ![LabSure Login](docs/screenshots/01-login.png) | ![LabSure Dashboard](docs/screenshots/02-dashboard.png) |

| Sample Listing, Search & Filters | Register New Sample |
|---|---|
| ![Samples Table](docs/screenshots/03-samples.png) | ![Register Sample](docs/screenshots/04-register-sample.png) |

| Result Review & Approvals | Laboratory PDF Reports |
|---|---|
| ![Approvals Queue](docs/screenshots/05-approvals.png) | ![Reports](docs/screenshots/06-reports.png) |

| Immutable Audit Trail | Swagger / OpenAPI 3 Documentation |
|---|---|
| ![Audit Logs](docs/screenshots/07-audit-logs.png) | ![Swagger UI](docs/screenshots/08-swagger-ui.png) |

---

## 4. Tech Stack Explained Simply

If you are new to these tools, here is **what each technology is and why we used it** in LabSure:

### Frontend (What the User Sees)
| Tool | Plain-English Role |
|---|---|
| **React 18** | Builds interactive screens (Dashboard, Forms, Tables, Modals) as reusable components. |
| **TypeScript** | Adds type safety on top of JavaScript so bugs are caught while coding, not in production. |
| **Vite 6** | Super-fast build and development server for React. |
| **Tailwind CSS** | Styles the app cleanly so it looks professional on desktop, tablet, and mobile. |
| **Axios** | Sends HTTP requests from React to the Java backend and automatically attaches login tokens. |
| **React Router 6** | Manages page navigation and blocks unauthorized users from restricted pages. |
| **Recharts** | Draws live charts on the Dashboard (pie chart for sample statuses, bar chart for monthly registrations). |

### Backend (The Brain & Business Rules)
| Tool | Plain-English Role |
|---|---|
| **Java 17 / 21 (LTS)** | Main programming language for both the backend API and the QA automation suite. |
| **Spring Boot 3.4** | Framework that lets us build reliable, structured REST APIs quickly. |
| **Spring Security + JWT** | Protects every endpoint with encrypted login tokens (**JSON Web Tokens**) and logs out tokens server-side using a unique UUID (`jti`) revocation list. |
| **BCrypt** | Scrambles passwords into irreversible hashes so plain passwords are never stored. |
| **Spring Data JPA / Hibernate** | Safely talks to MySQL using Java objects and parameterized queries (blocks SQL injection). |
| **Bean Validation** | Automatically rejects missing fields, invalid emails, and future dates with clear `400` errors. |
| **Swagger / OpenAPI 3** | Auto-generates an interactive webpage (`/swagger-ui.html`) to view and try every API endpoint. |
| **OpenPDF** | Generates real downloadable PDF laboratory certificates directly on the server. |

### Database (Where Data Is Stored)
| Tool | Plain-English Role |
|---|---|
| **MySQL 8.0** | Relational database with **13 connected tables**, primary keys, foreign keys, unique constraints, CHECK rules, and indexes. |
| **H2 (optional local profile)** | Lightweight in-memory database so anyone can try the app locally without installing MySQL first. |

### QA Automation & Testing (How We Verify Quality)
| Tool | Plain-English Role |
|---|---|
| **Selenium WebDriver 4** | Opens a real Chrome browser (including headless mode in CI) to click, type, and verify screens just like a human tester. |
| **Page Object Model (POM)** | Organizes Selenium code cleanly (one Java class per screen) so tests are easy to maintain when the UI changes. |
| **TestNG** | Organizes tests into groups (`smoke`, `ui`, `api`, `db`, `security`), runs suites, and captures screenshots on failure. |
| **Cucumber BDD** | Lets tests be written in plain English (`Given / When / Then`) so even non-coders can understand what is tested. |
| **REST Assured** | Automatically tests backend API endpoints, status codes, JSON structure (JSON Schema), response time, and security rules. |
| **Postman** | Manual API testing tool with a ready-made 12-request collection you can import and run. |
| **Java JDBC + SQL** | Connects directly to MySQL to check for duplicate IDs, missing audit logs, orphan rows, and API-to-database accuracy. |
| **Allure Reports** | Turns raw test results into a rich, visual HTML dashboard (published live to GitHub Pages!). |

### DevOps (How It Builds & Runs Anywhere)
| Tool | Plain-English Role |
|---|---|
| **Docker & Docker Compose** | Packages MySQL + Backend + Frontend into containers so the whole system runs with **one command**. |
| **GitHub Actions (CI/CD)** | Automatically builds the app, starts a real MySQL 8 database, runs all 43 tests, and publishes the Allure Report on every push to `main`. |

---

## 5. Who Uses LabSure? (4 User Roles)

Security is enforced on **both** the frontend menus AND the backend API (so a user cannot bypass restrictions by typing a URL or calling an API directly):

| Role | What They Can Do | What Is Blocked |
|---|---|---|
| **Administrator** | Everything: manage users, settings, register/edit/archive samples, assign technicians, view audit logs & dashboard | — |
| **Laboratory Technician** | View assigned samples, start testing, enter results, submit panels for review | Cannot approve own results, register samples, or manage users |
| **Reviewer** | Review submitted results, approve or reject (must give a reason), generate approved PDF reports, view audit logs | Cannot manage users or register samples |
| **Viewer** | Read-only access to permitted samples and **approved** PDF reports | Cannot create, edit, assign, approve, or see audit logs |

### Demo Accounts (For Testing Locally)
*(Change passwords via `LABSURE_DEMO_*_PASSWORD` environment variables or disable seeding with `LABSURE_SEED_ENABLED=false` in production.)*

| Role | Username | Password |
|---|---|---|
| Administrator | `admin` | `Admin@123` |
| Technician 1 | `technician` | `Tech@123` |
| Technician 2 | `technician2` | `Tech@123` |
| Reviewer | `reviewer` | `Review@123` |
| Viewer | `viewer` | `Viewer@123` |

---

## 6. How the Two Parts Fit Together

```mermaid
flowchart LR
    User["Human User / Browser"] --> UI["React 18 + TypeScript<br/>Frontend"]
    UI -->|REST API + JWT| API["Spring Boot 3.4<br/>Backend"]
    API -->|JPA / HikariCP| DB[("MySQL 8.0<br/>13 Tables")]

    SEL["Selenium + TestNG<br/>+ Cucumber BDD"] -->|Tests UI| UI
    RA["REST Assured +<br/>Postman"] -->|Tests API| API
    JDBC["Java JDBC +<br/>20 SQL Queries"] -->|Checks DB| DB
    SEL & RA & JDBC --> ALLURE["Allure HTML Report<br/>(GitHub Pages)"]
```

Full ER diagrams and workflow diagrams live in [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md).

---

## 7. Verified Automated Test Results

Every push to `main` runs all 5 test suites in [GitHub Actions Run #52701789615](https://github.com/Sowmya14aa/labsure-lims-qa-automation/actions/runs/52701789615) against a **real MySQL 8.0 container** and **headless Google Chrome**:

| Test Layer | Tool Used | Tests Run | Passed | Failed | CI Duration |
|---|---|---:|---:|---:|---:|
| Backend Integration | Spring Boot `MockMvc` + JUnit 5 | 5 | 5 | 0 | ~11 s |
| API Contract & Security | REST Assured + JSON Schema | 11 | 11 | 0 | 4.20 s |
| Database Integrity & Reconciliation | Java JDBC + **MySQL 8.0** | 6 | 6 | 0 | 1.90 s |
| End-to-End UI Automation | Selenium 4 + TestNG (Headless Chrome) | 13 | 13 | 0 | 37.13 s |
| BDD Acceptance Scenarios | Cucumber 7 (5 `.feature` files) | 8 | 8 | 0 | 13.15 s |
| **Total Verified** | | **43** | **43** | **0** | **100% Pass** |

Plus:
- **65 detailed manual test cases** in [docs/TEST_CASES.md](docs/TEST_CASES.md)
- **20 SQL validation queries** in [database/validation_queries.sql](database/validation_queries.sql) (`INNER JOIN`, `LEFT JOIN`, `RIGHT JOIN`, `GROUP BY`, `HAVING`, subqueries, duplicates, orphan checks, segregation-of-duties checks)
- **12-request Postman collection** in [postman/](postman/)
- **5 real bugs discovered, documented, fixed, and retested** in [docs/BUG_REPORTS.md](docs/BUG_REPORTS.md) — including `BUG-005`, where our CI runner caught a real same-second JWT collision during concurrent session logout!

---

## 8. Folder Structure

```
labsure-lims-qa-automation/
├── .github/workflows/labsure-ci-cd.yml   # Automated build + MySQL 8 + E2E QA + Allure deploy
├── backend/                              # Spring Boot 3.4 REST API + Dockerfile
├── frontend/                             # React 18 + TypeScript UI + Nginx Dockerfile + vercel.json
├── database/                             # schema.sql, seed.sql, validation_queries.sql (20 queries)
├── qa-automation/                        # Independent Java QA Automation Framework (Maven)
│   ├── src/main/java/com/labsure/qa/     # ConfigManager, DriverFactory, ApiClient, DatabaseManager, Page Objects
│   └── src/test/java/com/labsure/qa/     # UI, API, DB, and Cucumber BDD tests + JSON schemas + feature files
├── postman/                              # Postman collection + environments + runner guide
├── docs/                                 # SRS, Test Plan, 65 Test Cases, RTM, Bugs, Interview Prep, Screenshots
├── docker-compose.yml                    # Run MySQL 8 + Backend + Frontend together
├── render.yaml                           # Ready-to-deploy Render blueprint
└── .env.example                          # Placeholder environment variables (zero secrets committed)
```

---

## 9. How to Run Locally (Step by Step)

### Option 1: Docker Compose (Easiest Full Stack with MySQL 8)
```bash
cp .env.example .env
# Edit .env and set your own strong local passwords and JWT_SECRET
docker compose up --build
```
Open:
- Frontend UI: `http://localhost:3000`
- Backend Health: `http://localhost:8080/api/health`
- Swagger UI: `http://localhost:8080/swagger-ui.html`

### Option 2: Run Manually Without Docker (Zero MySQL Setup Using H2 Profile)
```bash
# Terminal 1 — Backend
cd backend
mvn clean test
mvn spring-boot:run -Dspring-boot.run.profiles=h2

# Terminal 2 — Frontend
cd frontend
npm install
npm run dev
```
Open `http://localhost:5173`.

### Option 3: Run the Independent QA Automation Suites
```bash
cd qa-automation

# 1. API tests (REST Assured + JSON Schema)
mvn test -DsuiteXmlFile=testng-api.xml -Dapi.base.url=http://localhost:8080/api

# 2. UI tests (Selenium + TestNG in headless Chrome)
mvn test -DsuiteXmlFile=testng-ui.xml -Dbase.url=http://localhost:5173 -Dheadless=true

# 3. BDD tests (Cucumber feature files)
mvn test -DsuiteXmlFile=testng-bdd.xml -Dbase.url=http://localhost:5173 -Dheadless=true

# 4. Database tests (Java JDBC against MySQL 8)
mvn test -DsuiteXmlFile=testng-db.xml -Ddb.url=jdbc:mysql://localhost:3306/labsure_lims -Ddb.user=labsure_user -Ddb.password=YOUR_PASSWORD

# 5. Build visual Allure Report
mvn allure:report
```

---

## 10. All QA & Engineering Documentation

| Document | What It Covers |
|---|---|
| [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) | System architecture, workflow state machine, JWT sequence diagram, ER diagram |
| [docs/SRS.md](docs/SRS.md) | Complete functional & non-functional requirements |
| [docs/TEST_PLAN.md](docs/TEST_PLAN.md) | IEEE 829-aligned test strategy, scope, entry/exit criteria, quality gates |
| [docs/TEST_CASES.md](docs/TEST_CASES.md) | 65 manual test cases across all modules |
| [docs/RTM.md](docs/RTM.md) | Requirement Traceability Matrix linking requirements to tests |
| [docs/BUG_REPORTS.md](docs/BUG_REPORTS.md) | 5 real defects found, fixed, and retested (plus [template](docs/BUG_REPORT_TEMPLATE.md)) |
| [docs/TEST_EXECUTION_REPORT.md](docs/TEST_EXECUTION_REPORT.md) | Exact verified local & CI/CD execution logs |
| [docs/TEST_SUMMARY_REPORT.md](docs/TEST_SUMMARY_REPORT.md) | Final release-readiness verdict and coverage metrics |
| [docs/TESTING_METHODOLOGIES.md](docs/TESTING_METHODOLOGIES.md) | How 16 testing types (BVA, EP, smoke, regression, etc.) apply to LabSure |
| [docs/API_TESTING_DOCS.md](docs/API_TESTING_DOCS.md) | Endpoint contracts, status codes, and example JSON payloads |
| [docs/DATABASE_TESTING_DOCS.md](docs/DATABASE_TESTING_DOCS.md) | SQL integrity invariants and JDBC validation guide |
| [docs/REGRESSION_CHECKLIST.md](docs/REGRESSION_CHECKLIST.md) | Release regression checklist |
| [docs/EXPLORATORY_TESTING_CHARTER.md](docs/EXPLORATORY_TESTING_CHARTER.md) | Exploratory testing missions & heuristics |
| [docs/INTERVIEW_PREP.md](docs/INTERVIEW_PREP.md) | 2-minute project pitch, resume bullets, and 20 interview Q&As |

---

## 11. Known Limitations & Future Improvements
- **JWT logout list** is stored in memory (good for single-server demos; multi-server production apps should store revoked tokens in Redis).
- **Live cloud deployment** (Railway / Vercel / Render) requires connecting your own hosting account — Dockerfiles, `render.yaml`, and `frontend/vercel.json` are already prepared.
- **Planned upgrades:** Flyway versioned DB migrations, parallel Selenium Grid cross-browser testing, k6 load testing, and email notifications on sample approval/rejection.
