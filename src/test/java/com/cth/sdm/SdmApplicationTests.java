package com.cth.sdm;

import com.cth.sdm.entity.DocumentHeader;
import com.cth.sdm.entity.User;
import com.cth.sdm.repository.DocumentHeaderRepository;
import com.cth.sdm.repository.UserRepository;
import com.cth.sdm.service.DocumentService;
import com.cth.sdm.service.ReportService;
import com.cth.sdm.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class SdmApplicationTests {

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DocumentService documentService;

    @Autowired
    private DocumentHeaderRepository documentHeaderRepository;

    @Autowired
    private ReportService reportService;

    @Test
    void contextLoads() {
        assertNotNull(userService);
        assertNotNull(documentService);
    }

    @Test
    void testUserManagementAndLocking() {
        User user = userService.createUser(User.builder()
                .username("testmaker")
                .password("password123")
                .fullName("Test Maker")
                .email("testmaker@cth.com")
                .role("ROLE_MAKER")
                .build());

        assertNotNull(user.getId());
        assertTrue(user.getAccountNonLocked());

        User locked = userService.lockUser(user.getId());
        assertFalse(locked.getAccountNonLocked());

        User unlocked = userService.unlockUser(user.getId());
        assertTrue(unlocked.getAccountNonLocked());
    }

    @Test
    void testDocumentSubmissionAndMakerCheckerFlow() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "P101_System_Concept_Statement.docx",
                "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                "1. Executive Summary\nTest content for system concept statement.".getBytes()
        );

        DocumentHeader submitted = documentService.submitDocument(
                "P101",
                "SDM",
                "Phase 1 Concept Document",
                "1.0",
                "DOC-P101-001",
                "testmaker",
                file
        );

        assertNotNull(submitted.getId());
        assertEquals("SUBMITTED_PENDING_APPROVAL", submitted.getStatus());
        assertEquals("SDM", submitted.getAppCode());
        assertEquals("P101", submitted.getDocIdCode());

        // Checker approves document
        DocumentHeader approved = documentService.approveDocument(submitted.getId(), "testchecker", "Approved with good quality");
        assertEquals("APPROVED", approved.getStatus());
        assertEquals("testchecker", approved.getCheckerUsername());
        assertNotNull(approved.getApprovedAt());
    }

    @Test
    void testReportGeneration() throws Exception {
        byte[] pdf = reportService.generatePdfReport();
        assertNotNull(pdf);
        assertTrue(pdf.length > 0);

        byte[] excel = reportService.generateExcelReport();
        assertNotNull(excel);
        assertTrue(excel.length > 0);
    }
}
