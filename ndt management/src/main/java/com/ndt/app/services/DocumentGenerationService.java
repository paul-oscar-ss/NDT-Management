package com.ndt.app.services;

import com.ndt.app.models.Addendum;
import com.ndt.app.models.ComponentDefect;
import com.ndt.app.models.NdtReport;
import com.ndt.app.models.NdtRequest;
import org.apache.poi.xwpf.usermodel.*;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTTblPr;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTTcPr;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class DocumentGenerationService {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    public byte[] generateReportDocx(NdtReport report) throws IOException {
        try (XWPFDocument document = new XWPFDocument()) {
            
            // 1. HEADER SECTION (Single-row tracking structure)
            XWPFTable headerTable = document.createTable(1, 3);
            headerTable.setWidth("100%");
            setTableBorders(headerTable);
            XWPFTableRow headerRow = headerTable.getRow(0);
            
            setCellTextAndBold(headerRow.getCell(0), "Report Serial No:\n" + report.getReportNo(), true);
            setCellTextAndBold(headerRow.getCell(1), "Issuance Date:\n" + report.getIssuanceDate().format(DATE_FORMATTER), true);
            setCellTextAndBold(headerRow.getCell(2), "Page Index:\n" + report.getPageTrackingIndex(), true);

            // Add spacing
            addSpacing(document);

            // 2. TITLE HEADER (Centered Bold Caption)
            XWPFParagraph titlePara = document.createParagraph();
            titlePara.setAlignment(ParagraphAlignment.CENTER);
            XWPFRun titleRun = titlePara.createRun();
            titleRun.setBold(true);
            titleRun.setFontSize(14);
            titleRun.setFontFamily("Arial");
            NdtRequest request = report.getRequest();
            titleRun.setText("Report on bond integrity evaluation of " + 
                    request.getComponentName().toUpperCase() + " for " + 
                    request.getEndUseEnvironment().toUpperCase() + " MISSION HARDWARE");

            addSpacing(document);

            // 3. REQUEST META-GRID
            XWPFParagraph section1 = document.createParagraph();
            XWPFRun sec1Run = section1.createRun();
            sec1Run.setBold(true);
            sec1Run.setText("I. REQUEST META-GRID");
            
            XWPFTable metaTable = document.createTable(4, 2);
            metaTable.setWidth("100%");
            setTableBorders(metaTable);
            
            setMetaRow(metaTable.getRow(0), "Request No. / Requested By:", request.getRequestNo() + " / " + request.getIndenterName());
            setMetaRow(metaTable.getRow(1), "Component Name / Identification No:", request.getComponentName() + " / " + request.getDeviceIdentificationNumber());
            setMetaRow(metaTable.getRow(2), "Inspection Stage / End Use Application:", request.getStageOfInspection() + " / " + request.getEndUseEnvironment());
            setMetaRow(metaTable.getRow(3), "Test Objective Description:", request.getTestObjective());

            addSpacing(document);

            // 4. TECHNICAL ENVIRONMENT SUMMARY
            XWPFParagraph section2 = document.createParagraph();
            XWPFRun sec2Run = section2.createRun();
            sec2Run.setBold(true);
            sec2Run.setText("II. TECHNICAL ENVIRONMENT SUMMARY");

            XWPFTable techTable = document.createTable(4, 2);
            techTable.setWidth("100%");
            setTableBorders(techTable);

            setMetaRow(techTable.getRow(0), "Testing Equipment Utilized:", report.getTestingEquipment());
            setMetaRow(techTable.getRow(1), "Mode of Inspection Executed:", report.getModeOfInspection());
            setMetaRow(techTable.getRow(2), "Operating Frequency parameters (Tx/Rx kHz):", report.getOperatingFrequency());
            
            String inspectionDates = report.getInspectionStartDate().format(DATE_FORMATTER) + " to " + 
                                     report.getInspectionEndDate().format(DATE_FORMATTER);
            setMetaRow(techTable.getRow(3), "Interval of Structural Inspection:", inspectionDates);

            addSpacing(document);

            // 5. CALIBRATION VERIFICATION BLOCK
            XWPFParagraph section3 = document.createParagraph();
            XWPFRun sec3Run = section3.createRun();
            sec3Run.setBold(true);
            sec3Run.setText("III. CALIBRATION VERIFICATION BLOCK");

            XWPFParagraph calPara = document.createParagraph();
            calPara.setBorderLeft(Borders.SINGLE);
            calPara.setIndentFromLeft(200);
            XWPFRun calRun = calPara.createRun();
            calRun.setItalic(true);
            calRun.setFontFamily("Courier New");
            calRun.setText(report.getCalibrationVerification());

            addSpacing(document);

            // 6. OBSERVATIONS LAYER
            XWPFParagraph section4 = document.createParagraph();
            XWPFRun sec4Run = section4.createRun();
            sec4Run.setBold(true);
            sec4Run.setText("IV. OBSERVATIONS & ANALYSIS");

            XWPFParagraph obsPara = document.createParagraph();
            XWPFRun obsRun = obsPara.createRun();
            obsRun.setText(report.getObservations());

            addSpacing(document);

            // 7. DISPOSITION & CLEARANCE SUMMARY
            XWPFParagraph section5 = document.createParagraph();
            XWPFRun sec5Run = section5.createRun();
            sec5Run.setBold(true);
            sec5Run.setText("V. DISPOSITION & CLEARANCE SUMMARY");

            XWPFParagraph dispPara = document.createParagraph();
            XWPFRun dispRun = dispPara.createRun();
            dispRun.setBold(true);
            dispRun.setText("Summary of Findings: " + report.getDispositionSummary());

            addSpacing(document);

            // 8. ANNEXURE & DEFECT BREAKDOWN METRICS (Table)
            List<ComponentDefect> defects = report.getDefects();
            if (defects != null && !defects.isEmpty()) {
                XWPFParagraph sectionAnnex = document.createParagraph();
                XWPFRun annexRun = sectionAnnex.createRun();
                annexRun.setBold(true);
                annexRun.setText("VI. ANNEXURE: SPATIAL DEFECT ANALYSIS");

                XWPFTable defectTable = document.createTable(defects.size() + 1, 5);
                defectTable.setWidth("100%");
                setTableBorders(defectTable);

                // Headers
                XWPFTableRow header = defectTable.getRow(0);
                setCellTextAndBold(header.getCell(0), "Panel Identification", true);
                setCellTextAndBold(header.getCell(1), "No. of Defects", true);
                setCellTextAndBold(header.getCell(2), "Area Per Panel (mm²)", true);
                setCellTextAndBold(header.getCell(3), "Defect Area (mm²)", true);
                setCellTextAndBold(header.getCell(4), "% Defect Area", true);

                // Populate rows
                for (int i = 0; i < defects.size(); i++) {
                    ComponentDefect defect = defects.get(i);
                    XWPFTableRow row = defectTable.getRow(i + 1);
                    setCellTextAndBold(row.getCell(0), defect.getPanelId(), false);
                    setCellTextAndBold(row.getCell(1), String.valueOf(defect.getNumDefects()), false);
                    setCellTextAndBold(row.getCell(2), String.format("%.2f", defect.getAreaPerPanel()), false);
                    setCellTextAndBold(row.getCell(3), String.format("%.2f", defect.getDefectArea()), false);
                    setCellTextAndBold(row.getCell(4), String.format("%.2f %%", defect.getPercentDefectArea()), false);
                }

                addSpacing(document);
            }

            // 9. ADDENDUM CONSOLIDATION
            List<Addendum> approvedAddenda = report.getAddenda().stream()
                    .filter(a -> "APPROVED".equalsIgnoreCase(a.getStatus()))
                    .toList();

            if (!approvedAddenda.isEmpty()) {
                XWPFParagraph addendumHeaderPara = document.createParagraph();
                XWPFRun addendumHeaderRun = addendumHeaderPara.createRun();
                addendumHeaderRun.setBold(true);
                addendumHeaderRun.setFontSize(12);
                addendumHeaderRun.setColor("FF0000"); // Red color for visual callout
                addendumHeaderRun.setText("VII. APPROVED ADDENDA (CONSOLIDATED)");

                for (Addendum addendum : approvedAddenda) {
                    XWPFParagraph addendumPara = document.createParagraph();
                    addendumPara.setBorderLeft(Borders.DOUBLE);
                    addendumPara.setIndentFromLeft(300);
                    XWPFRun addendumRun = addendumPara.createRun();
                    addendumRun.setText("Released Date: " + addendum.getApprovedDate().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss")) + "\n" +
                                         "Content:\n" + addendum.getContent());
                }
                addSpacing(document);
            }

            // 10. AUTHORIZATION TABLE
            XWPFTable signTable = document.createTable(2, 2);
            signTable.setWidth("100%");
            setTableBorders(signTable);
            
            XWPFTableRow signHeader = signTable.getRow(0);
            setCellTextAndBold(signHeader.getCell(0), "Inspected By:", true);
            setCellTextAndBold(signHeader.getCell(1), "Approved By:", true);

            XWPFTableRow signData = signTable.getRow(1);
            setCellTextAndBold(signData.getCell(0), report.getInspectedByName() + "\n" + report.getInspectedByDetails(), false);
            setCellTextAndBold(signData.getCell(1), report.getApprovedByName() + "\n" + report.getApprovedByDetails(), false);

            addSpacing(document);

            // 11. TARGET DISTRIBUTION BLOCK
            XWPFTable distTable = document.createTable(2, 2);
            distTable.setWidth("100%");
            setTableBorders(distTable);

            XWPFTableRow distRow1 = distTable.getRow(0);
            setCellTextAndBold(distRow1.getCell(0), "To:", true);
            setCellTextAndBold(distRow1.getCell(1), report.getToRouting(), false);

            XWPFTableRow distRow2 = distTable.getRow(1);
            setCellTextAndBold(distRow2.getCell(0), "Cc:", true);
            setCellTextAndBold(distRow2.getCell(1), report.getCcRouting(), false);

            ByteArrayOutputStream bOut = new ByteArrayOutputStream();
            document.write(bOut);
            return bOut.toByteArray();
        }
    }

    private void setMetaRow(XWPFTableRow row, String label, String value) {
        setCellTextAndBold(row.getCell(0), label, true);
        setCellTextAndBold(row.getCell(1), value != null ? value : "N/A", false);
    }

    private void setCellTextAndBold(XWPFTableCell cell, String text, boolean bold) {
        // Clear default paragraphs
        while (!cell.getParagraphs().isEmpty()) {
            cell.removeParagraph(0);
        }
        XWPFParagraph p = cell.addParagraph();
        p.setSpacingBefore(100);
        p.setSpacingAfter(100);
        
        String[] lines = text.split("\n");
        for (int i = 0; i < lines.length; i++) {
            XWPFRun r = p.createRun();
            r.setFontFamily("Arial");
            r.setFontSize(10);
            r.setBold(bold);
            r.setText(lines[i]);
            if (i < lines.length - 1) {
                p.createRun().addBreak();
            }
        }
    }

    private void addSpacing(XWPFDocument document) {
        XWPFParagraph spacing = document.createParagraph();
        spacing.setSpacingAfter(200);
    }

    private void setTableBorders(XWPFTable table) {
        CTTblPr tblPr = table.getCTTbl().getTblPr();
        if (tblPr != null && tblPr.isSetTblBorders()) {
            tblPr.getTblBorders().getTop().setVal(org.openxmlformats.schemas.wordprocessingml.x2006.main.STBorder.SINGLE);
            tblPr.getTblBorders().getBottom().setVal(org.openxmlformats.schemas.wordprocessingml.x2006.main.STBorder.SINGLE);
            tblPr.getTblBorders().getLeft().setVal(org.openxmlformats.schemas.wordprocessingml.x2006.main.STBorder.SINGLE);
            tblPr.getTblBorders().getRight().setVal(org.openxmlformats.schemas.wordprocessingml.x2006.main.STBorder.SINGLE);
            tblPr.getTblBorders().getInsideH().setVal(org.openxmlformats.schemas.wordprocessingml.x2006.main.STBorder.SINGLE);
            tblPr.getTblBorders().getInsideV().setVal(org.openxmlformats.schemas.wordprocessingml.x2006.main.STBorder.SINGLE);
        }
    }
}
