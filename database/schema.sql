-- ==============================================================================
-- LabSure LIMS - Normalized MySQL 8 Database Schema
-- Demonstrates: PK, FK, UNIQUE, NOT NULL, CHECK constraints, Indexes,
--               Referential Integrity, Timestamps, Normalized 3NF Design
-- ==============================================================================

CREATE DATABASE IF NOT EXISTS labsure_lims
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE labsure_lims;

-- Disable FK checks temporarily for clean re-creation in dev/test only
SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS audit_logs;
DROP TABLE IF EXISTS generated_reports;
DROP TABLE IF EXISTS result_approvals;
DROP TABLE IF EXISTS test_results;
DROP TABLE IF EXISTS test_parameters;
DROP TABLE IF EXISTS test_categories;
DROP TABLE IF EXISTS sample_assignments;
DROP TABLE IF EXISTS samples;
DROP TABLE IF EXISTS laboratories;
DROP TABLE IF EXISTS user_roles;
DROP TABLE IF EXISTS roles;
DROP TABLE IF EXISTS users;
DROP TABLE IF EXISTS app_settings;

SET FOREIGN_KEY_CHECKS = 1;

-- 1. Roles
CREATE TABLE roles (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(40)  NOT NULL UNIQUE,
    description VARCHAR(255) NOT NULL,
    created_at  DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
) ENGINE=InnoDB;

-- 2. Users
CREATE TABLE users (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    username      VARCHAR(60)  NOT NULL UNIQUE,
    email         VARCHAR(150) NOT NULL UNIQUE,
    full_name     VARCHAR(120) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    department    VARCHAR(100) NULL,
    active        BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at    DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at    DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    INDEX idx_users_active (active),
    INDEX idx_users_email (email)
) ENGINE=InnoDB;

-- 3. User-Role Mapping (Many-to-Many)
CREATE TABLE user_roles (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, role_id),
    CONSTRAINT fk_user_roles_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_user_roles_role FOREIGN KEY (role_id) REFERENCES roles (id) ON DELETE RESTRICT
) ENGINE=InnoDB;

-- 4. Laboratories
CREATE TABLE laboratories (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    lab_code    VARCHAR(20)  NOT NULL UNIQUE,
    name        VARCHAR(120) NOT NULL UNIQUE,
    location    VARCHAR(150) NOT NULL,
    specialty   VARCHAR(100) NOT NULL,
    active      BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at  DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at  DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6)
) ENGINE=InnoDB;

-- 5. Test Categories
CREATE TABLE test_categories (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    code        VARCHAR(30)  NOT NULL UNIQUE,
    name        VARCHAR(120) NOT NULL UNIQUE,
    description VARCHAR(500) NULL,
    active      BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at  DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
) ENGINE=InnoDB;

-- 6. Test Parameters (Reference Ranges - Synthetic Demo Only)
CREATE TABLE test_parameters (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    category_id      BIGINT       NOT NULL,
    parameter_code   VARCHAR(40)  NOT NULL UNIQUE,
    name             VARCHAR(120) NOT NULL,
    unit             VARCHAR(40)  NOT NULL,
    reference_min    DECIMAL(12,4) NULL,
    reference_max    DECIMAL(12,4) NULL,
    reference_text   VARCHAR(100) NULL,
    data_type        VARCHAR(20)  NOT NULL DEFAULT 'NUMERIC',
    mandatory        BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at       DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_test_param_category FOREIGN KEY (category_id) REFERENCES test_categories (id) ON DELETE RESTRICT,
    INDEX idx_param_category (category_id)
) ENGINE=InnoDB;

-- 7. Laboratory Samples
CREATE TABLE samples (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    sample_code      VARCHAR(30)  NOT NULL UNIQUE,
    sample_name      VARCHAR(150) NOT NULL,
    sample_type      VARCHAR(60)  NOT NULL,
    client_reference VARCHAR(120) NOT NULL,
    received_date    DATE         NOT NULL,
    description      VARCHAR(1000) NULL,
    priority         VARCHAR(20)  NOT NULL DEFAULT 'MEDIUM',
    status           VARCHAR(30)  NOT NULL DEFAULT 'REGISTERED',
    laboratory_id    BIGINT       NOT NULL,
    registered_by    BIGINT       NOT NULL,
    archived         BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at       DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at       DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_samples_lab        FOREIGN KEY (laboratory_id) REFERENCES laboratories (id) ON DELETE RESTRICT,
    CONSTRAINT fk_samples_registered FOREIGN KEY (registered_by) REFERENCES users (id) ON DELETE RESTRICT,
    CONSTRAINT uk_sample_duplicate   UNIQUE (sample_name, sample_type, client_reference, received_date),
    CONSTRAINT chk_sample_priority   CHECK (priority IN ('LOW', 'MEDIUM', 'HIGH', 'URGENT')),
    CONSTRAINT chk_sample_status     CHECK (status IN ('REGISTERED', 'ASSIGNED', 'IN_PROGRESS', 'SUBMITTED_FOR_REVIEW', 'APPROVED', 'REJECTED', 'COMPLETED')),
    INDEX idx_samples_status (status),
    INDEX idx_samples_type (sample_type),
    INDEX idx_samples_received_date (received_date),
    INDEX idx_samples_lab (laboratory_id),
    INDEX idx_samples_archived (archived)
) ENGINE=InnoDB;

-- 8. Sample Assignments
CREATE TABLE sample_assignments (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    sample_id      BIGINT      NOT NULL,
    technician_id  BIGINT      NOT NULL,
    assigned_by_id BIGINT      NOT NULL,
    category_id    BIGINT      NOT NULL,
    assigned_date  DATE        NOT NULL,
    due_date       DATE        NULL,
    status         VARCHAR(30) NOT NULL DEFAULT 'ASSIGNED',
    notes          VARCHAR(500) NULL,
    created_at     DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at     DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_assign_sample     FOREIGN KEY (sample_id)      REFERENCES samples (id)         ON DELETE RESTRICT,
    CONSTRAINT fk_assign_technician FOREIGN KEY (technician_id)  REFERENCES users (id)           ON DELETE RESTRICT,
    CONSTRAINT fk_assign_by         FOREIGN KEY (assigned_by_id) REFERENCES users (id)           ON DELETE RESTRICT,
    CONSTRAINT fk_assign_category   FOREIGN KEY (category_id)    REFERENCES test_categories (id) ON DELETE RESTRICT,
    CONSTRAINT chk_assign_status    CHECK (status IN ('ASSIGNED', 'IN_PROGRESS', 'SUBMITTED', 'COMPLETED', 'CANCELLED')),
    INDEX idx_assign_sample (sample_id),
    INDEX idx_assign_technician (technician_id),
    INDEX idx_assign_status (status)
) ENGINE=InnoDB;

-- 9. Test Results
CREATE TABLE test_results (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    sample_id      BIGINT       NOT NULL,
    assignment_id  BIGINT       NOT NULL,
    category_id    BIGINT       NOT NULL,
    parameter_id   BIGINT       NOT NULL,
    entered_by_id  BIGINT       NOT NULL,
    measured_value VARCHAR(255) NOT NULL,
    numeric_value  DECIMAL(12,4) NULL,
    unit           VARCHAR(40)  NULL,
    flag           VARCHAR(20)  NOT NULL DEFAULT 'NORMAL',
    status         VARCHAR(30)  NOT NULL DEFAULT 'DRAFT',
    remarks        VARCHAR(500) NULL,
    submitted_at   DATETIME(6)  NULL,
    created_at     DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at     DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_result_sample     FOREIGN KEY (sample_id)     REFERENCES samples (id)            ON DELETE RESTRICT,
    CONSTRAINT fk_result_assignment FOREIGN KEY (assignment_id) REFERENCES sample_assignments (id) ON DELETE RESTRICT,
    CONSTRAINT fk_result_category   FOREIGN KEY (category_id)   REFERENCES test_categories (id)    ON DELETE RESTRICT,
    CONSTRAINT fk_result_parameter  FOREIGN KEY (parameter_id)  REFERENCES test_parameters (id)    ON DELETE RESTRICT,
    CONSTRAINT fk_result_entered_by FOREIGN KEY (entered_by_id) REFERENCES users (id)              ON DELETE RESTRICT,
    CONSTRAINT uk_assign_param      UNIQUE (assignment_id, parameter_id),
    CONSTRAINT chk_result_status    CHECK (status IN ('DRAFT', 'SUBMITTED_FOR_REVIEW', 'APPROVED', 'REJECTED')),
    CONSTRAINT chk_result_flag      CHECK (flag IN ('NORMAL', 'LOW', 'HIGH', 'CRITICAL', 'INFO')),
    INDEX idx_results_sample (sample_id),
    INDEX idx_results_assignment (assignment_id),
    INDEX idx_results_status (status)
) ENGINE=InnoDB;

-- 10. Result Approvals
CREATE TABLE result_approvals (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    sample_id        BIGINT        NOT NULL,
    assignment_id    BIGINT        NOT NULL,
    reviewer_id      BIGINT        NOT NULL,
    decision         VARCHAR(20)   NOT NULL,
    rejection_reason VARCHAR(1000) NULL,
    comments         VARCHAR(1000) NULL,
    decided_at       DATETIME(6)   NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_approval_sample     FOREIGN KEY (sample_id)     REFERENCES samples (id)            ON DELETE RESTRICT,
    CONSTRAINT fk_approval_assignment FOREIGN KEY (assignment_id) REFERENCES sample_assignments (id) ON DELETE RESTRICT,
    CONSTRAINT fk_approval_reviewer   FOREIGN KEY (reviewer_id)   REFERENCES users (id)              ON DELETE RESTRICT,
    CONSTRAINT chk_approval_decision  CHECK (decision IN ('APPROVED', 'REJECTED')),
    INDEX idx_approvals_sample (sample_id),
    INDEX idx_approvals_reviewer (reviewer_id),
    INDEX idx_approvals_decision (decision)
) ENGINE=InnoDB;

-- 11. Generated Reports
CREATE TABLE generated_reports (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    report_reference VARCHAR(40)  NOT NULL UNIQUE,
    sample_id        BIGINT       NOT NULL,
    assignment_id    BIGINT       NOT NULL,
    approval_id      BIGINT       NULL,
    generated_by_id  BIGINT       NOT NULL,
    report_status    VARCHAR(30)  NOT NULL DEFAULT 'APPROVED',
    summary          VARCHAR(1000) NULL,
    generated_at     DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_report_sample     FOREIGN KEY (sample_id)       REFERENCES samples (id)            ON DELETE RESTRICT,
    CONSTRAINT fk_report_assignment FOREIGN KEY (assignment_id)   REFERENCES sample_assignments (id) ON DELETE RESTRICT,
    CONSTRAINT fk_report_approval   FOREIGN KEY (approval_id)     REFERENCES result_approvals (id)   ON DELETE SET NULL,
    CONSTRAINT fk_report_gen_by     FOREIGN KEY (generated_by_id) REFERENCES users (id)              ON DELETE RESTRICT,
    CONSTRAINT chk_report_status    CHECK (report_status IN ('DRAFT', 'APPROVED', 'ARCHIVED')),
    INDEX idx_reports_sample (sample_id),
    INDEX idx_reports_status (report_status)
) ENGINE=InnoDB;

-- 12. Audit Logs (Immutable trail)
CREATE TABLE audit_logs (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id        BIGINT       NULL,
    username       VARCHAR(60)  NULL,
    action         VARCHAR(60)  NOT NULL,
    entity_name    VARCHAR(60)  NOT NULL,
    entity_id      VARCHAR(60)  NOT NULL,
    previous_value TEXT         NULL,
    updated_value  TEXT         NULL,
    ip_address     VARCHAR(64)  NULL,
    created_at     DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_audit_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE SET NULL,
    INDEX idx_audit_entity (entity_name, entity_id),
    INDEX idx_audit_action (action),
    INDEX idx_audit_created_at (created_at),
    INDEX idx_audit_user (user_id)
) ENGINE=InnoDB;

-- 13. Application Settings
CREATE TABLE app_settings (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    setting_key   VARCHAR(80)  NOT NULL UNIQUE,
    setting_value VARCHAR(500) NOT NULL,
    description   VARCHAR(255) NULL,
    updated_by_id BIGINT       NULL,
    updated_at    DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_settings_user FOREIGN KEY (updated_by_id) REFERENCES users (id) ON DELETE SET NULL
) ENGINE=InnoDB;
