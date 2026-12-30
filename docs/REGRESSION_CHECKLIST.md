# Regression Testing Checklist — LabSure LIMS

Execute before every release tag or production deployment:

- [ ] `GET /api/health` returns `200 OK` with `"status": "UP"`.
- [ ] All 4 demo roles (`ADMIN`, `TECHNICIAN`, `REVIEWER`, `VIEWER`) can log in and see role-appropriate navigation only.
- [ ] `POST /api/auth/logout` immediately revokes the active JWT (`401` on replay).
- [ ] Admin registers a new sample and receives a unique `LS-YYYY-NNNN` code.
- [ ] Duplicate registration returns `409 Conflict` and does not create a second DB row.
- [ ] Search finds newly created sample; nonexistent search displays empty state cleanly.
- [ ] Status filter and pagination return accurate subsets.
- [ ] Admin assigns sample to active Technician; status changes `REGISTERED → ASSIGNED`.
- [ ] Technician records parameters (flags `LOW`/`NORMAL`/`HIGH` accurately computed) and submits panel.
- [ ] Non-numeric result value is rejected with `422`.
- [ ] Technician cannot approve their own results (`403` / SoD blocked).
- [ ] Reviewer rejection with empty reason is rejected (`422`).
- [ ] Reviewer approves submitted results; status changes to `APPROVED`.
- [ ] Approved PDF report generates (`RPT-YYYY-NNNN`), downloads with `%PDF` header, and marks sample `COMPLETED`.
- [ ] Viewer can download approved PDF reports but cannot register, assign, approve, or view audit logs.
- [ ] Audit trail contains entries for creation, assignment, submission, approval/rejection, and report generation.
- [ ] Dashboard counts match live database totals.
- [ ] `database/validation_queries.sql` returns zero violations across Q02, Q03, Q10, Q11, Q12, Q15, Q16, Q18.
