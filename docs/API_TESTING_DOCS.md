# REST API Testing Documentation — LabSure LIMS

Interactive OpenAPI 3 documentation is served live at **`/swagger-ui.html`** (spec at **`/v3/api-docs`**).

## Endpoint Contract Summary

| Method | Endpoint | Auth / Roles | Purpose | Expected Codes |
|---|---|---|---|---|
| `GET` | `/api/health` | Public | Health check | `200` |
| `POST` | `/api/auth/login` | Public | Authenticate & issue JWT | `200`, `400`, `401`, `403` |
| `POST` | `/api/auth/logout` | Any authenticated | Revoke active JWT | `200`, `401` |
| `GET` | `/api/auth/me` | Any authenticated | Current user profile | `200`, `401` |
| `GET` | `/api/dashboard/summary` | Any authenticated | Live DB KPIs & chart series | `200`, `401` |
| `GET` | `/api/samples` | Any authenticated | Search, filter, paginate samples | `200`, `401` |
| `GET` | `/api/samples/{id}` | Any authenticated | Sample detail by ID | `200`, `404` |
| `POST` | `/api/samples` | `ADMIN` | Register new sample (`LS-YYYY-NNNN`) | `201`, `400`, `403`, `409` |
| `PUT` | `/api/samples/{id}` | `ADMIN` | Update non-completed sample | `200`, `400`, `403`, `409`, `422` |
| `DELETE` | `/api/samples/{id}` | `ADMIN` | Archive (soft-delete) sample | `204`, `403`, `404` |
| `GET` | `/api/assignments` | Any authenticated | List assignments (Tech scoped) | `200` |
| `POST` | `/api/assignments` | `ADMIN` | Assign sample to technician | `201`, `403`, `422` |
| `PATCH` | `/api/assignments/{id}/start` | `ADMIN`, `TECHNICIAN` | Mark `IN_PROGRESS` | `200`, `403`, `422` |
| `GET` | `/api/results` | Any authenticated | List test results | `200` |
| `POST` | `/api/results` | `ADMIN`, `TECHNICIAN` | Save draft parameter value | `201`, `403`, `422` |
| `POST` | `/api/results/assignment/{id}/submit` | `ADMIN`, `TECHNICIAN` | Submit mandatory panel | `200`, `403`, `422` |
| `GET` | `/api/approvals` | `ADMIN`, `REVIEWER`, `TECHNICIAN` | Decision history | `200`, `403` |
| `POST` | `/api/approvals/{assignmentId}/approve` | `ADMIN`, `REVIEWER` | Approve (no self-approval) | `200`, `403`, `422` |
| `POST` | `/api/approvals/{assignmentId}/reject` | `ADMIN`, `REVIEWER` | Reject (reason mandatory) | `200`, `403`, `422` |
| `GET` | `/api/reports` | Any (Viewer: approved only) | List reports | `200` |
| `POST` | `/api/reports` | `ADMIN`, `REVIEWER` | Generate PDF report | `201`, `403`, `422` |
| `GET` | `/api/reports/{id}/download` | Any (Viewer: approved only) | Download `%PDF` bytes | `200`, `403`, `404` |
| `GET` | `/api/audit-logs` | `ADMIN`, `REVIEWER` | Paginated audit trail | `200`, `403` |
| `GET/POST/PUT` | `/api/users` | `ADMIN` | User & role administration | `200`, `201`, `403`, `409` |
| `GET/PUT` | `/api/settings` | `ADMIN` | Application configuration | `200`, `403`, `404` |

## Example Login Request & Response
```json
// POST /api/auth/login
{ "username": "admin", "password": "<password>" }

// 200 OK
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "tokenType": "Bearer",
  "expiresIn": 86400000,
  "user": { "id": 1, "username": "admin", "email": "admin@labsure.demo", "roles": ["ADMIN"], "active": true }
}
```
## Standardized Error Schema
```json
{
  "timestamp": "2026-12-30T06:30:00Z",
  "status": 422,
  "error": "Business Rule Violation",
  "message": "A rejection reason is mandatory when rejecting test results",
  "path": "/api/approvals/3/reject"
}
```
