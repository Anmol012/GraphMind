package com.graphmind.rag.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
class Chunk {
    private String id;
    private String documentId;
    private String content;
    private Integer chunkIndex;
    private Map<String, Object> metadata;
    private Instant timestamp;
}