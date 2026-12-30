# Postman Collection Execution Guide

## Files Included
- `LabSure_LIMS_API.postman_collection.json` — 12 chained requests including health check, JWT login, live dashboard, paginated sample search, registration, negative 401 test, assignments, approvals, reports, audit logs, soft-delete cleanup, and JWT logout revocation.
- `LabSure_Local.postman_environment.json` — Local environment (`http://localhost:8080/api`).
- `LabSure_Production.postman_environment.json` — Template for deployed environments.

## Running in Postman UI
1. Open Postman → **Import** → select the collection and `LabSure_Local.postman_environment.json`.
2. Select **LabSure Local** in the environment dropdown.
3. Click the collection → **Run collection** → **Run LabSure LIMS API Collection**.
4. Verify all assertion scripts pass.

## Running via Newman CLI
```bash
npx newman run postman/LabSure_LIMS_API.postman_collection.json \
  -e postman/LabSure_Local.postman_environment.json
```
