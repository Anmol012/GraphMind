
// AuditLogEntity.java
package com.graphmind.persistence.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Table(name = "audit_logs", indexes = {
    @Index(name = "idx_execution_id", columnList = "executionId"),
    @Index(name = "idx_timestamp", columnList = "timestamp")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuditLogEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String executionId;
    
    private String userId;
    
    @Enumerated(EnumType.STRING)
    private EventType eventType;
    
    private String component;
    
    @Column(columnDefinition = "TEXT")
    private String message;
    
    @Column(columnDefinition = "TEXT")
    private String details;
    
    private Instant timestamp;
    
    public enum EventType {
        EXECUTION_STARTED,
        EXECUTION_COMPLETED,
        EXECUTION_FAILED,
        NODE_EXECUTED,
        TOOL_CALLED,
        RETRIEVAL_PERFORMED,
        VALIDATION_COMPLETED
    }
}