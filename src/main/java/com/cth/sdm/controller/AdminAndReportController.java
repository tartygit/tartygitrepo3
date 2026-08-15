package com.cth.sdm.controller;

import com.cth.sdm.entity.DocumentHeader;
import com.cth.sdm.entity.DocumentTemplate;
import com.cth.sdm.entity.User;
import com.cth.sdm.repository.DocumentTemplateRepository;
import com.cth.sdm.service.DocumentService;
import com.cth.sdm.service.ReportService;
import com.cth.sdm.service.SystemSettingService;
import com.cth.sdm.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class AdminAndReportController {

    private final UserService userService;
    private final DocumentService documentService;
    private final ReportService reportService;
    private final SystemSettingService settingService;
    private final DocumentTemplateRepository templateRepository;

    // --- Admin User Maintenance Endpoints ---

    @GetMapping("/admin/users")
    public ResponseEntity<List<User>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @PostMapping("/admin/users")
    public ResponseEntity<User> createUser(@RequestBody User user) {
        return ResponseEntity.ok(userService.createUser(user));
    }

    @PutMapping("/admin/users/{id}/lock")
    public ResponseEntity<User> lockUser(@PathVariable Long id) {
        return ResponseEntity.ok(userService.lockUser(id));
    }

    @PutMapping("/admin/users/{id}/unlock")
    public ResponseEntity<User> unlockUser(@PathVariable Long id) {
        return ResponseEntity.ok(userService.unlockUser(id));
    }

    @PutMapping("/admin/users/{id}/reset-password")
    public ResponseEntity<User> resetPassword(@PathVariable Long id, @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(userService.resetPassword(id, body.get("newPassword")));
    }

    // --- Document Template Upload (Admin Only) ---

    @PostMapping("/admin/templates/upload")
    public ResponseEntity<?> uploadTemplate(
            @RequestParam("templateName") String templateName,
            @RequestParam("phaseNum") Integer phaseNum,
            @RequestParam("docIdCode") String docIdCode,
            @RequestParam("uploadedBy") String uploadedBy,
            @RequestParam("file") MultipartFile file
    ) throws Exception {
        File uploadDir = new File("./templates").getAbsoluteFile();
        if (!uploadDir.exists()) uploadDir.mkdirs();

        File saved = new File(uploadDir, System.currentTimeMillis() + "_" + file.getOriginalFilename()).getAbsoluteFile();
        file.transferTo(saved);

        DocumentTemplate template = DocumentTemplate.builder()
                .templateName(templateName)
                .phaseNum(phaseNum)
                .docIdCode(docIdCode)
                .filePath(saved.getAbsolutePath())
                .uploadedBy(uploadedBy)
                .uploadedAt(LocalDateTime.now())
                .build();

        return ResponseEntity.ok(templateRepository.save(template));
    }

    @GetMapping("/admin/templates")
    public ResponseEntity<List<DocumentTemplate>> getAllTemplates() {
        return ResponseEntity.ok(templateRepository.findAll());
    }

    // --- System Settings Management ---

    @GetMapping("/admin/settings")
    public ResponseEntity<?> getSettings() {
        return ResponseEntity.ok(Map.of(
                "APP_NAME", settingService.getSetting("APP_NAME", "Software Development Document Environment"),
                "APP_CODE", settingService.getSetting("APP_CODE", "SDM"),
                "WATCH_FOLDER", settingService.getSetting("WATCH_FOLDER", "./watch_folder")
        ));
    }

    @PostMapping("/admin/settings")
    public ResponseEntity<?> updateSettings(@RequestBody Map<String, String> settings) {
        settings.forEach((k, v) -> settingService.setSetting(k, v, "Updated via Admin Settings Panel"));
        return ResponseEntity.ok(Map.of("message", "Settings updated successfully"));
    }

    // --- Online & Export Reporting ---

    @GetMapping("/reports/online")
    public ResponseEntity<List<DocumentHeader>> getOnlineReport() {
        return ResponseEntity.ok(reportService.getReportData());
    }

    @GetMapping("/reports/pdf")
    public ResponseEntity<byte[]> downloadPdfReport() throws Exception {
        byte[] pdf = reportService.generatePdfReport();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=SDM_Approval_Report.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }

    @GetMapping("/reports/excel")
    public ResponseEntity<byte[]> downloadExcelReport() throws Exception {
        byte[] excel = reportService.generateExcelReport();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=SDM_Approval_Report.xlsx")
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(excel);
    }
}
