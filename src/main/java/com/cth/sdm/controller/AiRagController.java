package com.cth.sdm.controller;

import com.cth.sdm.entity.DocumentHeader;
import com.cth.sdm.service.AiRagService;
import com.cth.sdm.service.DocumentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/rag")
@RequiredArgsConstructor
public class AiRagController {

    private final DocumentService documentService;
    private final AiRagService aiRagService;

    @GetMapping("/recommendations/{docHeaderId}")
    public ResponseEntity<?> getDocumentRecommendations(@PathVariable Long docHeaderId) {
        try {
            DocumentHeader doc = documentService.getDocumentById(docHeaderId);
            Map<String, Object> result = aiRagService.processAndRecommend(doc);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
