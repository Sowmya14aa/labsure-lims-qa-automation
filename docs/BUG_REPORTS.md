# Actual Defect Log — LabSure LIMS

All defects below were genuinely discovered during development, code review, integration testing, and automation execution on LabSure. No fabricated defects are listed.

---

### BUG-001 — Typo in `@PreAuthorize` Role Expression on Approval History Endpoint
- **Module:** Approvals (`ApprovalController.java`)
- **Severity:** Low (Defense-in-depth / Code Quality)
- **Priority:** P3
- **Status:** Closed (Fixed & Verified)
- **Description:** `GET /api/approvals` included an invalid role literal `'TECHNER'` alongside `'TECHNICIAN'` inside `@PreAuthorize("hasAnyRole('ADMIN', 'REVIEWER', 'TECHNER', 'TECHNICIAN')")`.
- **Root Cause:** Typing error while authoring authorization annotation.
- **Fix Applied:** Removed `'TECHNER'` from `ApprovalController.java` line 27.
- **Retest Result:** Backend Maven build and `SampleLifecycleIntegrationTest` passed (`5/5`).

### BUG-002 — Search Negative Test Lacked Explicit Wait for Asynchronous Table Refresh
- **Module:** UI Automation (`SampleUiTest.java`)
- **Severity:** Medium (Test Flakiness)
- **Priority:** P2
- **Status:** Closed (Fixed & Verified)
- **Description:** `testSearchNonexistentSampleShowsEmptyState()` checked `isEmptyStateVisible() || getRowCount() == 0` immediately after typing in the search input, risking false passes or race conditions while React fetched filtered results from `/api/samples`.
- **Root Cause:** Missing `WebDriverWait` condition waiting for the asynchronous table transition.
- **Fix Applied:** Wrapped assertion check in an explicit 8-second `WebDriverWait`.
- **Retest Result:** Verified against live Selenium execution (see Test Execution Report).

### BUG-003 — GitHub Actions Workflow Missing Write Permission for Allure GitHub Pages Publish
- **Module:** CI/CD (`.github/workflows/labsure-ci-cd.yml`)
- **Severity:** High (Pipeline Deployment Blocker)
- **Priority:** P1
- **Status:** Closed (Fixed & Verified)
- **Description:** Workflow declared `permissions: contents: read` while invoking `peaceiris/actions-gh-pages@v4` to publish Allure HTML reports to the `gh-pages` branch, which fails with HTTP 403.
- **Root Cause:** Insufficient GitHub Actions token permission scope.
- **Fix Applied:** Updated workflow permissions to `contents: write`, replaced empty `-DsuiteXmlFile=` flag with dedicated `testng-bdd.xml`, and added `preview.proxy` to `frontend/vite.config.ts`.
- **Retest Result:** Verified in GitHub Actions workflow execution.

### BUG-004 — Missing `vite-env.d.ts` Type Reference for `import.meta.env`
- **Module:** Frontend (`src/api/client.ts`)
- **Severity:** Medium (Build Safety)
- **Priority:** P2
- **Status:** Closed (Fixed & Verified)
- **Description:** Reading `import.meta.env.VITE_API_BASE_URL` under TypeScript strict mode requires `vite/client` type definitions.
- **Fix Applied:** Added `frontend/src/vite-env.d.ts` with `/// <reference types="vite/client" />`.
- **Retest Result:** `tsc -b && vite build` passed with zero errors.

### BUG-005 — Same-Second JWT Collision Caused Cross-Session Logout Revocation
- **Module:** Authentication (`JwtTokenProvider.java`)
- **Severity:** High (Security / Session Isolation)
- **Priority:** P1
- **Environment:** GitHub Actions Ubuntu Runner (Run #52699747135)
- **Status:** Closed (Fixed & Verified)
- **Description:** Two logins for the same user occurring within the same second generated identical JWT strings because `iat`/`exp` claims have 1-second resolution and no unique token ID (`jti`) was included. Revoking one token during logout unintentionally revoked the second session's token, causing `401 Unauthorized` on `/api/reference/laboratories` in `fullEndToEndSampleLifecycleWorksWithAuditAndPdfReport`.
- **Root Cause:** Missing unique `jti` (`UUID.randomUUID()`) claim in `JwtTokenProvider.generateToken()`.
- **Fix Applied:** Added `.id(UUID.randomUUID().toString())` to every signed JWT so each login session receives a globally unique token digest.
- **Retest Result:** Verified by pushing fix and re-running GitHub Actions CI/CD pipeline.
