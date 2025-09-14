// AuditLogRepository.java
package graphmind.persistence.repository;

import com.graphmind.persistence.entity.AuditLogEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLogEntity, Long> {
    
    List<AuditLogEntity> findByExecutionId(String executionId);
    
    List<AuditLogEntity> findByEventType(AuditLogEntity.EventType eventType);
    
    @Query("SELECT a FROM AuditLogEntity a WHERE a.timestamp >= :since ORDER BY a.timestamp DESC")
    List<AuditLogEntity> findRecentLogs(Instant since);
    
    @Query("SELECT a FROM AuditLogEntity a WHERE a.executionId = :executionId ORDER BY a.timestamp ASC")
    List<AuditLogEntity> findExecutionTimeline(String executionId);
}