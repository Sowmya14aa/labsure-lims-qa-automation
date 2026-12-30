package com.labsure.lims.service;

import com.labsure.lims.entity.*;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class PdfReportService {

    private static final Color BRAND_BLUE = new Color(15, 76, 129);
    private static final Color LIGHT_BG = new Color(241, 245, 249);
    private static final DateTimeFormatter TS_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm 'UTC'")
            .withZone(ZoneOffset.UTC);

    public byte[] buildReportPdf(GeneratedReport report, List<TestResult> results, String orgName) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document doc = new Document(PageSize.A4, 36, 36, 40, 40);
            PdfWriter.getInstance(doc, out);
            doc.open();

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 20, BRAND_BLUE);
            Font subtitleFont = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.DARK_GRAY);
            Font sectionFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, BRAND_BLUE);
            Font labelFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, Color.DARK_GRAY);
            Font valueFont = FontFactory.getFont(FontFactory.HELVETICA, 9, Color.BLACK);
            Font disclaimerFont = FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 8, Color.GRAY);

            // Header Banner
            Paragraph title = new Paragraph(orgName, titleFont);
            title.setSpacingAfter(2);
            doc.add(title);

            Paragraph sub = new Paragraph("Official Laboratory Analysis Report  |  Reference: " + report.getReportReference(), subtitleFont);
            sub.setSpacingAfter(12);
            doc.add(sub);

            // Sample Information Table
            Sample s = report.getSample();
            doc.add(sectionHeading("1. Sample Information", sectionFont));
            PdfPTable infoTable = new PdfPTable(4);
            infoTable.setWidthPercentage(100);
            infoTable.setWidths(new float[]{22, 28, 22, 28});
            infoTable.setSpacingAfter(12);
            addKv(infoTable, "Sample ID", s.getSampleCode(), labelFont, valueFont);
            addKv(infoTable, "Report Ref", report.getReportReference(), labelFont, valueFont);
            addKv(infoTable, "Sample Name", s.getSampleName(), labelFont, valueFont);
            addKv(infoTable, "Sample Type", s.getSampleType(), labelFont, valueFont);
            addKv(infoTable, "Client Reference", s.getClientReference(), labelFont, valueFont);
            addKv(infoTable, "Received Date", s.getReceivedDate().toString(), labelFont, valueFont);
            addKv(infoTable, "Laboratory", s.getLaboratory().getName(), labelFont, valueFont);
            addKv(infoTable, "Priority", s.getPriority().name(), labelFont, valueFont);
            addKv(infoTable, "Test Category", report.getAssignment().getCategory().getName(), labelFont, valueFont);
            addKv(infoTable, "Report Status", report.getReportStatus().name(), labelFont, valueFont);
            doc.add(infoTable);

            // Test Results Table
            doc.add(sectionHeading("2. Analytical Test Results", sectionFont));
            PdfPTable resTable = new PdfPTable(5);
            resTable.setWidthPercentage(100);
            resTable.setWidths(new float[]{28, 16, 14, 22, 20});
            resTable.setSpacingAfter(12);
            addHeaderCell(resTable, "Parameter");
            addHeaderCell(resTable, "Measured Value");
            addHeaderCell(resTable, "Unit");
            addHeaderCell(resTable, "Reference Range");
            addHeaderCell(resTable, "Evaluation Flag");

            for (TestResult r : results) {
                addDataCell(resTable, r.getParameter().getName(), valueFont);
                addDataCell(resTable, r.getMeasuredValue(), valueFont);
                addDataCell(resTable, r.getUnit() != null ? r.getUnit() : r.getParameter().getUnit(), valueFont);
                addDataCell(resTable, r.getParameter().getReferenceText() != null ? r.getParameter().getReferenceText() : "N/A", valueFont);
                addDataCell(resTable, r.getFlag().name(), valueFont);
            }
            doc.add(resTable);

            // Approval Metadata
            doc.add(sectionHeading("3. Review & Approval Details", sectionFont));
            PdfPTable appTable = new PdfPTable(4);
            appTable.setWidthPercentage(100);
            appTable.setWidths(new float[]{22, 28, 22, 28});
            appTable.setSpacingAfter(12);
            ResultApproval approval = report.getApproval();
            addKv(appTable, "Decision", approval != null ? approval.getDecision().name() : "N/A", labelFont, valueFont);
            addKv(appTable, "Reviewed By", approval != null ? approval.getReviewer().getFullName() : "N/A", labelFont, valueFont);
            addKv(appTable, "Decision Date", approval != null ? TS_FMT.format(approval.getDecidedAt()) : "N/A", labelFont, valueFont);
            addKv(appTable, "Generated By", report.getGeneratedBy().getFullName(), labelFont, valueFont);
            addKv(appTable, "Generated At", TS_FMT.format(report.getGeneratedAt()), labelFont, valueFont);
            addKv(appTable, "Summary Notes", report.getSummary() != null ? report.getSummary() : "All checks complete.", labelFont, valueFont);
            doc.add(appTable);

            Paragraph disclaimer = new Paragraph(
                    "Notice: This document contains synthetic demonstration data generated by LabSure LIMS " +
                    "for software engineering and quality assurance portfolio purposes only. It does not represent " +
                    "medically, clinically, or scientifically certified laboratory findings.",
                    disclaimerFont
            );
            disclaimer.setSpacingBefore(18);
            doc.add(disclaimer);

            doc.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new IllegalStateException("Failed to generate laboratory PDF report", e);
        }
    }

    private Paragraph sectionHeading(String text, Font font) {
        Paragraph p = new Paragraph(text, font);
        p.setSpacingBefore(6);
        p.setSpacingAfter(6);
        return p;
    }

    private void addKv(PdfPTable table, String key, String value, Font labelFont, Font valueFont) {
        PdfPCell kCell = new PdfPCell(new Phrase(key, labelFont));
        kCell.setBackgroundColor(LIGHT_BG);
        kCell.setPadding(6);
        kCell.setBorderColor(Color.LIGHT_GRAY);
        table.addCell(kCell);

        PdfPCell vCell = new PdfPCell(new Phrase(value != null ? value : "-", valueFont));
        vCell.setPadding(6);
        vCell.setBorderColor(Color.LIGHT_GRAY);
        table.addCell(vCell);
    }

    private void addHeaderCell(PdfPTable table, String text) {
        Font hdr = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, Color.WHITE);
        PdfPCell cell = new PdfPCell(new Phrase(text, hdr));
        cell.setBackgroundColor(BRAND_BLUE);
        cell.setPadding(6);
        cell.setBorderColor(BRAND_BLUE);
        table.addCell(cell);
    }

    private void addDataCell(PdfPTable table, String text, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text != null ? text : "-", font));
        cell.setPadding(5);
        cell.setBorderColor(Color.LIGHT_GRAY);
        table.addCell(cell);
    }
}
