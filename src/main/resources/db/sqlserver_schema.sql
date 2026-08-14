-- SQL Server Schema DDL
IF NOT EXISTS (SELECT * FROM sys.tables WHERE name = 'sdm_users')
BEGIN
    CREATE TABLE sdm_users (
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        username VARCHAR(100) NOT NULL UNIQUE,
        password VARCHAR(255) NOT NULL,
        full_name VARCHAR(150),
        email VARCHAR(150),
        phone VARCHAR(50),
        role VARCHAR(50) NOT NULL,
        account_non_locked BIT DEFAULT 1,
        failed_attempts INT DEFAULT 0,
        password_expiry_date DATETIME2,
        enabled BIT DEFAULT 1,
        created_at DATETIME2 DEFAULT GETDATE()
    );
END;

IF NOT EXISTS (SELECT * FROM sys.tables WHERE name = 'sdm_system_settings')
BEGIN
    CREATE TABLE sdm_system_settings (
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        setting_key VARCHAR(100) NOT NULL UNIQUE,
        setting_value VARCHAR(1000),
        description VARCHAR(255),
        updated_at DATETIME2 DEFAULT GETDATE()
    );
END;

IF NOT EXISTS (SELECT * FROM sys.tables WHERE name = 'sdm_document_headers')
BEGIN
    CREATE TABLE sdm_document_headers (
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        app_code VARCHAR(3) NOT NULL,
        doc_id_code VARCHAR(20) NOT NULL,
        phase_num INT NOT NULL,
        phase_name VARCHAR(100) NOT NULL,
        deliverable_title VARCHAR(255) NOT NULL,
        description VARCHAR(MAX),
        version_num VARCHAR(20) DEFAULT '1.0',
        doc_code VARCHAR(50),
        status VARCHAR(50) DEFAULT 'DRAFT',
        maker_username VARCHAR(100),
        checker_username VARCHAR(100),
        file_path VARCHAR(500),
        file_type VARCHAR(50),
        uploaded_at DATETIME2 DEFAULT GETDATE(),
        approved_at DATETIME2
    );
END;

IF NOT EXISTS (SELECT * FROM sys.tables WHERE name = 'sdm_document_sections')
BEGIN
    CREATE TABLE sdm_document_sections (
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        header_id BIGINT NOT NULL,
        section_order INT NOT NULL,
        section_title VARCHAR(255) NOT NULL,
        section_content VARCHAR(MAX),
        CONSTRAINT fk_sec_header FOREIGN KEY (header_id) REFERENCES sdm_document_headers(id) ON DELETE CASCADE
    );
END;

IF NOT EXISTS (SELECT * FROM sys.tables WHERE name = 'sdm_approval_workflows')
BEGIN
    CREATE TABLE sdm_approval_workflows (
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        header_id BIGINT NOT NULL,
        action VARCHAR(50) NOT NULL,
        actor_username VARCHAR(100) NOT NULL,
        comments VARCHAR(1000),
        action_timestamp DATETIME2 DEFAULT GETDATE(),
        CONSTRAINT fk_wf_header FOREIGN KEY (header_id) REFERENCES sdm_document_headers(id) ON DELETE CASCADE
    );
END;

IF NOT EXISTS (SELECT * FROM sys.tables WHERE name = 'sdm_audit_trails')
BEGIN
    CREATE TABLE sdm_audit_trails (
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        action_type VARCHAR(50) NOT NULL,
        entity_name VARCHAR(50) NOT NULL,
        entity_id VARCHAR(100),
        performed_by VARCHAR(100) NOT NULL,
        details VARCHAR(MAX),
        event_timestamp DATETIME2 DEFAULT GETDATE()
    );
END;

IF NOT EXISTS (SELECT * FROM sys.tables WHERE name = 'sdm_document_templates')
BEGIN
    CREATE TABLE sdm_document_templates (
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        template_name VARCHAR(150) NOT NULL,
        phase_num INT NOT NULL,
        doc_id_code VARCHAR(20) NOT NULL,
        file_path VARCHAR(500) NOT NULL,
        uploaded_by VARCHAR(100) NOT NULL,
        uploaded_at DATETIME2 DEFAULT GETDATE()
    );
END;
