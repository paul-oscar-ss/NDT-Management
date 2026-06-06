package com.ndt.app.models;

import jakarta.persistence.*;

@Entity
@Table(name = "ndt_attachments")
public class NdtAttachment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String fileName;
    private String fileType;
    
    @Column(columnDefinition = "TEXT")
    private String filePath;

    @ManyToOne
    @JoinColumn(name = "request_id")
    private NdtRequest request;

    public NdtAttachment() {}

    public NdtAttachment(String fileName, String fileType, String filePath, NdtRequest request) {
        this.fileName = fileName;
        this.fileType = fileType;
        this.filePath = filePath;
        this.request = request;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }

    public String getFileType() { return fileType; }
    public void setFileType(String fileType) { this.fileType = fileType; }

    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }

    public NdtRequest getRequest() { return request; }
    public void setRequest(NdtRequest request) { this.request = request; }
}
