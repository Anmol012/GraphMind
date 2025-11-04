package graphmind.api.controller;

import graphmind.api.dto.IngestRequest;
import graphmind.api.dto.IngestResponse;
import graphmind.rag.embedding.EmbeddingService;
import graphmind.rag.ingestion.DocumentProcessor;
import graphmind.rag.model.Chunk;
import graphmind.rag.model.Document;
import graphmind.rag.retrieval.VectorStore;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class IngestController {
    
    private final DocumentProcessor documentProcessor;
    private final EmbeddingService embeddingService;
    private final VectorStore vectorStore;
    
    @PostMapping("/ingest")
    public ResponseEntity<IngestResponse> ingestDocument(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "chunkSize", required = false, defaultValue = "512") int chunkSize,
            @RequestParam(value = "overlap", required = false, defaultValue = "50") int overlap) {
        
        log.info("Ingesting document: {} (size: {} bytes)", file.getOriginalFilename(), file.getSize());
        
        try {
            String fileType = getFileExtension(file.getOriginalFilename());
            
            Document document = documentProcessor.processDocument(
                file.getInputStream(),
                file.getOriginalFilename(),
                fileType
            );
            
            List<Chunk> chunks = documentProcessor.chunkDocument(document, chunkSize, overlap);
            
            List<float[]> embeddings = embeddingService.embedChunks(chunks);
            
            vectorStore.storeBatch(chunks, embeddings);
            
            IngestResponse response = IngestResponse.builder()
                .documentId(document.getId())
                .fileName(file.getOriginalFilename())
                .chunksCreated(chunks.size())
                .status("SUCCESS")
                .message("Document ingested successfully")
                .build();
            
            log.info("Document ingested: {} with {} chunks", document.getId(), chunks.size());
            
            return ResponseEntity.ok(response);
            
        } catch (IOException e) {
            log.error("Failed to ingest document", e);
            
            IngestResponse errorResponse = IngestResponse.builder()
                .fileName(file.getOriginalFilename())
                .status("FAILED")
                .message("Failed to ingest document: " + e.getMessage())
                .build();
            
            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }
    
    @PostMapping("/ingest/batch")
    public ResponseEntity<List<IngestResponse>> ingestBatch(
            @RequestParam("files") List<MultipartFile> files,
            @RequestParam(value = "chunkSize", required = false, defaultValue = "512") int chunkSize,
            @RequestParam(value = "overlap", required = false, defaultValue = "50") int overlap) {
        
        log.info("Batch ingesting {} documents", files.size());
        
        List<IngestResponse> responses = files.stream()
            .map(file -> ingestDocument(file, chunkSize, overlap).getBody())
            .toList();
        
        return ResponseEntity.ok(responses);
    }
    
    @GetMapping("/ingest/status")
    public ResponseEntity<IngestStatusResponse> getStatus() {
        int totalVectors = vectorStore.size();
        
        IngestStatusResponse status = IngestStatusResponse.builder()
            .totalDocuments(totalVectors)
            .status("READY")
            .build();
        
        return ResponseEntity.ok(status);
    }
    
    private String getFileExtension(String filename) {
        if (filename == null) {
            return "txt";
        }
        
        int lastDot = filename.lastIndexOf('.');
        if (lastDot == -1) {
            return "txt";
        }
        
        return filename.substring(lastDot + 1).toLowerCase();
    }
    
    @lombok.Builder
    @lombok.Data
    private static class IngestStatusResponse {
        private int totalDocuments;
        private String status;
    }
}