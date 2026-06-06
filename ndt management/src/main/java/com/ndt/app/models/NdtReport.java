package com.ndt.app.models;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "ndt_reports")
public class NdtReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String reportNo; // Format: No. xxxx/xx/xxxx/xxxx/APS NDT/Rec:6199

    @OneToOne
    @JoinColumn(name = "request_id", nullable = false)
    private NdtRequest request;

    private String status; // PENDING, IN_PROGRESS, AWAITING_VERIFICATION, AWAITING_REVIEW, AWAITING_APPROVAL, APPROVED
    
    private LocalDate issuanceDate;
    private String pageTrackingIndex; // e.g. Page 1 of 3

    // Technical Environment Summary
    private String testingEquipment;   // e.g. SoUNDS Mk2 R5
    private String modeOfInspection;   // e.g. Pitch catch method
    private String operatingFrequency; // e.g. Tx/Rx kHz ranges
    private LocalDate inspectionStartDate;
    private LocalDate inspectionEndDate;

    // Calibration Block
    @Column(columnDefinition = "TEXT")
    private String calibrationVerification; // e.g., Calibration was done using known defect...

    // Observations
    @Column(columnDefinition = "TEXT")
    private String observations; // Unbound string

    // Disposition & Clearance Summary
    private String dispositionSummary; // e.g., 33 nos. of spot defects & 4 nos. of region defects observed

    // Authorization Table
    private String inspectedByName;
    private String inspectedByDetails; // Grade/Division
    private String approvedByName;
    private String approvedByDetails; // Designation/Entity

    // Target Distribution Block
    @Column(columnDefinition = "TEXT")
    private String toRouting;
    
    @Column(columnDefinition = "TEXT")
    private String ccRouting;

    @OneToMany(mappedBy = "report", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ComponentDefect> defects = new ArrayList<>();

    @OneToMany(mappedBy = "report", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Addendum> addenda = new ArrayList<>();

    public NdtReport() {}

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getReportNo() { return reportNo; }
    public void setReportNo(String reportNo) { this.reportNo = reportNo; }

    public NdtRequest getRequest() { return request; }
    public void setRequest(NdtRequest request) { this.request = request; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDate getIssuanceDate() { return issuanceDate; }
    public void setIssuanceDate(LocalDate issuanceDate) { this.issuanceDate = issuanceDate; }

    public String getPageTrackingIndex() { return pageTrackingIndex; }
    public void setPageTrackingIndex(String pageTrackingIndex) { this.pageTrackingIndex = pageTrackingIndex; }

    public String getTestingEquipment() { return testingEquipment; }
    public void setTestingEquipment(String testingEquipment) { this.testingEquipment = testingEquipment; }

    public String getModeOfInspection() { return modeOfInspection; }
    public void setModeOfInspection(String modeOfInspection) { this.modeOfInspection = modeOfInspection; }

    public String getOperatingFrequency() { return operatingFrequency; }
    public void setOperatingFrequency(String operatingFrequency) { this.operatingFrequency = operatingFrequency; }

    public LocalDate getInspectionStartDate() { return inspectionStartDate; }
    public void setInspectionStartDate(LocalDate inspectionStartDate) { this.inspectionStartDate = inspectionStartDate; }

    public LocalDate getInspectionEndDate() { return inspectionEndDate; }
    public void setInspectionEndDate(LocalDate inspectionEndDate) { this.inspectionEndDate = inspectionEndDate; }

    public String getCalibrationVerification() { return calibrationVerification; }
    public void setCalibrationVerification(String calibrationVerification) { this.calibrationVerification = calibrationVerification; }

    public String getObservations() { return observations; }
    public void setObservations(String observations) { this.observations = observations; }

    public String getDispositionSummary() { return dispositionSummary; }
    public void setDispositionSummary(String dispositionSummary) { this.dispositionSummary = dispositionSummary; }

    public String getInspectedByName() { return inspectedByName; }
    public void setInspectedByName(String inspectedByName) { this.inspectedByName = inspectedByName; }

    public String getInspectedByDetails() { return inspectedByDetails; }
    public void setInspectedByDetails(String inspectedByDetails) { this.inspectedByDetails = inspectedByDetails; }

    public String getApprovedByName() { return approvedByName; }
    public void setApprovedByName(String approvedByName) { this.approvedByName = approvedByName; }

    public String getApprovedByDetails() { return approvedByDetails; }
    public void setApprovedByDetails(String approvedByDetails) { this.approvedByDetails = approvedByDetails; }

    public String getToRouting() { return toRouting; }
    public void setToRouting(String toRouting) { this.toRouting = toRouting; }

    public String getCcRouting() { return ccRouting; }
    public void setCcRouting(String ccRouting) { this.ccRouting = ccRouting; }

    public List<ComponentDefect> getDefects() { return defects; }
    public void setDefects(List<ComponentDefect> defects) { this.defects = defects; }

    public List<Addendum> getAddenda() { return addenda; }
    public void setAddenda(List<Addendum> addenda) { this.addenda = addenda; }
}
