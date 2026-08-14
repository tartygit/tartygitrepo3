# Walkthrough & Deployment Instructions: Software Development Document Environment (SDDE)

## 1. Quick Start / Installation Instructions

### Prerequisites
- Java 21 JDK or higher
- Apache Maven 3.9+
- Python 3.10+ (for RAG module)
- Docker & Docker Compose (optional, for containerized local RAG)

### Build
To build the application executable JAR package including all objects and resources:
```bash
# On Windows:
build.bat

# On Linux / macOS:
mvn clean package -DskipTests
```

### Run
To launch the Spring Boot application:
```bash
# On Windows:
start.bat

# On Linux:
chmod +x start.sh
./start.sh
```
Access the application UI in your web browser at: **`http://localhost:8080`**
Access the OpenAPI / Swagger UI documentation at: **`http://localhost:8080/swagger-ui.html`**

### Run JUnit Tests
To run the automated test suite at any time:
```bash
# On Windows:
run_tests.bat

# On Linux / macOS:
mvn test
```

---

## 2. Walkthrough of Key Application Modules

### 2.1 Navigation & SDM Deliverables View
1. Open `http://localhost:8080`.
2. Click through Phase tabs 1 to 7 to inspect deliverables (`P101` through `P702`).
3. Click **"View Full Sections"** to view section content organized by tabbed frames.

### 2.2 Maker Submission & Document Ingestion
1. Click **"Submit Document"** from the left navigation bar.
2. Fill in App Code (3 characters, e.g., `SDM`), select Deliverable ID (e.g., `P101`), Version, Document Code, and upload an Excel or Word file.
3. Standard Excel/Word templates can be downloaded directly from the Phase 1 header buttons.
4. Alternatively, place files directly into `./watch_folder` to test the automated background ingestion engine.

### 2.3 Maker-Checker Review & Approval
1. Switch user role using **"Switch User / Login"** (e.g., login as `checker` / `checker123`).
2. Navigate to **"Maker & Checker Flow"**.
3. Click **"View"** to preview section content before approval.
4. Click **"Approve"** or **"Reject"** and enter review comments.

### 2.4 Reports & Exporting
1. Navigate to **"Online / PDF Reports"**.
2. View real-time submission status online.
3. Click **"Download PDF Report"** or **"Download Excel Report"** to export official status reports.

### 2.5 AI LLM RAG & Anthropic Multi-Agent Orchestration
1. Navigate to **"AI RAG & Recommendations"**.
2. Select any submitted document from the dropdown.
3. Observe the sequential multi-agent execution pipeline:
   - **ProcessorAgent:** Extracts structured facts.
   - **DrafterAgent:** Generates SDM guidance and technical recommendations.
   - **ReviewerAgent:** Signs off on hard security/compliance gates.
   - **LogReviewerAgent:** Audits process execution logs.

### 2.6 Admin Panel & Configuration
1. Login as `admin` (`admin123`) and click **"Admin Panel"**.
2. Manage users (lock, unlock, reset password).
3. Toggle LDAP Active Directory authentication or SMS/Email notification switches.
4. Upload admin-only document templates.

---

## 3. Local RAG Service Deployment (Docker / Python)
To start the dedicated Python Flask + FAISS RAG service:
```bash
cd rag_service
pip install -r requirements.txt
python app.py
```
Or via Docker Compose:
```bash
docker-compose up --build
```
