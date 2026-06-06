-- NDT Automation and Reporting System Database Schema (PostgreSQL & H2 Compatible)

-- Drop existing tables in reverse order of dependencies
DROP TABLE IF EXISTS addenda;
DROP TABLE IF EXISTS component_defects;
DROP TABLE IF EXISTS ndt_reports;
DROP TABLE IF EXISTS ndt_attachments;
DROP TABLE IF EXISTS ndt_requests;
DROP TABLE IF EXISTS dropdown_options;
DROP TABLE IF EXISTS user_roles;
DROP TABLE IF EXISTS roles;
DROP TABLE IF EXISTS users;

-- 1. Users Table
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    full_name VARCHAR(150),
    division VARCHAR(150),
    grade VARCHAR(100),
    email VARCHAR(150)
);

-- 2. Roles Table
CREATE TABLE roles (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) UNIQUE NOT NULL
);

-- 3. User Roles Join Table
CREATE TABLE user_roles (
    user_id BIGINT REFERENCES users(id) ON DELETE CASCADE,
    role_id BIGINT REFERENCES roles(id) ON DELETE CASCADE,
    PRIMARY KEY (user_id, role_id)
);

-- 4. Cascading Dropdown Options Table
CREATE TABLE dropdown_options (
    id BIGSERIAL PRIMARY KEY,
    category VARCHAR(50) NOT NULL, -- COMPONENT, ITEM_NAME, INSPECTION_STAGE
    option_value VARCHAR(255) NOT NULL,
    parent_component VARCHAR(255)
);

-- 5. NDT Requests Ingestion Table
CREATE TABLE ndt_requests (
    id BIGSERIAL PRIMARY KEY,
    request_no VARCHAR(50) UNIQUE NOT NULL,
    project_name VARCHAR(150) NOT NULL,
    component_name VARCHAR(150) NOT NULL,
    ndt_method VARCHAR(100) NOT NULL,
    test_objective TEXT,
    specific_item_details TEXT, -- Specific Pipe profiles
    previous_ndt_history VARCHAR(255),
    previous_ndt_report_number VARCHAR(100),
    device_identification_number VARCHAR(100) NOT NULL,
    batch_number VARCHAR(100),
    drawing_sketch_ref_number VARCHAR(100) NOT NULL,
    quantity INTEGER DEFAULT 1,
    stage_of_inspection VARCHAR(150) NOT NULL,
    location_interface_to_test VARCHAR(255),
    end_use_environment VARCHAR(255) NOT NULL,
    safety_handling_instructions TEXT,
    remarks TEXT, -- Unbound Remarks
    indenter_name VARCHAR(150) NOT NULL,
    indenter_division_name VARCHAR(150) NOT NULL,
    contact_phone_number VARCHAR(50) NOT NULL,
    indenter_division_head_mail_id VARCHAR(150) NOT NULL,
    location_of_item VARCHAR(255) NOT NULL,
    status VARCHAR(50) NOT NULL, -- SAVED, SUBMITTED, etc.
    created_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT REFERENCES users(id) ON DELETE SET NULL
);

-- 6. Attachments Table
CREATE TABLE ndt_attachments (
    id BIGSERIAL PRIMARY KEY,
    file_name VARCHAR(255) NOT NULL,
    file_type VARCHAR(100) NOT NULL,
    file_path TEXT NOT NULL,
    request_id BIGINT REFERENCES ndt_requests(id) ON DELETE CASCADE
);

-- 7. NDT Reports Table
CREATE TABLE ndt_reports (
    id BIGSERIAL PRIMARY KEY,
    report_no VARCHAR(100) UNIQUE NOT NULL,
    request_id BIGINT UNIQUE REFERENCES ndt_requests(id) ON DELETE CASCADE,
    status VARCHAR(50) NOT NULL, -- PENDING, APPROVED, etc.
    issuance_date DATE NOT NULL,
    page_tracking_index VARCHAR(50) NOT NULL,
    testing_equipment VARCHAR(150),
    mode_of_inspection VARCHAR(150),
    operating_frequency VARCHAR(100),
    inspection_start_date DATE,
    inspection_end_date DATE,
    calibration_verification TEXT,
    observations TEXT, -- Unbound Observations
    disposition_summary VARCHAR(255),
    inspected_by_name VARCHAR(150),
    inspected_by_details VARCHAR(255),
    approved_by_name VARCHAR(150),
    approved_by_details VARCHAR(255),
    to_routing TEXT,
    cc_routing TEXT
);

-- 8. Component Panel Defects Table (Annexure data)
CREATE TABLE component_defects (
    id BIGSERIAL PRIMARY KEY,
    report_id BIGINT REFERENCES ndt_reports(id) ON DELETE CASCADE,
    panel_id VARCHAR(100) NOT NULL,
    num_defects INTEGER DEFAULT 0,
    area_per_panel DOUBLE PRECISION DEFAULT 0.0,
    defect_area DOUBLE PRECISION DEFAULT 0.0
);

-- 9. Addenda Table (Mid-lifecycle changes)
CREATE TABLE addenda (
    id BIGSERIAL PRIMARY KEY,
    report_id BIGINT REFERENCES ndt_reports(id) ON DELETE CASCADE,
    content TEXT NOT NULL,
    status VARCHAR(50) NOT NULL, -- PENDING, APPROVED
    created_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    approved_date TIMESTAMP,
    created_by BIGINT REFERENCES users(id) ON DELETE SET NULL
);
