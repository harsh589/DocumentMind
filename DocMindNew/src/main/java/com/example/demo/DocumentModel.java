package com.example.demo;

import java.time.LocalDateTime;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "documentsTable")
public class DocumentModel {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String filename;
    private Long fileSize;
    private String userId;

    @Column(nullable = false)
    private String status;

    private Integer totalChunks;

    @Column(updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public UUID getId() { return id; }
    public String getFilename() { return filename; }
    public Long getFileSize() { return fileSize; }
    public String getUserId() { return userId; }
    public String getStatus() { return status; }
    public Integer getTotalChunks() { return totalChunks; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public void setId(UUID id) { this.id = id; }
    public void setFilename(String filename) { this.filename = filename; }
    public void setFileSize(Long fileSize) { this.fileSize = fileSize; }
    public void setUserId(String userId) { this.userId = userId; }
    public void setStatus(String status) { this.status = status; }
    public void setTotalChunks(Integer totalChunks) { this.totalChunks = totalChunks; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}