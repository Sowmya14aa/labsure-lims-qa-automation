# Database Testing Documentation — LabSure LIMS

## Validation Strategy
Database verification is performed at two levels:
1. **Manual / CI SQL Validation Script:** `database/validation_queries.sql` (20 queries covering `INNER JOIN`, `LEFT JOIN`, `RIGHT JOIN`, `GROUP BY`, `HAVING`, subqueries, correlated subqueries, aggregate functions, duplicate detection, orphan checks, NULL hygiene, audit completeness, and segregation of duties).
2. **Automated Java JDBC Suite:** `qa-automation/src/test/java/com/labsure/qa/db/DatabaseIntegrityTest.java` executes assertions directly against MySQL 8 using parameterized JDBC `PreparedStatement` queries, including live **API → Database Reconciliation**.

## Key Integrity Invariants
| Check | Query Ref | Expected Result |
|---|---|---|
| Unique `sample_code` | Q02 | `0` duplicates |
| Unique business key `(name, type, client, received_date)` | Q03 | `0` duplicates |
| Segregation of duties (`reviewer_id = entered_by_id`) | Q10 | `0` violations |
| Rejected approvals missing `rejection_reason` | Q11 | `0` violations |
| Orphan `test_results` without valid assignment/parameter | Q12 | `0` rows |
| Samples missing `SAMPLE_CREATED` audit entry | Q15 | `0` rows |
| Approved reports without `APPROVED` decision | Q18 | `0` rows |
