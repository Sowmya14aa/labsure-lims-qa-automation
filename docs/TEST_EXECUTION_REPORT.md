# Test Execution Report — LabSure LIMS

**Execution Date:** 2026-12-30  
**Environment:** Windows 11 • Temurin JDK 21.0.13 • Node.js 24.15 • Google Chrome 159 (headless) • Spring Boot 3.4.2 (`h2` MySQL-mode locally; MySQL 8.0 in GitHub Actions)

## 1. Verified CI/CD & Local Execution Summary

**Verified GitHub Actions Run:** https://github.com/Sowmya14aa/labsure-lims-qa-automation/actions/runs/52701789615 (PASSED — **43/43 tests**)  
**Allure Report (GitHub Pages):** https://sowmya14aa.github.io/labsure-lims-qa-automation/

| Test Suite | Command | Tests Run | Passed | Failed | Errors | Skipped | CI Duration | Exit |
|---|---|---:|---:|---:|---:|---:|---:|---:|
| Backend Integration (`MockMvc`) | `mvn clean verify` (`backend/`) | 5 | 5 | 0 | 0 | 0 | ~11 s | 0 |
| REST Assured API Suite | `mvn test -DsuiteXmlFile=testng-api.xml` | 11 | 11 | 0 | 0 | 0 | 4.20 s | 0 |
| JDBC MySQL 8.0 Suite | `mvn test -DsuiteXmlFile=testng-db.xml` | 6 | 6 | 0 | 0 | 0 | 1.90 s | 0 |
| Selenium + TestNG UI Suite | `mvn test -DsuiteXmlFile=testng-ui.xml` | 13 | 13 | 0 | 0 | 0 | 37.13 s | 0 |
| Cucumber BDD Suite | `mvn test -DsuiteXmlFile=testng-bdd.xml` | 8 | 8 | 0 | 0 | 0 | 13.15 s | 0 |
| **Total (CI/CD Run)** | | **43** | **43** | **0** | **0** | **0** | **3m 25s** | **0** |

## 2. Frontend Production Build Verification
- `npm run build` (`tsc -b && vite build`): **PASSED** in 9.48 s (`dist/assets/index-*.js` built cleanly, zero TypeScript errors).

## 3. Defects Identified & Fixed Before Sign-off
- `BUG-001` — Typo `'TECHNER'` in `ApprovalController` `@PreAuthorize` annotation (Fixed & retested).
- `BUG-002` — Missing explicit wait in `SampleUiTest.testSearchNonexistentSampleShowsEmptyState` (Fixed & retested).
- `BUG-003` — Missing `contents: write` permission in GitHub Actions workflow for Allure Pages publish (Fixed).
- `BUG-004` — Added `frontend/src/vite-env.d.ts` for strict `import.meta.env` typing (Fixed & retested).
- `BUG-005` — Same-second JWT collision caught by CI; fixed by adding unique UUID `jti` claim in `JwtTokenProvider.java` (Fixed & verified green in CI Run #52701789615).
