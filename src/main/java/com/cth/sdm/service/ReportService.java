package com.cth.sdm.service;

import com.cth.sdm.entity.DocumentHeader;
import com.cth.sdm.repository.DocumentHeaderRepository;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.UnitValue;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final DocumentHeaderRepository documentHeaderRepository;

    public List<DocumentHeader> getReportData() {
        return documentHeaderRepository.findAll();
    }

    public byte[] generatePdfReport() throws IOException {
        List<DocumentHeader> docs = getReportData();
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        PdfWriter writer = new PdfWriter(out);
        PdfDocument pdf = new PdfDocument(writer);
        Document document = new Document(pdf);

        document.add(new Paragraph("Software Development Document Environment - Approval Status Report")
                .setFontSize(16)
                .setBold());
        document.add(new Paragraph("Generated at: " + java.time.LocalDateTime.now().toString())
                .setFontSize(10));
        document.add(new Paragraph("\n"));

        Table table = new Table(UnitValue.createPercentArray(new float[]{1, 1, 2, 2, 2, 2}));
        table.setWidth(UnitValue.createPercentValue(100));

        table.addHeaderCell("ID");
        table.addHeaderCell("Doc ID");
        table.addHeaderCell("Title");
        table.addHeaderCell("Status");
        table.addHeaderCell("Maker");
        table.addHeaderCell("Approver (Checker)");

        for (DocumentHeader doc : docs) {
            table.addCell(String.valueOf(doc.getId()));
            table.addCell(doc.getDocIdCode() != null ? doc.getDocIdCode() : "");
            table.addCell(doc.getDeliverableTitle() != null ? doc.getDeliverableTitle() : "");
            table.addCell(doc.getStatus() != null ? doc.getStatus() : "");
            table.addCell(doc.getMakerUsername() != null ? doc.getMakerUsername() : "");
            table.addCell(doc.getCheckerUsername() != null ? doc.getCheckerUsername() : "N/A");
        }

        document.add(table);
        document.close();

        return out.toByteArray();
    }

    public byte[] generateExcelReport() throws IOException {
        List<DocumentHeader> docs = getReportData();
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("SDM Approval Report");

            Row headerRow = sheet.createRow(0);
            String[] headers = {"Header ID", "App Code", "Doc ID", "Phase", "Title", "Status", "Maker", "Approver", "Uploaded At", "Approved At"};

            CellStyle headerStyle = workbook.createCellStyle();
            Font font = workbook.createFont();
            font.setBold(true);
            headerStyle.setFont(font);

            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            int rowNum = 1;

            for (DocumentHeader doc : docs) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(doc.getId());
                row.createCell(1).setCellValue(doc.getAppCode());
                row.createCell(2).setCellValue(doc.getDocIdCode());
                row.createCell(3).setCellValue(doc.getPhaseName());
                row.createCell(4).setCellValue(doc.getDeliverableTitle());
                row.createCell(5).setCellValue(doc.getStatus());
                row.createCell(6).setCellValue(doc.getMakerUsername() != null ? doc.getMakerUsername() : "");
                row.createCell(7).setCellValue(doc.getCheckerUsername() != null ? doc.getCheckerUsername() : "N/A");
                row.createCell(8).setCellValue(doc.getUploadedAt() != null ? doc.getUploadedAt().format(formatter) : "");
                row.createCell(9).setCellValue(doc.getApprovedAt() != null ? doc.getApprovedAt().format(formatter) : "N/A");
            }

            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            workbook.write(out);
            return out.toByteArray();
        }
    }
}
