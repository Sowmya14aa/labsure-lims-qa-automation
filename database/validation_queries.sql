-- ==============================================================================
-- LabSure LIMS - SQL Validation & QA Verification Query Suite (20 Queries)
-- Demonstrates: INNER JOIN, LEFT JOIN, RIGHT JOIN, GROUP BY, HAVING,
--               Subqueries, Aggregates, Constraint Checks, Duplicate Detection
-- ==============================================================================

USE labsure_lims;

-- Q01: Verify row counts across all core tables
SELECT 'roles' AS table_name, COUNT(*) AS row_count FROM roles
UNION ALL SELECT 'users', COUNT(*) FROM users
UNION ALL SELECT 'user_roles', COUNT(*) FROM user_roles
UNION ALL SELECT 'laboratories', COUNT(*) FROM laboratories
UNION ALL SELECT 'test_categories', COUNT(*) FROM test_categories
UNION ALL SELECT 'test_parameters', COUNT(*) FROM test_parameters
UNION ALL SELECT 'samples', COUNT(*) FROM samples
UNION ALL SELECT 'sample_assignments', COUNT(*) FROM sample_assignments
UNION ALL SELECT 'test_results', COUNT(*) FROM test_results
UNION ALL SELECT 'result_approvals', COUNT(*) FROM result_approvals
UNION ALL SELECT 'generated_reports', COUNT(*) FROM generated_reports
UNION ALL SELECT 'audit_logs', COUNT(*) FROM audit_logs;

-- Q02: Detect duplicate sample_code values (expected: 0 rows)
SELECT sample_code, COUNT(*) AS duplicate_count
FROM samples
GROUP BY sample_code
HAVING COUNT(*) > 1;

-- Q03: Detect duplicate business keys (sample_name, sample_type, client_reference, received_date)
SELECT sample_name, sample_type, client_reference, received_date, COUNT(*) AS cnt
FROM samples
GROUP BY sample_name, sample_type, client_reference, received_date
HAVING COUNT(*) > 1;

-- Q04: INNER JOIN - Full sample lifecycle view with lab and registrar details
SELECT
    s.sample_code,
    s.sample_name,
    s.sample_type,
    s.status,
    s.priority,
    l.lab_code,
    l.name AS laboratory_name,
    u.username AS registered_by,
    s.received_date
FROM samples s
INNER JOIN laboratories l ON s.laboratory_id = l.id
INNER JOIN users u ON s.registered_by = u.id
WHERE s.archived = FALSE
ORDER BY s.received_date DESC;

-- Q05: INNER JOIN - Active assignments mapped to technicians and test categories
SELECT
    s.sample_code,
    s.status AS sample_status,
    sa.status AS assignment_status,
    tech.full_name AS technician_name,
    mgr.full_name AS assigned_by,
    tc.code AS category_code,
    sa.assigned_date
FROM sample_assignments sa
INNER JOIN samples s ON sa.sample_id = s.id
INNER JOIN users tech ON sa.technician_id = tech.id
INNER JOIN users mgr ON sa.assigned_by_id = mgr.id
INNER JOIN test_categories tc ON sa.category_id = tc.id
ORDER BY sa.assigned_date DESC;

-- Q06: LEFT JOIN - Find samples that have NOT yet been assigned to any technician
SELECT
    s.id,
    s.sample_code,
    s.sample_name,
    s.status,
    s.received_date
FROM samples s
LEFT JOIN sample_assignments sa ON s.id = sa.sample_id
WHERE sa.id IS NULL
  AND s.archived = FALSE;

-- Q07: RIGHT JOIN - Verify all test categories and count how many assignments use each
SELECT
    tc.code AS category_code,
    tc.name AS category_name,
    COUNT(sa.id) AS total_assignments
FROM sample_assignments sa
RIGHT JOIN test_categories tc ON sa.category_id = tc.id
GROUP BY tc.id, tc.code, tc.name
ORDER BY total_assignments DESC;

-- Q08: GROUP BY + Aggregate - Sample distribution by lifecycle status
SELECT
    status,
    COUNT(*) AS sample_count,
    ROUND(COUNT(*) * 100.0 / (SELECT COUNT(*) FROM samples WHERE archived = FALSE), 2) AS percentage
FROM samples
WHERE archived = FALSE
GROUP BY status
ORDER BY sample_count DESC;

-- Q09: GROUP BY + HAVING - Technician workload (technicians with >= 1 assignment)
SELECT
    u.username,
    u.full_name,
    COUNT(sa.id) AS assigned_count,
    SUM(CASE WHEN sa.status IN ('ASSIGNED', 'IN_PROGRESS') THEN 1 ELSE 0 END) AS active_count,
    SUM(CASE WHEN sa.status = 'COMPLETED' THEN 1 ELSE 0 END) AS completed_count
FROM users u
INNER JOIN sample_assignments sa ON u.id = sa.technician_id
GROUP BY u.id, u.username, u.full_name
HAVING COUNT(sa.id) >= 1
ORDER BY active_count DESC, assigned_count DESC;

-- Q10: CRITICAL BUSINESS RULE - Segregation of Duties check
-- Ensure NO technician approved or rejected their own submitted result (expected: 0 rows)
SELECT
    ra.id AS approval_id,
    s.sample_code,
    ra.reviewer_id,
    tr.entered_by_id,
    ra.decision,
    ra.decided_at
FROM result_approvals ra
INNER JOIN samples s ON ra.sample_id = s.id
INNER JOIN test_results tr ON ra.assignment_id = tr.assignment_id
WHERE ra.reviewer_id = tr.entered_by_id;

-- Q11: Rejection Reason Integrity check (expected: 0 rows)
SELECT id, sample_id, reviewer_id, decision, rejection_reason
FROM result_approvals
WHERE decision = 'REJECTED'
  AND (rejection_reason IS NULL OR TRIM(rejection_reason) = '');

-- Q12: Referential Integrity - Detect orphan test results without valid assignment/parameter (expected: 0 rows)
SELECT tr.id, tr.sample_id, tr.assignment_id, tr.parameter_id
FROM test_results tr
LEFT JOIN sample_assignments sa ON tr.assignment_id = sa.id
LEFT JOIN test_parameters tp ON tr.parameter_id = tp.id
WHERE sa.id IS NULL OR tp.id IS NULL;

-- Q13: Subquery - Samples with at least one OUT-OF-RANGE (HIGH/LOW/CRITICAL) test result
SELECT s.sample_code, s.sample_name, s.status, s.priority
FROM samples s
WHERE s.id IN (
    SELECT DISTINCT tr.sample_id
    FROM test_results tr
    WHERE tr.flag IN ('LOW', 'HIGH', 'CRITICAL')
)
ORDER BY s.sample_code;

-- Q14: Correlated Subquery - Latest approval decision per sample
SELECT
    s.sample_code,
    s.status,
    (SELECT ra.decision
     FROM result_approvals ra
     WHERE ra.sample_id = s.id
     ORDER BY ra.decided_at DESC
     LIMIT 1) AS latest_decision
FROM samples s
WHERE s.archived = FALSE
ORDER BY s.sample_code;

-- Q15: Audit Trail Completeness - Every registered sample must have a SAMPLE_CREATED audit log (expected: 0 rows)
SELECT s.id, s.sample_code
FROM samples s
LEFT JOIN audit_logs al
       ON al.entity_name = 'SAMPLE'
      AND al.entity_id = CAST(s.id AS CHAR)
      AND al.action IN ('SAMPLE_CREATED', 'CREATE')
WHERE al.id IS NULL;

-- Q16: NULL Value Hygiene - Check mandatory columns contain no blanks in users/samples
SELECT 'users_blank_email' AS check_name, COUNT(*) AS violation_count
FROM users WHERE email IS NULL OR TRIM(email) = ''
UNION ALL
SELECT 'samples_blank_name', COUNT(*)
FROM samples WHERE sample_name IS NULL OR TRIM(sample_name) = ''
UNION ALL
SELECT 'reports_blank_ref', COUNT(*)
FROM generated_reports WHERE report_reference IS NULL OR TRIM(report_reference) = '';

-- Q17: Monthly Sample Registration Trend (Dashboard chart reconciliation)
SELECT
    DATE_FORMAT(received_date, '%Y-%m') AS month_key,
    COUNT(*) AS registered_count
FROM samples
WHERE archived = FALSE
GROUP BY DATE_FORMAT(received_date, '%Y-%m')
ORDER BY month_key;

-- Q18: Report Integrity - Verify every APPROVED report maps to an APPROVED approval decision
SELECT
    gr.report_reference,
    s.sample_code,
    gr.report_status,
    ra.decision AS approval_decision,
    gen.username AS generated_by,
    gr.generated_at
FROM generated_reports gr
INNER JOIN samples s ON gr.sample_id = s.id
LEFT JOIN result_approvals ra ON gr.approval_id = ra.id
INNER JOIN users gen ON gr.generated_by_id = gen.id
WHERE gr.report_status = 'APPROVED'
  AND (ra.id IS NULL OR ra.decision <> 'APPROVED');

-- Q19: User-Role Mapping Audit - List every user with their assigned roles
SELECT
    u.username,
    u.email,
    u.active,
    GROUP_CONCAT(r.name ORDER BY r.name SEPARATOR ', ') AS roles
FROM users u
LEFT JOIN user_roles ur ON u.id = ur.user_id
LEFT JOIN roles r ON ur.role_id = r.id
GROUP BY u.id, u.username, u.email, u.active
ORDER BY u.username;

-- Q20: Recent Audit Activity Summary grouped by entity and action
SELECT
    entity_name,
    action,
    COUNT(*) AS event_count,
    MAX(created_at) AS last_event_at
FROM audit_logs
GROUP BY entity_name, action
HAVING COUNT(*) >= 1
ORDER BY last_event_at DESC;
