package com.cth.sdm.controller;

import com.cth.sdm.entity.DocumentHeader;
import com.cth.sdm.service.DocumentService;
import com.cth.sdm.service.TemplateGeneratorService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/documents")
@RequiredArgsConstructor
public class DocumentController {

    private final DocumentService documentService;
    private final TemplateGeneratorService templateGeneratorService;

    @GetMapping
    public ResponseEntity<List<DocumentHeader>> getAllDocuments() {
        return ResponseEntity.ok(documentService.getAllDocuments());
    }

    @GetMapping("/phase/{phaseNum}")
    public ResponseEntity<List<DocumentHeader>> getDocumentsByPhase(@PathVariable Integer phaseNum) {
        return ResponseEntity.ok(documentService.getDocumentsByPhase(phaseNum));
    }

    @GetMapping("/{id}")
    public ResponseEntity<DocumentHeader> getDocumentById(@PathVariable Long id) {
        return ResponseEntity.ok(documentService.getDocumentById(id));
    }

    @PostMapping("/submit")
    public ResponseEntity<?> submitDocument(
            @RequestParam("docIdCode") String docIdCode,
            @RequestParam(value = "appCode", required = false) String appCode,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "versionNum", required = false) String versionNum,
            @RequestParam(value = "docCode", required = false) String docCode,
            @RequestParam("makerUsername") String makerUsername,
            @RequestParam("file") MultipartFile file
    ) {
        try {
            DocumentHeader doc = documentService.submitDocument(docIdCode, appCode, description, versionNum, docCode, makerUsername, file);
            return ResponseEntity.ok(doc);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/{id}/approve")
    public ResponseEntity<?> approveDocument(
            @PathVariable Long id,
            @RequestParam("checkerUsername") String checkerUsername,
            @RequestParam(value = "comments", required = false) String comments
    ) {
        try {
            DocumentHeader approved = documentService.approveDocument(id, checkerUsername, comments);
            return ResponseEntity.ok(approved);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/{id}/reject")
    public ResponseEntity<?> rejectDocument(
            @PathVariable Long id,
            @RequestParam("checkerUsername") String checkerUsername,
            @RequestParam(value = "comments", required = false) String comments
    ) {
        try {
            DocumentHeader rejected = documentService.rejectDocument(id, checkerUsername, comments);
            return ResponseEntity.ok(rejected);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/template/excel")
    public ResponseEntity<byte[]> downloadExcelTemplate() throws Exception {
        byte[] bytes = templateGeneratorService.generateExcelTemplate();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=SDM_Standard_Template.xlsx")
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(bytes);
    }

    @GetMapping("/template/word")
    public ResponseEntity<byte[]> downloadWordTemplate() throws Exception {
        byte[] bytes = templateGeneratorService.generateWordTemplate();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=SDM_Standard_Template.docx")
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.wordprocessingml.document"))
                .body(bytes);
    }
}
