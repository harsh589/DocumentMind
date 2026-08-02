package com.example.demo;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;



@Service
public class DocumentService {

    private static final Logger log = LoggerFactory.getLogger(DocumentService.class);

    private final VectorStore vectorStore;
    private final DocumentRepo documentRepository;
    private final RateLimiterService rateLimiterService;
    private final ChatClient chatClient;

    @Value("${docmind.chunking.chunk-size:512}")
    private int chunkSize;

    public DocumentService(VectorStore vectorStore,
                           DocumentRepo documentRepository,
                           RateLimiterService rateLimiterService,
                           ChatClient chatClient) {
        this.vectorStore = vectorStore;
        this.documentRepository = documentRepository;
        this.rateLimiterService = rateLimiterService;
        this.chatClient = chatClient;
    }

    // ─── UPLOAD ────────────────────────────────────────────────
    public DocumentDto uploadDocument(
            MultipartFile file, String userId) throws IOException {

        rateLimiterService.checkLimit(userId);

        if (!file.getOriginalFilename().endsWith(".pdf")) {
            throw new IllegalArgumentException("Only PDF files are supported.");
        }

        DocumentModel entity = new DocumentModel();
        entity.setFilename(file.getOriginalFilename());
        entity.setFileSize(file.getSize());
        entity.setUserId(userId);
        entity.setStatus("PROCESSING");
        documentRepository.save(entity);

        try {
            String fullText = extractTextFromPdf(file);
            log.info("Extracted {} characters from PDF", fullText.length());

            List<String> chunks = chunkText(fullText);
            log.info("Created {} chunks", chunks.size());

            List<Document> aiDocuments = new ArrayList<>();
            for (String chunk : chunks) {
                Document doc = new Document(
                    chunk,
                    Map.of(
                        "docId", entity.getId().toString(),
                        "filename", file.getOriginalFilename(),
                        "userId", userId
                    )
                );
                aiDocuments.add(doc);
            }

            vectorStore.add(aiDocuments);

            entity.setStatus("COMPLETED");
            entity.setTotalChunks(chunks.size());
            documentRepository.save(entity);

            log.info("Document {} processed successfully", entity.getId());

            return new DocumentDto(
                entity.getId(),
                entity.getFilename(),
                chunks.size(),
                "COMPLETED"
            );

        } catch (Exception e) {
            entity.setStatus("FAILED");
            documentRepository.save(entity);
            log.error("Failed to process document: {}", e.getMessage());
            throw e;
        }
    }

    // ─── QUERY ─────────────────────────────────────────────────
    public QueryResponse queryDocument(
            String docId, String question, String userId) {

        rateLimiterService.checkLimit(userId);

        SearchRequest searchRequest = SearchRequest
                .builder()
                .query(question)
                .topK(4)
                .filterExpression("docId == '" + docId + "'")
                .build();

        List<Document> relevantChunks = vectorStore.similaritySearch(searchRequest);
        log.info("Found {} relevant chunks for query", relevantChunks.size());

        if (relevantChunks.isEmpty()) {
            return new QueryResponse(
                "No relevant information found in the document.",
                0,
                docId
            );
        }

        String context = relevantChunks.stream()
                .map(Document::getText)
                .reduce("", (a, b) -> a + "\n\n" + b);

        String prompt = """
                You are a helpful document assistant.
                Answer ONLY based on the context below.
                If not found, say "I don't know based on the document."

                CONTEXT:
                %s

                QUESTION:
                %s

                ANSWER:
                """.formatted(context, question);

        String answer = chatClient.prompt()
                .user(prompt)
                .call()
                .content();

        return new QueryResponse(answer, relevantChunks.size(), docId);
    }

    // ─── LIST ──────────────────────────────────────────────────
    public List<DocumentModel> listDocuments(String userId) {
        return documentRepository.findByUserId(userId);
    }

    // ─── HELPER: PDF Extract ───────────────────────────────────
    private String extractTextFromPdf(MultipartFile file) throws IOException {
        try (PDDocument pdf = Loader.loadPDF(file.getBytes())) {
            return new PDFTextStripper().getText(pdf);
        }
    }

    // ─── HELPER: Chunking ──────────────────────────────────────
    private List<String> chunkText(String text) {
        List<String> chunks = new ArrayList<>();
        String[] words = text.split("\\s+");
        StringBuilder chunk = new StringBuilder();
        int count = 0;

        for (String word : words) {
            chunk.append(word).append(" ");
            count++;
            if (count >= chunkSize) {
                chunks.add(chunk.toString().trim());
                chunk = new StringBuilder();
                count = 0;
            }
        }

        if (!chunk.isEmpty()) {
            chunks.add(chunk.toString().trim());
        }

        return chunks;
    }
}

