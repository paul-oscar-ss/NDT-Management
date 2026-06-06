package com.ndt.app.models;

import jakarta.persistence.*;

@Entity
@Table(name = "component_defects")
public class ComponentDefect {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "report_id", nullable = false)
    private NdtReport report;

    private String panelId;
    private Integer numDefects;
    private Double areaPerPanel; // mm^2
    private Double defectArea;   // mm^2

    public ComponentDefect() {}

    public ComponentDefect(NdtReport report, String panelId, Integer numDefects, Double areaPerPanel, Double defectArea) {
        this.report = report;
        this.panelId = panelId;
        this.numDefects = numDefects;
        this.areaPerPanel = areaPerPanel;
        this.defectArea = defectArea;
    }

    // Dynamic percent calculation helper
    public Double getPercentDefectArea() {
        if (areaPerPanel == null || areaPerPanel == 0) {
            return 0.0;
        }
        double percentage = (defectArea / areaPerPanel) * 100.0;
        return Math.round(percentage * 100.0) / 100.0; // Round to 2 decimal places
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public NdtReport getReport() { return report; }
    public void setReport(NdtReport report) { this.report = report; }

    public String getPanelId() { return panelId; }
    public void setPanelId(String panelId) { this.panelId = panelId; }

    public Integer getNumDefects() { return numDefects; }
    public void setNumDefects(Integer numDefects) { this.numDefects = numDefects; }

    public Double getAreaPerPanel() { return areaPerPanel; }
    public void setAreaPerPanel(Double areaPerPanel) { this.areaPerPanel = areaPerPanel; }

    public Double getDefectArea() { return defectArea; }
    public void setDefectArea(Double defectArea) { this.defectArea = defectArea; }
}
