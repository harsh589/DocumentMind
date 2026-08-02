package com.example.demo;

public class QueryResponse {
    private String answer;
    private Integer chunksUsed;
    private String documentId;

    public QueryResponse(String answer, Integer chunksUsed, String documentId) {
        this.answer = answer;
        this.chunksUsed = chunksUsed;
        this.documentId = documentId;
    }

    public String getAnswer() { return answer; }
    public Integer getChunksUsed() { return chunksUsed; }
    public String getDocumentId() { return documentId; }
}