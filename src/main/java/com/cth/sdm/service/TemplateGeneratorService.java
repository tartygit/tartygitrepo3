package com.cth.sdm.service;

import com.cth.sdm.entity.DocumentHeader;
import com.cth.sdm.entity.DocumentSection;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

@Service
public class TemplateGeneratorService {

    public byte[] generateExcelTemplate() throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("SDM_Document_Template");

            // Header Row
            Row headerRow = sheet.createRow(0);
            CellStyle headerStyle = workbook.createCellStyle();
            Font font = workbook.createFont();
            font.setBold(true);
            headerStyle.setFont(font);

            Cell c0 = headerRow.createCell(0);
            c0.setCellValue("Section Title");
            c0.setCellStyle(headerStyle);

            Cell c1 = headerRow.createCell(1);
            c1.setCellValue("Section Content");
            c1.setCellStyle(headerStyle);

            // Pre-populated standard metadata rows
            String[][] rows = {
                {"Title", "System Concept Statement"},
                {"Description", "Phase 1 Initiation document template"},
                {"1. Executive Summary", "Enter executive summary details here..."},
                {"2. Business Need & Problem Statement", "Describe the business need and context..."},
                {"3. Project Objectives & Scope", "Outline key objectives and system scope..."},
                {"4. High-Level System Architecture", "Describe overall architectural framework..."},
                {"5. Key Stakeholders & Roles", "List project stakeholders and key responsibilities..."},
                {"6. Initial Risk & Constraints Assessment", "Detail initial risks and technical constraints..."},
                {"7. Success Criteria & Metrics", "Define target KPIs and acceptance metrics..."}
            };

            int rowIdx = 1;
            for (String[] rData : rows) {
                Row r = sheet.createRow(rowIdx++);
                r.createCell(0).setCellValue(rData[0]);
                r.createCell(1).setCellValue(rData[1]);
            }

            sheet.autoSizeColumn(0);
            sheet.autoSizeColumn(1);

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            workbook.write(out);
            return out.toByteArray();
        }
    }

    public byte[] generateWordTemplate() throws IOException {
        try (XWPFDocument doc = new XWPFDocument()) {
            XWPFParagraph titlePara = doc.createParagraph();
            XWPFRun titleRun = titlePara.createRun();
            titleRun.setText("System Concept Statement (P101)");
            titleRun.setBold(true);
            titleRun.setFontSize(18);

            String[] sections = {
                "1. Executive Summary",
                "2. Business Need & Problem Statement",
                "3. Project Objectives & Scope",
                "4. High-Level System Architecture",
                "5. Key Stakeholders & Roles",
                "6. Initial Risk & Constraints Assessment",
                "7. Success Criteria & Metrics"
            };

            for (String sec : sections) {
                XWPFParagraph secPara = doc.createParagraph();
                XWPFRun secRun = secPara.createRun();
                secRun.setText(sec);
                secRun.setBold(true);
                secRun.setFontSize(14);

                XWPFParagraph contentPara = doc.createParagraph();
                XWPFRun contentRun = contentPara.createRun();
                contentRun.setText("[Insert content for " + sec + " here]");
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            doc.write(out);
            return out.toByteArray();
        }
    }
}
