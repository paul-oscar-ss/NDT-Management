package com.ndt.app.models;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "addenda")
public class Addendum {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "report_id", nullable = false)
    private NdtReport report;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String content; // The text content of the addendum

    private String status; // PENDING, APPROVED, REJECTED

    private LocalDateTime createdDate;
    private LocalDateTime approvedDate;

    @ManyToOne
    @JoinColumn(name = "created_by")
    private User createdBy;

    public Addendum() {}

    public Addendum(NdtReport report, String content, String status, LocalDateTime createdDate, User createdBy) {
        this.report = report;
        this.content = content;
        this.status = status;
        this.createdDate = createdDate;
        this.createdBy = createdBy;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public NdtReport getReport() { return report; }
    public void setReport(NdtReport report) { this.report = report; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getCreatedDate() { return createdDate; }
    public void setCreatedDate(LocalDateTime createdDate) { this.createdDate = createdDate; }

    public LocalDateTime getApprovedDate() { return approvedDate; }
    public void setApprovedDate(LocalDateTime approvedDate) { this.approvedDate = approvedDate; }

    public User getCreatedBy() { return createdBy; }
    public void setCreatedBy(User createdBy) { this.createdBy = createdBy; }
}
