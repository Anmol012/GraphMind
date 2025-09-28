package com.graphmind.rag.ingestion;

import com.graphmind.rag.model.Document;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class MetadataEnricher {
    
    public void enrich(Document document) {
        document.getMetadata().put("ingestion_time", Instant.now().toString());
        document.getMetadata().put("file_type", document.getFileType());
        document.getMetadata().put("file_name", document.getFileName());
        document.getMetadata().put("content_length", document.getContent().length());
    }
}