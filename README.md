<div align="center">

# LabSure — Laboratory Information Management System (LIMS)
### with Independent End-to-End Java QA Automation Framework

A production-style full-stack Laboratory Information Management System paired with a decoupled **Selenium WebDriver, TestNG, Cucumber BDD, REST Assured, JDBC, Allure Reports, Docker & GitHub Actions** quality assurance framework.

[![CI/CD Pipeline](https://github.com/Sowmya14aa/labsure-lims-qa-automation/actions/workflows/labsure-ci-cd.yml/badge.svg)](https://github.com/Sowmya14aa/labsure-lims-qa-automation/actions/workflows/labsure-ci-cd.yml)
![Java 17/21](https://img.shields.io/badge/Java-17%20%2F%2021-blue)
![Spring Boot 3.4](https://img.shields.io/badge/Spring%20Boot-3.4.2-6DB33F)
![React 18 + TS](https://img.shields.io/badge/React%2018-TypeScript-61DAFB)
![MySQL 8](https://img.shields.io/badge/MySQL-8.0-4479A1)
![Selenium 4](https://img.shields.io/badge/Selenium-4.27.0-43B02A)
![REST Assured](https://img.shields.io/badge/REST%20Assured-5.5.0-009688)

</div>

---

## 1. Project Overview & Business Problem

Analytical laboratories handle high-stakes sample workflows where spreadsheets and manual handoffs cause duplicate IDs, untracked status changes, unauthorized result approvals, and missing audit history.

**LabSure** models a realistic internal enterprise LIMS managing the complete lifecycle:

```
REGISTERED → ASSIGNED → IN_PROGRESS → SUBMITTED_FOR_REVIEW → APPROVED / REJECTED → COMPLETED
```

The repository intentionally separates two independently understandable components:
1. **The Web Application** (`backend/` + `frontend/` + `database/`) — Spring Boot 3.4 REST API, React 18/TypeScript dashboard, OpenPDF reporting, and normalized MySQL 8 schema.
2. **The Independent QA Automation Framework** (`qa-automation/` + `postman/`) — Black-box UI, API, and database testing with Allure Reports and failure screenshots.

> **Disclaimer:** All sample records, reference ranges, and test results are **synthetic demonstration data** for software engineering and QA portfolio purposes only.

---

## 2. Application Screenshots

| Login & Demo Accounts | Live Laboratory Dashboard |
|---|---|
| ![LabSure Login](docs/screenshots/01-login.png) | ![LabSure Dashboard](docs/screenshots/02-dashboard.png) |

| Sample Management | Register Sample |
|---|---|
| ![Samples Table](docs/screenshots/03-samples.png) | ![Register Sample](docs/screenshots/04-register-sample.png) |

| Result Review & Approvals | Laboratory Reports |
|---|---|
| ![Approvals Queue](docs/screenshots/05-approvals.png) | ![Reports](docs/screenshots/06-reports.png) |

| Immutable Audit Trail | Swagger / OpenAPI 3 Docs |
|---|---|
| ![Audit Logs](docs/screenshots/07-audit-logs.png) | ![Swagger UI](docs/screenshots/08-swagger-ui.png) |

---

## 3. Verified QA Execution Results

**GitHub Actions Run:** [Run #52701789615 (PASSED)](https://github.com/Sowmya14aa/labsure-lims-qa-automation/actions/runs/52701789615) — executed on Ubuntu with **MySQL 8.0** service container and headless Chrome.

| Test Suite | Tests Run | Passed | Failed | Skipped | CI Duration |
|---|---:|---:|---:|---:|---:|
| Backend Integration (`Spring Boot MockMvc`) | 5 | 5 | 0 | 0 | ~11 s |
| REST Assured API + JSON Schema Suite | 11 | 11 | 0 | 0 | 4.20 s |
| JDBC Database Integrity & Reconciliation (**MySQL 8.0**) | 6 | 6 | 0 | 0 | 1.90 s |
| Selenium WebDriver + TestNG UI Suite (Headless Chrome) | 13 | 13 | 0 | 0 | 37.13 s |
| Cucumber BDD Suite (5 Feature Files) | 8 | 8 | 0 | 0 | 13.15 s |
| **Total Verified in CI/CD** | **43** | **43** | **0** | **0** | **3m 25s (total)** |

---

## 4. Live Links & Verification Status

| Resource | Link / Status |
|---|---|
| **GitHub Repository** | https://github.com/Sowmya14aa/labsure-lims-qa-automation |
| **GitHub Actions CI/CD (Verified Green)** | https://github.com/Sowmya14aa/labsure-lims-qa-automation/actions/runs/52701789615 |
| **Allure HTML Report (GitHub Pages)** | https://sowmya14aa.github.io/labsure-lims-qa-automation/ |
| **Live Web App / Swagger API** | Deployment manifests ready (`render.yaml`, `frontend/vercel.json`, `docker-compose.yml`); requires hosting account authorization to publish live cloud instances |

---

## 3. Technology Stack

| Layer | Technologies |
|---|---|
| **Frontend** | React 18.3, TypeScript 5.7, Vite 6.0, Tailwind CSS 3.4, Axios, React Router 6, Recharts, Lucide Icons |
| **Backend** | Java 17 target (JDK 21 LTS), Spring Boot 3.4.2, Spring Web, Spring Data JPA, Spring Security, JJWT 0.12.6, Bean Validation, springdoc OpenAPI 3, OpenPDF 2.0.3, Actuator |
| **Database** | MySQL 8.0 (13 normalized tables with PK/FK/UK/CHECK/Indexes) + optional H2 MySQL-mode demo profile |
| **UI Automation** | Java, Selenium WebDriver 4.27 (Selenium Manager), TestNG 7.10, Cucumber BDD 7.20, Page Object Model |
| **API Automation** | REST Assured 5.5, JSON Schema Validator, Postman Collection (12 chained requests) |
| **Database Testing** | Java JDBC (`PreparedStatement`), 20 SQL Validation Queries (`database/validation_queries.sql`) |
| **Reporting** | Allure Reports 2.29, TestNG Surefire Reports, Cucumber HTML Report, Screenshots on Failure |
| **DevOps** | Docker (multi-stage), Docker Compose, GitHub Actions CI/CD (MySQL 8 service container) |

---

## 4. Architecture & Database ER Diagram

Full diagrams are documented in [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md).

```mermaid
flowchart LR
    UI["React 18 + TypeScript<br/>Vite + Tailwind + Recharts"] -->|Axios + JWT| API["Spring Boot 3.4 API<br/>Security + JPA + OpenPDF"]
    API -->|HikariCP / JDBC| DB[("MySQL 8.0<br/>13 Normalized Tables")]
    SEL["Selenium 4 + TestNG<br/>Cucumber BDD + POM"] -->|Headless Chrome| UI
    RA["REST Assured + JSON Schema<br/>Postman Collection"] -->|HTTP / JSON| API
    JDBC["Java JDBC Validator<br/>20 SQL Queries"] -->|SQL Checks| DB
```

---

## 5. Application Modules & Role-Based Access Control (RBAC)

| Module | Route | Summary |
|---|---|---|
| Authentication | `/login` | BCrypt login, HS256 JWT issuance, server-side token revocation on logout |
| Dashboard | `/` | Live DB KPIs, status distribution pie chart, monthly bar chart, technician workload, recent audit feed |
| Samples | `/samples` | Search (code/name/client), filters (type/status/date), pagination, edit, soft-archive |
| Register Sample | `/samples/register` | Auto-generated `LS-YYYY-NNNN` IDs, mandatory validation, duplicate `409` prevention |
| Test Assignments | `/assignments` | Admin allocates samples to active technicians under test categories; Tech starts testing |
| Test Results | `/results` | Parameter entry with auto `LOW/NORMAL/HIGH` flagging, non-numeric rejection, complete panel submission |
| Approvals | `/approvals` | Segregated review queue; self-approval blocked; mandatory rejection reason (`422`) |
| Laboratory Reports | `/reports` | Server-side OpenPDF certificates (`RPT-YYYY-NNNN`); Viewers see `APPROVED` reports only |
| Audit Logs | `/audit-logs` | Searchable, paginated immutable event trail with JSON snapshots |
| User Management | `/users` | Admin creates/updates accounts, roles, and activation status |
| Settings | `/settings` | Live configuration (org name, ID prefixes, SLA turnaround, governance flags) |

### Safe Portfolio Demo Accounts (Synthetic Only)
Seeded automatically when `LABSURE_SEED_ENABLED=true`. Override passwords via environment variables (`LABSURE_DEMO_*_PASSWORD`) or disable seeding in production (`LABSURE_SEED_ENABLED=false`).

| Role | Username | Email | Default Demo Password |
|---|---|---|---|
| **Administrator** | `admin` | `admin@labsure.demo` | `Admin@123` |
| **Technician** | `technician` | `tech@labsure.demo` | `Tech@123` |
| **Technician 2** | `technician2` | `tech2@labsure.demo` | `Tech@123` |
| **Reviewer** | `reviewer` | `reviewer@labsure.demo` | `Review@123` |
| **Viewer** | `viewer` | `viewer@labsure.demo` | `Viewer@123` |

---

## 6. Repository Structure

```
labsure-lims-qa-automation/
├── .github/workflows/labsure-ci-cd.yml   # Quality-gated CI/CD + MySQL 8 + Allure Pages
├── backend/                              # Spring Boot 3.4 REST API + Dockerfile + integration tests
├── frontend/                             # React 18 + TypeScript + Vite + Nginx Dockerfile + vercel.json
├── database/                             # schema.sql, seed.sql, validation_queries.sql (20 queries)
├── qa-automation/                        # Independent Java QA Automation Framework (Maven)
│   ├── src/main/java/com/labsure/qa/     # ConfigManager, DriverFactory, ApiClient, DatabaseManager, POM pages
│   └── src/test/java/com/labsure/qa/     # UI (TestNG), API (REST Assured), DB (JDBC), Cucumber BDD tests
├── postman/                              # Collection + Local/Prod environments + guide
├── docs/                                 # SRS, Test Plan, 65 Test Cases, RTM, Bugs, Methodologies, Interview Prep
├── docker-compose.yml                    # MySQL 8 + Backend + Frontend orchestrated stack
├── render.yaml                           # Ready-to-use Render Blueprint
└── .env.example                          # Placeholders only (no secrets)
```

---

## 7. Quick Start Commands

### Option A: Docker Compose (Recommended Full Stack with MySQL 8)
```bash
cp .env.example .env
# Edit .env with strong values
docker compose up --build
```
- Frontend: `http://localhost:3000`
- Backend API: `http://localhost:8080/api/health`
- Swagger UI: `http://localhost:8080/swagger-ui.html`

### Option B: Local Development (Backend + Frontend)
```bash
# Backend (MySQL 8 default, or add -Dspring-boot.run.profiles=h2 for zero-setup local mode)
cd backend
mvn clean test
mvn spring-boot:run -Dspring-boot.run.profiles=h2

# Frontend (separate terminal)
cd frontend
npm install
npm run dev
```

### Option C: Run Independent QA Automation Suites
```bash
cd qa-automation

# REST Assured API suite (with JSON Schema validation)
mvn test -DsuiteXmlFile=testng-api.xml -Dapi.base.url=http://localhost:8080/api

# Selenium WebDriver + TestNG UI suite (headless Chrome)
mvn test -DsuiteXmlFile=testng-ui.xml -Dbase.url=http://localhost:5173 -Dheadless=true

# Cucumber BDD suite
mvn test -DsuiteXmlFile=testng-bdd.xml -Dbase.url=http://localhost:5173 -Dheadless=true

# JDBC Database integrity & reconciliation suite (MySQL 8)
mvn test -DsuiteXmlFile=testng-db.xml -Ddb.url=jdbc:mysql://localhost:3306/labsure_lims -Ddb.user=labsure_user -Ddb.password=<PASS>

# Generate & open Allure report
mvn allure:report
```

---

## 8. QA Documentation Suite

- [System Architecture & ER Diagram](docs/ARCHITECTURE.md)
- [Software Requirements Specification (SRS)](docs/SRS.md)
- [Test Plan (IEEE 829 Aligned)](docs/TEST_PLAN.md)
- [65 Detailed Manual Test Cases](docs/TEST_CASES.md)
- [Requirement Traceability Matrix (RTM)](docs/RTM.md)
- [Actual Defect Reports](docs/BUG_REPORTS.md) & [Template](docs/BUG_REPORT_TEMPLATE.md)
- [Testing Methodologies (16 Techniques)](docs/TESTING_METHODOLOGIES.md)
- [API Testing Documentation](docs/API_TESTING_DOCS.md) & [Postman Guide](postman/POSTMAN_GUIDE.md)
- [Database Testing Documentation](docs/DATABASE_TESTING_DOCS.md) & [20 SQL Queries](database/validation_queries.sql)
- [Regression Checklist](docs/REGRESSION_CHECKLIST.md) & [Exploratory Charters](docs/EXPLORATORY_TESTING_CHARTER.md)
- [Interview Preparation Guide & Resume Bullets](docs/INTERVIEW_PREP.md)

---

## 9. Known Limitations & Future Enhancements
- In-memory JWT revocation list (`TokenRevocationService`) is single-node; multi-replica production deployments should move revocation tracking to Redis.
- Optional H2 profile is provided for zero-setup demos/unit tests; production & CI always use MySQL 8.0.
- Planned enhancements: Flyway versioned database migrations, parallel Selenium Grid cross-browser execution, k6 performance tests, and email notifications on approval/rejection.
