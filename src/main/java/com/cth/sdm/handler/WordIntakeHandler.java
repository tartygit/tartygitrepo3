package com.cth.sdm.handler;

import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

@Component
public class WordIntakeHandler implements IntakeHandler {

    @Override
    public boolean supports(String fileExtension) {
        return "docx".equalsIgnoreCase(fileExtension) || "doc".equalsIgnoreCase(fileExtension);
    }

    @Override
    public ParsedDocumentContent parse(InputStream inputStream, String filename) {
        List<ParsedSection> sections = new ArrayList<>();
        String title = filename;
        String description = "Word Ingested Document";

        try (XWPFDocument doc = new XWPFDocument(inputStream)) {
            String currentSectionTitle = "1. Executive Summary";
            StringBuilder currentContent = new StringBuilder();
            int order = 1;

            for (XWPFParagraph p : doc.getParagraphs()) {
                String text = p.getText().trim();
                if (text.isEmpty()) continue;

                // Check heading or section pattern (e.g. "1. Executive Summary", "2. Scope")
                if (text.matches("^\\d+\\.\\s+.*") || p.getStyle() != null && p.getStyle().startsWith("Heading")) {
                    if (currentContent.length() > 0) {
                        sections.add(new ParsedSection(order++, currentSectionTitle, currentContent.toString().trim()));
                        currentContent.setLength(0);
                    }
                    currentSectionTitle = text;
                } else {
                    currentContent.append(text).append("\n");
                }
            }

            if (currentContent.length() > 0) {
                sections.add(new ParsedSection(order, currentSectionTitle, currentContent.toString().trim()));
            }

            if (!sections.isEmpty()) {
                title = sections.get(0).title();
            }

        } catch (Exception e) {
            sections.add(new ParsedSection(1, "Parse Error", "Failed to parse Word document: " + e.getMessage()));
        }

        return new ParsedDocumentContent(title, description, sections);
    }
}
