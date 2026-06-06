package com.ndt.app.services;

import com.ndt.app.models.Addendum;
import com.ndt.app.models.ComponentDefect;
import com.ndt.app.models.NdtReport;
import com.ndt.app.models.NdtRequest;
import com.ndt.app.repositories.AddendumRepository;
import com.ndt.app.repositories.ComponentDefectRepository;
import com.ndt.app.repositories.NdtReportRepository;
import com.ndt.app.repositories.NdtRequestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ReportService {

    private final NdtReportRepository reportRepository;
    private final NdtRequestRepository requestRepository;
    private final AddendumRepository addendumRepository;
    private final ComponentDefectRepository defectRepository;
    private final NotificationService notificationService;

    public ReportService(NdtReportRepository reportRepository,
                         NdtRequestRepository requestRepository,
                         AddendumRepository addendumRepository,
                         ComponentDefectRepository defectRepository,
                         NotificationService notificationService) {
        this.reportRepository = reportRepository;
        this.requestRepository = requestRepository;
        this.addendumRepository = addendumRepository;
        this.defectRepository = defectRepository;
        this.notificationService = notificationService;
    }

    public NdtReport initializeReport(NdtRequest request) {
        NdtReport report = new NdtReport();
        report.setRequest(request);
        report.setReportNo(generateReportNo(request));
        report.setStatus("PENDING");
        report.setIssuanceDate(LocalDate.now());
        report.setPageTrackingIndex("Page 1 of 1");
        return reportRepository.save(report);
    }

    public NdtReport saveOrUpdateReport(NdtReport updatedReport) {
        NdtReport report = reportRepository.findById(updatedReport.getId())
                .orElseThrow(() -> new IllegalArgumentException("Report not found: " + updatedReport.getId()));

        report.setTestingEquipment(updatedReport.getTestingEquipment());
        report.setModeOfInspection(updatedReport.getModeOfInspection());
        report.setOperatingFrequency(updatedReport.getOperatingFrequency());
        report.setInspectionStartDate(updatedReport.getInspectionStartDate());
        report.setInspectionEndDate(updatedReport.getInspectionEndDate());
        report.setCalibrationVerification(updatedReport.getCalibrationVerification());
        report.setObservations(updatedReport.getObservations());
        report.setDispositionSummary(updatedReport.getDispositionSummary());
        report.setInspectedByName(updatedReport.getInspectedByName());
        report.setInspectedByDetails(updatedReport.getInspectedByDetails());
        report.setApprovedByName(updatedReport.getApprovedByName());
        report.setApprovedByDetails(updatedReport.getApprovedByDetails());
        report.setToRouting(updatedReport.getToRouting());
        report.setCcRouting(updatedReport.getCcRouting());
        
        if (report.getStatus().equals("PENDING")) {
            report.setStatus("IN_PROGRESS");
        }

        return reportRepository.save(report);
    }

    public void updateReportStatus(Long id, String status) {
        NdtReport report = reportRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Report not found: " + id));
        report.setStatus(status);
        reportRepository.save(report);

        if ("APPROVED".equalsIgnoreCase(status)) {
            // Update request status to CLOSED
            report.getRequest().setStatus("CLOSED");
            requestRepository.save(report.getRequest());
            // Trigger Notification dispatch
            notificationService.sendReportApprovalNotification(report);
        }
    }

    // Trigger Correction Loops back to Tester
    public void triggerTesterCorrectionLoop(Long reportId) {
        updateReportStatus(reportId, "AWAITING_VERIFICATION");
    }

    // Trigger Correction Loops back to Writer
    public void triggerWriterCorrectionLoop(Long reportId) {
        updateReportStatus(reportId, "AWAITING_REVIEW");
    }

    // Addendum Processing
    public Addendum addAddendum(Long reportId, String content, com.ndt.app.models.User author) {
        NdtReport report = reportRepository.findById(reportId)
                .orElseThrow(() -> new IllegalArgumentException("Report not found: " + reportId));
        
        Addendum addendum = new Addendum(report, content, "PENDING", LocalDateTime.now(), author);
        return addendumRepository.save(addendum);
    }

    public void approveAddendum(Long addendumId) {
        Addendum addendum = addendumRepository.findById(addendumId)
                .orElseThrow(() -> new IllegalArgumentException("Addendum not found: " + addendumId));
        
        addendum.setStatus("APPROVED");
        addendum.setApprovedDate(LocalDateTime.now());
        addendumRepository.save(addendum);

        // Send Email notifications for addendum release
        notificationService.sendAddendumReleaseNotification(addendum);
    }

    public void rejectAddendum(Long addendumId) {
        Addendum addendum = addendumRepository.findById(addendumId)
                .orElseThrow(() -> new IllegalArgumentException("Addendum not found: " + addendumId));
        addendum.setStatus("REJECTED");
        addendumRepository.save(addendum);
    }

    // Defect table helpers
    public ComponentDefect addDefect(Long reportId, ComponentDefect defect) {
        NdtReport report = reportRepository.findById(reportId)
                .orElseThrow(() -> new IllegalArgumentException("Report not found: " + reportId));
        defect.setReport(report);
        return defectRepository.save(defect);
    }

    public void clearDefects(Long reportId) {
        NdtReport report = reportRepository.findById(reportId)
                .orElseThrow(() -> new IllegalArgumentException("Report not found: " + reportId));
        report.getDefects().clear();
        reportRepository.save(report);
    }

    public List<NdtReport> getAllReports() {
        return reportRepository.findAll();
    }

    public Optional<NdtReport> getReportById(Long id) {
        return reportRepository.findById(id);
    }

    private synchronized String generateReportNo(NdtRequest request) {
        long count = reportRepository.count();
        // E.g., No. 0042/26/COMP/METHOD/APS NDT/Rec:6199
        int year = LocalDate.now().getYear() % 100;
        String compCode = request.getComponentName().replaceAll("[^a-zA-Z]", "").toUpperCase();
        if (compCode.length() > 4) compCode = compCode.substring(0, 4);
        String methodCode = request.getNdtMethod().replaceAll("[^a-zA-Z]", "").toUpperCase();
        if (methodCode.length() > 4) methodCode = methodCode.substring(0, 4);
        
        return String.format("No. %04d/%02d/%s/%s/APS NDT/Rec:6199", 
                count + 1, year, compCode, methodCode);
    }
}
