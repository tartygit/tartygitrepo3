package com.cth.sdm.handler;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

@Component
public class ExcelIntakeHandler implements IntakeHandler {

    @Override
    public boolean supports(String fileExtension) {
        return "xlsx".equalsIgnoreCase(fileExtension) || "xls".equalsIgnoreCase(fileExtension);
    }

    @Override
    public ParsedDocumentContent parse(InputStream inputStream, String filename) {
        List<ParsedSection> sections = new ArrayList<>();
        String title = filename;
        String description = "Excel Ingested Document";

        try (Workbook workbook = WorkbookFactory.create(inputStream)) {
            Sheet sheet = workbook.getSheetAt(0);
            int sectionOrder = 1;

            // Check if there is a header or key-value format
            for (Row row : sheet) {
                Cell cell0 = row.getCell(0);
                Cell cell1 = row.getCell(1);

                if (cell0 != null && cell1 != null) {
                    String secTitle = cell0.getStringCellValue().trim();
                    String secContent = cell1.getStringCellValue().trim();

                    if ("Title".equalsIgnoreCase(secTitle)) {
                        title = secContent;
                    } else if ("Description".equalsIgnoreCase(secTitle)) {
                        description = secContent;
                    } else if (!secTitle.isEmpty()) {
                        sections.add(new ParsedSection(sectionOrder++, secTitle, secContent));
                    }
                }
            }

            if (sections.isEmpty()) {
                // Read all rows into a formatted table text
                StringBuilder fullText = new StringBuilder();
                for (Row row : sheet) {
                    for (Cell cell : row) {
                        fullText.append(cell.toString()).append("\t");
                    }
                    fullText.append("\n");
                }
                sections.add(new ParsedSection(1, "Sheet Summary", fullText.toString()));
            }

        } catch (Exception e) {
            sections.add(new ParsedSection(1, "Parse Error", "Failed to parse Excel: " + e.getMessage()));
        }

        return new ParsedDocumentContent(title, description, sections);
    }
}
