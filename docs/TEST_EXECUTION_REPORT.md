# Test Execution Report — LabSure LIMS

**Execution Date:** 2026-12-30  
**Environment:** Windows 11 • Temurin JDK 21.0.13 • Node.js 24.15 • Google Chrome 159 (headless) • Spring Boot 3.4.2 (`h2` MySQL-mode locally; MySQL 8.0 in GitHub Actions)

## 1. Local Verified Execution Summary

| Test Suite | Command | Tests Run | Passed | Failed | Errors | Skipped | Duration | Exit |
|---|---|---:|---:|---:|---:|---:|---:|---:|
| Backend Integration (`MockMvc`) | `mvn clean test` (`backend/`) | 5 | 5 | 0 | 0 | 0 | 20.77 s | 0 |
| REST Assured API Suite | `mvn test -DsuiteXmlFile=testng-api.xml` | 11 | 11 | 0 | 0 | 0 | 23.26 s | 0 |
| Selenium + TestNG UI Suite | `mvn test -DsuiteXmlFile=testng-ui.xml` | 13 | 13 | 0 | 0 | 0 | 72.50 s | 0 |
| Cucumber BDD Suite | `mvn test -DsuiteXmlFile=testng-bdd.xml` | 8 | 8 | 0 | 0 | 0 | 26.72 s | 0 |
| **Total (Local Run)** | | **37** | **37** | **0** | **0** | **0** | **143.25 s** | **0** |

> **Database Suite Note:** `testng-db.xml` (JDBC MySQL 8 integrity & API-to-DB reconciliation) executes automatically against a real **MySQL 8.0** service container inside GitHub Actions CI/CD (`.github/workflows/labsure-ci-cd.yml`). See the GitHub Actions run logs for verified MySQL 8 JDBC results.

## 2. Frontend Production Build Verification
- `npm run build` (`tsc -b && vite build`): **PASSED** in 9.48 s (`dist/assets/index-*.js` built cleanly, zero TypeScript errors).

## 3. Defects Identified & Fixed Before Sign-off
- `BUG-001` — Typo `'TECHNER'` in `ApprovalController` `@PreAuthorize` annotation (Fixed & retested).
- `BUG-002` — Missing explicit wait in `SampleUiTest.testSearchNonexistentSampleShowsEmptyState` (Fixed & retested).
- `BUG-003` — Missing `contents: write` permission in GitHub Actions workflow for Allure Pages publish (Fixed).
- `BUG-004` — Added `frontend/src/vite-env.d.ts` for strict `import.meta.env` typing (Fixed & retested).
