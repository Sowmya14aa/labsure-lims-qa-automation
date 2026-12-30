# Exploratory Testing Charters — LabSure LIMS

## Charter 1: Segregation of Duties & Privilege Escalation
- **Mission:** Explore whether a Technician or Viewer can bypass frontend menu hiding to approve results, register samples, view audit logs, or download unapproved data.
- **Time Box:** 45 minutes
- **Heuristics:** Direct URL navigation (`/samples/register`, `/users`, `/settings`, `/audit-logs`), DevTools token replay, cross-role session switching in the same browser profile.

## Charter 2: Concurrent Double-Submission & Duplicate Prevention
- **Mission:** Test rapid double-clicks on Register Sample, Approve, and Generate Report buttons to ensure uniqueness constraints and idempotent UX prevent duplicate rows.
- **Time Box:** 30 minutes
- **Heuristics:** Fast clicking, browser Back/Forward after submission, resubmitting identical form payloads with different casing (`water` vs `Water`).

## Charter 3: Token Expiry & Stale Tab Handling
- **Mission:** Open two browser tabs logged in as Admin; sign out in Tab 1; trigger mutations in Tab 2. Confirm Tab 2 cleanly receives `401`, clears localStorage, and redirects to `/login`.
- **Time Box:** 25 minutes
