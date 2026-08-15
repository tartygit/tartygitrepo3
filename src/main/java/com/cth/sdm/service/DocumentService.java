package com.cth.sdm.service;

import com.cth.sdm.entity.ApprovalWorkflow;
import com.cth.sdm.entity.AuditTrail;
import com.cth.sdm.entity.DocumentHeader;
import com.cth.sdm.entity.DocumentSection;
import com.cth.sdm.handler.IntakeHandler;
import com.cth.sdm.repository.ApprovalWorkflowRepository;
import com.cth.sdm.repository.AuditTrailRepository;
import com.cth.sdm.repository.DocumentHeaderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DocumentService {

    private final DocumentHeaderRepository documentHeaderRepository;
    private final ApprovalWorkflowRepository approvalWorkflowRepository;
    private final AuditTrailRepository auditTrailRepository;
    private final List<IntakeHandler> intakeHandlers;
    private final SystemSettingService settingService;

    // Default deliverables mapping based on SDM specifications (IMG_6311)
    public static final Map<String, String> DELIVERABLES_MAP = Map.ofEntries(
            Map.entry("P101", "System Concept Statement"),
            Map.entry("P201", "Requirements Management Plan"),
            Map.entry("P202", "Business Requirements Document"),
            Map.entry("P203", "System Requirements Specification"),
            Map.entry("P204", "Software Requirements Specification"),
            Map.entry("P301", "System Design Document"),
            Map.entry("P302", "Software Design Document"),
            Map.entry("P303", "Database Design Document"),
            Map.entry("P304", "Interface Control Document"),
            Map.entry("P401", "Unit Test Plan & Results"),
            Map.entry("P402", "Source Code & Build Documentation"),
            Map.entry("P501", "Integration Test Plan & Results"),
            Map.entry("P502", "System Test Plan & Results"),
            Map.entry("P503", "User Acceptance Test (UAT) Plan & Sign-off"),
            Map.entry("P601", "Deployment Plan"),
            Map.entry("P602", "Operations & Maintenance Manual"),
            Map.entry("P603", "User Training Documentation"),
            Map.entry("P701", "Post-Implementation Review Report"),
            Map.entry("P702", "Maintenance & Support Plan")
    );

    public static final Map<Integer, String> PHASE_NAME_MAP = Map.of(
            1, "Phase 1: Project Initiation & Planning",
            2, "Phase 2: Requirements & Analysis",
            3, "Phase 3: Design",
            4, "Phase 4: Development & Construction",
            5, "Phase 5: Integration & Testing",
            6, "Phase 6: Deployment & Implementation",
            7, "Phase 7: Post-Implementation & Maintenance"
    );

    @Transactional
    public DocumentHeader submitDocument(
            String docIdCode,
            String appCode,
            String description,
            String versionNum,
            String docCode,
            String makerUsername,
            MultipartFile file
    ) throws Exception {

        if (appCode == null || appCode.isBlank()) {
            appCode = settingService.getSetting("APP_CODE", "SDM");
        }

        int phaseNum = Integer.parseInt(docIdCode.substring(1, 2));
        String deliverableTitle = DELIVERABLES_MAP.getOrDefault(docIdCode, "SDM Deliverable " + docIdCode);
        String phaseName = PHASE_NAME_MAP.getOrDefault(phaseNum, "Phase " + phaseNum);

        String ext = getFileExtension(file.getOriginalFilename());

        DocumentHeader header = DocumentHeader.builder()
                .appCode(appCode)
                .docIdCode(docIdCode)
                .phaseNum(phaseNum)
                .phaseName(phaseName)
                .deliverableTitle(deliverableTitle)
                .description(description)
                .versionNum(versionNum != null && !versionNum.isBlank() ? versionNum : "1.0")
                .docCode(docCode != null && !docCode.isBlank() ? docCode : "DOC-" + docIdCode + "-" + System.currentTimeMillis())
                .status("SUBMITTED_PENDING_APPROVAL")
                .makerUsername(makerUsername)
                .fileType(ext)
                .uploadedAt(LocalDateTime.now())
                .build();

        // Save file locally using absolute path
        File uploadDir = new File("./uploads").getAbsoluteFile();
        if (!uploadDir.exists()) uploadDir.mkdirs();
        File savedFile = new File(uploadDir, System.currentTimeMillis() + "_" + file.getOriginalFilename()).getAbsoluteFile();
        file.transferTo(savedFile);
        header.setFilePath(savedFile.getAbsolutePath());

        // Parse content using IntakeHandler
        IntakeHandler handler = intakeHandlers.stream()
                .filter(h -> h.supports(ext))
                .findFirst()
                .orElse(null);

        if (handler != null) {
            try (InputStream is = file.getInputStream()) {
                IntakeHandler.ParsedDocumentContent parsed = handler.parse(is, file.getOriginalFilename());
                for (IntakeHandler.ParsedSection sec : parsed.sections()) {
                    header.addSection(DocumentSection.builder()
                            .sectionOrder(sec.order())
                            .sectionTitle(sec.title())
                            .sectionContent(sec.content())
                            .build());
                }
            }
        }

        DocumentHeader savedHeader = documentHeaderRepository.save(header);

        // Record Approval Workflow step
        approvalWorkflowRepository.save(ApprovalWorkflow.builder()
                .headerId(savedHeader.getId())
                .action("SUBMITTED")
                .actorUsername(makerUsername)
                .comments("Submitted for approval by maker")
                .actionTimestamp(LocalDateTime.now())
                .build());

        // Audit Trail
        auditTrailRepository.save(AuditTrail.builder()
                .actionType("SUBMIT_DOCUMENT")
                .entityName("DocumentHeader")
                .entityId(savedHeader.getId().toString())
                .performedBy(makerUsername)
                .details("Document " + docIdCode + " submitted by Maker: " + makerUsername)
                .eventTimestamp(LocalDateTime.now())
                .build());

        // Notify Approvers if enabled
        if (settingService.getBooleanSetting("NOTIFICATION_APPROVER_ENABLED", false)) {
            System.out.println("[APPROVER NOTIFICATION SIMULATOR] Document " + docIdCode + " submitted. Notification sent to Checkers/Approvers.");
        }

        return savedHeader;
    }

    @Transactional
    public DocumentHeader approveDocument(Long headerId, String checkerUsername, String comments) {
        DocumentHeader header = documentHeaderRepository.findById(headerId)
                .orElseThrow(() -> new IllegalArgumentException("Document not found"));

        header.setStatus("APPROVED");
        header.setCheckerUsername(checkerUsername);
        header.setApprovedAt(LocalDateTime.now());

        DocumentHeader saved = documentHeaderRepository.save(header);

        approvalWorkflowRepository.save(ApprovalWorkflow.builder()
                .headerId(headerId)
                .action("APPROVED")
                .actorUsername(checkerUsername)
                .comments(comments)
                .actionTimestamp(LocalDateTime.now())
                .build());

        auditTrailRepository.save(AuditTrail.builder()
                .actionType("APPROVE_DOCUMENT")
                .entityName("DocumentHeader")
                .entityId(headerId.toString())
                .performedBy(checkerUsername)
                .details("Document " + header.getDocIdCode() + " APPROVED by " + checkerUsername)
                .eventTimestamp(LocalDateTime.now())
                .build());

        return saved;
    }

    @Transactional
    public DocumentHeader rejectDocument(Long headerId, String checkerUsername, String comments) {
        DocumentHeader header = documentHeaderRepository.findById(headerId)
                .orElseThrow(() -> new IllegalArgumentException("Document not found"));

        header.setStatus("REJECTED");
        header.setCheckerUsername(checkerUsername);

        DocumentHeader saved = documentHeaderRepository.save(header);

        approvalWorkflowRepository.save(ApprovalWorkflow.builder()
                .headerId(headerId)
                .action("REJECTED")
                .actorUsername(checkerUsername)
                .comments(comments)
                .actionTimestamp(LocalDateTime.now())
                .build());

        auditTrailRepository.save(AuditTrail.builder()
                .actionType("REJECT_DOCUMENT")
                .entityName("DocumentHeader")
                .entityId(headerId.toString())
                .performedBy(checkerUsername)
                .details("Document " + header.getDocIdCode() + " REJECTED by " + checkerUsername)
                .eventTimestamp(LocalDateTime.now())
                .build());

        return saved;
    }

    public List<DocumentHeader> getDocumentsByPhase(Integer phaseNum) {
        return documentHeaderRepository.findByPhaseNum(phaseNum);
    }

    public List<DocumentHeader> getAllDocuments() {
        return documentHeaderRepository.findAll();
    }

    public DocumentHeader getDocumentById(Long id) {
        return documentHeaderRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Document not found: " + id));
    }

    private String getFileExtension(String name) {
        if (name == null) return "";
        int idx = name.lastIndexOf('.');
        return idx > 0 ? name.substring(idx + 1) : "";
    }
}
