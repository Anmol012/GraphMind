package com.graphmind.persistence.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Table(name = "vectors")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VectorEntity {
    
    @Id
    private String id;
    
    private String documentId;
    
    @Column(columnDefinition = "TEXT")
    private String content;
    
    @Column(columnDefinition = "vector(1536)")
    private String embedding;
    
    @Column(columnDefinition = "TEXT")
    private String metadata;
    
    private Integer chunkIndex;
    
    private Instant timestamp;
}