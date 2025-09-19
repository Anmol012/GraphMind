package com.graphmind.rag.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Map;

// Document.java
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Document {
    private String id;
    private String fileName;
    private String fileType;
    private String content;
    private Map<String, Object> metadata;
    private Instant timestamp;
}