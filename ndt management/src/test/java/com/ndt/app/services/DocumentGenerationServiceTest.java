package com.ndt.app.services;

import com.ndt.app.models.ComponentDefect;
import com.ndt.app.models.NdtReport;
import com.ndt.app.models.NdtRequest;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class DocumentGenerationServiceTest {

    @Autowired
    private DocumentGenerationService documentGenerationService;

    @Test
    public void testGenerateReportDocx_Success() throws IOException {
        // Arrange
        NdtRequest request = new NdtRequest();
        request.setRequestNo("REQ-2026-TEST");
        request.setProjectName("TEST PROJECT APEX");
        request.setComponentName("Polyimide Pipes");
        request.setSpecificItemDetails("DN100 Double-Walled");
        request.setNdtMethod("Ultrasonic Pitch-Catch");
        request.setStageOfInspection("Post-Cure Verification");
        request.setTestObjective("Verify bonding integrity along secondary welding seams");
        request.setDeviceIdentificationNumber("SN-9092");
        request.setEndUseEnvironment("High-Vacuum Propellant Feed");
        request.setIndenterName("Dr. Alan Grant");
        request.setIndenterDivisionName("Paleo-Structures Section");
        request.setIndenterDivisionHeadMailId("grant@agency.gov");
        request.setCreatedDate(LocalDateTime.now());

        NdtReport report = new NdtReport();
        report.setId(1L);
        report.setReportNo("No. 0001/26/PIPE/UT/APS NDT/Rec:6199");
        report.setRequest(request);
        report.setStatus("IN_PROGRESS");
        report.setIssuanceDate(LocalDate.now());
        report.setPageTrackingIndex("Page 1 of 1");
        
        report.setTestingEquipment("SoUNDS Mk2 R5");
        report.setModeOfInspection("Pitch catch method");
        report.setOperatingFrequency("75-125 kHz");
        report.setInspectionStartDate(LocalDate.now().minusDays(2));
        report.setInspectionEndDate(LocalDate.now());
        
        report.setCalibrationVerification("Calibration was done using known defect (50X50mm) on reference specimen.");
        report.setObservations("Ultrasonic scans show clear signal echo along most nodes. Minor thickness variations noted on panel boundary.");
        report.setDispositionSummary("0 spot defects & 0 region defects observed.");
        report.setInspectedByName("John Hammond");
        report.setInspectedByDetails("Lead NDT Engineer, Div 4");
        report.setApprovedByName("Ian Malcolm");
        report.setApprovedByDetails("QA Chief Director");
        report.setToRouting("Project Manager, Apex Space");
        report.setCcRouting("Control Room, Lab 12");
        
        report.setDefects(new ArrayList<>());
        report.getDefects().add(new ComponentDefect(report, "Panel Alpha", 2, 400.0, 12.0));
        report.getDefects().add(new ComponentDefect(report, "Panel Beta", 0, 400.0, 0.0));

        // Act
        byte[] docxBytes = documentGenerationService.generateReportDocx(report);

        // Assert
        assertNotNull(docxBytes);
        assertTrue(docxBytes.length > 0);

        // Verify it parses as a valid zip-based XWPFDocument structure
        try (ByteArrayInputStream bIn = new ByteArrayInputStream(docxBytes);
             XWPFDocument parsedDoc = new XWPFDocument(bIn)) {
            assertNotNull(parsedDoc);
            assertFalse(parsedDoc.getParagraphs().isEmpty());
            
            // Check title header paragraph presence
            boolean hasHeaderKeyword = parsedDoc.getParagraphs().stream()
                    .anyMatch(p -> p.getText().contains("integrity evaluation"));
            assertTrue(hasHeaderKeyword, "The document should contain the standard title header keywords");
        }
    }
}
