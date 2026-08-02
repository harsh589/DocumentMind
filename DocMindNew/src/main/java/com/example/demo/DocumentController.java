package com.example.demo;

import java.io.IOException;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;


@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    private static final Logger log = LoggerFactory.getLogger(DocumentController.class);

    private final DocumentService documentService;

    public DocumentController(DocumentService documentService) {
        this.documentService = documentService;
    }

    @PostMapping("/upload")
    public ResponseEntity<DocumentDto> uploadDocument(
            @RequestParam("file") MultipartFile file,
            @RequestHeader("X-User-Id") String userId) {
        try {
            log.info("Upload request from user: {}", userId);
            DocumentDto response = documentService.uploadDocument(file, userId);
            return ResponseEntity.ok(response);
        } catch (IOException e) {
            log.error("Upload failed: {}", e.getMessage());
            return ResponseEntity.internalServerError().build();
        }
    }

    @PostMapping("/{docId}/query")
    public ResponseEntity<QueryResponse> queryDocument(
            @PathVariable String docId,
            @RequestBody QueryRequest request,
            @RequestHeader("X-User-Id") String userId) {
        log.info("Query request from user: {} for doc: {}", userId, docId);
        QueryResponse response = documentService.queryDocument(
            docId, request.getQuestion(), userId);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<DocumentModel>> listDocuments(
            @RequestHeader("X-User-Id") String userId) {
        log.info("List request from user: {}", userId);
        return ResponseEntity.ok(documentService.listDocuments(userId));
    }
}





