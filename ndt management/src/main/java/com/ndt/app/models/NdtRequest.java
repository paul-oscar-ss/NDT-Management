package com.ndt.app.models;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "ndt_requests")
public class NdtRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String requestNo;

    // Core Identifiers
    private String projectName;
    private String componentName;
    private String ndtMethod;
    
    @Column(columnDefinition = "TEXT")
    private String testObjective;
    
    @Column(columnDefinition = "TEXT")
    private String specificItemDetails; // Profile details for Polyimide Pipes

    // Tracking Attributes
    private String previousNdtHistory;
    private String previousNdtReportNumber;
    private String deviceIdentificationNumber;
    private String batchNumber;
    private String drawingSketchRefNumber;
    private Integer quantity;

    // Logistics & Safety
    private String stageOfInspection;
    private String locationInterfaceToTest;
    private String endUseEnvironment;
    
    @Column(columnDefinition = "TEXT")
    private String safetyHandlingInstructions;
    
    @Column(columnDefinition = "TEXT")
    private String remarks; // Unbound string

    // Indenter/Client Metadata
    private String indenterName;
    private String indenterDivisionName;
    private String contactPhoneNumber;
    private String indenterDivisionHeadMailId;
    private String locationOfItem;

    // Status and Auditing
    private String status; // SAVED, SUBMITTED, AWAITING_NDT, WAITING_FOR_NDT, REVERTED, CLOSED
    private LocalDateTime createdDate;
    
    @ManyToOne
    @JoinColumn(name = "created_by")
    private User createdBy;

    @OneToMany(mappedBy = "request", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<NdtAttachment> attachments = new ArrayList<>();

    @OneToOne(mappedBy = "request", cascade = CascadeType.ALL, orphanRemoval = true)
    private NdtReport report;

    public NdtRequest() {}

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getRequestNo() { return requestNo; }
    public void setRequestNo(String requestNo) { this.requestNo = requestNo; }

    public String getProjectName() { return projectName; }
    public void setProjectName(String projectName) { this.projectName = projectName; }

    public String getComponentName() { return componentName; }
    public void setComponentName(String componentName) { this.componentName = componentName; }

    public String getNdtMethod() { return ndtMethod; }
    public void setNdtMethod(String ndtMethod) { this.ndtMethod = ndtMethod; }

    public String getTestObjective() { return testObjective; }
    public void setTestObjective(String testObjective) { this.testObjective = testObjective; }

    public String getSpecificItemDetails() { return specificItemDetails; }
    public void setSpecificItemDetails(String specificItemDetails) { this.specificItemDetails = specificItemDetails; }

    public String getPreviousNdtHistory() { return previousNdtHistory; }
    public void setPreviousNdtHistory(String previousNdtHistory) { this.previousNdtHistory = previousNdtHistory; }

    public String getPreviousNdtReportNumber() { return previousNdtReportNumber; }
    public void setPreviousNdtReportNumber(String previousNdtReportNumber) { this.previousNdtReportNumber = previousNdtReportNumber; }

    public String getDeviceIdentificationNumber() { return deviceIdentificationNumber; }
    public void setDeviceIdentificationNumber(String deviceIdentificationNumber) { this.deviceIdentificationNumber = deviceIdentificationNumber; }

    public String getBatchNumber() { return batchNumber; }
    public void setBatchNumber(String batchNumber) { this.batchNumber = batchNumber; }

    public String getDrawingSketchRefNumber() { return drawingSketchRefNumber; }
    public void setDrawingSketchRefNumber(String drawingSketchRefNumber) { this.drawingSketchRefNumber = drawingSketchRefNumber; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }

    public String getStageOfInspection() { return stageOfInspection; }
    public void setStageOfInspection(String stageOfInspection) { this.stageOfInspection = stageOfInspection; }

    public String getLocationInterfaceToTest() { return locationInterfaceToTest; }
    public void setLocationInterfaceToTest(String locationInterfaceToTest) { this.locationInterfaceToTest = locationInterfaceToTest; }

    public String getEndUseEnvironment() { return endUseEnvironment; }
    public void setEndUseEnvironment(String endUseEnvironment) { this.endUseEnvironment = endUseEnvironment; }

    public String getSafetyHandlingInstructions() { return safetyHandlingInstructions; }
    public void setSafetyHandlingInstructions(String safetyHandlingInstructions) { this.safetyHandlingInstructions = safetyHandlingInstructions; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }

    public String getIndenterName() { return indenterName; }
    public void setIndenterName(String indenterName) { this.indenterName = indenterName; }

    public String getIndenterDivisionName() { return indenterDivisionName; }
    public void setIndenterDivisionName(String indenterDivisionName) { this.indenterDivisionName = indenterDivisionName; }

    public String getContactPhoneNumber() { return contactPhoneNumber; }
    public void setContactPhoneNumber(String contactPhoneNumber) { this.contactPhoneNumber = contactPhoneNumber; }

    public String getIndenterDivisionHeadMailId() { return indenterDivisionHeadMailId; }
    public void setIndenterDivisionHeadMailId(String indenterDivisionHeadMailId) { this.indenterDivisionHeadMailId = indenterDivisionHeadMailId; }

    public String getLocationOfItem() { return locationOfItem; }
    public void setLocationOfItem(String locationOfItem) { this.locationOfItem = locationOfItem; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getCreatedDate() { return createdDate; }
    public void setCreatedDate(LocalDateTime createdDate) { this.createdDate = createdDate; }

    public User getCreatedBy() { return createdBy; }
    public void setCreatedBy(User createdBy) { this.createdBy = createdBy; }

    public List<NdtAttachment> getAttachments() { return attachments; }
    public void setAttachments(List<NdtAttachment> attachments) { this.attachments = attachments; }

    public NdtReport getReport() { return report; }
    public void setReport(NdtReport report) { this.report = report; }
}
