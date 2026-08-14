-- PostgreSQL Schema DDL
CREATE TABLE IF NOT EXISTS sdm_users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    full_name VARCHAR(150),
    email VARCHAR(150),
    phone VARCHAR(50),
    role VARCHAR(50) NOT NULL,
    account_non_locked BOOLEAN DEFAULT TRUE,
    failed_attempts INT DEFAULT 0,
    password_expiry_date TIMESTAMP,
    enabled BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS sdm_system_settings (
    id BIGSERIAL PRIMARY KEY,
    setting_key VARCHAR(100) NOT NULL UNIQUE,
    setting_value VARCHAR(1000),
    description VARCHAR(255),
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS sdm_document_headers (
    id BIGSERIAL PRIMARY KEY,
    app_code VARCHAR(3) NOT NULL,
    doc_id_code VARCHAR(20) NOT NULL,
    phase_num INT NOT NULL,
    phase_name VARCHAR(100) NOT NULL,
    deliverable_title VARCHAR(255) NOT NULL,
    description TEXT,
    version_num VARCHAR(20) DEFAULT '1.0',
    doc_code VARCHAR(50),
    status VARCHAR(50) DEFAULT 'DRAFT',
    maker_username VARCHAR(100),
    checker_username VARCHAR(100),
    file_path VARCHAR(500),
    file_type VARCHAR(50),
    uploaded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    approved_at TIMESTAMP
);

CREATE TABLE IF NOT EXISTS sdm_document_sections (
    id BIGSERIAL PRIMARY KEY,
    header_id BIGINT NOT NULL,
    section_order INT NOT NULL,
    section_title VARCHAR(255) NOT NULL,
    section_content TEXT,
    CONSTRAINT fk_sec_header FOREIGN KEY (header_id) REFERENCES sdm_document_headers(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS sdm_approval_workflows (
    id BIGSERIAL PRIMARY KEY,
    header_id BIGINT NOT NULL,
    action VARCHAR(50) NOT NULL,
    actor_username VARCHAR(100) NOT NULL,
    comments VARCHAR(1000),
    action_timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_wf_header FOREIGN KEY (header_id) REFERENCES sdm_document_headers(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS sdm_audit_trails (
    id BIGSERIAL PRIMARY KEY,
    action_type VARCHAR(50) NOT NULL,
    entity_name VARCHAR(50) NOT NULL,
    entity_id VARCHAR(100),
    performed_by VARCHAR(100) NOT NULL,
    details TEXT,
    event_timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS sdm_document_templates (
    id BIGSERIAL PRIMARY KEY,
    template_name VARCHAR(150) NOT NULL,
    phase_num INT NOT NULL,
    doc_id_code VARCHAR(20) NOT NULL,
    file_path VARCHAR(500) NOT NULL,
    uploaded_by VARCHAR(100) NOT NULL,
    uploaded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
