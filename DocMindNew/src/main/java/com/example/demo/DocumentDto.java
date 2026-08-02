package com.example.demo;

import java.util.UUID;

public class DocumentDto {
    private UUID documentId;
    private String filename;
    private Integer totalChunks;
    private String status;

    public DocumentDto(UUID documentId, String filename,
                       Integer totalChunks, String status) {
        this.documentId = documentId;
        this.filename = filename;
        this.totalChunks = totalChunks;
        this.status = status;
    }

    public UUID getDocumentId() { return documentId; }
    public String getFilename() { return filename; }
    public Integer getTotalChunks() { return totalChunks; }
    public String getStatus() { return status; }
}