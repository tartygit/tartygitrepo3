# Functional Specification: Software Development Document Environment (SDDE)

## 1. System Overview
The **Software Development Document Environment (SDDE)** is an enterprise document lifecycle management platform built with Java 21, Spring Boot 3.2, and a local Python FAISS/Ollama AI RAG engine. It facilitates the ingestion, classification, approval, and AI review of Software Development Methodology (SDM) deliverables across 7 standard phases.

## 2. Core Functional Modules

### 2.1 SDM 7-Phase Deliverables Lifecycle
- **Phase 1: Project Initiation & Planning**
  - Deliverable: System Concept Statement (`P101`)
- **Phase 2: Requirements & Analysis**
  - Deliverables: Requirements Management Plan (`P201`), Business Requirements Document (`P202`), System Requirements Specification (`P203`), Software Requirements Specification (`P204`)
- **Phase 3: Design**
  - Deliverables: System Design Document (`P301`), Software Design Document (`P302`), Database Design Document (`P303`), Interface Control Document (`P304`)
- **Phase 4: Development & Construction**
  - Deliverables: Unit Test Plan & Results (`P401`), Source Code & Build Documentation (`P402`)
- **Phase 5: Integration & Testing**
  - Deliverables: Integration Test Plan & Results (`P501`), System Test Plan & Results (`P502`), User Acceptance Test (UAT) Plan & Sign-off (`P503`)
- **Phase 6: Deployment & Implementation**
  - Deliverables: Deployment Plan (`P601`), Operations & Maintenance Manual (`P602`), User Training Documentation (`P603`)
- **Phase 7: Post-Implementation & Maintenance**
  - Deliverables: Post-Implementation Review Report (`P701`), Maintenance & Support Plan (`P702`)

### 2.2 Ingestion & Auto-Folder Watcher Engine
- Extensible `IntakeHandler` supporting Excel (`.xlsx`, `.xls`), Word (`.docx`), PowerPoint (`.pptx`), XML, and PDF.
- Scheduled folder watcher service checking `./watch_folder` every 5 seconds, auto-parsing and moving files to `./watch_folder/processed` or `./watch_folder/failed`.
- Date/time audit logging recorded in `sdm_audit_trails`.

### 2.3 Maker-Checker Approval Workflow
- **Maker Action:** Upload/Submit document with 3-character Application Code (default `SDM`), document ID (`P101`..`P702`), version, and description.
- **Checker Action:** Preview document sections in interactive modal; perform Approve or Reject with mandatory reviewer comments.
- **Notification Toggles:** Configurable SMS / Email alerts upon submission or approval.

### 2.4 Multi-Database Support
- Profiles available for Oracle DB (`application-oracle.properties`), PostgreSQL (`application-postgresql.properties`), SQL Server (`application-sqlserver.properties`), and default H2 in-memory DB.

### 2.5 Admin Module & Configuration
- User maintenance: creation, account lock/unlock, password reset, expiration date handling.
- Template management: Admin-only upload of standard phase templates.
- Configurable authentication toggles: LDAP Active Directory switch, SMS toggle, Email toggle.

### 2.6 AI LLM RAG & Anthropic Multi-Agent Orchestration
- **ProcessorAgent:** Ingests document sections and extracts core facts.
- **DrafterAgent:** Generates AI-assisted technical recommendations.
- **ReviewerAgent:** Enforces hard sign-off gates (Security, Compliance, Traceability).
- **LogReviewerAgent:** Audits process logs to verify zero execution anomalies.

## 3. Reporting Capabilities
- **Online Report Viewer:** Real-time status table showing Maker, Approver, timestamps, and status.
- **Export Formats:** Downloadable PDF (`/api/reports/pdf`) and Excel (`/api/reports/excel`).
