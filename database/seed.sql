-- ==============================================================================
-- LabSure LIMS - Synthetic Demonstration Seed Data (Reference SQL Script)
-- NOTE: Passwords are NOT stored in plain text. Spring Boot's DataSeeder also
--       seeds idempotently on startup with BCrypt hashes from env variables.
--       All laboratory data below is purely SYNTHETIC for portfolio demo use.
-- ==============================================================================

USE labsure_lims;

-- 1. Roles
INSERT IGNORE INTO roles (name, description) VALUES
  ('ADMIN',      'Full administrative access across samples, users, audit logs, and settings'),
  ('TECHNICIAN', 'Views assigned samples, executes tests, and submits results for review'),
  ('REVIEWER',   'Reviews submitted results, approves or rejects with reason, generates reports'),
  ('VIEWER',     'Read-only access to permitted samples and approved laboratory reports');

-- 2. Laboratories
INSERT IGNORE INTO laboratories (lab_code, name, location, specialty, active) VALUES
  ('LAB-WQ',  'Water Quality & Environmental Lab', 'Building A, Floor 2', 'Environmental Analysis', TRUE),
  ('LAB-MAT', 'Materials & Metallurgy Lab',        'Building B, Floor 1', 'Material Characterization', TRUE),
  ('LAB-FS',  'Food Safety & Chemistry Lab',       'Building A, Floor 3', 'Chemical Assay', TRUE),
  ('LAB-MIC', 'General Microbiology Lab',          'Building C, Floor 1', 'Microbial Screening', TRUE);

-- 3. Test Categories
INSERT IGNORE INTO test_categories (code, name, description, active) VALUES
  ('WQ-CHEM', 'Water Chemistry Panel',       'Synthetic physicochemical water quality indicators', TRUE),
  ('FS-NUT',  'Food Composition Analysis',   'Synthetic moisture, ash, protein, and pH checks', TRUE),
  ('MAT-TEN', 'Tensile & Hardness Profile',  'Synthetic mechanical material testing metrics', TRUE),
  ('ENV-SOIL','Soil Composition Screen',     'Synthetic soil acidity, conductivity, and organic matter', TRUE);

-- 4. Test Parameters (Synthetic ranges - NOT medical/clinical references)
INSERT IGNORE INTO test_parameters (category_id, parameter_code, name, unit, reference_min, reference_max, reference_text, data_type, mandatory)
SELECT id, 'WQ_PH', 'pH Level', 'pH', 6.5000, 8.5000, '6.5 - 8.5 pH', 'NUMERIC', TRUE FROM test_categories WHERE code = 'WQ-CHEM';
INSERT IGNORE INTO test_parameters (category_id, parameter_code, name, unit, reference_min, reference_max, reference_text, data_type, mandatory)
SELECT id, 'WQ_TDS', 'Total Dissolved Solids', 'mg/L', 0.0000, 500.0000, '< 500 mg/L', 'NUMERIC', TRUE FROM test_categories WHERE code = 'WQ-CHEM';
INSERT IGNORE INTO test_parameters (category_id, parameter_code, name, unit, reference_min, reference_max, reference_text, data_type, mandatory)
SELECT id, 'WQ_TURB', 'Turbidity', 'NTU', 0.0000, 5.0000, '< 5.0 NTU', 'NUMERIC', TRUE FROM test_categories WHERE code = 'WQ-CHEM';
INSERT IGNORE INTO test_parameters (category_id, parameter_code, name, unit, reference_min, reference_max, reference_text, data_type, mandatory)
SELECT id, 'WQ_HARD', 'Total Hardness (CaCO3)', 'mg/L', 50.0000, 300.0000, '50 - 300 mg/L', 'NUMERIC', TRUE FROM test_categories WHERE code = 'WQ-CHEM';

INSERT IGNORE INTO test_parameters (category_id, parameter_code, name, unit, reference_min, reference_max, reference_text, data_type, mandatory)
SELECT id, 'FS_MOIST', 'Moisture Content', '%', 0.0000, 14.0000, '<= 14.0 %', 'NUMERIC', TRUE FROM test_categories WHERE code = 'FS-NUT';
INSERT IGNORE INTO test_parameters (category_id, parameter_code, name, unit, reference_min, reference_max, reference_text, data_type, mandatory)
SELECT id, 'FS_ASH', 'Ash Content', '%', 0.1000, 5.0000, '0.1 - 5.0 %', 'NUMERIC', TRUE FROM test_categories WHERE code = 'FS-NUT';
INSERT IGNORE INTO test_parameters (category_id, parameter_code, name, unit, reference_min, reference_max, reference_text, data_type, mandatory)
SELECT id, 'FS_PROT', 'Protein Content', '%', 5.0000, 30.0000, '5.0 - 30.0 %', 'NUMERIC', TRUE FROM test_categories WHERE code = 'FS-NUT';

INSERT IGNORE INTO test_parameters (category_id, parameter_code, name, unit, reference_min, reference_max, reference_text, data_type, mandatory)
SELECT id, 'MAT_TEN', 'Tensile Strength', 'MPa', 250.0000, 650.0000, '250 - 650 MPa', 'NUMERIC', TRUE FROM test_categories WHERE code = 'MAT-TEN';
INSERT IGNORE INTO test_parameters (category_id, parameter_code, name, unit, reference_min, reference_max, reference_text, data_type, mandatory)
SELECT id, 'MAT_ELONG', 'Elongation at Break', '%', 10.0000, 40.0000, '10 - 40 %', 'NUMERIC', TRUE FROM test_categories WHERE code = 'MAT-TEN';
INSERT IGNORE INTO test_parameters (category_id, parameter_code, name, unit, reference_min, reference_max, reference_text, data_type, mandatory)
SELECT id, 'MAT_HARD', 'Rockwell Hardness', 'HRB', 60.0000, 98.0000, '60 - 98 HRB', 'NUMERIC', TRUE FROM test_categories WHERE code = 'MAT-TEN';

INSERT IGNORE INTO test_parameters (category_id, parameter_code, name, unit, reference_min, reference_max, reference_text, data_type, mandatory)
SELECT id, 'SOIL_PH', 'Soil pH', 'pH', 5.5000, 7.8000, '5.5 - 7.8 pH', 'NUMERIC', TRUE FROM test_categories WHERE code = 'ENV-SOIL';
INSERT IGNORE INTO test_parameters (category_id, parameter_code, name, unit, reference_min, reference_max, reference_text, data_type, mandatory)
SELECT id, 'SOIL_EC', 'Electrical Conductivity', 'dS/m', 0.1000, 2.0000, '0.1 - 2.0 dS/m', 'NUMERIC', TRUE FROM test_categories WHERE code = 'ENV-SOIL';
INSERT IGNORE INTO test_parameters (category_id, parameter_code, name, unit, reference_min, reference_max, reference_text, data_type, mandatory)
SELECT id, 'SOIL_OM', 'Organic Matter', '%', 1.5000, 8.0000, '1.5 - 8.0 %', 'NUMERIC', TRUE FROM test_categories WHERE code = 'ENV-SOIL';

-- 5. Application Settings
INSERT IGNORE INTO app_settings (setting_key, setting_value, description) VALUES
  ('organization_name',      'LabSure Analytical Services (Demo)', 'Display name printed on laboratory reports'),
  ('sample_id_prefix',       'LS',                                 'Prefix used when auto-generating sample codes'),
  ('report_ref_prefix',      'RPT',                                'Prefix used for generated PDF report references'),
  ('default_turnaround_days','5',                                  'Default SLA turnaround target in days'),
  ('require_rejection_reason','true',                              'Mandate explanation when rejecting submitted results'),
  ('allow_self_approval',    'false',                              'Segregation of duties: block technician self-approval');
