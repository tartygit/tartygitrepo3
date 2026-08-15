package com.cth.sdm.handler;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

@Component
public class PdfIntakeHandler implements IntakeHandler {

    @Override
    public boolean supports(String fileExtension) {
        return "pdf".equalsIgnoreCase(fileExtension);
    }

    @Override
    public ParsedDocumentContent parse(InputStream inputStream, String filename) {
        List<ParsedSection> sections = new ArrayList<>();
        String title = filename;

        try {
            byte[] bytes = inputStream.readAllBytes();
            try (PDDocument document = Loader.loadPDF(bytes)) {
                PDFTextStripper stripper = new PDFTextStripper();
                String text = stripper.getText(document);

                String[] lines = text.split("\r?\n");
                int order = 1;
                String currentTitle = "Page Content Summary";
                StringBuilder currentContent = new StringBuilder();

                for (String line : lines) {
                    String trimmed = line.trim();
                    if (trimmed.isEmpty()) continue;

                    if (trimmed.matches("^\\d+\\.\\s+.*")) {
                        if (currentContent.length() > 0) {
                            sections.add(new ParsedSection(order++, currentTitle, currentContent.toString().trim()));
                            currentContent.setLength(0);
                        }
                        currentTitle = trimmed;
                    } else {
                        currentContent.append(trimmed).append("\n");
                    }
                }

                if (currentContent.length() > 0) {
                    sections.add(new ParsedSection(order, currentTitle, currentContent.toString().trim()));
                }

                if (sections.isEmpty()) {
                    sections.add(new ParsedSection(1, "PDF Document Text", text.trim()));
                }
            }
        } catch (Exception e) {
            sections.add(new ParsedSection(1, "Parse Error", "Failed to parse PDF document: " + e.getMessage()));
        }

        return new ParsedDocumentContent(title, "PDF Ingested Document", sections);
    }
}
