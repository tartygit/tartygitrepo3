import openpyxl
from openpyxl.styles import Font, PatternFill, Alignment, Border, Side

wb = openpyxl.Workbook()
ws = wb.active
ws.title = "SDM Matrix & Specifications"

# Title Header
ws.merge_cells('A1:F1')
ws['A1'] = "SOFTWARE DEVELOPMENT DOCUMENT ENVIRONMENT (SDDE) - SPECIFICATION MATRIX"
ws['A1'].font = Font(name='Segoe UI', size=14, bold=True, color='FFFFFF')
ws['A1'].fill = PatternFill(start_color='1E293B', end_color='1E293B', fill_type='solid')
ws['A1'].alignment = Alignment(horizontal='center', vertical='center')

# Column Headers
headers = ["Phase #", "Phase Name", "Deliverable ID", "Deliverable Document Title", "Default App Code", "Required Sections"]
ws.append([])
ws.append(headers)

for col_num in range(1, 7):
    cell = ws.cell(row=3, column=col_num)
    cell.font = Font(bold=True, color='FFFFFF')
    cell.fill = PatternFill(start_color='2563EB', end_color='2563EB', fill_type='solid')
    cell.alignment = Alignment(horizontal='center', vertical='center')

rows_data = [
    (1, "Project Initiation & Planning", "P101", "System Concept Statement", "SDM", "Exec Summary, Business Need, Scope, Architecture, Stakeholders, Risks, Metrics"),
    (2, "Requirements & Analysis", "P201", "Requirements Management Plan", "SDM", "Scope, Traceability, Requirement Metrics, Roles, Approvals"),
    (2, "Requirements & Analysis", "P202", "Business Requirements Document", "SDM", "Context, Stakeholder Req, Functional, Non-Functional, User Stories, Workflow"),
    (2, "Requirements & Analysis", "P203", "System Requirements Specification", "SDM", "System Context, Interfaces, Data Flow, Security Requirements"),
    (2, "Requirements & Analysis", "P204", "Software Requirements Specification", "SDM", "Software Modules, API Spec, Performance, Reliability"),
    (3, "Design", "P301", "System Design Document", "SDM", "High-level Design, Component Specs, Network Topology"),
    (3, "Design", "P302", "Software Design Document", "SDM", "Class Diagrams, Package Structure, Sequence Diagrams"),
    (3, "Design", "P303", "Database Design Document", "SDM", "ERD, Data Dictionary, Schema DDL, Indexing Strategy"),
    (3, "Design", "P304", "Interface Control Document", "SDM", "REST Endpoint Protocols, Data Mapping, Security Token Spec"),
    (4, "Development & Construction", "P401", "Unit Test Plan & Results", "SDM", "Test Suites, Coverage Target, Execution Log"),
    (4, "Development & Construction", "P402", "Source Code & Build Documentation", "SDM", "Maven POM Config, Spring Boot Version, Build Scripts"),
    (5, "Integration & Testing", "P501", "Integration Test Plan & Results", "SDM", "Module Integration, End-to-End Scenarios"),
    (5, "Integration & Testing", "P502", "System Test Plan & Results", "SDM", "System Performance, Load Test, Security Pentest"),
    (5, "Integration & Testing", "P503", "User Acceptance Test (UAT) Plan & Sign-off", "SDM", "Business Acceptance, UAT Sign-off Matrix"),
    (6, "Deployment & Implementation", "P601", "Deployment Plan", "SDM", "Cutover Steps, Rollback Plan, Environment Setup"),
    (6, "Deployment & Implementation", "P602", "Operations & Maintenance Manual", "SDM", "Monitoring, Healthcheck Endpoint, Backup Procedures"),
    (6, "Deployment & Implementation", "P603", "User Training Documentation", "SDM", "User Guide, Admin Instructions, Walkthrough"),
    (7, "Post-Implementation & Maintenance", "P701", "Post-Implementation Review Report", "SDM", "Lessons Learned, Performance Review"),
    (7, "Post-Implementation & Maintenance", "P702", "Maintenance & Support Plan", "SDM", "SLA Support, Bug Tracking, Release Schedule")
]

for row in rows_data:
    ws.append(list(row))

wb.save("docs/Software_Development_Document_Environment_Matrix.xlsx")
print("Excel matrix generated successfully.")
