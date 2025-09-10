package com.graphmind.persistence.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Table(name = "execution_states")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExecutionStateEntity {
    
    @Id
    private String executionId;
    
    private String userId;
    
    @Column(length = 2000)
    private String query;
    
    @Column(columnDefinition = "TEXT")
    private String context;
    
    @Column(columnDefinition = "TEXT")
    private String subTasks;
    
    @Column(columnDefinition = "TEXT")
    private String retrievedChunks;
    
    @Column(columnDefinition = "TEXT")
    private String toolInvocations;
    
    private String currentNode;
    private String nextNode;
    
    private Boolean needsRetrieval;
    private Boolean needsValidation;
    private Boolean requiresReplan;
    
    private Integer retryCount;
    private Integer maxRetries;
    
    @Column(columnDefinition = "TEXT")
    private String finalAnswer;
    
    @Column(columnDefinition = "TEXT")
    private String citations;
    
    @Enumerated(EnumType.STRING)
    private ExecutionStatus status;
    
    private Instant startTime;
    private Instant endTime;
    
    @Column(columnDefinition = "TEXT")
    private String metadata;
    
    @Version
    private Long version;
    
    public enum ExecutionStatus {
        PENDING, RUNNING, COMPLETED, FAILED, NEEDS_RETRY
    }
}
